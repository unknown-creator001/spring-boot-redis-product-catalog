# Learning guide
1. Trace the first get: Redis miss -> SQL -> JSON serialization -> set with expiry. Trace the next get; compare DB counter.
2. Implement find using cache-aside; catch only cache failures inside cache operations. Never disguise a PostgreSQL outage as a cache miss.
3. Complete invalidate, then update and read back. Explain why deleting before committing is risky. TTL limits normal stale reads, not a strict consistency guarantee.
4. Start/stop Redis, inspect hits/misses/errors and timeouts. Run tests with both services running.
5. Use EXPLAIN ANALYZE select * from product where sku > 'BOOK-01' order by sku limit 2; compare keyset with OFFSET after adding synthetic data.
6. Stretch: TTL jitter, request coalescing, outbox-based invalidation, multi-instance race test, cache version migration, cache size policy. Explain the stale-fill race and why a transactional database remains the source of truth.
Exit criteria: demonstrate hit/miss, invalidation, TTL, outage fallback, pagination and explain eventual consistency.
