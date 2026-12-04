# HLD Case Studies - Part 2

---
# 11. Payment System
**Requirements:** pay-in/payout, never double charge, auditable, consistent, integrates with PSPs (Stripe/Razorpay/bank).
**Principles:** **idempotency keys** on every request; **double-entry ledger** (each transaction = debit + credit rows; balances derived/verified); immutable append-only records; strong consistency (SQL transactions) for money state; asynchronous reconciliation with PSP/bank files; PCI-DSS (tokenize cards, never store PAN/CVV).
**Flow:** checkout -> Payment Service creates payment (status CREATED, idempotency key unique) -> call PSP (timeout + retry-safe) -> PSP webhook (signature verified, idempotent) updates status -> emit event (Kafka) -> Order service continues. Unknown outcomes (timeouts) -> query PSP / reconcile job.
**Failure handling:** saga for order-payment-inventory; refunds as compensations; retry with backoff; reconciliation jobs detect mismatches; dead-letter + manual review.
**Data:** `payments(id, order_id, amount, currency, status, psp_ref, idempotency_key UNIQUE)`, `ledger_entries(id, txn_id, account_id, debit/credit, amount)`.

---
# 12. E-commerce (Amazon-like) Checkout & Inventory
**Services:** catalog/search, cart, inventory, order, payment, shipping, notification, recommendations. 
**Catalog:** read-heavy -> cache + CDN + Elasticsearch for search; product DB sharded.
**Cart:** Redis/DB per user; merge guest/user carts.
**Inventory consistency (flash sale):** reserve stock atomically (`UPDATE stock SET qty=qty-1 WHERE sku=? AND qty>0` or Redis Lua decrement); reservation with TTL, released on payment failure/timeout; queue requests during spikes (virtual waiting room); avoid oversell, accept slight undersell.
**Order flow (saga):** create order PENDING -> reserve inventory -> authorize payment -> confirm order -> create shipment -> notify. Compensations on failure.
**Deep dive:** hot product contention (sharded counters, pre-allocated stock buckets), price/promotions service, idempotent order creation, eventual consistency for search index, personalization.

---
# 13. Ticket Booking (BookMyShow / Ticketmaster)
**Hard part:** concurrent seat selection and surges on release. **Strong consistency for seats.**
**Design:** seat map cached for browsing (eventual ok); on selection -> **hold** seats (DB row lock `SELECT ... FOR UPDATE` or Redis `SET seat:show:A1 user NX EX 300`); payment within hold time; on success mark BOOKED (transaction), on failure/expiry release (TTL). Unique constraint (show_id, seat_id) as final guard.
**Surges:** virtual queue/waiting room (token-based admission), rate limit, scale read path via cache/CDN, async confirmation emails, idempotent payment callbacks.
**Search:** by city/movie/date using Elasticsearch or indexed SQL.

---
# 14. Distributed Cache / Key-Value Store (Dynamo / Redis-cluster style)
**Goals:** low latency, horizontal scale, high availability, tunable consistency.
**Partitioning:** consistent hashing with virtual nodes. **Replication:** each key stored on N successive ring nodes; **quorum** reads/writes (W+R>N). **Conflict handling:** last-write-wins or vector clocks; read repair; **anti-entropy** with Merkle trees; **hinted handoff** for temporarily down nodes; **gossip** for membership/failure detection; sloppy quorum.
**Single node:** hash table in memory, eviction (LRU/LFU), TTL, persistence via WAL/snapshot; LSM tree (memtable + SSTables + compaction + bloom filters) for disk-backed.
**Client:** smart client or coordinator node; connection pooling; retries.
**Trade-offs:** CAP (AP with tunable), latency vs consistency.

---
# 15. Distributed Message Queue (Kafka-like)
**Topic -> partitions -> segments on disk (append-only log + index).** Producers append (batched, compressed); brokers replicate partitions with leader/follower (ISR); consumers pull and track offsets (stored in internal topic); consumer groups for parallelism; retention & compaction; **zero-copy** reads; controller (KRaft/ZooKeeper) handles metadata/leader election. Delivery semantics via acks, idempotent producers, transactions. Scale by adding partitions/brokers; rebalance on membership change.

---
# 16. Metrics / Monitoring System (Prometheus/Datadog-like)
**Ingest:** agents/exporters push or server pulls metrics (name + labels + timestamp + value); write path through Kafka to absorb bursts; **time-series DB** (Prometheus TSDB, Influx, Timescale) with downsampling (1s -> 1m -> 1h) and retention tiers; compression (delta-of-delta, XOR); sharding by metric/labels.
**Query:** PromQL-like aggregations; dashboards (Grafana); caching of common queries.
**Alerting:** rule evaluator over streams/queries -> alert manager (grouping, dedupe, silence, escalation to PagerDuty/Slack).
**Deep dive:** high-cardinality labels problem, backfill, multi-tenant isolation, HA pairs.

---
# 17. Collaborative Editor (Google Docs)
**Real-time sync:** clients connect via WebSocket to the doc's server (sticky by doc id). Concurrency control: **Operational Transformation** (server transforms concurrent ops to converge) or **CRDTs** (commutative ops; e.g., Yjs, Automerge). Persist operation log + periodic snapshots; versions/history from log; presence + cursors via ephemeral channel; permissions/sharing in metadata DB; offline edits merge on reconnect.

---
# 18. Search Engine (basic design)
**Pipeline:** crawler -> document store -> parsing/tokenizing -> **inverted index** (term -> postings with doc ids, positions, TF) built in batch (MapReduce/Spark) and sharded by document (each shard has full index of subset) with replicas; query: parse -> scatter to shards -> each returns top-k with BM25 + features -> merge -> re-rank (ML, PageRank/authority) -> snippet generation -> cache popular queries. Freshness via incremental/real-time index segments; spell correction; query autocomplete; personalization.

---
# 19. Hotel / Airbnb Booking
**Search** (geo + date availability + filters): Elasticsearch/geo index over listings; availability stored as per-listing date ranges/inventory table. **Booking:** reserve dates atomically (unique constraint on (listing, date) or range-overlap check inside a transaction); hold + payment; prevent overlapping bookings; cancellations/refund policies; reviews after stay; dynamic pricing service; host calendar sync (iCal). Consistency strong for inventory, eventual for search index (re-validate availability at booking).

---
# 20. Leaderboard / Real-time Ranking
Redis sorted set (`ZADD`, `ZREVRANGE`, `ZREVRANK`) per game/season; shard by leaderboard id; for millions of players partition by score range or approximate rank via buckets/percentiles; persist snapshots to DB; top-N cached; time-windowed boards (daily/weekly) by key suffix with TTL.

---
# 21. Unique ID Generator
Requirements: unique, roughly time-ordered, 64-bit, high throughput, no single point of failure. **Snowflake:** 1 sign bit + 41-bit ms timestamp + 10-bit machine id + 12-bit sequence (4096/ms/node). Handle clock going backwards (wait/refuse), machine id assignment via ZooKeeper/config. Alternatives: UUIDv4 (no order), UUIDv7/ULID (time-ordered), DB sequences with step per node, ticket servers.

---
# 22. Counters at Scale (likes, views)
Avoid hot row: **sharded counters** (N sub-counters summed on read), buffer increments in memory/Redis then batch flush to DB, stream (Kafka) -> aggregation (Flink) -> store; approximate uniques with **HyperLogLog**; exact dedupe of likes needs (user, item) unique constraint/set.

---
# 23. Design Google Maps / Navigation (outline)
Map tiles (pre-rendered vector tiles on CDN, zoom levels), graph of road segments with weights, routing via Dijkstra/A*/Contraction Hierarchies (precomputed), real-time traffic from GPS probes (stream processing) updating edge weights, ETA ML models, geospatial index (quadtree/S2/geohash), reverse geocoding.

---
# 24. Design a Pastebin / Gist
Like URL shortener + blob store: unique key generator, content in object storage (S3) with metadata in DB, expiry (TTL), CDN caching, size limits, abuse detection, syntax highlighting client-side.

---
# 25. Design an API Rate Limiting + Throttling Platform for Multi-tenant SaaS
Per-tenant quotas, plan tiers, rules engine, usage metering via streaming pipeline, billing integration, soft vs hard limits, burst handling, dashboards, per-region enforcement with eventual global sync.

---
# Answer template (use for ANY design question)
1. Clarify scope + scale (5 min) 2. Back-of-envelope (3 min) 3. API + data model (5 min) 4. High-level diagram (10 min) 5. Deep dive 2 components (15 min) 6. Bottlenecks, failures, monitoring, trade-offs (7 min).
