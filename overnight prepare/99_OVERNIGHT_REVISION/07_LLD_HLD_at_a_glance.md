# LLD + HLD at a glance

## LLD steps
Requirements -> entities -> relationships -> interfaces/enums -> classes -> patterns -> concurrency -> extension points.
Classics: Parking lot (Strategy pricing/allocation, State of spot), Elevator (State + scheduler), Vending (State), ATM (Chain of Resp.), Splitwise (split Strategy + simplify debts heap), BookMyShow (seat lock TTL), Chess/TTT (board + piece polymorphism), LRU (hashmap + DLL), Rate limiter (token bucket), Logger (levels + appenders chain), Notification (Strategy/Factory + queue).

## HLD steps
Requirements -> estimates -> API -> data model -> architecture -> deep dive -> bottlenecks/trade-offs -> monitoring.
**Numbers:** 1M req/day ~ 12 QPS; 86,400 s/day; RAM 100 ns, SSD 100 us, DC network 0.5 ms, cross-continent 150 ms; 99.9% = 8.76 h/yr; 99.99% = 52 min/yr.
**Blocks:** LB (L4/L7) | cache (aside, TTL, LRU) | CDN | SQL/NoSQL | replicas | sharding (consistent hashing) | queues/Kafka | object store | search index | ID gen (Snowflake) | rate limiter | circuit breaker | retries + backoff + jitter | idempotency keys | monitoring (metrics/logs/traces).
**Patterns:** monolith vs microservices, CQRS, event sourcing, saga, outbox, fan-out on write vs read (hybrid for celebrities), 2PC vs saga, leader-follower, quorum W+R>N.
**One-liners per design:**
- URL shortener: base62(ID), KV store + Redis cache, 302 redirect, 100:1 reads.
- Feed: hybrid fan-out, Redis timelines, CDN media.
- Chat: WebSocket gateways, per-chat sequence, offline queue + push, Cassandra.
- Notification: API -> queues per channel -> workers -> providers, retry + DLQ.
- Rate limiter: token bucket in Redis (Lua), 429 + Retry-After.
- YouTube: object store -> transcoding DAG -> CDN, HLS/DASH.
- Uber: geohash/quadtree, location stream, matching, trip state machine.
- Dropbox: chunking + dedupe, metadata DB, sync events.
- Typeahead: trie / top-k per prefix, cache.
- Payments: idempotency, ledger, saga, reconciliation.
Top mistakes: skipping requirements; jumping to microservices; ignoring failure/bottlenecks; not stating trade-offs.
