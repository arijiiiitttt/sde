# HLD Case Studies - Part 1 (each follows: requirements -> estimates -> API -> data -> architecture -> deep dive -> trade-offs)

---
# 1. URL Shortener (TinyURL / bit.ly)
**Functional:** shorten URL, redirect, optional custom alias, expiry, analytics. **Non-functional:** very low redirect latency, high availability, 100:1 read:write.
**Estimates:** 100M new URLs/month ~ 40 writes/s; reads 4k/s avg (peak ~12k/s). 5 years = 6B URLs x ~500 B = 3 TB. 7-char base62 gives 62^7 ~ 3.5e12 codes (enough).
**API:** `POST /api/v1/urls {longUrl, alias?, ttl?} -> {shortUrl}`; `GET /{code} -> 302 Location: longUrl`.
**Data:** `urls(code PK, long_url, user_id, created_at, expires_at)`; key-value store (DynamoDB/Cassandra/sharded MySQL by code); clicks in a separate analytics pipeline.
**Code generation options:** (a) counter/Snowflake ID -> base62 (no collisions; predictable - add shuffle/offset), (b) random 7 chars + check existence (retry on collision), (c) hash(longUrl) take 7 chars + collision handling, (d) pre-generated key service (KGS) handing out ranges to app servers.
**Architecture:** Client -> CDN/LB -> stateless app servers -> Redis cache (hot codes, LRU) -> DB. Redirect path: cache hit ~1 ms; miss -> DB -> populate cache. Analytics: emit click event to Kafka -> aggregation -> OLAP.
**301 vs 302:** 301 cached by browsers (less load, lose analytics, hard to change); 302 for tracking/expiry.
**Deep dive:** ID generation uniqueness across servers (ZooKeeper ranges / Snowflake); cache sizing (20% hot keys of 3 TB data ~ tens of GB); expiry via TTL index/cron; abuse prevention (rate limit, malware blocklist); multi-region reads with replicas.

---
# 2. Rate Limiter (API gateway level)
**Requirements:** limit by user/IP/API key, low added latency, distributed, accurate enough, informative errors (429 + `Retry-After`).
**Algorithms:** fixed window counter (burst at boundary), sliding window log (accurate, memory heavy), sliding window counter (weighted previous window, good tradeoff), token bucket (allows bursts, most common), leaky bucket (smooth output).
**Design:** gateway middleware -> Redis (`INCR` + `EXPIRE` or Lua script for atomic token bucket) keyed `rate:{user}:{window}`; rules stored in config service; local in-memory prefilter + async sync to Redis for ultra scale; fail-open vs fail-closed policy if Redis is down.
**Distributed issues:** race conditions (use Lua/atomic ops), clock skew (use Redis time), hot keys, multi-region (per-region limits or global with eventual sync).
**Response headers:** `X-RateLimit-Limit/Remaining/Reset`, `Retry-After`.

---
# 3. News Feed / Twitter Timeline
**Functional:** post tweets, follow, home timeline (ranked), likes. **Scale:** 300M MAU, 100M DAU, avg 200 follows, read-heavy (feed reads >> posts).
**Estimates:** 100M DAU x 2 posts = 200M posts/day ~ 2.3k writes/s; reads 100 views/day => 10B/day ~ 115k reads/s.
**Core question:** fan-out.
- *Fan-out on write (push):* on post, insert tweet id into each follower's timeline list (Redis). Fast reads, expensive for users with millions of followers.
- *Fan-out on read (pull):* build feed at read time by merging followees' recent tweets. Cheap writes, slow reads.
- *Hybrid:* push for normal users; for celebrities (> ~100k followers) skip fan-out and merge their tweets at read time.
**Architecture:** Post Service -> tweet store (sharded by tweet_id, Cassandra/MySQL) + Kafka event -> Fan-out workers -> timeline cache (Redis list/sorted set per user, cap ~800 ids). Feed Service reads id list, hydrates tweets/users via batch cache lookups, applies ranking service. Media -> S3 + CDN. Social graph store (followers/following) in graph/KV store sharded by user_id. Search via Elasticsearch.
**Deep dive:** pagination with cursor (tweet id/time), cold-start users, ranking (recency + engagement), cache eviction for inactive users (rebuild on login), deletions (lazy filter at read), counters (likes) with sharded counters/async aggregation.

---
# 4. Chat System (WhatsApp / Messenger)
**Functional:** 1:1 and group chat, delivery/read receipts, online presence, media, history, push notifications.
**Scale:** 500M DAU, 40 messages/user/day -> 20B msgs/day ~ 230k msgs/s avg.
**Connections:** WebSocket gateway servers hold persistent connections (~100k+ per node); a **session registry** (Redis) maps user -> gateway node. Sender's gateway publishes to chat service; chat service looks up recipient's gateway and pushes; if offline -> store + push notification (APNs/FCM).
**Message flow:** client sends msg (client-generated id for idempotency) -> gateway -> message service assigns per-conversation sequence number -> persist (Cassandra/HBase partitioned by chat_id, clustered by time/seq) -> route to online recipients -> ack states (sent, delivered, read).
**Group chat:** small groups fan-out on write to member inboxes; large channels fan-out on read.
**Ordering:** per-conversation sequence/lamport counters; client reorders.
**Presence:** heartbeats to presence service (Redis with TTL); publish status to interested contacts lazily.
**Media:** upload to object storage via presigned URL; send only reference + thumbnail.
**Security:** E2E encryption (Signal protocol): keys exchanged via server, server stores ciphertext only.
**Deep dive:** reconnect & sync (last seen seq), multi-device, spam limits, storage tiering, sharding by chat_id.

---
# 5. Notification System
**Requirements:** push, SMS, email, in-app; templates; user preferences; scheduling; high throughput; retries; no duplicates.
**Architecture:** Producers (services) -> Notification API (validate, dedupe via idempotency key, check preferences/DND) -> Kafka topics per channel -> channel workers -> providers (FCM/APNs, Twilio, SES). Template service renders content. Scheduler (delayed queue / DB + cron / Redis sorted set). Status tracking DB + webhooks from providers (delivered/opened/bounced).
**Reliability:** retries with exponential backoff + jitter; dead-letter queue; provider failover; rate limit per provider; priority queues (OTP > marketing); batching for digest.
**Deep dive:** fan-out for broadcasts (split campaign into chunks), user timezone sends, unsubscribe compliance, deduplication window, analytics pipeline.

---
# 6. File Storage & Sync (Dropbox / Google Drive)
**Core ideas:** split files into ~4 MB chunks, hash each chunk (SHA-256) -> **dedupe** and upload only changed chunks (delta sync). Metadata service (file tree, versions, chunk list, permissions) in SQL; chunk store in object storage (S3); notification service (long polling/WebSocket) tells other devices of changes; sync client watches filesystem, uses local DB of states.
**Flow:** client computes chunk hashes -> asks server which are missing -> uploads missing chunks (parallel, resumable) -> commits new file version -> other devices notified -> download missing chunks.
**Deep dive:** conflict resolution (create "conflicted copy" or last-writer-wins with versions), sharing/ACLs, resumable uploads, cold storage tiers, virus scanning, encryption at rest, strong consistency for metadata, eventual for blobs.

---
# 7. Video Streaming (YouTube / Netflix)
**Upload pipeline:** client -> upload service (chunked/resumable) -> raw object storage -> message queue -> **transcoding workers** (DAG: split into segments -> encode multiple resolutions/bitrates/codecs -> thumbnails -> packaging HLS/DASH) -> processed storage -> CDN origin. Metadata DB (title, status), search index.
**Playback:** client requests manifest; **adaptive bitrate streaming** picks quality per bandwidth; segments (2-10 s) served from CDN edges; popular content pre-pushed to edge caches (Netflix Open Connect inside ISPs).
**Scale estimate:** 500 hours/min uploaded x (3-5 renditions) => PB/day storage; egress dominates cost -> CDN essential.
**Deep dive:** recommendations (offline ML + online ranking), view counts (approximate, batch aggregation), DRM, live streaming (ingest RTMP -> low-latency HLS), cost tiers (cold storage for old videos).

---
# 8. Ride Sharing (Uber)
**Components:** Rider/Driver apps, Location service, Matching/Dispatch, Trip service, Pricing (surge), Payments, Notifications, Maps/ETA.
**Location:** drivers send GPS every ~4 s over WebSocket/MQTT -> Redis geo-index or in-memory geohash/S2 cells sharded by city region. Nearby search = query cell + neighbours.
**Matching:** find K nearest available drivers within radius; rank by ETA (routing service) + rating; send offer with timeout; on decline/timeout go next; lock driver while offered (avoid double assignment - atomic state in Redis/DB).
**Trip state machine:** REQUESTED -> MATCHED -> ARRIVED -> STARTED -> COMPLETED/CANCELED. Persist events; idempotent transitions.
**Surge:** compute demand/supply per cell every minute (stream processing).
**Deep dive:** hot cities/sharding, location history storage (time-series/Kafka -> data lake), payments with idempotency + ledger, ETA accuracy, fraud detection.

---
# 9. Typeahead / Autocomplete
**Requirements:** top 5-10 suggestions per prefix in < 100 ms; updates from search logs (not real-time).
**Design:** offline pipeline aggregates query frequencies (daily/hourly) -> build trie / prefix-map where each node stores top-k completions -> serve from memory/Redis, sharded by prefix range; client debounces (200 ms) and caches; CDN/browser cache for popular prefixes. Add personalization/trending as a re-rank layer.
**Deep dive:** trie memory (compress, store top-k only), updating without downtime (build new snapshot, swap), typo tolerance (edit-distance/fuzzy index), multi-language.

---
# 10. Web Crawler
**Components:** seed URLs -> **URL frontier** (priority + per-host politeness queues) -> fetchers (async, DNS cache) -> content parser -> dedupe (content hash/simhash) -> link extractor -> URL filter/normalizer (+ Bloom filter for seen URLs) -> storage + indexer. Respect robots.txt and crawl-delay; distribute by hashing hostname to crawler nodes; handle spider traps (depth limit); re-crawl scheduling by change frequency.
