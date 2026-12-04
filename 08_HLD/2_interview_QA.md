# HLD - Interview Questions & Answers

**Q1. Vertical vs horizontal scaling?** Vertical: bigger machine (simple, limit, SPOF). Horizontal: more machines (needs stateless design, LB, data partitioning; near-unlimited).

**Q2. What is a load balancer and how does it choose servers?** See concepts; mention health checks, L4/L7, algorithms, and LB itself needs redundancy.

**Q3. Cache strategies and invalidation?** Cache-aside most common; TTL + explicit invalidation on writes; protect against stampede (locks/jitter), hot keys (replication/local cache), penetration (cache nulls / bloom filter).

**Q4. SQL vs NoSQL for a design?** Decide by access patterns, consistency needs, scale. e.g., payments -> SQL; chat messages -> wide-column/KV; sessions -> Redis; search -> Elasticsearch.

**Q5. How does consistent hashing work and why?** Nodes and keys are hashed on a ring; a key goes to the next node clockwise; adding/removing a node remaps only neighbours (~K/N keys); virtual nodes balance load.

**Q6. CAP theorem in practice?** Partitions happen, so choose C or A for the partition scenario; e.g., banking favours consistency, social feed favours availability.

**Q7. How do you generate unique IDs in a distributed system?** Snowflake: 41-bit timestamp + 10-bit machine + 12-bit sequence (time-sortable, no coordination). Alternatives: UUID, DB ticket servers, ranges handed to app servers.

**Q8. Kafka vs RabbitMQ/SQS?** Kafka: distributed log, high throughput, retention + replay, partition ordering, consumer groups. RabbitMQ/SQS: traditional queues, per-message ack, routing, simpler task processing.

**Q9. How to ensure exactly-once / handle duplicates?** Practically at-least-once delivery + idempotent consumers (dedup key, upserts, idempotency keys), transactional outbox for DB+event atomicity.

**Q10. Monolith vs microservices?** Monolith simpler, strong consistency, easy debugging; microservices allow independent scaling/deploys/team autonomy but add latency, partial failures, data consistency challenges, operational overhead.

**Q11. How do you design for high availability?** Remove SPOFs (redundant LB/app/DB), multi-AZ replication, health checks + auto-failover, graceful degradation, backups, DR plan (RTO/RPO), deployment strategies (canary/blue-green).

**Q12. How would you design a URL shortener?** See concepts: ID generator + base62, KV store, cache, redirect 302/301, analytics via async events, scale estimation.

**Q13. Design Twitter news feed?** Hybrid fan-out, Redis timelines, ranking, media on CDN, sharded tweet store by tweet_id/user_id.

**Q14. Design WhatsApp?** WebSockets, message routing via user->gateway mapping, store-and-forward queues for offline users, ack states, group fan-out, Cassandra store, push notifications.

**Q15. Design a rate limiter.** Token bucket at API gateway with Redis; per key; atomic Lua script; return 429.

**Q16. SQL database becoming a bottleneck - what do you do?** Index/optimize queries -> cache -> read replicas -> vertical scale -> partition tables -> shard -> move hot data to NoSQL/search; CQRS.

**Q17. Sync vs async communication between services?** Sync (REST/gRPC): simple, immediate response, but coupling and cascading failure. Async (events/queue): decoupled, resilient to spikes, eventual consistency.

**Q18. What is the saga pattern?** Distributed transaction as sequence of local transactions with compensating actions (choreography via events or orchestration by a coordinator).

**Q19. What is CQRS and event sourcing?** CQRS separates write model from read model(s). Event sourcing stores state as a sequence of events and rebuilds state by replay.

**Q20. How do you handle hot partitions/hot keys?** Add randomness/salting to key, split hot shard, local caching, replicate hot keys, rate limit, request coalescing.

**Q21. How do you scale WebSockets?** Many connections per node (epoll), sticky or registry mapping user->node, pub/sub (Redis/Kafka) for cross-node delivery, horizontal scaling of gateway nodes, heartbeats.

**Q22. Latency numbers - why know them?** To reason about cache vs disk vs network, justify batching, caching, CDN, and region placement.

**Q23. What is a CDN and when push vs pull?** Edge caches; pull = fetch on first request (simple), push = pre-upload (for big, predictable content).

**Q24. Idempotency - how implement for payments?** Client sends `Idempotency-Key`; server stores key -> response; repeated key returns stored result; unique constraint prevents duplicate execution.

**Q25. SLI/SLO/SLA?** Indicator (measured metric, e.g., p99 latency), Objective (target, 99.9%), Agreement (contractual with penalties). Error budget = 1 - SLO.

**Q26. Strong vs eventual consistency - examples?** Bank balance, inventory (strong); likes count, feeds, DNS (eventual).

**Q27. How would you design for read-heavy vs write-heavy systems?** Read-heavy: caches, replicas, CDN, denormalize. Write-heavy: sharding, batching, LSM-tree stores (Cassandra), queues to absorb spikes, append-only logs.

**Q28. How do you do zero-downtime deployments and DB migrations?** Rolling/blue-green/canary; backward-compatible migrations (expand -> migrate -> contract), feature flags.

**Q29. What is a circuit breaker?** Stops calling a failing dependency after threshold (open), tries probes (half-open), restores (closed) - prevents cascading failures.

**Q30. How do you estimate capacity?** Users -> actions/day -> QPS (avg, peak) -> storage (record size x count x retention x replication) -> bandwidth -> servers (QPS / per-server capacity).
