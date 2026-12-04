# Rapid Fire Questions (answer out loud, then check)

Cover the answer column, speak the answer, then reveal. Mark anything you miss and re-read its one-pager.

| # | Question | Answer |
|---|---|---|
| 1 | What are the 4 pillars of OOP? | Encapsulation, abstraction, inheritance, polymorphism. |
| 2 | Overloading vs overriding? | Compile-time same name different params vs runtime subclass redefinition. |
| 3 | Abstract class vs interface? | Abstract: shared state/code, single inheritance; interface: contract, many allowed. |
| 4 | Why composition over inheritance? | Less coupling, runtime flexibility, easier testing. |
| 5 | State the 5 SOLID principles. | SRP, OCP, LSP, ISP, DIP. |
| 6 | Why override hashCode with equals? | Equal objects must hash equally or hash collections break. |
| 7 | What is dependency injection? | Passing dependencies in from outside instead of creating them inside. |
| 8 | Name 3 creational, structural, behavioral patterns. | Singleton/Factory/Builder; Adapter/Decorator/Proxy; Strategy/Observer/State. |
| 9 | Process vs thread? | Process has its own address space; threads share memory within a process. |
| 10 | Four deadlock conditions? | Mutual exclusion, hold and wait, no preemption, circular wait. |
| 11 | Mutex vs semaphore? | Mutex = ownership lock; semaphore = signaling counter. |
| 12 | What is a context switch? | Saving one task's state and loading another's; pure overhead. |
| 13 | What is virtual memory? | Per-process address space mapped to RAM/disk by paging. |
| 14 | What is thrashing? | Excessive page faults so CPU mostly waits for paging. |
| 15 | What is Belady's anomaly? | More frames causing more faults (FIFO). |
| 16 | Paging vs segmentation? | Fixed-size vs variable logical units. |
| 17 | What does fork() do? | Creates a child process copy (copy-on-write). |
| 18 | Zombie vs orphan? | Finished but not reaped vs parent died (adopted by init). |
| 19 | What is a race condition? | Result depends on thread interleaving of unsynchronized shared access. |
| 20 | Which scheduling gives min avg waiting time? | SJF (shortest job first). |
| 21 | What is a TLB? | Cache of page table translations. |
| 22 | Internal vs external fragmentation? | Waste inside allocated block vs scattered free holes. |
| 23 | TCP vs UDP? | Reliable ordered connection-oriented vs fast connectionless. |
| 24 | TCP 3-way handshake? | SYN, SYN-ACK, ACK. |
| 25 | What happens when you type a URL? | DNS -> TCP -> TLS -> HTTP -> server -> response -> render. |
| 26 | HTTP status 401 vs 403? | Unauthenticated vs authenticated but forbidden. |
| 27 | PUT vs PATCH vs POST? | Replace (idempotent), partial update, create/non-idempotent. |
| 28 | What is DNS? | Hierarchical system mapping domain names to IPs. |
| 29 | What is NAT? | Maps private IPs to a public IP:port. |
| 30 | Switch vs router? | L2 MAC-based vs L3 IP-based. |
| 31 | What is CORS? | Browser policy letting servers allow cross-origin requests via headers. |
| 32 | HTTP/1.1 vs 2 vs 3? | Persistent; multiplexed binary over TCP; QUIC over UDP. |
| 33 | Flow vs congestion control? | Receiver capacity (rwnd) vs network capacity (cwnd). |
| 34 | What does TLS provide? | Confidentiality, integrity, authentication. |
| 35 | What is a load balancer? | Distributes traffic across servers; L4 or L7. |
| 36 | What is a CDN? | Edge caches close to users for static content. |
| 37 | Cookie vs session vs JWT? | Client data; server state keyed by cookie; signed stateless token. |
| 38 | How many hosts in a /26? | 62 usable (64 addresses). |
| 39 | What is ACID? | Atomicity, Consistency, Isolation, Durability. |
| 40 | 1NF, 2NF, 3NF, BCNF? | Atomic; no partial dep; no transitive dep; every determinant is a super key. |
| 41 | Clustered vs non-clustered index? | Physical order (one per table) vs separate structure. |
| 42 | What is the leftmost prefix rule? | Composite index (a,b,c) serves a, a+b, a+b+c. |
| 43 | Isolation levels? | Read uncommitted, read committed, repeatable read, serializable. |
| 44 | Dirty vs non-repeatable vs phantom read? | Uncommitted data; row changed; new rows appear. |
| 45 | What is MVCC? | Multiple row versions so readers don't block writers. |
| 46 | SQL vs NoSQL? | Fixed schema + ACID + joins vs flexible schema + horizontal scale. |
| 47 | State CAP. | During partition, choose consistency or availability. |
| 48 | Sharding vs replication? | Split data across nodes vs copy data to nodes. |
| 49 | DELETE vs TRUNCATE vs DROP? | Row removal with WHERE; fast wipe; remove table. |
| 50 | WHERE vs HAVING? | Filters rows vs groups. |
| 51 | What is the N+1 problem? | One query for list plus N queries for related data. |
| 52 | Why B+ tree for indexes? | High fan-out, shallow height, linked leaves for range scans. |
| 53 | What is WAL? | Log changes before writing data pages for crash recovery. |
| 54 | Optimistic vs pessimistic locking? | Version check on write vs lock up front. |
| 55 | Keyset vs OFFSET pagination? | Seek by last key (fast) vs skip rows (slow). |
| 56 | Cache-aside pattern? | App checks cache, on miss loads DB and fills cache. |
| 57 | 2PC vs saga? | Blocking atomic commit vs compensating local transactions. |
| 58 | RANK vs DENSE_RANK? | Gaps after ties vs no gaps. |
| 59 | Complexity of binary search / heap push / build heap? | O(log n) / O(log n) / O(n). |
| 60 | BFS vs DFS use? | Shortest path unweighted/levels vs cycle, topo, backtracking. |
| 61 | When does greedy fail? | No greedy-choice property (e.g. coin change {1,3,4}). |
| 62 | Dijkstra vs Bellman-Ford? | Non-negative weights vs handles negatives. |
| 63 | How to detect a cycle in a linked list? | Floyd fast-slow pointers. |
| 64 | How to build an LRU cache? | HashMap + doubly linked list. |
| 65 | Quick sort worst case? | O(n^2) on bad pivots. |
| 66 | Top-k elements approach? | Min-heap of size k, O(n log k). |
| 67 | Union-Find optimizations? | Path compression + union by rank. |
| 68 | Memoization vs tabulation? | Top-down cache vs bottom-up table. |
| 69 | Topological sort applies to? | DAGs - dependencies/scheduling. |
| 70 | Sliding window when? | Contiguous range with monotonic validity. |
| 71 | Strategy vs State? | Client picks algorithm vs object changes behaviour with state. |
| 72 | How to prevent double booking? | Lock/unique constraint/optimistic version, seat hold with TTL. |
| 73 | Token bucket? | Tokens refill at fixed rate; request consumes one. |
| 74 | Consistent hashing benefit? | Adding/removing nodes remaps only ~K/N keys. |
| 75 | Fan-out on write vs read? | Precompute timelines vs compute at read; hybrid for celebrities. |
| 76 | Idempotency key? | Client token so repeated requests produce one effect. |
| 77 | Kafka vs RabbitMQ? | Replayable log with partitions vs broker queue with ack/routing. |
| 78 | Monolith vs microservices? | Simple single deploy vs independent services with distributed complexity. |
| 79 | Circuit breaker? | Stop calling failing dependency; half-open probes. |
| 80 | Snowflake ID? | Timestamp + machine + sequence bits. |
| 81 | SLI vs SLO vs SLA? | Metric, target, contractual promise. |
| 82 | What is a bloom filter? | Probabilistic set: no false negatives, some false positives. |
| 83 | Docker vs VM? | Shared kernel lightweight vs full guest OS. |
| 84 | Image vs container? | Immutable template vs running instance. |
| 85 | CMD vs ENTRYPOINT? | Default overridable command vs fixed executable. |
| 86 | Multi-stage build? | Build in one stage, ship only artifacts in a slim stage. |
| 87 | How to persist container data? | Volumes or bind mounts. |
| 88 | merge vs rebase? | Preserve history with merge commit vs linear replay. |
| 89 | reset vs revert? | Move branch pointer vs new commit undoing changes. |
| 90 | Recover a lost commit? | git reflog. |
| 91 | chmod 755 means? | rwx for owner, r-x for group and others. |
| 92 | kill -15 vs -9? | Graceful SIGTERM vs forced SIGKILL. |
| 93 | CI vs CD? | Auto build/test each change vs auto delivery/deploy. |
| 94 | Blue-green vs canary? | Parallel env swap vs gradual percentage rollout. |
| 95 | var vs let vs const? | Function scope/hoisted vs block scope; const no reassignment. |
| 96 | What is a closure? | Function retaining its lexical scope variables. |
| 97 | Event loop order? | Sync, microtasks, then macrotask. |
| 98 | Debounce vs throttle? | Run after quiet period vs at most once per interval. |
| 99 | Why keys in React lists? | Stable identity for correct diffing. |
| 100 | useEffect dependency array? | Controls when effect re-runs; [] once. |
| 101 | XSS vs CSRF vs SQLi fixes? | Escape/CSP; SameSite+tokens; parameterized queries. |
| 102 | JWT drawback? | Hard to revoke; keep short-lived + refresh rotation. |
| 103 | CSR vs SSR vs SSG? | Render in browser vs per request on server vs at build. |
| 104 | How does Node handle concurrency? | Single-thread event loop + non-blocking I/O. |
| 105 | What is middleware? | Functions in request pipeline with req, res, next. |
| 106 | OAuth2 code flow with PKCE? | Redirect, consent, code, exchange for tokens using code verifier. |

Total: 106 questions.
