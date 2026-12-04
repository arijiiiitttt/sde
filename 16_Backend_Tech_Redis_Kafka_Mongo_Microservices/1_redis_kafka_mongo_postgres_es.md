# Backend Technologies: Redis, Kafka, RabbitMQ, MongoDB, PostgreSQL, Elasticsearch

# REDIS
- In-memory KV store, single-threaded command execution (very fast, ~100k ops/s), optional persistence: **RDB** snapshots, **AOF** append-only log, both.
- **Data types:** String (counters `INCR`, cache), Hash (objects), List (queues, `LPUSH/BRPOP`), Set (unique, `SADD`, intersections), Sorted Set (leaderboards, `ZADD/ZRANGE`, rate limit windows, delayed queues), Bitmap, HyperLogLog (approx unique count), Geo (`GEOADD/GEOSEARCH`), Streams (log with consumer groups), Pub/Sub.
- **Expiry & eviction:** `EXPIRE/TTL`; policies `allkeys-lru`, `volatile-lru`, `allkeys-lfu`, `noeviction`. 
- **Caching patterns:** cache-aside, write-through, write-behind. Problems: **stampede** (many misses at once -> lock/singleflight/early refresh/jitter TTL), **penetration** (queries for non-existent keys -> cache null or Bloom filter), **avalanche** (many keys expire together -> randomize TTL), **hot key** (replicate/local cache).
- **Transactions:** `MULTI/EXEC` (queued, no rollback), `WATCH` optimistic locking, **Lua scripts** for atomic logic (rate limiter).
- **Distributed lock:** `SET lock:x <uuid> NX PX 30000`; release via Lua check-and-delete; Redlock debates (use fencing tokens for correctness).
- **Scaling:** replication (async), **Sentinel** (failover), **Cluster** (16384 hash slots sharding). 
- **Use cases:** cache, session store, rate limiting, leaderboard, queues, pub/sub, geo, dedupe, distributed lock.
- Rate limiter snippet: `INCR key; if first then EXPIRE key 60; if count > limit reject`.

# KAFKA
- Distributed commit log. **Topic** split into **partitions** (ordered, append-only, replicated). **Producer** chooses partition by key hash (same key -> same partition -> ordering). **Consumer group**: each partition consumed by one consumer in the group (parallelism = #partitions); offsets committed per group; consumers can replay by resetting offsets.
- **Broker** stores data; **leader/follower** replicas; `acks=0/1/all`, `min.insync.replicas`; ISR (in-sync replicas). Durability vs latency trade-off. Retention by time/size; log compaction keeps latest per key.
- **Delivery semantics:** at-most-once (commit before process), at-least-once (process then commit; duplicates possible - default practical), exactly-once (idempotent producer + transactions within Kafka; end-to-end needs idempotent consumers).
- **Rebalancing** when consumers join/leave; avoid long processing without polling.
- **Why Kafka is fast:** sequential disk I/O, page cache, zero-copy (`sendfile`), batching + compression, partitioned parallelism.
- **Use cases:** event streaming, log aggregation, CDC (Debezium), async microservice communication, stream processing (Kafka Streams/Flink), metrics.
- **vs RabbitMQ:** Rabbit = smart broker, push, routing (exchanges: direct/topic/fanout), per-message ack, delete after consume; Kafka = dumb broker/smart consumer, pull, retention + replay, huge throughput. **SQS** = managed queue (standard at-least-once; FIFO exactly-once-ish), **SNS** = pub/sub fan-out.
- **Patterns:** Dead-letter queue, retry topics with backoff, **outbox pattern** (write event in same DB transaction, relay publishes), idempotent consumer (dedupe by event id), schema registry (Avro/Protobuf), backpressure.

# MONGODB (document DB)
- BSON documents in collections; flexible schema; `_id` ObjectId. **Embed vs reference:** embed for 1:few read-together data; reference for large/many-to-many/independently updated data. Document limit 16 MB.
- CRUD: `find/insertOne/updateOne($set,$inc,$push)/deleteOne`; **aggregation pipeline** (`$match, $group, $sort, $project, $lookup, $unwind`).
- **Indexes:** single, compound (ESR rule: Equality, Sort, Range), multikey (arrays), text, TTL, geospatial; `explain()`.
- **Replica set:** primary + secondaries, election on failure, read preferences, write concern (`w: majority`), read concern. **Sharding:** shard key choice (cardinality, avoid monotonic), `mongos` router, config servers; hashed vs ranged.
- Transactions supported (multi-document, replica set) but use sparingly. Consistency: strong on primary by default.
- When to pick Mongo: evolving schema, hierarchical documents, high write scale; avoid for heavy relational joins/strict multi-entity transactions.

# POSTGRESQL (features interviewers like)
- MVCC (xmin/xmax), `VACUUM`/autovacuum to reclaim dead tuples, **WAL**, streaming replication, logical replication, partitioning (range/list/hash), **JSONB** + GIN indexes, full-text search, extensions (PostGIS, pg_trgm, pgvector), `EXPLAIN (ANALYZE, BUFFERS)`, index types (B-tree, Hash, GIN, GiST, BRIN), partial & expression indexes, CTEs, window functions, `LISTEN/NOTIFY`, row-level security, advisory locks, `SELECT ... FOR UPDATE SKIP LOCKED` (job queue), connection pooling via PgBouncer, default isolation Read Committed.
- Locks & bloat, long transactions harm vacuum; `pg_stat_statements` to find slow queries.

# ELASTICSEARCH / SEARCH
- Inverted index: term -> posting list of doc ids; analyzers (tokenizer + filters, stemming, stop words); relevance scoring **TF-IDF/BM25**; shards + replicas; near-real-time (refresh ~1s); not a primary DB (eventual consistency, no transactions). Use for full-text search, log analytics (ELK), autocomplete, faceted filters. Keep in sync via CDC/queue.

# OTHER DATA STORES
- **Cassandra**: wide-column, leaderless, tunable consistency, LSM tree (memtable + SSTables + compaction), partition key + clustering key, write-optimized, model by query (denormalize). Gossip, hinted handoff.
- **DynamoDB**: managed KV/document, partition+sort key, GSI/LSI, on-demand scaling, single-digit ms.
- **Neo4j** graph DB for relationships (social, fraud, recommendations).
- **InfluxDB/TimescaleDB** time-series. **ClickHouse/BigQuery/Snowflake** OLAP column stores. **S3** object store.
- **LSM tree vs B-tree:** LSM = fast writes (sequential), reads may check multiple levels (bloom filters); B-tree = in-place updates, predictable reads.

# Q&A
**Q1. Why is Redis fast with a single thread?** In-memory, no lock contention, efficient data structures, I/O multiplexing (epoll); (Redis 6+ uses I/O threads for network only).
**Q2. How do you implement a distributed lock with Redis? Pitfalls?** SET NX PX with unique token and safe unlock; lock expiry vs long work -> renew/fencing tokens; Redis failover can break guarantees.
**Q3. How to prevent cache stampede?** Mutex/singleflight per key, probabilistic early refresh, stale-while-revalidate, TTL jitter.
**Q4. How does Kafka guarantee ordering?** Only within a partition; use a key to route related events to one partition.
**Q5. What happens if a Kafka consumer crashes?** Group rebalances; partitions reassigned; resumes from last committed offset (possible reprocessing -> idempotency).
**Q6. How do you get exactly-once?** Idempotent producer + transactions + consumer reads `read_committed`, and idempotent sinks (dedupe key / upsert).
**Q7. Kafka vs RabbitMQ?** See above.
**Q8. Embed vs reference in MongoDB?** See above; choose by access pattern and growth.
**Q9. How does MongoDB sharding choose a shard key?** High cardinality, even distribution, matches query patterns, not monotonic.
**Q10. Why use Elasticsearch next to a DB?** Full-text relevance/aggregations that the DB can't do efficiently; DB remains source of truth.
**Q11. LSM vs B+ tree?** Write throughput and compaction vs predictable reads and in-place updates.
**Q12. How do you make "write to DB and publish event" reliable?** Transactional outbox + relay/CDC; or listen to the DB's WAL (Debezium).
**Q13. How do you build a leaderboard?** Redis sorted set: `ZADD score member`, `ZREVRANGE 0 9 WITHSCORES`, `ZREVRANK`.
**Q14. SKIP LOCKED?** Lets multiple workers claim different rows without blocking - DB-backed job queue.
**Q15. When not to use a cache?** Strongly consistent critical reads, low read:write ratio, data that changes per request, tiny datasets that DB serves quickly.
