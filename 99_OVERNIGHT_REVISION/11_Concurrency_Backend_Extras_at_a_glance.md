# Concurrency, Backend Tech & Extras at a glance

**Concurrency:** concurrency (interleave) vs parallelism (simultaneous). Race = unsynchronized shared mutable state. Tools: mutex, semaphore, condition var, atomics/CAS, read-write lock, thread pool, blocking queue. Deadlock = 4 conditions; fix with lock order/tryLock. `volatile` = visibility not atomicity. Pool size: CPU ~ cores; I/O ~ cores x (1 + wait/compute). Python GIL: threads for I/O, processes for CPU, asyncio for many I/O tasks. Node: event loop + worker threads.
**Redis:** in-memory, single-threaded commands; types String/Hash/List/Set/ZSet/Stream; TTL + eviction (LRU/LFU); cache-aside; stampede/penetration/avalanche fixes; lock `SET NX PX` + token; Lua for atomic; Sentinel (failover) vs Cluster (16384 slots).
**Kafka:** topic -> partitions (ordered), consumer groups, offsets, replication (ISR, acks=all), at-least-once + idempotent consumers, outbox pattern, fast due to sequential IO + zero-copy + batching. Rabbit/SQS = queues with ack; Kafka = log with replay.
**Mongo:** embed vs reference, compound index ESR, replica set + sharding (shard key high-cardinality, non-monotonic).
**Postgres:** MVCC + vacuum, WAL, JSONB/GIN, partial indexes, EXPLAIN ANALYZE, SKIP LOCKED queue, PgBouncer.
**Microservices:** own DB per service, saga/outbox, API gateway, service discovery, circuit breaker + retries (backoff+jitter) + bulkhead + timeouts, tracing (OpenTelemetry), contract tests; start with a modular monolith.
**Security:** bcrypt/argon2 for passwords, HMAC/signatures, TLS (ECDHE + AES-GCM), OWASP Top 10, CSP/HSTS, least privilege, rotate secrets.
**GenAI:** LLM = next-token predictor, context window, hallucination; RAG = embed + retrieve + generate; prompt injection mitigation; evaluate with golden sets.
**Testing:** pyramid; AAA; mock vs stub vs fake; TDD; flaky test causes; contract tests.
**Patterns code:** Strategy (swap algorithm), Observer (notify), State (behaviour per state), Decorator (wrap + stack), Factory (create by input), Chain (pipeline), Command (undo).

## Java at a glance
JDK = JRE + tools; JVM runs bytecode (JIT). Heap young/old, metaspace, stacks. G1 default GC. String immutable + pool; `==` vs `equals`; Integer cache -128..127. HashMap: (n-1)&hash, chaining -> tree at 8, resize at 0.75. CHM: CAS + bin locks, no nulls. ArrayList vs LinkedList vs ArrayDeque. Fail-fast iterators. Comparable vs Comparator. `volatile` visibility only; `synchronized` vs `ReentrantLock`; executors, CompletableFuture, latch/barrier/semaphore. Streams lazy, map vs flatMap, Optional as return type. Records/sealed/pattern matching. Spring: IoC/DI (constructor injection), `@Transactional` proxy pitfalls, N+1 -> JOIN FETCH, lazy init exception, `@ControllerAdvice`, JWT filter.
Java DSA tips: `lo + (hi-lo)/2`, `Integer.compare` in comparators, `PriorityQueue` min-heap, `ArrayDeque` over Stack, `merge/computeIfAbsent`, `StringBuilder`.
