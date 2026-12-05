% Distributed Systems: Advanced
% Failure models, time, consensus (Paxos, Raft), replication and quorums, CRDTs, gossip, distributed transactions, exactly-once, stream processing
% Book 07 of 12  |  Level: Advanced  |  Code: com.sd.hld.distributed, hld.messaging
# 1. The distributed-systems mindset
A distributed system is a set of independent computers that appears as one. The difficulty is not scale but **partial failure and uncertainty**: a request that times out may have succeeded, failed, or be still in flight. You cannot tell.

## 1.1 The eight fallacies (Deutsch)
The network is reliable; latency is zero; bandwidth is infinite; the network is secure; topology doesn't change; there is one administrator; transport cost is zero; the network is homogeneous. Each one, assumed true, produces production incidents.

## 1.2 Failure models
| Model | Behaviour | Handling |
|---|---|---|
| Crash-stop | Node halts forever | Replication, failover |
| Crash-recovery | Node restarts, may lose volatile state | Durable logs (WAL), idempotent recovery |
| Omission | Messages lost/dropped | Retries, acks |
| Timing / performance | Slow, delayed, GC pause | Timeouts, adaptive failure detectors |
| Network partition | Groups can't talk | Quorums, CP/AP choice |
| Byzantine | Arbitrary/malicious behaviour | BFT consensus (PBFT, blockchains), mostly out of scope inside one company |
Most systems assume **crash-recovery + omission + partitions**.

## 1.3 Impossibility results to know
- **FLP**: in an asynchronous system, no deterministic consensus protocol can guarantee termination if even one node can crash. Practical protocols (Paxos, Raft) stay **safe always** and are **live only when the network is reasonably synchronous** (randomised timeouts).
- **CAP**: during a partition choose consistency or availability (Book 05).
- **Two Generals**: no protocol over an unreliable channel guarantees both sides know the other agreed; hence idempotency and retries rather than certainty.

# 2. Time, clocks and ordering (`LogicalClocks.java`)
## 2.1 Why wall clocks lie
Clocks drift (tens of ppm) and NTP corrections can move them backwards; leap seconds; VM pauses. **Never use timestamps from different machines to decide order of events** unless you bound the uncertainty.
## 2.2 Lamport clocks
Counter incremented on each event; on receive, `max(local, remote) + 1`. Guarantee: `a happened-before b => L(a) < L(b)`. The converse is false. Gives a total order (break ties by node id) consistent with causality, but cannot detect concurrency.
## 2.3 Vector clocks
One counter per node. `V1 < V2` iff all components <= and one <. If neither dominates, events are **concurrent** (a conflict to resolve: Dynamo "siblings"). Size grows with number of writers (prune or use dotted version vectors).
## 2.4 Hybrid logical clocks (HLC)
`(physical, logical)` pair: close to real time yet preserves causality; used by CockroachDB, MongoDB. Receive rule: `l = max(l, msg.l, pt)` with logical counter adjustments.
## 2.5 TrueTime (Spanner)
GPS + atomic clocks expose **time as an interval [earliest, latest]**. A transaction waits out the uncertainty (commit wait, ~7 ms) before releasing locks, giving **external consistency** (linearizable transactions) globally.
## 2.6 Ordering guarantees in messaging
Per-partition FIFO (Kafka), causal order, total order broadcast (equivalent to consensus). Ask: what order do I really need, and per what key?

# 3. Replication and quorums (`QuorumKvStore`, `LeaderFollowerReplication`)
## 3.1 Quorum rule
N replicas, write quorum W, read quorum R. **W + R > N** guarantees read and write sets intersect, so a read sees the latest acknowledged write (given version comparison). Typical N=3, W=2, R=2. Tunable: W=1,R=N fast writes; W=N,R=1 fast reads.
Caveats: **sloppy quorums** + hinted handoff improve availability but break the intersection guarantee; concurrent writes need version vectors or LWW (clock skew can drop writes); a failed write that reached some replicas leaves partial state; quorum alone is **not** linearizable without read repair/consensus for certain interleavings.
## 3.2 Anti-entropy and repair
- **Read repair**: fix stale replicas found during reads.
- **Hinted handoff**: another node stores writes for a down replica and replays later.
- **Merkle trees** (`MerkleTree`): compare hash trees between replicas to find divergent key ranges with O(log n) exchanged hashes, then sync only those ranges.
## 3.3 Conflict resolution
| Strategy | Notes |
|---|---|
| Last-writer-wins (LWW) | Simple; loses concurrent writes; needs good clocks (HLC) |
| Version vectors + siblings | Keep all concurrent versions; application or user merges (shopping cart) |
| CRDTs | Data types with mathematically guaranteed merge (Section 6) |
| Operational transformation / CRDT sequences | Collaborative text editing (Google Docs, Figma) |
| Application-level rules | Business-specific merge (max, union, sum) |

# 4. Consensus
Consensus lets a group of nodes agree on a value (or an ordered log of values) despite failures. It underlies leader election, distributed locks, metadata stores (ZooKeeper, etcd, Consul), and replicated state machines (databases like Spanner, CockroachDB, TiKV).
Safety properties: **agreement**, **validity**, (and termination under partial synchrony). Majority quorum of size `floor(N/2)+1` tolerates `f` crashes with `N = 2f + 1` (3 nodes tolerate 1, 5 tolerate 2).

## 4.1 Paxos (single-decree) (`PaxosSingleDecree.java`)
Roles: proposer, acceptor, learner.
- **Phase 1a/1b (prepare/promise)**: proposer picks unique number `n`, asks acceptors to promise not to accept proposals below `n`; acceptors reply with the highest-numbered proposal they already accepted.
- **Phase 2a/2b (accept/accepted)**: proposer must propose the **value of the highest accepted proposal it heard about** (else its own). A value is **chosen** once a majority accepts it, and every later proposal will carry that same value: this is the heart of the safety proof (the demo shows proposer B being forced to re-propose A).
- **Liveness**: dueling proposers can livelock (demo shows P1's accept rejected): use a **distinguished proposer (leader)** = Multi-Paxos, with randomised backoff.
- **Multi-Paxos**: stable leader skips Phase 1 for subsequent log slots, making steady state one round trip. Variants: Fast Paxos, EPaxos (leaderless), Flexible Paxos (different quorums for phases).

## 4.2 Raft (`RaftConsensus.java`)
Designed for understandability; equivalent to Multi-Paxos in power.
1. **Roles**: Follower, Candidate, Leader. **Terms** are logical epochs; each term has at most one leader.
2. **Leader election**: a follower that hears no heartbeat within a **randomised election timeout** becomes a candidate, increments term, votes for itself, sends `RequestVote`. Voters grant one vote per term and **only to candidates whose log is at least as up-to-date** (compare last term then last index). A majority wins. Randomised timeouts make split votes rare.
3. **Log replication**: the leader appends client commands, sends `AppendEntries(prevLogIndex, prevLogTerm, entries, leaderCommit)`. Followers reject if the previous entry doesn't match (**log matching property**), the leader decrements `nextIndex` and retries until logs agree, then overwrites conflicting suffixes.
4. **Commit**: an entry is committed when stored on a majority **and** belongs to the leader's current term (older-term entries commit indirectly: avoids the Figure-8 anomaly). Followers apply committed entries in order to their state machine.
5. **Safety**: Election Safety (one leader per term: asserted every tick in the demo), Leader Append-Only, Log Matching, Leader Completeness (a committed entry is in every future leader's log), State Machine Safety.
6. **Practicalities not in the demo**: persistent state (`currentTerm`, `votedFor`, log) fsynced before replying; **snapshots/log compaction**; **membership change** (joint consensus or single-server changes); **pre-vote** (prevents a partitioned node from disrupting the cluster with higher terms); **leader leases / read index** for linearizable reads without a log round trip; client request de-duplication (session ids).
What the demo proves: a leader is elected, entries replicate and commit on all nodes, a crashed leader is replaced in a higher term, the old leader rejoins as a follower and catches up, and with only 2 of 5 nodes alive **no leader can be elected** (unavailable but consistent: CP).

## 4.3 Consensus in practice
| System | Protocol | Used for |
|---|---|---|
| ZooKeeper | ZAB (Paxos-like) | Coordination, leader election, config |
| etcd | Raft | Kubernetes state, config |
| Consul | Raft | Discovery, KV |
| Spanner | Paxos per shard + TrueTime + 2PC across shards | Global SQL |
| CockroachDB / TiKV | Raft per range | Distributed SQL/KV |
| Kafka | KRaft (Raft) for metadata; ISR replication for data | Metadata, partition leaders |
Keep consensus groups **small (3 to 7)** and use them for **metadata and coordination**, not for bulk data; shard data across many groups.

## 4.4 Leader election and failure detection (`FailureDetectionAndElection.java`)
Heartbeats with timeouts; **adaptive/phi-accrual detectors** compute suspicion from observed inter-arrival distribution instead of a fixed timeout. Election algorithms: Bully (highest id wins; simple, assumes known membership), Raft/Paxos-based (safe under partitions), lease-based (leader holds a time-bound lease; needs bounded clock drift). **Split brain** (two leaders) is prevented by quorum and by **fencing tokens** (`FencingLock`).

## 4.5 Byzantine fault tolerance (brief)
Tolerates arbitrary behaviour with `N = 3f + 1`. PBFT, Tendermint, HotStuff (blockchains). Costly (O(n^2) messages); used where participants don't trust each other.

# 5. Gossip and membership (`GossipSimulation.java`)
Each node periodically picks a random peer and exchanges state (push, pull, or push-pull). Information spreads **exponentially**: reaches all N nodes in O(log N) rounds with high probability, no coordinator, tolerant of failures (the demo converges 1024 nodes in a handful of rounds even with 30 dead nodes). Uses: membership and failure detection (SWIM, Serf, Cassandra, Consul), aggregate computation, rumour spreading of config, anti-entropy. Trade-offs: eventual, probabilistic, bandwidth overhead; tune fan-out and interval; use suspicion states to avoid false positives.

# 6. CRDTs (`Crdts.java`)
**Conflict-free Replicated Data Types** converge without coordination if merge is **commutative, associative, idempotent** (a join-semilattice).
| CRDT | Idea | Caveat |
|---|---|---|
| G-Counter | Per-node counters; merge = element-wise max; value = sum | Increment only |
| PN-Counter | Two G-Counters (increments, decrements) | Can go negative |
| LWW-Register | Highest timestamp wins | Clock skew can lose updates |
| OR-Set | Unique tag per add; remove deletes observed tags; **add wins** over concurrent remove | Tombstone growth, needs GC |
| LWW-Element-Set, 2P-Set | Simpler sets | Limitations on re-add |
| Sequence CRDTs (RGA, Logoot, Yjs) | Collaborative text | Metadata overhead |
State-based CRDTs ship full state (merge); operation-based CRDTs ship ops (need reliable causal delivery). Used in Redis Enterprise, Riak, Figma/Notion-style collaboration, offline-first apps. Limitation: can't enforce invariants that need coordination (e.g., "balance never negative", "unique username"); for those use consensus/escrow.

# 7. Distributed transactions (`DistributedTransactions.java`)
## 7.1 Two-phase commit (2PC)
Coordinator: Phase 1 **prepare** (each participant durably logs it can commit and locks resources, votes yes/no); Phase 2 **commit/abort** broadcast. Atomic across participants. **Blocking problem**: if the coordinator crashes after participants voted yes, they hold locks in doubt until it recovers (the demo shows all participants stuck in PREPARED). Mitigations: replicate the coordinator with consensus (Spanner), timeouts with termination protocol, 3PC (non-blocking in theory, rarely used). 2PC also reduces availability (all must be up) and adds latency.
## 7.2 Sagas
A saga is a sequence of **local transactions** T1..Tn each with a **compensating transaction** Ci. On failure at Tk, run C(k-1)..C1 in reverse. Two styles:
- **Orchestration**: a coordinator (workflow engine) calls steps and compensations; clear flow, central point of control.
- **Choreography**: services react to each other's events; decoupled but hard to follow/debug.
Properties: ACD without isolation (**ACD, not ACID**): intermediate states are visible. Handle with **semantic locks** (status = PENDING), commutative updates, re-reads, and pessimistic ordering (do the hardest-to-compensate step last). Compensations must be **idempotent and retryable**; some actions can't be undone (email sent) so use pivot/retriable steps carefully.
## 7.3 Other approaches
- **TCC** (Try-Confirm-Cancel): reserve resources in Try, then Confirm or Cancel (payments, inventory).
- **Transactional outbox + idempotent consumers** (`OutboxPattern`): reliable event publication.
- **Percolator / Calvin / Spanner**: distributed ACID with timestamps/deterministic ordering.
- **Single-writer principle / aggregate boundaries (DDD)**: design so transactions stay within one partition.

# 8. Exactly-once and idempotency
Reality: networks deliver **at-least-once** if you retry; **at-most-once** if you don't. "Exactly-once processing" = at-least-once delivery + **idempotent effects**.
Techniques:
- **Idempotency keys** (`IdempotencyKeys`): store (key to response); replay result; handle concurrent duplicates by waiting for the first.
- **Natural idempotence**: `SET x=5`, upserts, `PUT`; avoid `x = x + 1` unless deduplicated.
- **Deduplication tables / inbox**: unique constraint on message id; process inside the same DB transaction as the effect.
- **Kafka**: idempotent producer (sequence numbers), transactions (atomic read-process-write across topics), `isolation.level=read_committed`.
- **Fencing tokens** to reject stale actors (`FencingLock`).
- **Versioned writes** / compare-and-set (optimistic concurrency).

# 9. Stream processing
- **Event time vs processing time**: results must reflect when events *happened*. Events arrive out of order and late.
- **Windows**: tumbling (fixed, non-overlapping), sliding (overlap), session (gap-based).
- **Watermarks**: heuristic "no events older than T expected"; window closes when watermark passes its end; **allowed lateness** and **side outputs** for stragglers (`AdClickAggregator`).
- **State**: keyed state in RocksDB, checkpointed (Chandy-Lamport style barriers in Flink) for **exactly-once state** after failures.
- **Backpressure**, **partitioned parallelism**, **joins** (stream-stream windows, stream-table enrichment), **exactly-once sinks** (two-phase commit sinks or idempotent upserts).
- Architectures: **Lambda** (batch layer for correctness + speed layer for freshness, two code paths) vs **Kappa** (single streaming path, reprocess by replaying the log).

# 10. Real-system anatomy summaries
| System | Key ideas |
|---|---|
| **Dynamo / Cassandra / Riak** | Consistent hashing with vnodes, preference lists, N/R/W quorums, hinted handoff, read repair, gossip membership, vector clocks or LWW, Merkle anti-entropy; PA/EL |
| **Bigtable / HBase** | Sorted tablets (ranges), LSM (memtable + SSTables + WAL), master assigns tablets, Chubby/ZooKeeper for locks; GFS/HDFS storage |
| **Spanner** | Paxos groups per shard, TrueTime, 2PC across groups, external consistency, SQL |
| **Kafka** | Partitioned replicated commit log, ISR, leader per partition, consumer groups, offset commits, log compaction, zero-copy sequential I/O |
| **GFS / HDFS** | Single master metadata + 64/128 MB chunks x3 replicas, large sequential I/O, relaxed consistency |
| **MapReduce / Spark** | Move computation to data; deterministic re-execution of failed tasks (lineage) |
| **ZooKeeper / etcd** | Small consistent store via consensus; watches; ephemeral nodes/leases |

# 11. Testing and verifying distributed systems
- **Jepsen**: injects partitions/crashes while recording operations, then checks histories for linearizability violations.
- **Chaos engineering** (Chaos Monkey, Litmus): kill instances, add latency, drop packets in production-like environments with guardrails.
- **Deterministic simulation** (FoundationDB, TigerBeetle): run the whole cluster in one thread with a seeded RNG and virtual time, so any failure is reproducible. The `RaftConsensus` demo uses exactly this style: a seeded tick-based cluster plus invariant checks (one leader per term) every tick.
- **Model checking** (TLA+, P): specify protocols and exhaustively explore interleavings; used by AWS, MongoDB.
- **Property-based testing**: generate random operation sequences, compare against a simple model (as in the `QuadTree`/`ProximityService` brute-force comparisons).
- **Observability**: tracing with correlation ids, per-request logs, lag metrics.

# 12. Design heuristics
1. Prefer **idempotent, commutative** operations; they make retries and reordering harmless.
2. Make **state machines deterministic** and replicate their input log (replicated state machine).
3. Minimise cross-partition transactions: shape aggregates around access patterns.
4. Put **timeouts on everything** and decide what to do on timeout (retry, fail, degrade).
5. Separate **control plane** (consensus, small, strongly consistent) from **data plane** (scale-out, eventually consistent).
6. Assume **gray failures**: nodes that are slow or partially broken are worse than dead ones; use health checks that exercise real work.
7. Make everything **observable** before you make it clever.

# 13. Exercises
1. Extend `RaftConsensus` with a network partition test: isolate the leader with one follower, show the majority side elects a new leader, heal, and verify the stale leader steps down and truncates uncommitted entries.
2. Add vector-clock siblings to `QuorumKvStore` instead of version numbers; implement a shopping-cart merge.
3. Prove why `W + R > N` guarantees intersection; construct a counter-example with sloppy quorums.
4. Implement 2PC with a durable decision log and a recovery procedure for in-doubt participants.
5. Design an idempotent payment API end to end: keys, storage, concurrent duplicates, crash between charge and response.
6. Write a TLA+-style invariant list for a distributed lock service.

# 14. Where to go next
Book 08 applies these ideas to service architectures (microservices, CQRS, event sourcing); Book 09 covers operating them. Outside reading: *Designing Data-Intensive Applications* chapters 5, 7, 8, 9, 11; the Raft paper and thesis (Ongaro); "Paxos Made Simple" (Lamport); "Time, Clocks, and the Ordering of Events" (Lamport); Jepsen analyses; the Spanner and Dynamo papers.
