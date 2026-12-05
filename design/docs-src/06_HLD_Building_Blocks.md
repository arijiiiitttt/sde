% HLD Building Blocks
% DNS, CDN, load balancers, caches, databases, indexes, replication, sharding, queues, search, storage, ID generation and more
% Book 06 of 12  |  Level: Intermediate  |  Code: hld/cache, hld/lb, hld/algo, hld/messaging, hld/ratelimit
# 1. Edge and traffic management
## 1.1 DNS and global routing
Resolution walks root, TLD, authoritative servers and is cached at every level by TTL. Tools: **GeoDNS** (nearest region), **latency-based** and **weighted** routing (canary, A/B), **health-checked failover**, **anycast** (many locations advertise one IP; BGP routes to the nearest). Trade-off: cached records mean failover takes at least a TTL; use short TTLs for critical records.

## 1.2 CDN (Content Delivery Network)
Geographically distributed caches that serve static (images, JS, video segments) and increasingly dynamic content close to users.
- **Pull CDN**: edge fetches from origin on first request, caches by TTL (simplest). **Push CDN**: you upload content (good for large, rarely-changing files).
- **Cache keys** include URL (+ selected headers/query params). Control with `Cache-Control: max-age, s-maxage, stale-while-revalidate`, `ETag`, `Last-Modified`.
- **Invalidation**: purge by URL/tag, or version the filename (`app.3f9a.js`) so you never need to purge (preferred).
- **Origin shield**: a mid-tier cache that collapses edge misses to protect the origin.
- Also provides TLS termination, DDoS absorption, WAF, image resizing, edge compute.
- Use when: static assets, video streaming, global user base, spiky load. Avoid caching private/personalised data without `Vary`/signed URLs.

## 1.3 Load balancers (`LoadBalancers.java`)
| Algorithm | How | Use when | Weakness |
|---|---|---|---|
| Round robin | Rotate | Homogeneous, stateless | Ignores load |
| Weighted RR (smooth) | Capacity weights, interleaved | Mixed hardware | Static weights |
| Least connections | Fewest active | Long-lived, variable-cost requests | Needs state |
| Least response time | Fastest recent | Heterogeneous latency | Noisy |
| IP / key hash | Sticky by client | Cache affinity, session stickiness | Uneven; resharding moves keys |
| Consistent hashing | Ring (see `ConsistentHashing`) | Caches, stateful shards | Needs vnodes for balance |
| Power of two choices | Sample 2, pick lighter | Large pools, cheap near-optimal | Randomness |
Health checks (active probes + passive outlier ejection), connection draining on deploy, slow start for new nodes, TLS termination, and **HA of the LB itself** (active-passive with virtual IP, or DNS/anycast over multiple LBs; cloud LBs are distributed already). **Global server load balancing** routes across regions.
L4 (NLB, HAProxy tcp) vs L7 (ALB, NGINX, Envoy): L7 can route by path/header and do canaries, retries, rate limits.

## 1.4 Reverse proxy and API gateway
A reverse proxy fronts servers (TLS, compression, caching, buffering slow clients). An **API gateway** adds authentication, rate limiting, request routing, request/response transformation, quotas, analytics (see `ApiGateway`). Avoid putting business logic in the gateway; it becomes a bottleneck and a coupling point.

## 1.5 Rate limiting (`RateLimiters.java`)
| Algorithm | Behaviour | Memory | Notes |
|---|---|---|---|
| Token bucket | Bursts up to capacity, steady refill | O(1)/key | Most common; AWS, Stripe |
| Leaky bucket | Constant output rate, queue | O(1) | Smooths traffic |
| Fixed window | Counter per window | O(1) | Boundary burst (2x) |
| Sliding window log | Exact timestamps | O(limit) | Precise but memory-heavy |
| Sliding window counter | Weighted previous + current | O(1) | Good accuracy/cost |
Distributed: store counters in Redis; make check-and-update atomic with a **Lua script** (or `INCR` + `EXPIRE`). Choose keys (user, API key, IP, endpoint), return `429` + `Retry-After`. Local per-node limiters with periodic sync trade accuracy for speed. Fail-open vs fail-closed when the limiter store is down is a policy decision.

# 2. Caching (`CachePatterns.java`, `LruCache`, `LfuCache`)
## 2.1 Where to cache
Client/browser, CDN, API gateway, application memory (Caffeine), distributed cache (Redis/Memcached), database buffer pool, materialised views. **Each layer multiplies hit rate but also stale-data risk.**

## 2.2 Strategies
| Pattern | Read | Write | Pros | Cons |
|---|---|---|---|---|
| Cache-aside (lazy) | App checks cache, loads DB on miss | Write DB, **invalidate** cache | Simple, resilient to cache failure | Miss penalty, stale window, race conditions |
| Read-through | Cache loads from DB | n/a | App code simpler | Cache needs loader |
| Write-through | n/a | Write cache + DB synchronously | Consistent | Slower writes, caches rarely-read data |
| Write-back (behind) | n/a | Write cache, async flush to DB | Very fast writes, coalescing | Data loss risk on crash |
| Write-around | n/a | Write DB only | Avoids cache pollution | Read after write misses |
| Refresh-ahead | Proactively reload before expiry | n/a | Hides latency | Wasted refreshes |
Why *invalidate* instead of *update* on write: concurrent update ordering can leave stale data in cache permanently; delete is idempotent and safe.

## 2.3 Eviction policies
LRU (recency), LFU (frequency), FIFO, Random, TTL, **TinyLFU** (admission by frequency sketch: Caffeine), ARC/2Q (adaptive). Redis offers `allkeys-lru`, `volatile-ttl`, etc. Size caches by **working set**, not total data.

## 2.4 The classic cache problems
| Problem | Cause | Mitigation |
|---|---|---|
| **Stampede / thundering herd** | Hot key expires, thousands of misses hit DB | **Single-flight** (`SingleFlight`), locks/leases, request coalescing, jittered TTLs, refresh-ahead, serve-stale-while-revalidate |
| **Penetration** | Requests for keys that don't exist bypass cache | Cache negative results (short TTL), Bloom filter in front |
| **Avalanche** | Many keys expire together or cache node dies | TTL jitter, replication (`DistributedCacheCluster`), multi-level cache, circuit breaker to protect DB |
| **Hot key** | One key overloads a shard | Local in-process cache, key replication (`key#1..N`), read replicas |
| **Inconsistency** | Race between DB write and cache fill | Delete-after-write, short TTL, versioned values, CDC-driven invalidation |
| **Cold start** | Empty cache after deploy/failure | Warm-up, gradual traffic shift |

## 2.5 Redis vs Memcached
Memcached: simple multi-threaded string cache. Redis: rich data structures (lists, hashes, sets, sorted sets, streams, HyperLogLog, geo), persistence (RDB/AOF), replication, clustering with hash slots (16384), Lua scripting, pub/sub; single-threaded command execution gives atomic commands (`MiniRedis`). Use sorted sets for leaderboards (`Leaderboard`), `SET NX PX` for locks (with fencing caveats: `FencingLock`).

# 3. Databases
## 3.1 Choosing a database (start from access patterns)
| Type | Examples | Strengths | Use for |
|---|---|---|---|
| Relational (OLTP) | PostgreSQL, MySQL | ACID, joins, constraints, rich queries | Orders, payments, users, anything relational |
| Key-value | Redis, DynamoDB, Riak | O(1) access, huge scale | Sessions, carts, caches, counters |
| Document | MongoDB, Couchbase | Flexible schema, aggregates in one document | Catalogs, CMS, profiles |
| Wide-column | Cassandra, HBase, Bigtable | Massive write throughput, time-ordered partitions | Messaging history, time-series, IoT, feeds |
| Graph | Neo4j, JanusGraph | Relationship traversal | Social graph, fraud, recommendations |
| Time-series | InfluxDB, TimescaleDB, Prometheus | Append-heavy, downsampling, retention | Metrics, monitoring |
| Search | Elasticsearch, OpenSearch, Solr | Full-text, ranking, aggregations | Search, log analytics |
| Columnar OLAP / warehouse | BigQuery, Redshift, ClickHouse, Snowflake | Scans and aggregations over huge data | Analytics, BI |
| NewSQL | Spanner, CockroachDB, TiDB, Yugabyte | SQL + horizontal scale + strong consistency | Global transactional systems |
| Vector | pgvector, Pinecone, Milvus | Nearest-neighbour similarity | Embeddings, semantic search, RAG |
| Object store | S3, GCS, Azure Blob | Cheap, durable (11 nines), unlimited | Media, backups, data lake |

**Default advice**: begin with PostgreSQL; add specialised stores when a measured need appears. **Polyglot persistence** is powerful and increases operational load.

## 3.2 Indexing
- **B-tree / B+tree**: balanced, sorted pages; O(log n) reads/range scans; in-place updates; used by most relational DBs. Write amplification and random I/O on writes.
- **LSM-tree** (`LsmTree.java`): writes go to WAL + memtable, flushed as immutable sorted SSTables, compacted in background. Sequential writes (high throughput), reads check multiple levels (mitigated by Bloom filters, block cache). Used by Cassandra, RocksDB, LevelDB, HBase.
| | B-tree | LSM-tree |
|---|---|---|
| Write throughput | Lower (random I/O) | Higher (sequential) |
| Read latency | Predictable | May touch several SSTables |
| Space amplification | Moderate | Compaction overhead |
| Write amplification | Page rewrites | Compaction rewrites |
| Range scans | Excellent | Good after compaction |
- Composite index column order follows the **leftmost prefix** rule; **covering index** satisfies a query without table lookup; **partial/filtered index** reduces size; indexes slow writes and use space: index only what queries need.
- **Hash index**: equality only. **Inverted index**: text search (`InvertedIndex`). **Geospatial**: geohash/quadtree/R-tree (`Geohash`, `QuadTree`). **Bitmap**: low-cardinality analytics.
- Always read the **query plan** (`EXPLAIN`); watch for full scans, missing indexes, N+1 queries.

## 3.3 Transactions and concurrency control
- **2PL** (locks) vs **MVCC** (snapshots, readers don't block writers: PostgreSQL, InnoDB). **Optimistic concurrency** with version columns: `UPDATE ... WHERE id=? AND version=?`.
- Deadlocks: consistent lock ordering, short transactions, retries.
- Pessimistic row locks (`SELECT ... FOR UPDATE`) for hot contended rows (inventory); `SKIP LOCKED` for job queues.
- Avoid distributed transactions where possible: use sagas (Book 07).

## 3.4 Replication
| Mode | Description | Pros | Cons / issues |
|---|---|---|---|
| Single-leader (primary/replica) | Writes to leader, replicate to followers | Simple, strong writes | Replication lag, failover complexity, write bottleneck |
| Multi-leader | Multiple writable regions | Local writes, DR | **Write conflicts** (resolve with LWW/CRDT/app logic) |
| Leaderless (Dynamo-style) | Quorum reads/writes (`QuorumKvStore`) | High availability | Tunable consistency, read repair, hinted handoff |
Replication **sync** (no loss, higher latency), **async** (fast, possible loss on failover), **semi-sync** (at least one replica acks). Lag anomalies and fixes: read-your-writes, monotonic reads (`LeaderFollowerReplication`). Use replicas for read scaling and analytics, never assume zero lag.

## 3.5 Partitioning / sharding (`ShardingStrategies`, `ConsistentHashing`)
| Strategy | Good for | Risks |
|---|---|---|
| Range | Range scans, ordered data | Hot ranges (time-ordered keys) |
| Hash (mod N) | Even distribution | Resharding moves almost everything |
| Consistent hashing | Elastic clusters, caches | Needs virtual nodes; no range scans |
| Directory/lookup | Tenant placement, flexibility | Lookup service dependency |
| Geo/region | Data residency, latency | Cross-region queries |
Challenges: **hot shards** (celebrity user; salt keys, split hot keys), **cross-shard joins/transactions** (denormalise, saga, scatter-gather), **rebalancing** (virtual shards: create many more logical shards than nodes, move whole shards), **global secondary indexes** (local per shard vs global: scatter-gather vs distributed index maintenance), **unique constraints** across shards (global ID service).
Choose the shard key from the **most frequent access pattern** (user id for user-centric data); keep related data co-located.

## 3.6 Denormalisation, materialised views, CDC
Precompute joins for fast reads; keep derived data updated via **Change Data Capture** (Debezium reading the DB log) or events; accept eventual consistency. The write path becomes: write source of truth, emit event, update views/search/cache asynchronously.

## 3.7 Data warehouse, lake and pipelines
OLTP (row stores) vs OLAP (columnar, compressed, scan-optimised). Pipeline: sources, CDC/Kafka, stream/batch processing (Spark, Flink), lake (Parquet on S3), warehouse (BigQuery/Snowflake), serving. **Lambda** (batch + speed layers) vs **Kappa** (stream only, replay the log). Data quality, schema registry (Avro/Protobuf compatibility), lineage.

# 4. Messaging and streaming (`MiniKafka`, `VisibilityTimeoutQueue`, `OutboxPattern`, `PubSubSystem`)
## 4.1 Why asynchronous messaging
Decouple producers from consumers, absorb spikes (buffer), enable retries, fan-out to many consumers, and let slow work happen off the request path.

## 4.2 Queue vs log vs pub/sub
| Model | Semantics | Examples |
|---|---|---|
| Work queue | Each message consumed by one worker, deleted on ack | SQS, RabbitMQ, ActiveMQ |
| Pub/sub topic | Each subscriber gets a copy | SNS, Google Pub/Sub, RabbitMQ exchanges |
| Distributed log | Append-only, retained, consumers track offsets, replayable | Kafka, Pulsar, Kinesis, Redpanda |
Log advantages: replay, multiple independent consumer groups, ordering within partition, massive throughput via sequential I/O and batching. Queue advantages: per-message ack/visibility timeouts, priorities, delayed delivery, simpler semantics.

## 4.3 Kafka mental model
Topic -> partitions (ordered logs, replicated across brokers with leader + ISR) -> producers choose partition by key (ordering per key) -> **consumer groups**: each partition is read by one consumer in the group. Offsets committed per group/partition. Retention by time/size or **log compaction** (keep last value per key). Throughput scales with partitions; ordering only within a partition; rebalancing pauses consumption.
`MiniKafka` demonstrates keys-to-partitions, group assignment, rebalance, redelivery without commit, independent groups.

## 4.4 Delivery semantics
| Semantics | How | Risk |
|---|---|---|
| At-most-once | Commit/ack before processing | Message loss |
| At-least-once | Ack after processing; retry | **Duplicates** (make consumers idempotent) |
| Exactly-once (effectively) | Idempotent producer + transactional write + idempotent consumer/dedupe key (`OutboxPattern` inbox) | Complexity; true exactly-once across systems does not exist |
Key rule: **at-least-once + idempotency = effectively exactly-once**.

## 4.5 Reliability patterns
- **Dead Letter Queue** for poison messages after N attempts (`VisibilityTimeoutQueue`).
- **Visibility timeout** so crashed consumers' messages reappear.
- **Retry with exponential backoff and jitter**, retry topics with delays.
- **Transactional outbox** to atomically save state and publish (`OutboxPattern`); **CDC** as an outbox alternative.
- **Back-pressure**: bounded queues, consumer lag alerts, autoscale consumers on lag.
- **Ordering**: per-key partitioning; avoid global ordering; handle out-of-order with sequence numbers.
- **Schema evolution**: Avro/Protobuf with a registry; additive compatible changes.
- **Idempotent consumer**: dedupe table keyed by event id, or naturally idempotent operations (upsert).

# 5. Search (`InvertedIndex`)
Analyzer (tokenise, lowercase, stop-words, stem) -> **inverted index** (term to posting list of doc ids, frequencies, positions) -> ranking (TF-IDF, BM25, plus signals like freshness, popularity, personalisation) -> top-K. Index is **sharded** by document; a query is scattered to all shards and merged (scatter-gather); each shard has replicas. Near-real-time refresh (segments, merge). Keep the **source of truth in a DB** and feed the search index via CDC/queue; handle reindexing with aliases. Typeahead uses a prefix structure (`TrieAutocomplete`) with cached top-K per prefix. Fuzzy matching via edit distance/n-grams; semantic search via embeddings + ANN index (HNSW).

# 6. Storage systems
## 6.1 Object storage (`BlobStoreS3Lite`)
Flat namespace of immutable objects with metadata; erasure coding for 11-nines durability; versioning; lifecycle policies (hot/warm/cold/archive); multipart upload for large files; **presigned URLs** so clients upload/download directly (app servers never proxy bytes); event notifications on upload.
## 6.2 Distributed file systems
GFS/HDFS: one **namenode/master** (metadata) + many **chunkservers/datanodes** (64-128 MB blocks, replicated x3). Optimised for large sequential reads and appends; not for many small files.
## 6.3 Block and file storage
Block (EBS): low-latency volumes for DBs. File (NFS/EFS): shared POSIX. Object for everything else.
## 6.4 Chunking and dedupe (`FileSyncDropbox`)
Split files into chunks addressed by content hash; upload only missing chunks; content-defined chunking resists insertions; metadata DB maps file to chunk list; sync clients use change notifications + delta sync.

# 7. Unique ID generation (`SnowflakeId`, `Base62Codec`, `UrlShortenerService`)
| Approach | Pros | Cons |
|---|---|---|
| Auto-increment DB | Simple, ordered | Single bottleneck, leaks counts, hard to shard |
| UUID v4 | No coordination | 128-bit, random (bad for B-tree locality), unreadable |
| UUID v7 / ULID | Time-ordered + random | Larger than 64-bit |
| **Snowflake** (41b time, 10b worker, 12b seq) | 64-bit, sortable, 4096 ids/ms/worker | Needs unique worker ids, clock-rollback handling |
| Range allocation (ticket servers) | Few coordinator calls (`UrlShortenerService`) | Gaps on crash |
| Hash of content | Dedupe | Collisions to handle |
Short codes: base62 of a counter (predictable: add random/encryption if enumeration matters) or random 7 chars with collision check.

# 8. Coordination and distributed primitives
- **Service discovery** (`ServiceRegistry`): registry (Consul, etcd, Eureka) with heartbeats/TTL; client-side or server-side load balancing; DNS-based (Kubernetes Services).
- **Configuration and feature flags**: central store, push/poll with versioning, gradual rollout by percentage/cohort, kill switches.
- **Leader election and locks**: ZooKeeper/etcd (Raft-based) with leases; use **fencing tokens** (`FencingLock`). Prefer designs not needing locks.
- **Distributed scheduling**: cron with leader election, delay queues, job tables with `SKIP LOCKED`, workflow engines (Temporal, Airflow) (`DagScheduler`).
- **Time and ordering**: don't trust wall clocks across nodes; use logical clocks (`LogicalClocks`).

# 9. Approximate and probabilistic structures (`hld/algo`)
| Structure | Answers | Error | Use |
|---|---|---|---|
| Bloom filter | Is x in set? | False positives only | Skip disk lookups, dedupe crawl, cache penetration |
| Count-Min Sketch | Approx frequency | Over-estimates | Trending, abuse detection, TinyLFU |
| HyperLogLog | Distinct count | ~1-2% | Unique visitors, cardinality, mergeable across shards |
| Space-Saving / Top-K | Heavy hitters | Bounded | Trending topics, hot keys |
| Reservoir sampling | Uniform sample of a stream | n/a | Logging, analytics samples |
| Merkle tree | Which blocks differ? | none | Replica sync (anti-entropy), Git |
| Skip list | Ordered map | probabilistic balance | Redis ZSET, memtables |
| Geohash / quadtree | Spatial proximity | boundary cases | Nearby search |

# 10. Putting blocks together: reference architecture
```
 Clients (web/mobile)
    |  DNS (GeoDNS) -> CDN (static, media, edge cache)
    v
 Load balancer (L7, TLS termination, health checks)
    v
 API gateway (auth, rate limit, routing)
    v
 Stateless services (autoscaled) --> Cache (Redis) --> Primary DB (+ read replicas)
    |                      \--> Search index <-- CDC --- DB
    |--> Message broker (Kafka/SQS) --> Workers (email, feed fan-out, thumbnails, analytics)
    |--> Object storage (S3) + CDN for media
    v
 Observability: metrics, logs, traces; alerting; feature flags; config; secrets
```
# 11. Exercises
1. Choose a database and shard key for a messaging app (1:1 chats, groups, history). Justify with access patterns.
2. Show how a cache-aside write race creates stale data; fix with delete-after-write and TTL.
3. Calculate the Bloom filter size to hold 100M URLs at 0.1% false positive rate.
4. Design retry policy for a consumer: attempts, backoff, DLQ, idempotency key.
5. Explain how a Kafka consumer group rebalance affects ordering and latency.
6. Compare B-tree and LSM for a write-heavy IoT workload.

# 12. Where to go next
Book 07 goes below these blocks: how replicated systems agree (consensus), what time means, and how to get atomicity without a single database. Outside reading: *Designing Data-Intensive Applications* chapters 3 to 7, Kafka documentation, "Dynamo: Amazon's Highly Available Key-value Store", "Bigtable", "The Log" by Jay Kreps.
