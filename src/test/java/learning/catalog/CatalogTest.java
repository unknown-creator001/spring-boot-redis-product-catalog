package learning.catalog;
import java.math.BigDecimal;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.data.redis.RedisConnectionFailureException;
import org.springframework.jdbc.core.JdbcTemplate;
import io.micrometer.core.instrument.MeterRegistry;
import io.micrometer.core.instrument.simple.SimpleMeterRegistry;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@SpringBootTest
class CatalogTest {
    @Autowired CatalogService service;
    @Autowired StringRedisTemplate redis;
    @Autowired JdbcTemplate jdbc;
    @Autowired MeterRegistry metrics;
    @Test void hitAndInvalidation(){
        String sku="BOOK-01";
        redis.delete(service.key(sku));
        double before=metrics.counter("catalog.db.reads").count();
        var first=service.find(sku);
        assertEquals(first,service.find(sku));
        assertEquals(before+1,metrics.counter("catalog.db.reads").count());
        assertTrue(redis.getExpire(service.key(sku))>0);
        service.update(sku,new ProductUpdate("Updated workbook",new BigDecimal("29.00")));
        assertFalse(Boolean.TRUE.equals(redis.hasKey(service.key(sku))));
        assertEquals("Updated workbook",service.find(sku).name());
    }
    @Test void redisFailureStillReturnsDatabaseRecord(){
        var unavailable=mock(StringRedisTemplate.class);
        when(unavailable.opsForValue()).thenThrow(new RedisConnectionFailureException("offline"));
        var fallback=new CatalogService(jdbc,unavailable,new SimpleMeterRegistry());
        assertEquals("BOOK-02",fallback.find("BOOK-02").sku());
    }
    @Test void keysetPage(){
        var first=service.page("",2);
        assertEquals(2,first.size());
        var next=service.page(first.get(1).sku(),2);
        assertEquals("PEN-01",next.get(0).sku());
        assertThrows(ApiException.class,()->service.page("",0));
    }
}
