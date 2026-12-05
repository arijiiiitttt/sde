% HLD Case Studies
% 30 complete system designs: requirements, estimates, APIs, data models, architecture, deep dives and trade-offs
% Book 10 of 12  |  Level: Intermediate to Advanced  |  Code: com.sd.hld.cases (13 runnable mini-implementations)
# How to read this book
Each design follows the framework from Book 05: **requirements, estimates, API, data model, architecture, deep dive, trade-offs**. Numbers are order-of-magnitude assumptions to practise reasoning, not facts about any company. Where a runnable Java demo exists the class is named (`com.sd.hld.cases.X` or another package).

| # | Design | # | Design |
|---|---|---|---|
| 1 | URL Shortener | 16 | Ride Hailing (Uber) |
| 2 | Pastebin | 17 | Nearby Places (Yelp) |
| 3 | Rate Limiter Service | 18 | Maps and Navigation |
| 4 | Unique ID Generator | 19 | Payment System |
| 5 | Key-Value Store (Dynamo) | 20 | Ticket Booking |
| 6 | Distributed Cache | 21 | Hotel / Airbnb Booking |
| 7 | News Feed | 22 | E-commerce (Amazon) |
| 8 | Twitter | 23 | Web Search Engine |
| 9 | Instagram | 24 | Metrics Monitoring |
| 10 | Chat (WhatsApp) | 25 | Ad Click Aggregation |
| 11 | Notification System | 26 | Distributed Message Queue |
| 12 | Typeahead / Autocomplete | 27 | Distributed Job Scheduler |
| 13 | Web Crawler | 28 | Leaderboard |
| 14 | YouTube / Netflix | 29 | Video Conferencing (Zoom) |
| 15 | Dropbox / Google Drive | 30 | Collaborative Editor (Google Docs) |

# 1. URL Shortener (`UrlShortenerService`, `Base62Codec`)
**Requirements**: create short link (optional alias, expiry), redirect fast, analytics; 100M new URLs/month, 100:1 read:write, 5-year retention.
**Estimates**: 40 writes/s, 4k reads/s (peak 10k); 6B records x 500 B = 3 TB (x3 replicas); hot cache ~35 GB.
**API**: `POST /v1/urls {longUrl, alias?, ttl?} -> {shortUrl}`; `GET /{code} -> 301/302 Location`.
**Data**: `urls(code PK, long_url, user_id, created_at, expires_at)` in a KV/NoSQL store partitioned by code; `clicks` in an append-only stream.
```
 Client -> CDN/LB -> Redirect svc -> Redis (code->url) -miss-> KV store (sharded by code)
                 \-> Create svc -> ID allocator (range lease) -> base62 -> KV store
 Redirect svc -> Kafka (click events) -> analytics pipeline -> OLAP
```
**Deep dive**: (1) **ID generation**: each app server leases a range of 1000 ids from a coordinator (ZooKeeper/DB counter) and encodes base62: no collisions, no per-request coordination (demo proves 4000 unique codes across servers). Predictability can be hidden by multiplying with a coprime and mod 62^7, or by random codes with a uniqueness check. (2) **301 vs 302**: 301 is cached by browsers (less load, no analytics); 302 lets you count clicks and change targets. (3) **Custom alias** uniqueness through `putIfAbsent`/conditional write. (4) **Expiry** via TTL + lazy check. (5) **Abuse**: malware scanning, rate limits, blocklists.
**Trade-offs**: counter-based (short, predictable) vs hash-based (collisions, longer) vs random.

# 2. Pastebin
**Requirements**: store text blobs up to 10 MB, unique URL, expiry, optional private; 1M new pastes/day, 10:1 read:write.
**Estimates**: 12 writes/s; 120 reads/s; 1M x 10 KB avg = 10 GB/day = 3.6 TB/year; large pastes go to object storage.
**Design**: metadata (id, owner, created, expiry, size, s3_key, visibility) in SQL/NoSQL; content in **object storage**; id from key-generation service (pre-generated random keys in a table, handed out in batches); CDN for reads; cleanup job deletes expired paste metadata and blobs (lifecycle rules).
**Deep dive**: key generation service avoids collision handling on the hot path; **syntax highlighting** client-side; **abuse** (spam, malware, secrets leakage): size caps, rate limits, scanning; **deduplicate** identical content by content hash; **private** pastes use unguessable ids + auth check.
**Trade-offs**: store small pastes inline in DB (fewer hops) vs always in object store (uniform).

# 3. Rate Limiter Service (`RateLimiters`)
**Requirements**: limit requests per user/API key/IP/endpoint; low latency (< 2 ms added); distributed across gateways; configurable rules; return 429 + headers.
**Estimates**: 1M req/s through gateways; per-key state tiny (counter + timestamp).
```
 Client -> API gateway -> [local limiter + Redis cluster (Lua token bucket)] -> backend
                         rules service (config, pushed/polled, versioned)
```
**Deep dive**: algorithm choice (token bucket default; sliding-window counter for strict windows); **atomicity** via Redis Lua script (read-refill-decrement in one step) or `INCR+EXPIRE`; **sharding** keys by hash across Redis nodes; **race conditions** across gateways solved by central atomic store, or **local counters with periodic sync** (approximate, faster, can over-admit by gateways x sync window); **hot keys** (one abusive IP): local pre-filter; **failure policy**: fail-open for non-critical APIs, fail-closed for login/payments; multi-tier limits (per user, per IP, global); **fairness** with weighted quotas; **distributed clocks**: use Redis server time.
**Trade-offs**: accuracy vs latency vs cost; centralised vs local.

# 4. Unique ID Generator (`SnowflakeId`)
**Requirements**: 64-bit, roughly time-sortable, 10k+ ids/s per node, no single point of failure.
**Options**: DB auto-increment (bottleneck), UUID (128-bit, unordered), **Snowflake** (41-bit ms timestamp | 10-bit worker | 12-bit sequence), ticket servers, ULID/UUIDv7.
**Deep dive**: worker id assignment through ZooKeeper/etcd lease or config; **sequence overflow** within a millisecond waits for the next ms; **clock rollback** (NTP step back) must be detected and the generator must refuse or wait (demo throws); epoch customisation gives ~69 years; ids leak creation time and volume (acceptable?); **k-ordering** across workers is only approximate (ordering within ms by worker id, not causality).
**Trade-offs**: coordination-free scale vs strict ordering; use consensus-based sequencers only if strict monotonicity is a requirement.

# 5. Key-Value Store (Dynamo-style) (`ConsistentHashing`, `QuorumKvStore`, `LsmTree`, `MerkleTree`)
**Requirements**: get/put by key, high availability, horizontal scale, tunable consistency, low latency; AP system.
```
 Client -> any node (coordinator) -> consistent-hash ring -> preference list (N replicas)
 each node: WAL -> memtable -> SSTables (LSM) + Bloom filters
 background: gossip membership, hinted handoff, read repair, Merkle anti-entropy
```
**Deep dive**: **partitioning** with consistent hashing and virtual nodes (balance, heterogeneity); **replication** to next N distinct nodes clockwise; **quorum** N=3, W=2, R=2 (W+R>N); **versioning** with vector clocks and sibling resolution or LWW; **sloppy quorum + hinted handoff** for availability; **failure detection** by gossip with phi-accrual; **anti-entropy** with Merkle trees per key range; **storage engine** LSM (fast writes) with compaction strategies; **membership change**: new node takes vnodes and streams data; **hot partitions** mitigations.
**Trade-offs**: availability and write throughput vs consistency complexity; for strong consistency use Raft-per-shard (Spanner/etcd style).

# 6. Distributed Cache (`DistributedCacheCluster`, `LruCache`)
**Requirements**: sub-ms reads, millions of QPS, TTL, eviction, HA, minimal staleness.
**Design**: cache servers store data in memory with LRU/LFU; **client-side consistent hashing** or proxy (Twemproxy/Envoy) or Redis Cluster hash slots (16384); **replication** (primary + replica, async) for failover; **eviction** policy + memory limits; **TTL with jitter**.
**Deep dive**: hot keys (local L1 cache, replicate hot keys); stampede (single-flight, locks, stale-while-revalidate); consistency with DB (delete-after-write, TTL, CDC invalidation); **cold start** after node loss (replication factor 2 absorbs failure; demo shows 100% hits vs ~75%); resharding with minimal movement; observability (hit ratio, evictions, latency, memory fragmentation).
**Trade-offs**: write-through vs cache-aside; persistence vs speed; client vs proxy topology.

# 7. News Feed (`NewsFeedFanout`, `SocialFeedLite`)
**Requirements**: post, follow, personalised timeline, low read latency; 300M DAU.
**Estimates**: see Book 05 (reads 70k/s avg; 200k peak).
```
 Post svc -> posts DB + Kafka "PostCreated" -> Fan-out workers -> per-user feed lists (Redis)
 Feed read: feed list (ids) + celebrity posts pulled -> hydrate (post cache, user cache) -> rank -> return
```
**Deep dive**: **push (fan-out on write)** gives O(1) reads but huge write amplification for celebrities; **pull** gives cheap writes, expensive reads; **hybrid**: push for normal users, pull for accounts above a follower threshold (demo: celebrity post causes zero fan-out writes and is merged at read). Feed lists store only **post ids** (capped, e.g., 800) to bound memory; **hydration** from caches; **ranking** (chronological vs ML-ranked with features); **inactive users**: skip fan-out for users not seen in 30 days, build on demand; **pagination** with cursors; **deletes/edits** via tombstones; **social graph** store sharded by user.
**Trade-offs**: freshness vs cost; ranking latency; storage of feeds.

# 8. Twitter
**Requirements**: tweet (280 chars + media), follow, home timeline, user timeline, search, trends, notifications.
**Design**: tweets in sharded store (Snowflake ids: time-sortable, so sort by id); social graph store (follower/followee adjacency, sharded by user); timelines per section 7 (hybrid fan-out); media on object storage + CDN; search via near-real-time inverted index (partitioned by time); **trends** via stream processing: Count-Min Sketch/Space-Saving over sliding windows with decay; **notifications** via the notification pipeline.
**Deep dive**: celebrity tweets (fan-out threshold), **retweets/likes counters** (sharded counters, async aggregation, approximate display), **hot-tweet** read amplification (cache + replicated), **timeline ranking**, **abuse/spam** detection, deletion consistency across caches.
**Trade-offs**: exactness of counters vs scale (eventually consistent counters are fine).

# 9. Instagram
**Requirements**: photo/video upload, feed, follow, likes/comments, stories (24h), explore.
**Design**: upload via **presigned URLs** straight to object storage; async pipeline (Kafka): virus/moderation scan, resize into multiple renditions, thumbnail, extract metadata; metadata in sharded SQL/NoSQL with Snowflake ids; **CDN** for delivery with adaptive sizes; feed via hybrid fan-out; **stories** stored with TTL (24h expiry) and ordered per user; likes counters sharded; **explore** from offline ML recommendations + candidate retrieval.
**Deep dive**: image pipeline idempotency (retries safe), content-addressed storage for dedupe, storage tiering (hot recent, cold old), privacy and block lists applied at read, notification fan-out, geographic replication of media.
**Trade-offs**: storing multiple renditions (storage) vs on-the-fly resizing at CDN edge (compute).

# 10. Chat System (WhatsApp/Slack) (`ChatServer`)
**Requirements**: 1:1 and group chat, delivery/read receipts, presence, media, history sync, multi-device; 500M DAU, 100B messages/day.
**Estimates**: 100B/day = 1.2M msgs/s avg; 100 bytes x 1.2M = 120 MB/s text; connections: tens of millions concurrent.
```
 Client <-WebSocket-> Gateway nodes (millions of connections, stateless except connection map)
 Gateway -> Chat svc -> Kafka (per-conversation partition) -> Message store (Cassandra/HBase, key = conv_id, time-ordered)
 Session/presence service (Redis: user -> gateway node; heartbeat TTL)
 Push gateway (APNs/FCM) for offline users;  media -> object storage + CDN
```
**Deep dive**: **message flow**: sender to gateway, persist first, then route to recipient's gateway(s) via session service, ack back; offline users get push + queued messages, synced by `lastSeq`; **ordering** via per-conversation sequence numbers (assigned by the partition owner) and client-side dedupe on `(conv, seq)` (demo); **group fan-out** for small groups on write, large channels pull; **delivery semantics** at-least-once with idempotent client handling; **presence** via heartbeat TTL (not a permanent flag) and fan-out throttling; **multi-device** sync with per-device cursors; **E2E encryption** (Signal protocol): server stores ciphertext, key exchange via prekeys; **storage**: wide-column partitioned by conversation, clustered by time; **connection management**: consistent hashing/sticky routing, graceful reconnect storms (jitter).
**Trade-offs**: simplicity of central sequencing vs scale; E2EE limits server features (search, moderation).

# 11. Notification System (`NotificationService`)
**Requirements**: push/SMS/email/in-app, templates, preferences, scheduling, 10M notifications/hour spikes, no duplicates, rate limiting per user.
```
 Producers -> Notification API (validate, dedupe by idempotency key) -> Kafka (per channel + priority topics)
 -> Channel workers (rate limit, template render, preference check) -> providers (FCM/APNs/Twilio/SES)
 provider callbacks -> status store;   retries -> delay queue -> DLQ;   scheduler for timed sends
```
**Deep dive**: **priority lanes** (OTP/security vs marketing), per-user and per-provider **rate limiting**, **quiet hours**, **preferences/opt-outs** (legally required), **retry with backoff + failover to secondary provider** (demo shows channel fallback), **idempotency** to prevent duplicate sends, **template service** with localisation, **batching/digests**, **tracking** (delivered/opened/clicked) and **suppression lists** (bounces, unsubscribes), device token hygiene (remove invalid tokens).
**Trade-offs**: at-least-once with dedupe vs at-most-once for marketing; cost across providers.

# 12. Typeahead / Autocomplete (`TrieAutocomplete`)
**Requirements**: suggestions per keystroke in < 100 ms, top-5 by popularity/personalisation, fresh trending.
**Estimates**: 10B searches/day, avg 5 keystrokes -> 500k suggestion QPS peak; prefixes dominate, cached.
**Design**: offline pipeline aggregates query logs (Spark/Flink) into (query, frequency) -> builds a **trie with top-K per node** (or prefix-to-top-K map) -> served from memory on sharded nodes (shard by prefix range) -> fronted by CDN/edge cache for popular prefixes; **trending** layer from streaming counts merged at query time; personalisation re-ranks a candidate list.
**Deep dive**: updating: weekly rebuild + hourly deltas, atomic swap of the new trie snapshot; **debounce** on client (send after 100-150 ms pause), **cancel** stale requests; cache by prefix with short TTL; filter offensive suggestions; multi-language (unicode normalisation, n-grams for CJK); typo tolerance via edit-distance/fuzzy index.
**Trade-offs**: memory for precomputed top-K vs compute on demand; freshness vs stability.

# 13. Web Crawler (`WebCrawler`, `BloomFilter`)
**Requirements**: crawl billions of pages, politeness, dedupe, freshness, robots.txt, extensible processing.
**Estimates**: 1B pages/month = 400 pages/s; avg 500 KB -> 500 TB/month raw.
```
 Seed URLs -> URL Frontier (priority + per-host queues) -> Fetchers (DNS cache, robots cache) -> content store
 -> Parser/link extractor -> URL filter/normalizer -> dedupe (Bloom filter + URL DB) -> Frontier
 content fingerprint (simhash) -> near-duplicate detection;  scheduler recrawls by change rate
```
**Deep dive**: **frontier** = front queues by priority, back queues one per host to enforce **politeness delay** (demo proves no host is hit faster than its delay); **dedupe** (URL normalisation, Bloom filter, then exact store; content hashing/SimHash for near-duplicates); **DNS** caching; **robots.txt** caching; **spider traps** (depth limits, URL pattern limits); **distribution** by hashing host to crawler nodes; **recrawl policy** by observed change frequency; **JS rendering** via headless browsers for a subset; fault tolerance via checkpointed frontier.
**Trade-offs**: breadth vs freshness; strict dedupe vs memory.

# 14. YouTube / Netflix
**Requirements**: upload, transcode, stream adaptively worldwide, search, recommendations; 2B users, 500 hours uploaded per minute.
```
 Upload -> chunked resumable upload -> object storage (raw) -> Kafka -> Transcode farm (DAG: split, encode N
 resolutions/codecs, audio, thumbnails, DRM) -> segments (HLS/DASH) in object storage -> CDN (edge + ISP caches)
 Player: fetch manifest -> ABR picks bitrate by bandwidth/buffer -> segments over HTTP
 Metadata DB (sharded), search index, recommendation service, view counts via stream aggregation
```
**Deep dive**: **video processing as a DAG** (parallelise by splitting into GOP-aligned chunks; see `DagScheduler`); **adaptive bitrate streaming** with 2-6 s segments; **CDN strategy** (popularity-based pre-positioning: Netflix Open Connect boxes inside ISPs, long-tail from origin shield); **storage tiering** and per-title encoding; **resumable uploads**; **view counting** (async, dedupe, approximate then reconciled); **DRM and signed URLs**; **live streaming** (ingest RTMP/SRT -> low-latency HLS, 2-10 s delay); cost dominated by egress and storage.
**Trade-offs**: encode cost vs bandwidth savings (AV1); latency vs quality.

# 15. Dropbox / Google Drive (`FileSyncDropbox`, `MerkleTree`)
**Requirements**: file sync across devices, sharing, versioning, offline, large files; 500M users, 15 GB average.
```
 Desktop client (watcher, chunker, local DB) <-> Sync service (metadata, notification) -> Metadata DB (sharded SQL)
 Block server -> content-addressed chunk store (object storage)  Notification service (long poll/WebSocket)
```
**Deep dive**: **chunking** (4 MB fixed vs content-defined: demo shows insertion at front changes 100% of fixed chunks but ~1% with CDC); **dedupe** by SHA-256 across users (security: convergent-encryption caveats); **delta sync** (upload only missing chunks); **metadata** (file tree, versions, permissions) in a strongly consistent DB, sharded by user/namespace; **conflict resolution** (create "conflicted copy" using version vectors); **notifications** so clients pull changes (cursor-based change feed); **sharing/permissions** ReBAC; **resumable** and parallel chunk upload; **versioning** by immutable chunk lists; storage lifecycle for old versions; client-side integrity with hashes/Merkle trees.
**Trade-offs**: chunk size (metadata overhead vs dedupe granularity); sync latency vs battery/bandwidth.

# 16. Ride Hailing (Uber) (`RideSharing`, `ProximityService`)
**Requirements**: request ride, match nearby driver, live tracking, ETA, pricing, payments, ratings; 20M rides/day, 5M drivers online sending location every 4 s.
**Estimates**: 5M/4 = **1.25M location updates/s**; rides 230/s avg (peak 1k).
```
 Driver app --location--> Location gateway -> Kafka -> Location service (in-memory geo index, sharded by cell)
 Rider -> Trip service -> Matching service (query nearby drivers, offer sequentially) -> Dispatch
 Trip state machine (durable DB), ETA/routing service, Pricing/surge, Payments, Notifications, Maps
```
**Deep dive**: **geo index**: geohash/S2 cells in memory (Redis GEO or custom), shard by cell; updates overwrite the driver's position (no need for durable storage of every point; sample to a store for analytics); **matching**: find drivers in neighbouring cells, rank by ETA (road network), offer to one driver at a time with timeout, lock the driver atomically (demo's atomic claim), handle declines; **trip lifecycle** as a durable state machine with idempotent transitions; **surge pricing** by demand/supply per cell with smoothing; **ETA** via graph shortest path + live traffic ML; **location streaming** to rider via WebSocket; **consistency**: a driver must not be double-assigned; **dispatch scale**: partition city-wise (cells of the world), each with its own matcher; **fraud** and safety.
**Trade-offs**: matching optimality (batch global assignment every 2 s) vs immediate greedy nearest.

# 17. Nearby Places (Yelp) (`ProximityService`, `Geohash`, `QuadTree`)
**Requirements**: search businesses within a radius; add/update places; 100M businesses, 5k QPS reads, rare writes.
**Design**: businesses in relational/NoSQL DB (source of truth); **geospatial index** keyed by geohash (prefix of precision ~5-6) -> place ids; query = own cell + 8 neighbours -> distance filter (haversine) -> rank (rating, distance, relevance); read-heavy so cache cells; updates infrequent (batch to index, eventual).
**Deep dive**: **geohash boundary problem** (adjacent points can have different prefixes: always query neighbours; demo matches brute force on 5000 points); **variable density**: quadtree/S2 subdivides dense areas (Manhattan) while deserts stay coarse; choose precision from radius; **sharding** by geohash prefix (hot cities: further split) or by place id; **search with filters** (category, open now) via Elasticsearch geo queries; **ranking** blends distance and quality.
**Trade-offs**: geohash (simple, prefix search in any DB) vs quadtree (adaptive, in-memory) vs R-tree/PostGIS.

# 18. Maps and Navigation
**Requirements**: render map tiles, search places, compute routes with live traffic, ETA.
**Design**: **map tiles** pre-rendered or vector tiles at zoom levels (z/x/y), stored in object storage + CDN; **road graph** (nodes intersections, edges roads with weights) partitioned geographically; routing with **contraction hierarchies / A*** (plain Dijkstra is too slow at continental scale); **live traffic** from GPS probe data aggregated per road segment (stream processing, 1-2 min windows) adjusting edge weights; **ETA** ML on historical + live; geocoding via search index; offline maps as downloadable regions.
**Deep dive**: hierarchical graph (highways overlay) for long routes; precomputation vs dynamic updates trade-off; map matching (snap noisy GPS to roads, HMM); privacy of location data; incremental map updates (vector tile diffs).
**Trade-offs**: precomputed fast queries vs freshness with traffic; accuracy vs cost.

# 19. Payment System (`WalletLedger`, `IdempotencyKeys`, `DistributedTransactions`)
**Requirements**: pay merchants, wallets, refunds, multiple PSPs/cards; **never double charge, never lose money**; 1k TPS; audit and reconciliation.
```
 Client -> Payment API (idempotency key) -> Payment service (state machine) -> PSP adapter(s) -> Card network/bank
 Ledger service (double-entry, append-only) <- events;  Webhook handler (PSP callbacks, signature verified)
 Reconciliation job (PSP settlement files vs ledger), Fraud/risk service, Notification
```
**Deep dive**: **idempotency keys** persisted with request hash and response (demo: 50 concurrent duplicates cause 1 charge); **state machine** `CREATED -> AUTHORIZED -> CAPTURED -> SETTLED | FAILED | REFUNDED` with durable transitions; **double-entry ledger** (every movement = debit + credit; balances derived; sum zero); **exactly-once effect** = at-least-once calls + idempotent PSP requests (pass your key to the PSP); **unknown outcome** on timeout: do **not** assume failure; query PSP status / reconcile; **webhooks** authenticated by HMAC, processed idempotently; **reconciliation** daily to detect mismatches; **PCI scope reduction** through tokenisation (card data handled only by the vault/PSP); **sagas** for multi-step flows (reserve funds, pay, settle) with compensations; **consistency**: strong consistency within ledger DB (ACID SQL, serialisable for balance updates or optimistic version checks); **multi-currency** with integer minor units; **fraud** scoring inline with latency budget.
**Trade-offs**: sync PSP call in request path (simple, tail latency) vs async with polling/webhooks.

# 20. Ticket Booking (`BookMyShow`)
**Requirements**: browse shows, select seats, hold, pay, confirm; flash sales (100k users for 10k seats); no double booking.
**Design**: seat inventory per show in a strongly consistent store (SQL row per seat or Redis + DB); **two-phase booking**: HOLD (atomic multi-seat with TTL 5-10 min) then CONFIRM after payment (demo proves one winner under 50-way contention); **virtual waiting room** (queue) in front of hot events to meter admission; CDN for static catalogue; search/browse via read replicas/caches (stale counts acceptable; correctness enforced at hold time).
**Deep dive**: hold implementation options: `INSERT ... ON CONFLICT DO NOTHING` with unique `(show_id, seat_id)`, `SELECT ... FOR UPDATE SKIP LOCKED`, Redis `SET NX PX`; **expiry** via TTL + sweeper that releases; **payment timeout** race (payment succeeds after hold expiry: refund or re-validate); **idempotent confirm**; **hot partition** per show: shard by show id and rate-limit entry; **fairness** and bot defence (CAPTCHA, tokens); **overselling** prevention for general-admission via atomic counters.
**Trade-offs**: pessimistic locks (simple, contention) vs optimistic (retries); queueing vs failing fast.

# 21. Hotel / Airbnb Booking (`HotelBooking`)
**Requirements**: search by location/date/filters, availability, book, cancel, pricing; 10M listings.
**Design**: **search** service (Elasticsearch: geo + filters + ranking) separate from **availability/booking** service (source of truth, relational): inventory table `(room_type, date) -> available_count` (hotels) or per-listing calendar (Airbnb); booking transaction decrements inventory for each night atomically (`UPDATE ... SET available = available - 1 WHERE available > 0` for all dates, in one transaction) or uses interval locks; search results use **eventually consistent availability** and are **revalidated** at booking time.
**Deep dive**: **double booking** prevention via constraints/transactions; **overbooking policy** (hotels intentionally oversell a bit); **holds** during payment; **pricing** (dynamic, per-night calendar, taxes, fees, currencies); **cancellation policies** and refunds (sagas); **reviews** and ranking; **sharding** by listing id/region; **cache** popular searches; **calendar sync** with external channels (iCal, channel managers) with conflict resolution.
**Trade-offs**: search freshness vs cost; strict inventory vs overbooking.

# 22. E-commerce (Amazon)
**Requirements**: catalogue, search, cart, checkout, orders, inventory, payments, shipping; flash-sale spikes.
**Design**: microservices by bounded context (Catalogue, Search, Cart, Pricing, Inventory, Order, Payment, Shipping, Reviews, Recommendations) behind an API gateway; **catalogue** read-heavy in document store + cache + search index fed by CDC; **cart** in KV store/Redis with TTL (merge on login); **checkout saga**: validate cart -> reserve inventory -> authorise payment -> create order -> ship; compensations release stock/refund; **inventory** with reservation counts and TTL, atomic decrement per SKU/warehouse (hot SKU contention: split counters per shard/bucket and sum); **order** service event-sourced or state machine with outbox events to shipping/notifications/analytics.
**Deep dive**: **flash sales** (queue admission, pre-warmed caches, cache static pages at CDN, reserve via Redis Lua then async write-behind to DB, protect DB with rate limits); **search relevance** and facets; **recommendations** (offline + real-time features); **price consistency** (snapshot price at cart/checkout); **idempotent order creation**; **returns/refunds** workflow; **multi-warehouse fulfilment** optimisation.
**Trade-offs**: oversell risk vs conversion (soft reservation); strong consistency only on money and inventory.

# 23. Web Search Engine (`InvertedIndex`, `WebCrawler`)
**Requirements**: crawl, index, rank, serve results < 200 ms for billions of documents.
```
 Crawler -> raw docs -> parse/clean -> index builder (MapReduce/Spark) -> sharded inverted index segments
 Query -> frontend -> query understanding (spell, intent) -> scatter to index shards (each with replicas)
 -> shard returns top-K (by BM25 + static rank) -> aggregator merges -> re-rank (ML, personalisation) -> snippets
```
**Deep dive**: **document-partitioned** index (each shard holds a subset of docs: scatter-gather, simple scaling); **posting-list compression** (delta + varint, Elias-Fano), skip pointers for AND queries; **ranking**: text relevance (BM25), link analysis (PageRank), freshness, click models, ML (learning to rank); **tiered indexes** (hot/high-quality docs first, early termination); **caching** of popular queries/results; **query understanding** (spell correction, synonyms, entity recognition); **freshness** via a small real-time index merged with the large batch index; **tail latency** control (hedged requests, timeouts with partial results); **spam/SEO** defence.
**Trade-offs**: recall vs latency (early termination); index freshness vs build cost.

# 24. Metrics Monitoring (`MetricsMonitoring`)
**Requirements**: ingest millions of metric points/s, query dashboards, alert; retention months.
**Design**: agents/collectors push or Prometheus-style pull -> **Kafka** buffer -> stream aggregators -> **time-series DB** (TSDB: write-optimised, compressed with delta-of-delta + XOR (Gorilla)); **downsampling** rollups (raw 10 s for 15 days, 1 min for 90 days, 1 h for 2 years); query engine with aggregation functions; **alert evaluator** evaluating rules periodically (N consecutive windows, as in the demo) -> notification system; dashboards via Grafana.
**Deep dive**: **cardinality control** (labels like user_id explode series), sharding by metric-name+labels hash, **hot series** replicas, **rollups at ingest vs query**, long-range queries use pre-aggregated tiers, **push vs pull** trade-offs, **alert noise** (dedupe, grouping, silencing), **HA** of the alerting path (dead man's switch), multi-tenant isolation.
**Trade-offs**: resolution vs cost; pre-aggregation flexibility vs query speed.

# 25. Ad Click Aggregation (`AdClickAggregator`)
**Requirements**: count clicks per ad per minute, near-real-time dashboards, billing accuracy, 1M clicks/s peak, handle duplicates and late events.
```
 Click servers -> Kafka (partition by ad_id) -> Stream processor (Flink: dedupe, tumbling windows,
 watermarks) -> OLAP store (ClickHouse/Druid) + raw events to object storage (batch reconciliation)
```
**Deep dive**: **event time windows + watermarks + allowed lateness** (demo: out-of-order within lateness counted, later events to side output); **dedupe** by click id (state with TTL / Bloom filter); **exactly-once** with checkpointing + idempotent/transactional sinks; **hot ads** (key skew): two-stage aggregation (local pre-aggregate by `ad_id#salt`, then merge); **Lambda reconciliation**: batch job recomputes from raw log nightly for billing truth; **fraud/click-bot filtering**; **late data** policy for billing.
**Trade-offs**: speed (approximate real-time) vs correctness (batch truth); state size vs dedupe window.

# 26. Distributed Message Queue (`MiniKafka`, `VisibilityTimeoutQueue`)
**Requirements**: durable, high-throughput publish/subscribe, ordering per key, replay, consumer groups.
**Design**: topics -> partitions; each partition = replicated **append-only log** on a leader broker with follower replicas (ISR); producers batch and compress, choose partition by key; consumers pull and track offsets; **controller** (Raft/KRaft) manages metadata and leader election; **retention** by time/size or compaction.
**Deep dive**: **sequential disk I/O + page cache + zero-copy** give throughput; **acks** `0/1/all` and `min.insync.replicas` for durability trade-offs; **ISR** shrinks on slow followers; **unclean leader election** (availability vs data loss); **consumer rebalancing** pauses; **exactly-once** via idempotent producers and transactions; **backpressure** via pull model; **ordering** only within partition; **hot partitions**; **message size limits**; **dead-letter** topics; compare with SQS (visibility timeout, per-message ack).
**Trade-offs**: partitions (parallelism) vs overhead; durability vs latency.

# 27. Distributed Job Scheduler (`DelayedScheduler`, `DagScheduler`)
**Requirements**: run millions of delayed/cron jobs reliably, at-least-once, retries, priorities, dependencies; scale-out workers.
**Design**: **job store** (DB: job id, payload, next_run_at, status, attempts, lease_until) partitioned by time/hash; **schedulers** poll due jobs with `SELECT ... WHERE next_run_at <= now AND status='READY' FOR UPDATE SKIP LOCKED LIMIT N`, set a **lease** (visibility timeout), push to a queue; **workers** execute, heartbeat, mark done; expired leases are re-queued (at-least-once, so jobs must be idempotent); recurring jobs compute next run on completion; **DAG workflows** with dependency tracking.
**Deep dive**: **timing wheels / delay queues** for in-memory dispatch near-term jobs while DB holds far-future jobs; **leader election** only for cron planners (avoid duplicates) or partition ownership by hash; **exactly-once illusion** via idempotency keys; **retries** with backoff and DLQ; **priority/fairness** across tenants; **long-running jobs** with heartbeats and checkpoints; **clock skew** (use DB time).
**Trade-offs**: polling DB (simple) vs queue-native delay (SQS delay, Kafka timers) vs workflow engine (Temporal).

# 28. Leaderboard (`Leaderboard`, `MiniRedis`)
**Requirements**: real-time top-K, a player's rank, scores updated at 100k/s, 100M players.
**Design**: Redis **sorted set** per leaderboard (`ZADD`, `ZREVRANGE`, `ZREVRANK`) gives O(log n); persistence via periodic snapshot and event log in DB; for global scale **shard by score range or user hash** and merge top-K from shards (scatter-gather); time-windowed boards (daily/weekly) by key naming + TTL.
**Deep dive**: **exact rank for 100M players** in one ZSET is feasible (memory ~10 GB) but hot; alternatives: **approximate rank** via score buckets/histograms (percentile = cumulative counts), exact for top 1000 only; **tie-breaking** (score then earlier timestamp encoded into the score); **write hot spots** (batch updates, async via queue); **friends leaderboard** (fetch friend scores and sort client/server side); **anti-cheat** validation of scores.
**Trade-offs**: exact vs approximate ranks; real-time vs batch.

# 29. Video Conferencing (Zoom)
**Requirements**: low-latency (< 200 ms) audio/video for 2 to 1000 participants, screen share, recording.
**Design**: **WebRTC**: signalling server (WebSocket) exchanges SDP/ICE; peers use **STUN** to discover public addresses and **TURN** relays when NAT blocks direct paths; for >3 participants use an **SFU** (Selective Forwarding Unit) that receives each stream once and forwards selected streams to others (scales better than full mesh and cheaper than an MCU that mixes video); **simulcast/SVC** (several quality layers per sender) so the SFU picks layers per receiver bandwidth; media over **UDP/SRTP** with congestion control, FEC, jitter buffers; **recording** by a server-side participant writing to object storage; **region-aware routing** to the nearest SFU cluster, with cascaded SFUs for global meetings.
**Deep dive**: **network adaptation** (bandwidth estimation, drop layers rather than stall), **audio priority** (audio quality over video), **active speaker detection**, **scaling** meetings across SFU nodes (meeting-to-node assignment via a control plane, sticky), **security** (DTLS-SRTP, optional E2EE with insertable streams), **webinar mode** (few senders, many viewers via HLS/CDN).
**Trade-offs**: mesh (no server cost, N^2 uplinks) vs SFU vs MCU (CPU-heavy, uniform layout).

# 30. Collaborative Editor (Google Docs) (`Crdts`, `LogicalClocks`)
**Requirements**: many users edit one document simultaneously with low latency, no lost edits, offline support, history.
**Design**: clients keep a local replica and apply edits immediately (optimistic); a **collaboration server** per document (sticky by doc id) sequences/relays operations; persistence via operation log + periodic snapshots; presence/cursors over WebSocket.
**Deep dive**: two families of conflict resolution: **Operational Transformation (OT)**: server orders operations and transforms concurrent ones against each other (used by Google Docs; needs a central server and careful transformation functions); **CRDTs** (RGA, Logoot, Yjs/Automerge): each character gets a unique, ordered identifier so operations commute; works peer-to-peer and offline, at the price of metadata growth (garbage collection/compaction needed). **Document sharding** by doc id; **snapshots + log replay** for fast load; **undo** per user (inverse ops); **access control** (ReBAC) and sharing links; **version history** by named snapshots; **comments** anchored to ranges that must move with edits (anchors as CRDT positions).
**Trade-offs**: OT (central, mature, complex transforms) vs CRDT (decentralised, offline-first, larger state).

# 31. Cross-cutting patterns across all 30 designs
| Pattern | Seen in |
|---|---|
| Cache + CDN for read-heavy paths | 1, 2, 6, 7, 12, 14, 17, 22 |
| Async pipelines via a log/queue | 7, 9, 11, 14, 19, 24, 25 |
| Hybrid push/pull to tame skew | 7, 8, 10 |
| Idempotency + at-least-once | 11, 19, 20, 22, 27 |
| Geo-indexing | 16, 17, 18 |
| Hot-key / skew mitigation (salting, replication, two-stage aggregation) | 6, 8, 25, 28 |
| Sharding by entity id with consistent hashing | 5, 6, 10, 15, 21 |
| State machines with durable transitions | 16, 19, 20, 22 |
| Stream processing with windows and watermarks | 8, 24, 25 |
| Strong consistency only where money or inventory is involved | 19, 20, 21, 22 |
| Object storage + CDN for blobs | 2, 9, 14, 15 |
| Leader election / coordination for control plane | 5, 26, 27 |

# 32. How to practise
1. Pick a design, set a 45-minute timer, and draw it from memory using the framework.
2. Check the numbers: redo estimates with different assumptions (10x users) and say what changes.
3. For each design list **three failure scenarios** and how the system behaves.
4. Open the matching Java demo and modify a parameter to see the trade-off (change the celebrity threshold in `NewsFeedFanout`, the politeness delay in `WebCrawler`, W and R in `QuorumKvStore`).
5. Explain the design aloud to someone else; fix the parts where you stumble.
