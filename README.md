# Redis Product Catalog

A PostgreSQL-backed catalog with cache-aside reads, bounded Redis timeout, TTL and write invalidation.

## Starter branch

Implement the TODOs before consulting the reference. Tests intentionally fail until complete.

## Learning workflow

Use **starter** to implement the commented TODOs independently. **main** is the full reference. Read LEARNING.md and practice each milestone before looking at the solution. The supplied tests compile in starter but intentionally fail until implementation.

Requirements: Java 17+, Maven 3.9 recommended, Git, terminal/IDE. Docker with Compose v2 is also required.

    git clone https://github.com/unknown-creator001/spring-boot-redis-product-catalog.git
    cd spring-boot-redis-product-catalog
    git switch starter
    git switch -c my-learning

    docker compose up -d --wait
    mvn verify
    mvn spring-boot:run

See API.md for curl and cache inspection commands.

Use mvn verify to run the automated tests and create a build. GitHub Actions verifies main and compiles starter. Commit each completed milestone on your learning branch.

## Boundaries

Redis is a performance optimization, not the system of record. Cache-aside is eventually consistent; concurrent stale fills and failed invalidations can return old data until TTL. No public deployment/authentication.

Educational use only, synthetic data only. Never deploy tutorial credentials or unauthenticated services to public networks.
