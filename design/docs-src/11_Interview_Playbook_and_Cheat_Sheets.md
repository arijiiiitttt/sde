% Interview Playbook & Cheat Sheets
% How to run an LLD or HLD interview, what each level is expected to show, one-page summaries, and a 100-question review bank
% Book 11 of 12  |  Level: All  |  Code: all
# 1. What interviewers are really evaluating
| Signal | Weak | Strong |
|---|---|---|
| Problem solving | Jumps to a solution | Clarifies, structures, prioritises |
| Trade-off reasoning | "X is best" | "X because requirement Y; costs Z; alternative W if constraint changes" |
| Depth | Buzzwords | Can explain how it works and fails |
| Communication | Silent or rambling | Narrates, checks in, uses diagrams |
| Pragmatism | Over-engineers | Starts simple, evolves with scale |
| Ownership | Ignores operations | Mentions monitoring, failure, rollout, cost |
| Collaboration | Defensive | Takes hints, adjusts |

## 1.1 Level expectations
| Level | LLD | HLD |
|---|---|---|
| Junior / SDE1 | Clean classes, basic patterns, working code | Understand components; follow a guided design |
| Mid / SDE2 | Extensible design, concurrency basics, edge cases | Drive a design, sensible estimates, one deep dive |
| Senior | Principled design, testability, trade-offs, mentoring tone | Own the whole design, multiple deep dives, failure modes, evolution, cost |
| Staff+ | Shapes the problem, simplifies radically | Cross-system impact, org constraints, migration paths, risk management |

# 2. The LLD interview: 45-60 minutes
1. **Clarify (5 min)**: "Who are the actors? What are the top use cases? Single process? Do we need concurrency, persistence, extensibility X?" Write the requirement list on screen.
2. **Entities and relationships (5 min)**: nouns to classes, enumerate states; sketch a class diagram.
3. **APIs (5 min)**: public method signatures of the main service, in terms of use cases.
4. **Patterns (only where needed)**: Strategy for pluggable rules, State for lifecycles, Observer for events, Factory for creation, Builder for complex objects.
5. **Code the core flow (20-25 min)**: compile-ready Java, interfaces for variability, no over-abstraction. Narrate decisions.
6. **Edge cases and concurrency (5 min)**: invalid input, duplicates, race conditions, invariants.
7. **Extend (5 min)**: "How would you add X?" Show that you add a class instead of editing many.
**Script for the opening**: "Let me confirm requirements before designing. In scope: A, B, C. Out of scope: D. Assumptions: single JVM, in-memory storage, thread safety required for booking. Does that match?"

# 3. The HLD interview: 45-60 minutes
| Minutes | Step | Output |
|---|---|---|
| 0-5 | Scope + functional requirements | 3-5 features, who the users are |
| 5-8 | Non-functional + scale | DAU, QPS, latency, availability, consistency |
| 8-12 | Estimation | QPS, storage, bandwidth, cache size |
| 12-17 | API + data model | Endpoints, entities, partition key, DB choice |
| 17-27 | High-level diagram | Client, LB, services, DB, cache, queue, CDN |
| 27-45 | **Deep dives** (interviewer-guided) | Hardest 2-3 problems with trade-offs |
| 45-55 | Bottlenecks, failure, scaling, monitoring | Single points of failure, back-pressure, alerts |
| 55-60 | Summary and extensions | Recap decisions, next steps |

## 3.1 Phrases that signal seniority
- "The read:write ratio is about 100:1, so I will optimise the read path with caching and denormalisation."
- "This needs strong consistency only for X; everywhere else eventual consistency is acceptable because..."
- "The failure mode here is a hot partition; I would mitigate with key salting and local caching."
- "To keep this idempotent, the client sends an idempotency key which we store with the response."
- "Before scaling, I would measure: the first bottleneck is probably the database connection pool."
- "We can start with a modular monolith and extract this service when the team or scale demands it."

## 3.2 Common HLD mistakes
1. Drawing boxes before stating requirements and scale.
2. Picking technology by name ("use Kafka") without saying why.
3. Ignoring **data model and access patterns**.
4. No numbers: "it will scale" instead of QPS and capacity.
5. Single points of failure (one DB, one queue, one region) left unmentioned.
6. Ignoring **consistency**: not stating what happens on concurrent writes.
7. Forgetting **operational concerns**: monitoring, deploys, backups, security.
8. Over-engineering for Google scale when the requirement is 10k users.
9. Not handling hot keys, celebrities, or thundering herds.
10. Not discussing trade-offs or alternatives.

## 3.3 Handling hints and pushback
When the interviewer asks "what if X fails?" they are probing, not attacking. Answer in three parts: **detect** (health checks, timeouts), **contain** (circuit breaker, bulkhead, isolation), **recover** (failover, retry with idempotency, reconcile).

# 4. One-page cheat sheets
## 4.1 Latency and capacity
| Item | Value |
|---|---|
| Memory read | 100 ns |
| SSD random read | 16-100 us |
| DC round trip | 0.5 ms |
| Cross-continent RTT | 150 ms |
| 1 day | ~10^5 s (86,400) |
| 1 M requests/day | ~12 QPS |
| 1 B requests/day | ~12 k QPS |
| 1 KB x 1 M | 1 GB |
| Typical app server | 1-10k simple QPS |
| Redis node | ~100k ops/s |
| Single SQL primary (OLTP) | 5-20k simple QPS |
| Kafka broker | 100s MB/s |
| Availability 99.9 / 99.99 | 8.8 h / 52 min downtime per year |

## 4.2 Technology selection
| Need | Choose | Why |
|---|---|---|
| Transactions, relations | PostgreSQL / MySQL | ACID, joins, mature |
| Key lookups at huge scale | DynamoDB / Cassandra / Redis | Partitioned, fast |
| Flexible documents | MongoDB | Aggregate per document |
| Full-text and filters | Elasticsearch / OpenSearch | Inverted index |
| Time-series | Prometheus / TimescaleDB / InfluxDB | Compression, downsampling |
| Analytics | BigQuery / ClickHouse / Snowflake | Columnar scans |
| Blobs | S3 / GCS | Cheap durable |
| Cache / counters / leaderboards | Redis | In-memory structures |
| Event streaming / log | Kafka | Replayable, partitioned |
| Work queue with ack/retry | SQS / RabbitMQ | Per-message semantics |
| Coordination / locks | etcd / ZooKeeper | Consensus |
| Graph traversal | Neo4j | Relationship queries |
| Global strong consistency | Spanner / CockroachDB | Distributed SQL |
| Workflow orchestration | Temporal / Step Functions / Airflow | Durable execution |
| Vector similarity | pgvector / Milvus / Pinecone | ANN search |

## 4.3 Problem to technique
| Symptom | Technique |
|---|---|
| Reads too heavy | Cache, replicas, CDN, denormalise |
| Writes too heavy | Shard, batch, async, LSM store, queue |
| Hot key | Salt/replicate, local cache, split counters |
| Slow dependency | Timeout, circuit breaker, bulkhead, fallback |
| Spike | Queue, autoscale, shed load, rate limit |
| Duplicate processing | Idempotency key, dedupe table |
| Lost messages | Persistent log, ack after processing, outbox |
| Ordering needed | Partition by key, sequence numbers |
| Cross-service transaction | Saga, outbox, TCC |
| Global users | CDN, GeoDNS, multi-region, edge compute |
| Big files | Presigned upload, chunking, resumable |
| Unique IDs | Snowflake / range allocation |
| Nearby search | Geohash / quadtree / S2 |
| Approximate counting | HyperLogLog, Count-Min, Bloom |
| Replica divergence | Merkle trees, read repair, CRDT |
| Leader needed | Raft-based lock/lease + fencing token |
| Slow deep pagination | Keyset (cursor) pagination |
| Thundering herd | Single-flight, jittered TTL, serve-stale |

## 4.4 Consistency cheat sheet
Linearizable > sequential > causal > read-your-writes / monotonic > eventual. CP: ZooKeeper, etcd, Spanner, HBase. AP: Cassandra, DynamoDB (default), Riak. Quorum: W + R > N. At-least-once + idempotency = effectively exactly-once. 2PC blocks; sagas compensate. Use strong consistency for money and inventory, eventual for feeds and counters.

## 4.5 Design patterns one-liners
Strategy (swap algorithm), State (lifecycle), Observer (notify), Command (undo/queue), Decorator (wrap behaviour), Adapter (convert interface), Facade (simplify), Proxy (control access), Composite (tree), Factory (create), Builder (assemble), Singleton (one instance), Template Method (skeleton), Chain of Responsibility (pipeline), Mediator (hub), Memento (snapshot), Flyweight (share), Visitor (new ops), Iterator (traverse), Prototype (clone), Bridge (two hierarchies), Interpreter (grammar), Null Object (no-op).

## 4.6 SOLID in one line each
**S** one reason to change. **O** extend without editing. **L** subtypes keep promises. **I** small interfaces. **D** depend on abstractions.

## 4.7 Java collections complexity
| Structure | get | add | remove | Notes |
|---|---|---|---|---|
| ArrayList | O(1) | O(1) amortised end / O(n) middle | O(n) | Backed by array |
| LinkedList | O(n) | O(1) at ends | O(1) with node | Poor cache locality |
| HashMap | O(1) avg | O(1) avg | O(1) avg | Treeifies at 8 collisions, O(log n) worst |
| TreeMap | O(log n) | O(log n) | O(log n) | Sorted, red-black tree |
| LinkedHashMap | O(1) | O(1) | O(1) | Insertion/access order, LRU basis |
| PriorityQueue | O(1) peek | O(log n) | O(log n) | Binary heap |
| ArrayDeque | O(1) ends | O(1) | O(1) ends | Preferred stack/queue |
| ConcurrentHashMap | O(1) | O(1) | O(1) | Lock-free reads, per-bin locking |
| ConcurrentSkipListMap | O(log n) | O(log n) | O(log n) | Sorted + concurrent |

## 4.8 Concurrency cheat sheet
Visibility needs happens-before (`volatile`, lock, final, thread start/join). Atomicity needs lock or CAS. Avoid deadlock by lock ordering or `tryLock`. Use bounded queues. `ConcurrentHashMap.compute` for atomic updates. Prefer immutability and confinement. Pools: CPU-bound = cores, I/O-bound = more or virtual threads. Never swallow `InterruptedException`.

## 4.9 HTTP status codes
200 OK, 201 Created, 202 Accepted, 204 No Content, 301/302/307/308 redirects, 304 Not Modified, 400 Bad Request, 401 Unauthenticated, 403 Forbidden, 404 Not Found, 409 Conflict, 410 Gone, 422 Unprocessable, 429 Too Many Requests, 500 Internal, 502 Bad Gateway, 503 Unavailable (+ `Retry-After`), 504 Gateway Timeout.

## 4.10 SQL vs NoSQL quick test
Use **SQL** if: relational data, ad hoc queries, transactions, moderate scale. Use **NoSQL** if: known access patterns, huge scale or write rate, flexible schema, low-latency key access, easy horizontal partitioning. Ask: "What are my top 3 queries, and what is my partition key?"

# 5. Estimation drill: five quick exercises
1. 50M DAU, each makes 10 requests/day. QPS? (500M/86,400 ~ 5.8k avg; peak x3 ~ 17k)
2. 10M photos/day at 2 MB: storage per year? (20 TB/day x 365 = 7.3 PB, x3 replicas ~ 22 PB; hence tiering)
3. 1M concurrent WebSocket connections at 10 KB memory each: RAM? (10 GB plus buffers; ~20-50 servers at 50k conns each with headroom)
4. Chat: 100B messages/day at 100 B each: daily ingest? (10 TB/day; 3.6 PB/year; 1.2M msgs/s)
5. Cache: 100M daily unique items, 1 KB each, cache 20%: size? (20 GB)

# 6. Review bank: 100 questions (answer aloud, then check the book)
## 6.1 OOP, SOLID, patterns (1-25)
1. Explain encapsulation vs abstraction. 2. Inheritance vs composition: when each? 3. What is polymorphism? Overloading vs overriding resolution time? 4. Explain each SOLID letter with an example. 5. What is an LSP violation in `Square extends Rectangle`? 6. Define coupling and cohesion. 7. What is dependency injection vs inversion? 8. When is a Singleton harmful? 9. Three ways to implement a thread-safe Singleton in Java. 10. Factory Method vs Abstract Factory. 11. When to use Builder? 12. Why is `Cloneable` discouraged? 13. Decorator vs Proxy vs Adapter. 14. Strategy vs State. 15. How would you implement undo/redo? 16. Observer pitfalls (leaks, ordering)? 17. Template Method vs Strategy. 18. Visitor: what is double dispatch, and what replaces it in Java 21? 19. When is Flyweight useful? 20. Chain of Responsibility use cases. 21. What is a Null Object? 22. Explain the law of Demeter. 23. DRY vs wrong abstraction. 24. What makes a class immutable? 25. `equals`/`hashCode` contract?
## 6.2 Concurrency and LLD (26-45)
26. What is the Java Memory Model's happens-before? 27. `volatile` vs `synchronized` vs `Atomic*`. 28. Why is double-checked locking broken without `volatile`? 29. What causes deadlock and how do you prevent it? 30. `ReentrantLock` advantages over `synchronized`. 31. How does `ConcurrentHashMap` achieve concurrency? 32. `CountDownLatch` vs `CyclicBarrier` vs `Semaphore`. 33. How do you size a thread pool? 34. Why avoid unbounded queues? 35. `CompletableFuture` composition methods. 36. What are virtual threads good for? 37. Implement a bounded blocking queue. 38. Implement an LRU cache. 39. Implement a rate limiter (token bucket). 40. Design a parking lot. 41. Design an elevator controller. 42. Prevent double booking of a seat. 43. Design Splitwise settlement. 44. Design a logger framework. 45. Design a pub-sub system with per-subscriber ordering.
## 6.3 HLD fundamentals and building blocks (46-75)
46. Steps of an HLD interview. 47. Estimate QPS for 100M DAU x 20 requests. 48. Compute availability of serial dependencies. 49. CAP: explain with an example. 50. PACELC. 51. Strong vs eventual consistency: when each? 52. Isolation levels and anomalies. 53. Vertical vs horizontal scaling. 54. Why stateless services? 55. Load balancing algorithms. 56. L4 vs L7. 57. What does a CDN do? Cache invalidation approach? 58. Cache-aside vs write-through vs write-back. 59. Cache stampede mitigation. 60. Redis vs Memcached. 61. SQL vs NoSQL. 62. B-tree vs LSM. 63. Index design rules (leftmost prefix). 64. Replication modes and lag problems. 65. Sharding strategies and hot shard handling. 66. Consistent hashing and virtual nodes. 67. Queue vs log; Kafka consumer groups. 68. Delivery semantics. 69. Outbox pattern purpose. 70. How do you generate unique IDs at scale? 71. Offset vs cursor pagination. 72. Idempotent API design. 73. REST vs gRPC vs GraphQL. 74. WebSocket vs SSE vs long polling. 75. How do rate limiters work distributed?
## 6.4 Distributed systems, architecture, reliability (76-100)
76. What is FLP? 77. Lamport vs vector vs hybrid clocks. 78. Quorum condition W+R>N: why? 79. Explain Paxos safety in one paragraph. 80. Raft election and log replication. 81. Why odd cluster sizes? 82. What is split brain and how to prevent it? 83. Fencing tokens: why needed? 84. CRDTs: properties and examples. 85. Gossip protocols. 86. 2PC vs saga. 87. Orchestration vs choreography. 88. Exactly-once: reality? 89. Event sourcing + CQRS trade-offs. 90. Microservices vs modular monolith. 91. Bounded context and aggregate. 92. Service mesh role. 93. Circuit breaker states. 94. Retry storms and how to avoid them. 95. SLI/SLO/error budget. 96. Blue-green vs canary. 97. Multi-region active-active challenges. 98. JWT pitfalls. 99. OAuth2 authorisation code + PKCE flow. 100. OWASP top risks and mitigations.

# 7. Mock interview scripts
## 7.1 Mock LLD: "Design a library of rate limiters"
Clarify (per user? algorithms? thread-safe? distributed?). Interface `Limiter.allow(key)`. Implementations TokenBucket, SlidingWindow. Factory by config. Concurrency: per-key atomic state with `ConcurrentHashMap.compute`. Time injected. Extensions: distributed via Redis Lua, metrics, dynamic rules. Compare with `RateLimiters.java`.
## 7.2 Mock HLD: "Design a notification system"
Scope (push, SMS, email; scheduled; preferences). Scale (10M/hour peak spikes). Architecture (API, Kafka per channel + priority, workers, providers, status store). Deep dives: idempotency/dedupe, provider failover, rate limits, retries and DLQ, templates. Failure modes: provider outage, duplicate delivery, Kafka lag. Monitoring: delivery rate, lag, provider error rates. Compare with Book 10 #11 and `NotificationService`.
## 7.3 Self-review rubric (score 1-5 each)
Requirements clarity; estimation; API and data model; architecture coherence; deep-dive depth; trade-off articulation; failure handling; communication; time management.

# 8. A 30-day practice calendar
| Week | Focus |
|---|---|
| 1 | Patterns + SOLID: implement 10 patterns from memory; solve 5 LLD cases |
| 2 | Concurrency + 8 more LLD cases; one timed machine-coding session per two days |
| 3 | HLD fundamentals + building blocks; 8 HLD designs from Book 10 |
| 4 | Distributed systems + remaining designs; 6 full mock interviews with a peer |

# 9. Final advice
- Optimise for **clarity over cleverness** and **trade-offs over answers**.
- Be honest about what you do not know; reason from first principles.
- Revisit your own production experience: real incidents make the best deep dives.
- Keep a **design journal**: after each system you build or study, write what scaled, what broke, and what you would change.
- Build things: run the Java demos, modify them, break them. Understanding comes from building.
