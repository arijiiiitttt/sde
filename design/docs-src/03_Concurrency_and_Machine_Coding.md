% Concurrency & Machine Coding
% Java concurrency from the memory model to virtual threads, plus a time-boxed method for machine-coding rounds
% Book 03 of 12  |  Level: Intermediate  |  Code: com.sd.lld.concurrency
# 1. Why concurrency matters in design
Almost every real LLD problem hides a concurrency question: *two users book the same seat*, *two threads update one balance*, *a cache is read by 1000 threads*. Concurrency bugs are **non-deterministic**, so you must reason about them rather than hope tests catch them.

Three hazards:
- **Race condition / data race**: outcome depends on timing (lost update on `count++`).
- **Visibility**: one thread's write is not seen by another (no happens-before edge).
- **Ordering**: compiler/CPU reorder operations; safe publication of objects needs synchronisation.

Three liveness problems: **deadlock** (circular wait), **livelock** (busy retrying without progress), **starvation** (a thread never gets the resource).

# 2. The Java Memory Model (JMM) in one page
- Each thread may cache variables; without synchronisation another thread can see stale values or reorderings.
- **happens-before** edges guarantee visibility and ordering:
  - unlock of a monitor happens-before every later lock of the same monitor,
  - a write to a `volatile` field happens-before every later read of it,
  - `Thread.start()` happens-before everything in the started thread; everything in a thread happens-before `join()` returns,
  - actions before putting into a concurrent collection happen-before actions after retrieving that element,
  - `final` fields are safely published after the constructor finishes (if `this` did not escape).
- **Atomicity**: `volatile` gives visibility, **not** atomicity for compound actions (`count++` is read-modify-write). Use `AtomicInteger`, locks, or `LongAdder`.
- **Safe publication** options: static initialiser, `volatile` field, `final` field, lock-protected field, concurrent collection.

Demo: `AtomicsAndMemoryModel` (volatile stop flag, CAS loops, lock-free stack, `LongAdder`, ABA fix).

# 3. Threads and their life cycle
`NEW -> RUNNABLE -> (BLOCKED | WAITING | TIMED_WAITING) -> TERMINATED`. Create work as `Runnable`/`Callable` and submit to an `ExecutorService`; avoid managing raw threads. Handle `InterruptedException` correctly: either propagate or restore the flag with `Thread.currentThread().interrupt()`; never swallow it silently. Interruption is Java's cooperative cancellation mechanism.

Daemon threads do not keep the JVM alive. Always name pool threads for debugging (`ThreadFactory`).

# 4. Building blocks
## 4.1 `synchronized`
Intrinsic monitor lock: mutual exclusion + visibility. Keep critical sections small; never call alien code (callbacks) while holding a lock; lock on private objects, not on `this` or public fields. `wait/notify` always inside a `while` loop (spurious wakeups).

## 4.2 `ReentrantLock` and `Condition`
Features beyond `synchronized`: `tryLock(timeout)` (deadlock avoidance), `lockInterruptibly`, fairness option, multiple `Condition` queues. Always unlock in `finally`. Demo: `BoundedBlockingQueue` uses one lock with `notFull`/`notEmpty` conditions (what `ArrayBlockingQueue` does).

## 4.3 `ReadWriteLock` and `StampedLock`
Many readers or one writer. Beneficial when reads dominate and the critical section is non-trivial. `StampedLock.tryOptimisticRead()` lets readers proceed without locking and validate afterwards (`ReadWriteCache.Point`). Not reentrant.

## 4.4 Atomics, CAS, and lock-free structures
`compareAndSet` is a hardware compare-and-swap. Loop until success (`LockFreeStack`). Pitfalls: **ABA** (value changes A to B to A; fix with `AtomicStampedReference`), livelock under heavy contention (`LongAdder` stripes counters across cells and sums on read).

## 4.5 Concurrent collections
| Class | Use | Notes |
|---|---|---|
| `ConcurrentHashMap` | Shared map | Lock-free reads, fine-grained writes; atomic `compute`, `merge`, `putIfAbsent`; never lock externally |
| `CopyOnWriteArrayList` | Read-mostly listener lists | Copy on every write (O(n)); iteration is snapshot |
| `ConcurrentLinkedQueue` | Unbounded non-blocking FIFO | CAS based |
| `BlockingQueue` (`ArrayBlockingQueue`, `LinkedBlockingQueue`, `SynchronousQueue`, `PriorityBlockingQueue`, `DelayQueue`) | Producer-consumer, bounded backpressure | `put/take` block; `offer/poll(timeout)` |
| `ConcurrentSkipListMap` | Sorted concurrent map | O(log n), lock-free |

## 4.6 Synchronizers
`CountDownLatch` (wait for N events, one-shot), `CyclicBarrier` (N threads meet, reusable), `Semaphore` (N permits), `Phaser` (dynamic phases), `Exchanger`. Demo: `SynchronizersDemo`.

## 4.7 Executors and thread pools
`ThreadPoolExecutor(core, max, keepAlive, queue, factory, rejectionPolicy)`.
- **Sizing**: CPU-bound: about `cores` threads. I/O-bound: `cores * (1 + wait/compute)`.
- Use **bounded queues** and a rejection policy to apply back-pressure; unbounded queues hide overload until OOM.
- `Executors.newCachedThreadPool()` can create unbounded threads; `newFixedThreadPool` uses an unbounded queue. Prefer explicit construction in production.
- Always `shutdown()` then `awaitTermination()`.
Demo: `CustomThreadPool` shows workers + blocking queue + graceful drain + reject-when-full.

## 4.8 `CompletableFuture` (async composition)
Pipelines with `thenApply`, `thenCompose`, `thenCombine`, `allOf`, `anyOf`, `exceptionally`, `completeOnTimeout`, `orTimeout`. Always pass your own executor for blocking work (the common pool is small). Demo: `CompletableFuturePipeline` (fan-out/fan-in, fallbacks, timeout, hedged request).

## 4.9 Virtual threads (Java 21)
Cheap user-mode threads scheduled on a few carrier threads; blocking I/O parks the virtual thread instead of an OS thread. Use `Executors.newVirtualThreadPerTaskExecutor()` for I/O-bound request-per-thread code; do not pool them; avoid long `synchronized` blocks with blocking calls inside (pinning in older JDKs). Not useful for CPU-bound work. Demo: `VirtualThreadsDemo` (10,000 sleeping tasks).

## 4.10 `ThreadLocal` and scoped values
`ThreadLocal` stores per-thread context (request id, transaction); remember to `remove()` in pooled threads to avoid leaks and cross-request contamination.

# 5. Thread-safety design strategies (in order of preference)
1. **Don't share**: thread confinement, stack confinement, `ThreadLocal`, message passing.
2. **Don't mutate**: immutable objects, persistent data, records.
3. **Use proven concurrent classes** (`ConcurrentHashMap`, `BlockingQueue`).
4. **Lock correctly**: one lock per invariant, consistent lock order, minimal scope.
5. **Lock-free/atomic** only when measured need.

Further techniques: **lock striping** (one lock per bucket), **copy-on-write**, **read-write separation**, **actor model** (single-threaded mailbox per entity: `PubSubSystem` gives each subscriber its own single-thread executor for ordering), **optimistic concurrency** (version numbers: `EventSourcingCqrs.append(expectedVersion)`).

# 6. Classic concurrency problems and solutions
| Problem | Solution | Demo |
|---|---|---|
| Producer-consumer | Bounded blocking queue; backpressure | `BoundedBlockingQueue` |
| Readers-writers | RW lock / StampedLock / copy-on-write | `ReadWriteCache` |
| Dining philosophers (deadlock) | Global resource ordering; tryLock with backoff; limit diners | `DiningPhilosophers` |
| Bank transfer deadlock | Lock accounts in id order; or tryLock + retry | `DeadlockAvoidance`, `WalletLedger` |
| Rate limiting concurrent callers | Token bucket with atomic state | `RateLimiters` |
| Double booking | Atomic all-or-nothing hold + TTL; DB unique constraint | `BookMyShow` |
| Thundering herd on cache miss | Single-flight | `CachePatterns.SingleFlight` |
| Duplicate request processing | Idempotency keys | `IdempotencyKeys` |
| Delayed/periodic tasks | `DelayQueue` + dispatcher | `DelayedScheduler` |
| Parallel dependent tasks | DAG + `CompletableFuture` | `DagScheduler` |

## 6.1 Deadlock: the four Coffman conditions
Mutual exclusion, hold-and-wait, no pre-emption, circular wait. Break any one: **lock ordering** (breaks circular wait), `tryLock` with timeout (breaks hold-and-wait), acquire all locks atomically, use a single lock. Detect with `jstack` / `ThreadMXBean.findDeadlockedThreads()`.

## 6.2 Check-then-act and compound actions
`if (!map.containsKey(k)) map.put(k, v)` is a race even on a `ConcurrentHashMap`. Use `putIfAbsent`, `computeIfAbsent`, `merge`. The same applies to "check balance then debit": one atomic section or one lock.

## 6.3 Memory consistency pitfalls
- Double-checked locking without `volatile` is broken.
- `this` escaping from a constructor (registering listeners, starting threads) breaks safe publication.
- Non-atomic `long`/`double` writes on 32-bit JVMs (mark `volatile`).
- Mutating a collection while iterating (fail-fast) even single-threaded.

# 7. Testing and debugging concurrent code
- Hammer tests: many threads, many iterations, assert **invariants** (sum conserved, no duplicates), as in `SnowflakeId`, `WalletLedger`, `BookMyShow`.
- Use latches to force interleavings (`CountDownLatch` start gate).
- Inject clocks and schedulers to make timing deterministic.
- Tools: `jstack`, JFR (Java Flight Recorder), ThreadSanitizer-like tools (jcstress for memory-model tests), IntelliJ debugger thread view.
- Metrics: thread pool queue depth, active threads, rejected tasks, lock contention.

# 8. Performance notes
Amdahl's law: speed-up limited by the serial fraction (`1 / (s + (1-s)/N)`). Contention, false sharing (adjacent hot fields on one cache line; `@Contended`), and context switching cost more than the lock itself. Measure with JMH; avoid micro-optimisation without data.

# 9. Machine-coding rounds: a method that works
A *machine-coding round* asks you to produce **working, runnable, well-structured code** in 60 to 120 minutes for a mini-system (parking lot, splitwise, cab booking...).

## 9.1 Time plan (90 minutes)
| Minutes | Activity |
|---|---|
| 0-10 | Clarify requirements; list **must-have**, **nice-to-have**, **out of scope**; confirm input/output format |
| 10-20 | Entities, relationships, main interfaces; decide where patterns help; write class skeleton |
| 20-60 | Implement core use cases end-to-end (happy path first), keep it compiling and runnable |
| 60-75 | Edge cases, validation, error handling, concurrency if required |
| 75-85 | Driver/`main` or tests with sample scenarios; demo output |
| 85-90 | Explain extensibility and trade-offs |

## 9.2 What evaluators score
1. **Working code** for all stated scenarios (non-negotiable).
2. **Separation of concerns** (models, services, strategies, repositories).
3. **Extensibility** (new vehicle type, new split type, new pricing rule without editing existing classes).
4. **Readability** (names, small methods, consistent style).
5. **Correct handling of edge cases** and concurrency when relevant.
6. **Testability** (injected dependencies; a demo driver).

## 9.3 Skeleton to type in the first 10 minutes
```java
// model
record Ticket(String id, ...) {}
// extension points (interfaces)
interface PricingStrategy { long price(...); }
interface AllocationStrategy { Optional<Spot> pick(...); }
// services
class ParkingService { ParkingService(Repo repo, PricingStrategy p, Clock c) {...} }
// driver
public class Main { public static void main(String[] a) { /* scenario 1..n with printed output */ } }
```
## 9.4 Habits that save you
- Use **in-memory repositories** behind interfaces.
- Use **enums** for fixed sets, **records** for values, **interfaces** for what varies.
- Throw **specific exceptions** and catch them in the driver to print friendly messages.
- Don't build a UI, database, REST layer, or logging framework unless asked.
- Keep money in `long`; time injected; IDs generated by a small counter service.
- Write the **driver first** for tricky flows: it clarifies the API you wish you had.
- If you run out of time, a smaller **complete** solution beats a larger broken one.

## 9.5 Concurrency questions to expect and answer pattern
"What if two users do this at once?" Answer in layers: (1) identify the shared state and invariant; (2) pick the smallest lock scope or an atomic structure; (3) mention a DB unique constraint/optimistic version for distributed deployments; (4) show a test with N threads (as in `BookMyShow.main`).

# 10. Exercises
1. Implement a **bounded rate limiter** per user with `ConcurrentHashMap<String, TokenBucket>` and eviction of idle entries.
2. Build a **read-through cache** with TTL and single-flight loading; prove with a stampede test.
3. Write a **parallel merge sort** with `ForkJoinPool`; find the cut-off where sequential wins.
4. Implement `ReentrantLock` from `AtomicReference` + `LockSupport.park`.
5. Recreate a **deadlock** with two locks, capture it with `jstack`, fix it by lock ordering.
6. Implement a **thread-safe LRU** using `LinkedHashMap` and `ReentrantLock`; compare with `synchronized`.

# 11. Where to go next
Book 04 applies this chapter (parking lot, ticket booking, wallet). Outside reading: *Java Concurrency in Practice* (Goetz), *The Art of Multiprocessor Programming* (Herlihy and Shavit), JEP 444 (virtual threads), the JMM chapter (JLS 17).
