# System Design in Java: LLD + HLD, from basics to advanced

A self-contained study library: **12 PDF books (115 pages)** + **a Java 21 code base with 121 self-checking demos** (zero external dependencies).
The books explain *why*; the code proves *how*. Every Java class has a `main` that asserts its own claims, so a green run means everything described was verified.

## 1. Quick start
```bash
# Requires JDK 21+
./run.sh                                          # compile + run ALL 121 demos (prints PASS/FAIL summary)
./run.sh com.sd.hld.distributed.RaftConsensus     # run a single demo
mvn -q compile exec:java                          # alternative via Maven (see note below)
# Windows: run.bat
```
Rebuild the PDFs (optional): `./scripts/build_pdfs.sh` (needs Python 3 + `reportlab`). Markdown sources are in `docs-src/`.

## 2. The books (`pdfs/`)
| # | Book | Level | What you get |
|---|---|---|---|
| 00 | Roadmap & Study Plan | - | 2-week, 8-week and 30-week plans, project map, glossary |
| 01 | LLD Foundations | Basic | OOP, UML, SOLID, GRASP, clean code, immutability, testing, smells |
| 02 | Design Patterns | Basic-Mid | All 23 GoF patterns + Object Pool, Null Object, Specification, Repository/DI; comparisons, JDK examples, anti-patterns |
| 03 | Concurrency & Machine Coding | Mid | Java Memory Model, locks, atomics, executors, CompletableFuture, virtual threads, deadlocks, 90-minute machine-coding method |
| 04 | LLD Case Studies | Mid-Adv | 29 implemented problems (requirements, design, algorithms, edge cases, extensions) + 20 practice problems |
| 05 | HLD Fundamentals | Basic | Framework, NFRs, estimation + worked examples, scalability, availability math, CAP/PACELC, consistency, isolation, networking, API design |
| 06 | HLD Building Blocks | Mid | DNS, CDN, LB, rate limiting, caching, databases, indexing (B-tree vs LSM), replication, sharding, queues/Kafka, search, storage, IDs, probabilistic structures |
| 07 | Distributed Systems Advanced | Adv | Failure models, clocks, quorums, Paxos, Raft, gossip, CRDTs, 2PC/sagas, exactly-once, stream processing, Jepsen-style testing |
| 08 | Architecture & Microservices | Mid-Adv | Styles, DDD, microservices, CQRS, event sourcing, mesh, deployment, multi-tenancy, strangler fig |
| 09 | Reliability, Security & Ops | Mid-Adv | SLOs, resilience patterns, observability, DR/multi-region, authN/authZ, OAuth/JWT, encryption, OWASP, FinOps |
| 10 | HLD Case Studies | Mid-Adv | 30 full designs (URL shortener ... Google Docs) with estimates, diagrams, deep dives, trade-offs |
| 11 | Interview Playbook & Cheat Sheets | All | Frameworks, level expectations, cheat sheets, 100-question review bank, mock scripts |

## 3. The code (`src/main/java/com/sd/`)
| Package | Demos | Contents |
|---|---|---|
| `lld/basics` | 3 | OOP pillars, SOLID (each principle), immutability |
| `lld/patterns/creational` | 6 | Singleton (3 variants), Factory Method, Abstract Factory, Builder, Prototype, Object Pool |
| `lld/patterns/structural` | 7 | Adapter, Bridge, Composite, Decorator, Facade, Flyweight, Proxy (incl. JDK dynamic proxy) |
| `lld/patterns/behavioral` | 14 | Chain of Responsibility, Command, Interpreter, Iterator, Mediator, Memento, Observer, State, Strategy, Template Method, Visitor (+sealed alternative), Null Object, Specification, Repository/DI |
| `lld/concurrency` | 10 | Bounded blocking queue, custom thread pool, RW/Stamped locks, dining philosophers, synchronizers, CompletableFuture pipeline, deadlock avoidance, atomics/CAS/ABA, delay scheduler, virtual threads |
| `lld/cases` | 29 | Parking lot, elevator, LRU, LFU, tic-tac-toe, snake & ladder, vending machine, ATM, library, BookMyShow, Splitwise, logger, notifications, pub/sub, chess, hotel booking, ride sharing, food delivery, file system, order book, DAG scheduler, TTL store, shopping cart, traffic signal, blackjack, spreadsheet, meeting rooms, social feed, HashMap |
| `hld/algo` | 15 | Consistent hashing, rendezvous hashing, Bloom filter, Count-Min sketch, HyperLogLog, skip list, trie autocomplete, geohash, quadtree, Merkle tree, Snowflake IDs, Base62, **LSM tree with WAL**, inverted index (TF-IDF), heavy hitters + reservoir sampling |
| `hld/ratelimit` `cache` `lb` | 3 | 5 rate-limit algorithms; cache-aside/write-through/write-back + single-flight; 6 load-balancing algorithms |
| `hld/resilience` | 4 | Circuit breaker, retry with jittered backoff, bulkhead/timeout/hedging, idempotency keys |
| `hld/messaging` | 3 | Kafka-like partitioned log with consumer groups, SQS-like visibility-timeout queue + DLQ, transactional outbox |
| `hld/distributed` | 11 | Lamport/vector/hybrid clocks, CRDTs, gossip, **Raft (election + replication + safety checks)**, Paxos, 2PC + Saga, quorum KV (read repair, hinted handoff), fencing-token locks, failure detector + bully election, sharding strategies, replication lag + session guarantees |
| `hld/microservices` | 3 | API gateway filter chain, service registry, event sourcing + CQRS |
| `hld/cases` | 13 | URL shortener, news feed (hybrid fan-out), chat, web crawler (politeness proven), wallet ledger, leaderboard, metrics monitoring, ad-click aggregation (watermarks), proximity search, Dropbox chunking (fixed vs content-defined), cache cluster, mini-Redis, S3-lite (versioning, multipart, presigned URLs) |

Tests are deterministic: time and randomness are injected (`LongSupplier clock`, seeded `Random`), and concurrency demos assert invariants (money conserved, no duplicate IDs, exactly one winner for a seat).

## 4. How to study
1. Read `pdfs/00_Roadmap_and_Study_Plan.pdf` and pick a plan.
2. For each chapter: read, open the matching Java file, run it, change a constant, predict the result, then re-run.
3. Close the book and redraw the design from memory; explain it aloud.

## 5. Honest scope notes
- No library can contain literally *everything* in system design. This one covers the standard curriculum for LLD/HLD interviews and real-world architecture; each book ends with pointers to deeper reading.
- Book 10 contains **30 designs**; **13 have runnable Java code** (the rest are design-only, but reuse building blocks that are implemented, e.g. consistent hashing, LSM, Raft, rate limiters).
- Code is educational, not production-grade: single-JVM simulations of distributed protocols (Raft omits persistence, snapshots, membership changes; the LSM tree is in-memory with a WAL file; etc.). Each class documents what it omits.
- Capacity numbers and company-specific architectures in the books are order-of-magnitude teaching assumptions, not facts about any company.
- Verification status: all 121 demos were compiled with JDK 21 and pass (`./run.sh`). `pom.xml` is provided for convenience but was **not executed** (Maven was unavailable in the build environment); `run.sh` / `run.bat` only need `javac`.

## 6. Layout
```
README.md  pom.xml  run.sh  run.bat  .gitignore
pdfs/        12 PDF books
docs-src/    Markdown sources of the books
scripts/     md2pdf.py, build_pdfs.sh
src/main/java/com/sd/   AllDemos.java + all packages above
```
