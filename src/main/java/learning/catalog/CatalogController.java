package learning.catalog;
import java.util.*;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;
@RestController @RequestMapping("/products")
class CatalogController {
    private final CatalogService service;
    CatalogController(CatalogService service){this.service=service;}
    @GetMapping("/{sku}") Product find(@PathVariable String sku){return service.find(sku);}
    @PutMapping("/{sku}") Product update(@PathVariable String sku,@Valid @RequestBody ProductUpdate request){return service.update(sku,request);}
    @GetMapping List<Product> page(@RequestParam(defaultValue="") String after,@RequestParam(defaultValue="20") int limit){return service.page(after,limit);}
}
