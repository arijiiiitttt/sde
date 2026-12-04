# High Level Design / System Design - Concepts

## 1. Interview framework (45-60 min)
1. **Requirements** - functional (core features), non-functional (scale, latency, availability, consistency, durability). Ask: DAU? read:write ratio? data size? geo?
2. **Estimations** (back-of-envelope): QPS, storage, bandwidth.
3. **API design** (REST endpoints / gRPC) + **data model**.
4. **High-level architecture** (boxes and arrows): clients -> LB -> services -> cache -> DB -> queues -> workers.
5. **Deep dive** into 2-3 hardest components (data partitioning, feed generation, consistency).
6. **Bottlenecks, failure modes, trade-offs, monitoring.**

### Estimation numbers to memorize
- 1 day = 86,400 s ~ 1e5 s. 1M req/day ~ 12 QPS; 100M/day ~ 1,200 QPS. Peak ~ 2-5x avg.
- 1 KB = 1e3 B; 1 M = 1e6; 1 B = 1e9; 1 char = 1 B (ASCII).
- Latency: L1 ~1 ns, RAM ~100 ns, SSD read ~100 us, network in same DC ~0.5 ms, disk seek ~10 ms, cross-continent ~150 ms.
- Storage example: 100M users x 1 KB = 100 GB; 1M photos/day x 200 KB = 200 GB/day ~ 73 TB/year.
- One machine: ~1k-10k simple QPS app, DB ~ thousands QPS; Redis ~100k ops/s.
- Availability: 99.9% = 8.76 h/yr down; 99.99% = 52 min/yr; 99.999% = 5 min/yr.

## 2. Core building blocks
- **Load balancer**: L4/L7; RR, least-conn, consistent hashing; health checks; sticky sessions (avoid).
- **Reverse proxy / API gateway**: auth, rate limiting, routing, TLS termination.
- **Caching**: client, CDN, app cache (Redis/Memcached), DB buffer. Patterns: cache-aside, write-through, write-back. Eviction: LRU/LFU/TTL. Issues: stampede, stale data, hot keys, consistency.
- **CDN**: static + media, push vs pull.
- **Database**: SQL vs NoSQL; indexing; replication (leader-follower); sharding (range/hash/consistent); read replicas; connection pooling.
- **Message queues / streams**: Kafka (log, partitions, consumer groups, replay), RabbitMQ/SQS (task queues). Decouple, buffer spikes, async processing, at-least-once delivery -> idempotent consumers; dead letter queues.
- **Blob/object storage**: S3 for images/videos.
- **Search**: inverted index (Elasticsearch/OpenSearch).
- **Unique ID generation**: UUID, Snowflake (timestamp + machine + sequence), DB ticket server.
- **Rate limiting**: token bucket / sliding window; at gateway; Redis counters.
- **Consistent hashing**: ring + virtual nodes; adding/removing nodes remaps only ~1/N keys.
- **Bloom filter**: probabilistic membership (no false negatives) to avoid DB hits.
- **Service discovery**, **config management**, **circuit breaker**, **retry with exponential backoff + jitter**, **bulkheads**, **timeouts**.
- **Monitoring**: metrics (Prometheus/Grafana), logs (ELK), tracing (Jaeger/OpenTelemetry), alerts, SLI/SLO/SLA.
- **Security**: authN/Z (OAuth2, JWT), HTTPS, input validation, encryption at rest.

## 3. Architectural styles
- **Monolith** (simple, one deploy) vs **Microservices** (independent deploy/scale; cost: network calls, distributed data, ops complexity). Start monolith, split when needed.
- **Event-driven**, **CQRS** (separate read/write models), **Event sourcing**, **Saga**, **Outbox**, **BFF**, **Serverless**.
- **Sync (REST/gRPC) vs async (queue)** communication.
- **Idempotency**: same request repeated -> same effect (idempotency keys for payments).
- **Scalability**: vertical vs horizontal; stateless services scale by adding nodes; push state to DB/cache.
- **Availability**: redundancy, replication, failover (active-passive/active-active), multi-AZ/region, graceful degradation.
- **Consistency models**: strong, eventual, causal, read-your-writes. CAP, PACELC.
- **Consensus**: Raft/Paxos (leader election; used in etcd, ZooKeeper).
- **Data pipelines**: batch (Spark) vs stream (Flink/Kafka Streams); lambda/kappa architecture.

## 4. Classic designs - cheat summaries
### URL shortener (TinyURL)
- API: `POST /shorten`, `GET /{code}` -> 301/302. ~100:1 read:write.
- Code: base62 of auto-increment/Snowflake ID, or hash + collision check; 7 chars base62 = 3.5e12 combos.
- Store: key-value (code -> long URL, ttl, user). Cache hot URLs in Redis. 302 if you want analytics. Rate limit; custom aliases; expiry cleanup.
### Rate limiter
- Algorithms: token bucket, leaky bucket, fixed/sliding window. Redis `INCR` + `EXPIRE` or Lua for atomicity; per-user/IP/API key; distributed via shared Redis; return 429 + `Retry-After`.
### News feed / Twitter timeline
- Fan-out on write (precompute feed per follower; fast reads, heavy for celebrities) vs fan-out on read (compute on request) -> **hybrid** (celebrities pulled at read time). Feed in Redis lists; posts in DB; media in S3+CDN; ranking service.
### Chat system (WhatsApp)
- WebSocket gateway servers, presence service, message store (Cassandra/HBase by chat_id + time), per-user inbox/queue, delivery/read receipts, offline push (APNs/FCM), group chat fan-out, E2E encryption, message ordering by sequence per conversation.
### Notification system
- API -> queue (per channel) -> workers -> providers (email/SMS/push); templates, preferences, dedup, retries with backoff, rate limits per provider, DLQ.
### YouTube/Netflix
- Upload -> object store -> transcoding pipeline (multiple bitrates, chunked, DAG workers) -> CDN; adaptive bitrate streaming (HLS/DASH); metadata DB; recommendations offline.
### Uber / Ride hailing
- Geospatial index (geohash/quadtree/S2) for nearby drivers; location updates via WebSocket (every ~4s) to in-memory store (Redis geo); matching service; trip state machine; surge pricing; payments with idempotency.
### Dropbox / Google Drive
- Chunk files (4 MB), dedupe by hash, metadata DB, block storage, sync via change events/long polling, versioning, delta sync.
### Typeahead/autocomplete
- Trie or sorted prefix index + top-k per prefix precomputed from search logs; cache hot prefixes; update offline.
### Distributed cache / KV store
- Consistent hashing, replication, eviction, write policy, hot key handling; Dynamo-style: quorum (W+R>N), vector clocks/LWW, gossip, hinted handoff, anti-entropy (Merkle trees).
### Web crawler
- URL frontier (priority + politeness per host), fetchers, DNS cache, content dedupe (hash/simhash), robots.txt, bloom filter for seen URLs, distributed by host hash.
### Payment system / E-commerce checkout
- Idempotency keys, ledger (double-entry), saga for order->payment->inventory, exactly-once effect through dedup, reconciliation jobs, inventory reservation with TTL.
### Ticket booking (BookMyShow)
- Seat hold with TTL (Redis lock / DB row lock), strong consistency for inventory, queue for flash traffic, payment callback idempotency.
### Google Docs (collaboration)
- Operational Transform / CRDT, WebSocket, per-doc server affinity, version history.
### Distributed ID generator, Unique counter (likes/views)
- Sharded counters + async aggregation; approximate counters (HyperLogLog for unique counts).

## 5. Data partitioning & replication details
- **Hash sharding** (uniform) vs **range** (range scans, hotspots). Choose shard key by access pattern; avoid monotonic keys on range shards.
- **Resharding**: consistent hashing, virtual nodes, pre-split shards.
- **Replication**: leader-follower for read scale; promote on failure; async lag; multi-region.
- **Quorum**: N replicas, W writes, R reads; W+R>N -> strong-ish consistency.

## 6. Reliability patterns
Timeouts everywhere, retries with backoff+jitter (only for idempotent ops), circuit breaker, bulkhead, fallback/graceful degradation, backpressure, load shedding, health checks, blue-green/canary deployments, feature flags, chaos testing, runbooks, post-mortems.

## 7. Latency vs throughput optimization
Cache, CDN, async processing, batching, compression, connection reuse, indexes, denormalization, read replicas, pagination, parallelism, edge compute.
