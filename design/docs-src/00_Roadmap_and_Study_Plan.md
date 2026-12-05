% Roadmap & Study Plan
% System Design in Java: how to use this library, from zero to staff-level
% Book 00 of 12  |  LLD + HLD  |  120+ runnable Java demos
# How this library is organised
This package contains **12 PDF books** and a **Java 21 code base (no external dependencies)** whose every class is a self-checking demo. The books explain *why*; the code proves *how*. Read a chapter, open the matching Java file, run it, then break it on purpose.

| Book | Topic | Level | Matching code |
|---|---|---|---|
| 01 | LLD Foundations: OOP, SOLID, UML, clean design | Basic | `lld/basics` |
| 02 | Design Patterns: all 23 GoF + modern extras | Basic to Intermediate | `lld/patterns/*` |
| 03 | Concurrency & Machine-Coding Approach | Intermediate | `lld/concurrency` |
| 04 | LLD Case Studies (29 systems with code + 20 practice problems) | Intermediate to Advanced | `lld/cases` |
| 05 | HLD Fundamentals: estimation, scaling, CAP, consistency | Basic | n/a (math + concepts) |
| 06 | HLD Building Blocks: LB, cache, DB, queues, search... | Intermediate | `hld/cache`, `hld/lb`, `hld/algo`, `hld/messaging` |
| 07 | Distributed Systems Advanced: Raft, Paxos, CRDT, sagas | Advanced | `hld/distributed` |
| 08 | Architecture & Microservices: DDD, CQRS, ES, mesh | Intermediate to Advanced | `hld/microservices` |
| 09 | Reliability, Security & Operations | Intermediate to Advanced | `hld/resilience`, `hld/ratelimit` |
| 10 | HLD Case Studies (30 designs) | Intermediate to Advanced | `hld/cases` |
| 11 | Interview Playbook & Cheat Sheets | All | all |

## Project layout
```
system-design-java/
  README.md              <- start here
  pdfs/                  <- the 12 books (+ docs-src/ Markdown sources)
  pom.xml  run.sh  run.bat
  src/main/java/com/sd/
    AllDemos.java        <- runs all 120+ demos, prints PASS/FAIL
    common/T.java        <- tiny assertion helper (no JUnit needed)
    lld/basics           <- OOP pillars, SOLID, immutability
    lld/patterns/{creational,structural,behavioral}
    lld/concurrency      <- blocking queue, thread pool, locks, CompletableFuture, virtual threads
    lld/cases            <- 29 machine-coding problems (parking lot ... spreadsheet)
    hld/algo             <- consistent hashing, bloom, HLL, LSM tree, Merkle, Snowflake...
    hld/ratelimit  hld/cache  hld/lb  hld/resilience  hld/messaging
    hld/distributed      <- Raft, Paxos, CRDT, gossip, quorum KV, 2PC, saga, fencing locks
    hld/microservices    <- API gateway, service registry, event sourcing + CQRS
    hld/cases            <- URL shortener, news feed, chat, crawler, wallet, mini-Redis, S3-lite...
```
## Running the code
```
./run.sh                                  # compile + run every demo
./run.sh com.sd.hld.distributed.RaftConsensus   # run one demo
mvn -q compile exec:java                  # same via Maven (needs Maven + JDK 21)
```
Every demo ends silently on success and throws `AssertionError` with a message on failure, so a green run means every claim in the comments was verified.

# Study plans
## Plan A: 2 weeks (interview crash course)
| Day | Do |
|---|---|
| 1 | Book 01 (SOLID, UML) + Book 11 (framework). Run `Solid`, `OopPillars`. |
| 2 | Book 02: Strategy, Factory, Observer, State, Decorator, Builder, Singleton. Code each. |
| 3 | Book 04: Parking Lot, LRU, Tic-Tac-Toe, Elevator. Re-implement from a blank file in 45 minutes each. |
| 4 | Book 03: threads, locks, producer-consumer. Run `BoundedBlockingQueue`, `DeadlockAvoidance`. |
| 5 | Book 05: estimation, CAP, consistency. Do 5 back-of-envelope calculations by hand. |
| 6-7 | Book 06: cache, LB, DB, sharding, queues. Run `ConsistentHashing`, `CachePatterns`, `MiniKafka`. |
| 8-10 | Book 10: URL shortener, news feed, chat, rate limiter, notification, ride-hailing. Draw each from memory. |
| 11 | Book 07 skim: Raft/Paxos/quorum intuition. Book 09: SLOs, resilience. |
| 12-13 | Mock interviews using the playbook (Book 11). Time-box 45 minutes. |
| 14 | Review cheat sheets; list your 10 weakest topics; patch them. |

## Plan B: 8 weeks (deep mastery)
| Week | Focus | Deliverable |
|---|---|---|
| 1 | OOP, SOLID, UML, clean code | Refactor 3 messy classes into SOLID design |
| 2 | All 23 patterns | Implement each pattern twice (classic + lambda/record version) |
| 3 | Concurrency + 10 LLD cases | Build a thread pool, rate limiter, scheduler without libraries |
| 4 | Remaining LLD cases + machine-coding speed | 6 cases at 60-minute timer each |
| 5 | HLD fundamentals + building blocks | One-page summary per component (cache, LB, DB...) |
| 6 | Distributed systems (Raft, quorum, CRDT, sagas) | Modify `RaftConsensus` to add a network partition test |
| 7 | Architecture, reliability, security | Write an ADR (architecture decision record) for a real system you know |
| 8 | 30 HLD case studies + mocks | 10 full mock designs, record yourself, review |

## Plan C: Working engineer (1 topic per week, 30 weeks)
Read one chapter per week and apply it to a real system at work: what would break at 10x load? Where is the single point of failure? What is our consistency model? Keep a design journal.

# How to read each chapter
1. **Concept**: read the definition and the "why it exists" problem statement.
2. **Trade-offs**: every design choice trades something; write down what is traded.
3. **Code**: open the matching Java demo, read it, run it, change one constant and predict the result.
4. **Recall**: close the book, draw the design on paper from memory.
5. **Teach**: explain it aloud in 3 minutes. If you cannot, you do not own it yet.

# Skills map: what interviewers actually test
| Skill | LLD | HLD |
|---|---|---|
| Requirements clarification | Actors, use cases, constraints | Functional + non-functional, scale, SLAs |
| Modelling | Classes, relationships, state | Data model, APIs, partitioning |
| Trade-off reasoning | Inheritance vs composition, pattern choice | Consistency vs availability, cost vs latency |
| Correctness | Concurrency, edge cases, invariants | Failure modes, idempotency, ordering |
| Communication | Clean diagrams, naming | Structured walk-through, back-of-envelope math |
| Depth | Extensibility without rewrite | Bottleneck analysis, evolution path |

# What "complete" means here
> Honest scope note: no single library can literally contain *every* topic in system design, because the field keeps growing. This library covers the standard curriculum used for FAANG-level LLD/HLD interviews and real-world architecture: OOP and design principles, all GoF patterns, concurrency, 29 LLD problems, estimation, scaling, storage, caching, messaging, consensus, microservices, reliability, security, and 30 HLD designs, with 120+ verified Java implementations. Each book ends with "Where to go next" pointers for deeper specialised reading.

# Glossary of abbreviations
| Term | Meaning |
|---|---|
| LLD / HLD | Low-Level Design (classes, patterns) / High-Level Design (services, data, scale) |
| SLI / SLO / SLA | Service Level Indicator / Objective / Agreement |
| QPS / RPS | Queries / requests per second |
| P50 / P99 | 50th / 99th percentile latency |
| CAP | Consistency, Availability, Partition tolerance |
| ACID / BASE | Atomicity-Consistency-Isolation-Durability / Basically Available, Soft state, Eventually consistent |
| CDN | Content Delivery Network |
| WAL | Write-Ahead Log |
| LSM | Log-Structured Merge tree |
| CRDT | Conflict-free Replicated Data Type |
| CQRS / ES | Command Query Responsibility Segregation / Event Sourcing |
| DLQ | Dead Letter Queue |
| TTL | Time To Live |
| RF | Replication Factor |
