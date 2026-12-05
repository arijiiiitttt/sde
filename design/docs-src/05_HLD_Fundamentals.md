% HLD Fundamentals
% Requirements, estimation, scalability, availability, CAP/PACELC, consistency models, networking and API design
% Book 05 of 12  |  Level: Basic  |  No code: this is the mathematics and vocabulary of scale
# 1. What is High-Level Design?
HLD defines the **major components** (clients, load balancers, services, caches, databases, queues, CDNs), **how they communicate**, **where data lives**, and **how the system behaves at scale and under failure**. A good HLD answers: *what breaks first at 10x traffic, and what do we do about it?*

## 1.1 A repeatable framework (use it in every design)
1. **Clarify scope** (3-5 min): who are the users, what are the top 3-5 features, what is out of scope?
2. **Non-functional requirements**: scale (DAU, QPS), latency targets, availability, consistency, durability, security, cost, regions.
3. **Back-of-envelope estimation**: QPS, storage, bandwidth, memory for cache.
4. **API design**: main endpoints/RPCs with request/response shapes.
5. **Data model & storage choice**: entities, access patterns, SQL vs NoSQL, partition key.
6. **High-level architecture diagram**: boxes and arrows for the happy path.
7. **Deep dive** on 2-3 hard parts (hot keys, fan-out, consistency, ordering, matching).
8. **Bottlenecks and trade-offs**: failure scenarios, scaling plan, monitoring, evolution.

# 2. Requirements
## 2.1 Functional
What the system does: "users shorten URLs", "users send messages", "drivers get matched". Write them as short user stories and decide **read vs write ratio** early.

## 2.2 Non-functional requirements (NFRs)
| NFR | Questions to ask | Typical targets |
|---|---|---|
| Scalability | DAU/MAU, QPS now and in 3 years, growth rate, peak/average ratio | 10M DAU, 100k QPS peak |
| Latency | P50/P99 targets per operation, user-perceived limits | reads P99 < 200 ms; page load < 2 s |
| Availability | Allowed downtime, regional failure tolerance | 99.9% to 99.99% |
| Durability | Can we ever lose data? | 11 nines for object storage; zero loss for payments |
| Consistency | Can users see stale data? For how long? | strong for balances, eventual for feeds |
| Throughput | Bytes/s for media, messages/s | depends |
| Security / privacy | AuthN/Z, encryption, PII, compliance (GDPR, PCI) | |
| Cost | Budget, cost per request | |
| Operability | Deployments, observability, on-call burden | |
| Compliance / data residency | Region pinning | |

> Interview habit: state **assumptions explicitly** ("assume 100M DAU, 10:1 read/write"). Interviewers reward explicit reasoning more than the exact numbers.

# 3. Back-of-envelope estimation
## 3.1 Numbers every engineer should know
| Operation | Approx. latency |
|---|---|
| L1 cache reference | 1 ns |
| L2 cache reference | 4 ns |
| Branch mispredict | 3 ns |
| Mutex lock/unlock | 17 ns |
| Main memory reference | 100 ns |
| Compress 1 KB (Snappy) | 2 us |
| Send 1 KB over 1 Gbps network | 10 us |
| Read 4 KB random from SSD | 16-100 us |
| Read 1 MB sequentially from memory | 3-10 us |
| Round trip within same datacenter | 0.5 ms |
| Read 1 MB sequentially from SSD | 50-200 us |
| HDD seek | 2-10 ms |
| Read 1 MB sequentially from HDD | 1-5 ms |
| Round trip California to Netherlands | 150 ms |

Takeaways: memory is ~1000x faster than SSD random reads and ~100,000x faster than a cross-continent round trip. **Avoid network hops and disk seeks on hot paths; batch; cache.**

## 3.2 Powers of two and units
| Power | Value | Name |
|---|---|---|
| 2^10 | 1 Thousand (1,024) | 1 KB |
| 2^20 | 1 Million | 1 MB |
| 2^30 | 1 Billion | 1 GB |
| 2^40 | 1 Trillion | 1 TB |
| 2^50 | 1 Quadrillion | 1 PB |

Time: 1 day = 86,400 s ~ **10^5 s** (round for mental math). 1 month ~ 2.5 x 10^6 s. 1 year ~ 3 x 10^7 s.

## 3.3 Estimation recipe
- **QPS** = (users x actions per user per day) / 86,400. **Peak QPS** = average x (2 to 10).
- **Storage per day** = writes per day x bytes per write; multiply by replication (x3) and retention (years).
- **Bandwidth** = QPS x payload size (ingress and egress separately).
- **Cache size**: 80/20 rule: cache the hot 20% of daily unique read data.
- **Servers** = peak QPS / QPS per server (typically 1k-10k for a simple service; 100-500 for heavy compute), plus headroom 30-50% and N+1 redundancy.

## 3.4 Worked example A: URL shortener
Assume 100M new URLs/month, read:write = 100:1, record 500 bytes, keep 5 years.
- Writes: 100M / (30 x 86,400) ~ **40 writes/s**; reads ~ **4,000 reads/s** (peak maybe 10k).
- Storage: 100M x 12 x 5 = 6B records x 500 B = **3 TB** (x3 replication = 9 TB). Fits sharded SQL/NoSQL easily.
- Key space: 6B codes need base62 with 7 chars (62^7 = 3.5 x 10^12): plenty.
- Cache: reads 4k/s x 86,400 = 345M reads/day; 20% hot of unique ~ 70M x 500 B = **35 GB**: fits one big Redis or a small cluster.

## 3.5 Worked example B: Twitter-like timeline
Assume 300M DAU, each posts 2 tweets/day, reads timeline 20 times/day, tweet 300 bytes text, 10% have a 500 KB image.
- Writes: 600M/day = **7k tweets/s** (peak 20k). Reads: 6B timeline loads/day = **70k reads/s** (peak 200k).
- Text storage: 600M x 300 B = 180 GB/day = 65 TB/year. Media: 60M x 500 KB = **30 TB/day** (object storage + CDN).
- Fan-out on write for average user with 200 followers: 7k x 200 = **1.4M timeline inserts/s**: sizeable but feasible; celebrities require hybrid fan-out (Book 10).

## 3.6 Worked example C: Video streaming bandwidth
10M concurrent viewers x 3 Mbps = 30 Tbps egress. No single origin can serve that: **CDN is mandatory**, with ISP-embedded caches (Netflix Open Connect).

## 3.7 Little's Law
**L = lambda x W**: average items in system = arrival rate x average time in system. If 1,000 req/s each take 200 ms, there are 200 requests in flight; size thread pools/connection pools accordingly. Also explains why latency spikes cause queues to explode.

# 4. Scalability
## 4.1 Vertical vs horizontal
| | Vertical (scale up) | Horizontal (scale out) |
|---|---|---|
| How | Bigger machine | More machines |
| Limits | Hardware ceiling, cost grows super-linearly | Needs distribution logic |
| Failure | Single point of failure | Tolerates node loss |
| Complexity | Low | High (state, consistency, routing) |
Start vertical (simple), design the app **stateless** so horizontal scale is easy later.

## 4.2 Statelessness
Servers keep no user session in memory; state lives in a shared store (Redis, DB) or in signed tokens (JWT). Then any server can handle any request, enabling load balancing, auto-scaling, and rolling deploys.

## 4.3 The scale cube (AKF)
- **X-axis**: clone identical instances behind a load balancer.
- **Y-axis**: functional decomposition (microservices, separate by capability).
- **Z-axis**: data partitioning (shard by user id/region).

## 4.4 Typical evolution of an architecture
1. Single server (app + DB). 2. Separate DB from app server. 3. Add load balancer + multiple stateless app servers. 4. Add **cache** and **CDN**. 5. DB **read replicas**. 6. **Async processing** with queues for slow work. 7. **Shard** the database. 8. Split into **services**. 9. **Multi-region** active-active. 10. Specialised stores (search, time-series, graph, blob).
Never jump to step 9 for 10k users: complexity is a cost.

## 4.5 Finding bottlenecks
Check in order: CPU, memory, disk I/O, network, database (slow queries, locks, connection limits), downstream dependencies, hot partitions, GC pauses, thread-pool exhaustion. Use USE (Utilisation, Saturation, Errors) for resources and RED (Rate, Errors, Duration) for services.

## 4.6 Universal Scalability Law (intuition)
Throughput grows sub-linearly because of **contention** (serial parts, locks: Amdahl) and **coherency cost** (crosstalk between nodes) that can even make more nodes slower. Design to minimise shared state and cross-node coordination.

# 5. Availability and reliability
## 5.1 The nines
| Availability | Downtime / year | Downtime / month |
|---|---|---|
| 99% (two nines) | 3.65 days | 7.3 h |
| 99.9% | 8.76 h | 43.8 min |
| 99.95% | 4.38 h | 21.9 min |
| 99.99% | 52.6 min | 4.4 min |
| 99.999% | 5.26 min | 26 s |

## 5.2 Composing availability
- **Series** (all must work): A = A1 x A2 x ... A service calling 3 dependencies each 99.9% is ~99.7%.
- **Parallel / redundant** (any works): A = 1 - (1-A1)(1-A2). Two 99% replicas give 99.99% (if failures are independent: they often are not: shared power, same deploy, same region).
- Therefore: **remove single points of failure**, reduce hard dependencies on the critical path, degrade gracefully when optional dependencies fail.

## 5.3 Redundancy and failover
| Mode | Description | Trade-off |
|---|---|---|
| Active-passive (hot/warm/cold standby) | Standby takes over on failure | Wasted capacity, failover delay |
| Active-active | All nodes serve traffic | Best utilisation; harder state/consistency |
| N+1 / N+2 | Spare capacity for failures | Cost vs safety |
Multi-AZ protects against datacenter failure; multi-region against regional disasters.

## 5.4 Failure detection and recovery
Health checks, heartbeats, timeouts, quorum-based decisions (avoid **split brain**: two leaders). Automate failover; test it (chaos engineering).

## 5.5 RTO and RPO
- **RPO** (Recovery Point Objective): how much data loss is tolerable (0 = synchronous replication).
- **RTO** (Recovery Time Objective): how long until service resumes.
Backup/DR strategies: backup-restore (hours), pilot light, warm standby, multi-site active-active (seconds).

# 6. Performance
- **Latency**: time for one operation. **Throughput**: operations per second. They interact: pushing utilisation past ~70-80% makes latency grow non-linearly (queueing theory: wait ~ rho/(1-rho)).
- **Percentiles, not averages**: P50 hides outliers; users experience P99. With fan-out to N backends, overall latency is dominated by the slowest: if each call has P99 = 100 ms and you call 100 backends in parallel, **~63% of requests** see at least one slow call. Mitigation: hedged requests, timeouts, reducing fan-out, caching.
- **Tail latency sources**: GC pauses, noisy neighbours, cold caches, retries, lock contention, network jitter.
- **Techniques**: caching, batching, compression, async I/O, connection pooling, pre-computation, denormalisation, CDNs, data locality, indexes, pagination.

# 7. CAP, PACELC and consistency
## 7.1 CAP theorem
In the presence of a **network partition (P)** a system must choose between **Consistency (C)** (every read sees the latest write, linearizability) and **Availability (A)** (every non-failing node answers). Partitions are not optional in distributed systems, so the real choice is **CP vs AP during a partition**.
| Type | Behaviour in partition | Examples |
|---|---|---|
| CP | Refuse/err on the minority side to stay consistent | ZooKeeper, etcd, HBase, Spanner, Raft-based stores |
| AP | Serve possibly stale data, reconcile later | Cassandra, DynamoDB (default), Riak, CouchDB |
Common misunderstandings: CAP is *not* "pick any two" in normal operation; "C" in CAP is linearizability, not ACID's C; many systems are tunable per request (quorums, see Book 07).

## 7.2 PACELC
If **P**artition: choose **A** or **C**; **E**lse (normal operation): choose **L**atency or **C**onsistency. Even without partitions, strong consistency costs latency (cross-replica coordination). Dynamo/Cassandra: PA/EL. Spanner: PC/EC. MongoDB default: PA/EC (varies).

## 7.3 Consistency models (strongest to weakest)
| Model | Guarantee | Cost / note |
|---|---|---|
| Linearizable (strong) | Operations appear instantaneous in a real-time order | Needs consensus/leader; highest latency |
| Sequential | All see the same order, not necessarily real-time | |
| Causal | Causally related writes seen in order; concurrent ones may differ | Vector clocks (see `LogicalClocks`) |
| Read-your-writes | You always see your own writes | Session tokens (see `LeaderFollowerReplication`) |
| Monotonic reads | Never go backwards in time | Sticky sessions / version tokens |
| Eventual | If writes stop, replicas converge | Cheapest; needs conflict resolution (LWW, CRDT) |
Choose per feature: bank balance (linearizable), social likes (eventual), chat messages (per-conversation order, causal-ish).

## 7.4 ACID and transaction isolation
ACID: **A**tomicity, **C**onsistency (invariants), **I**solation, **D**urability. Isolation levels and anomalies:
| Level | Dirty read | Non-repeatable read | Phantom | Write skew |
|---|---|---|---|---|
| Read Uncommitted | possible | possible | possible | possible |
| Read Committed | no | possible | possible | possible |
| Repeatable Read / Snapshot | no | no | possible* | possible |
| Serializable | no | no | no | no |
(*depends on DB; snapshot isolation prevents phantoms for reads but allows write skew.) Default in PostgreSQL/Oracle is Read Committed; MySQL InnoDB default is Repeatable Read.

## 7.5 BASE
**B**asically **A**vailable, **S**oft state, **E**ventually consistent: the NoSQL-era trade of strict guarantees for availability and scale. Application must handle stale reads and conflicts.

# 8. Networking fundamentals
## 8.1 Request path of a web request
`Browser -> DNS lookup -> TCP handshake -> TLS handshake -> HTTP request -> CDN/edge -> load balancer -> app server -> cache/DB -> response`.

## 8.2 Protocols
| Protocol | Use | Notes |
|---|---|---|
| TCP | Reliable ordered stream | 3-way handshake; head-of-line blocking; congestion control |
| UDP | Unreliable datagrams | Low latency: video, games, DNS, QUIC |
| HTTP/1.1 | Text; keep-alive | One request per connection at a time; head-of-line blocking |
| HTTP/2 | Binary, multiplexed streams, header compression | Single TCP connection; TCP-level HOL remains |
| HTTP/3 (QUIC over UDP) | Multiplexing without TCP HOL, faster handshakes | Better on lossy mobile networks |
| TLS 1.3 | Encryption + auth | 1-RTT handshake; 0-RTT resumption |
| WebSocket | Full-duplex persistent connection | Chat, live updates; needs sticky/connection-aware LB |
| SSE (Server-Sent Events) | Server to client stream over HTTP | Simple one-way push |
| Long polling | Request held open until data | Fallback for old clients |
| gRPC | Protobuf over HTTP/2, streaming | Internal service-to-service; strong typing |

## 8.3 DNS
Hierarchical name resolution (root, TLD, authoritative) with caching by TTL. Used for **GeoDNS** (route to nearest region), **weighted/latency-based routing**, **failover**. Beware: DNS TTL makes failover slow; clients cache.

## 8.4 Load balancing layers
- **L4** (transport): routes TCP/UDP by IP/port; very fast; no content awareness.
- **L7** (application): routes by URL/header/cookie; TLS termination; more CPU; enables canary routing, auth, rate limits.

# 9. API design
## 9.1 REST conventions
Resources are nouns: `GET /users/42`, `POST /users`, `PUT /users/42` (replace, idempotent), `PATCH` (partial), `DELETE` (idempotent). Status codes: 200/201/204, 400 (validation), 401/403 (authN/Z), 404, 409 (conflict), 422, 429 (rate limit), 500/502/503/504.
- **Idempotency**: GET, PUT, DELETE are idempotent by definition; make POST safe to retry with an `Idempotency-Key` header (see `IdempotencyKeys`).
- **Versioning**: `/v1/...` or header; never break clients silently; additive changes are safe.
- **Pagination**: *Offset/limit* is simple but slow for deep pages (DB scans skipped rows) and unstable under inserts. **Cursor/keyset pagination** (`WHERE id < :last ORDER BY id DESC LIMIT 20`) is O(log n) and stable. Return `next_cursor`.
- **Filtering/sorting/field selection**: whitelisted fields only; avoid arbitrary queries.
- **Error model**: consistent JSON `{code, message, details, request_id}`.
- **Rate limit headers**: `X-RateLimit-Limit/Remaining/Reset`, `Retry-After`.
- **Bulk/async APIs**: long operations return `202 Accepted` + a job URL to poll, or a webhook.

## 9.2 REST vs gRPC vs GraphQL
| | REST/JSON | gRPC | GraphQL |
|---|---|---|---|
| Strengths | Simple, cacheable, ubiquitous | Fast, typed, streaming, codegen | Client chooses fields; one round trip |
| Weaknesses | Over/under-fetching | Not browser-native, less human readable | Caching harder, N+1 server queries, complexity/DoS risk |
| Best for | Public APIs | Internal microservices | Mobile/BFF aggregating many sources |

## 9.3 Webhooks and events
Server-to-server callbacks: sign payloads (HMAC), retry with backoff, deliver at-least-once, require consumers to be idempotent, provide delivery logs.

## 9.4 Authentication basics
API keys (identify apps), session cookies, **OAuth 2.0 / OIDC** (delegated authorisation, login), **JWT** (signed claims; short-lived + refresh tokens). Details in Book 09.

# 10. Data modelling for scale
1. List **access patterns first** (queries) then design the schema (especially in NoSQL).
2. Pick a **partition (shard) key** with high cardinality and even access; avoid monotonic keys that create hot shards.
3. Denormalise for read-heavy paths; keep a source of truth.
4. Separate hot and cold data (tiered storage, TTL archives).
5. Decide **consistency boundaries**: what must be updated atomically goes in one partition/aggregate.
6. Plan **schema evolution**: backward/forward compatible changes, expand-contract migrations.

# 11. Common trade-off dilemmas
| Decision | Option A | Option B |
|---|---|---|
| SQL vs NoSQL | Relations, transactions, ad hoc queries | Horizontal scale, flexible schema, known access patterns |
| Push vs pull | Fast reads, costly writes | Cheap writes, slow reads |
| Sync vs async | Simple, immediate | Resilient, decoupled, eventual |
| Cache aside vs write-through | Simple, stale window | Fresher, slower writes |
| Strong vs eventual | Correctness | Availability, latency |
| Monolith vs microservices | Simplicity | Team autonomy, independent scaling |
| Normalise vs denormalise | Write simplicity | Read speed |
| Precompute vs compute on demand | Fast reads, storage cost | Freshness |

# 12. Exercises
1. Estimate QPS, storage, and bandwidth for Instagram (500M DAU, 1 photo upload/day per 10 users, 50 views/user/day).
2. Compute the availability of a service with 4 serial dependencies at 99.95% each; add redundancy to reach 99.99%.
3. Explain why offset pagination breaks with concurrent inserts; implement keyset pagination in SQL.
4. Give an example of a feature that should be CP and one that should be AP in the same product.
5. A service has 200 req/s and average latency 300 ms: how many concurrent requests (Little's law)? How many threads are needed?

# 13. Where to go next
Book 06 covers each building block in depth (cache, LB, DB, queues). Outside reading: *Designing Data-Intensive Applications* (Kleppmann) is the single best companion; *Site Reliability Engineering* (Google); "Latency numbers every programmer should know".
