package learning.catalog;

import java.math.BigDecimal;
import java.time.Duration;
import java.util.*;
import jakarta.validation.constraints.*;
import org.slf4j.LoggerFactory;
import org.springframework.dao.DataAccessException;
import org.springframework.stereotype.Service;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.data.redis.core.StringRedisTemplate;
import tools.jackson.databind.json.JsonMapper;
import io.micrometer.core.instrument.MeterRegistry;

record Product(String sku,String name,BigDecimal price){}
record ProductUpdate(@NotBlank @Size(max=100) String name,@NotNull @DecimalMin("0.00") @Digits(integer=10,fraction=2) BigDecimal price){}

/** Database reads remain correct if Redis is unreachable. Keys are versioned to support schema changes. */
@Service
class CatalogService {
    static final Duration TTL=Duration.ofSeconds(60);
    private final JdbcTemplate jdbc;
    private final StringRedisTemplate redis;
    private final JsonMapper mapper=JsonMapper.builder().build();
    private final MeterRegistry metrics;
    private final org.slf4j.Logger log=LoggerFactory.getLogger(CatalogService.class);
    CatalogService(JdbcTemplate jdbc,StringRedisTemplate redis,MeterRegistry metrics){
        this.jdbc=jdbc;this.redis=redis;this.metrics=metrics;
    }
    String key(String sku){return "catalog:v1:product:"+sku;}
    void validateSku(String sku){if(!sku.matches("[A-Z0-9-]{1,32}"))throw ApiException.bad("Invalid SKU");}
    Product fromDb(String sku){
        metrics.counter("catalog.db.reads").increment();
        return jdbc.query("select sku,name,price from product where sku=?",(rs,n)->new Product(rs.getString(1),rs.getString(2),rs.getBigDecimal(3)),sku)
            .stream().findFirst().orElseThrow(()->ApiException.missing("Product not found"));
    }
    Product find(String sku) {
        // TODO: Read cache first, fall back to SQL on miss or cache error, fill cache with TTL.
        throw new UnsupportedOperationException("TODO implementation");
    }
    Product update(String sku,ProductUpdate request){
        validateSku(sku);
        // JdbcTemplate update is one autocommitted statement here; only invalidate AFTER success.
        int changed=jdbc.update("update product set name=?,price=? where sku=?",request.name(),request.price(),sku);
        if(changed==0)throw ApiException.missing("Product not found");
        invalidate(sku);
        return fromDb(sku);
    }
    void invalidate(String sku){
        // TODO: Delete the cached SKU after a successful database update; handle Redis outages.
        throw new UnsupportedOperationException("TODO implementation");
    }
    List<Product> page(String after,int limit){
        if(limit<1||limit>100)throw ApiException.bad("Limit must be 1..100");
        if(!after.isEmpty())validateSku(after);
        // Keyset pagination: use the last SKU from the preceding page, avoiding expensive OFFSET.
        return jdbc.query("select sku,name,price from product where sku>? order by sku limit ?",
            (rs,n)->new Product(rs.getString(1),rs.getString(2),rs.getBigDecimal(3)),after,limit);
    }
}
