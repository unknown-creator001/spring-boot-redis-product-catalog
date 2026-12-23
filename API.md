# API
    curl http://localhost:8080/products/BOOK-01
    curl http://localhost:8080/products/BOOK-01
    docker compose exec redis redis-cli TTL catalog:v1:product:BOOK-01
    curl -X PUT -H 'Content-Type: application/json' -d '{"name":"New workbook","price":30.00}' http://localhost:8080/products/BOOK-01
    curl 'http://localhost:8080/products?limit=2&after=BOOK-01'
    curl http://localhost:8080/actuator/metrics/catalog.cache.hits

GET by SKU returns 404 for missing products. PUT changes an existing product only. Price must be nonnegative with at most two decimal places. GET list uses an exclusive SKU cursor, sorted ascending. Test outage by stopping only Redis, calling GET, and starting Redis again. Observe bounded timeout and fallback.
