# Concurrency & Multithreading (language-agnostic + Java/Python/JS flavour)

## 1. Concepts
- **Concurrency** = dealing with many things at once (interleaving). **Parallelism** = doing many things simultaneously (multi-core). **Asynchrony** = non-blocking start now, result later.
- CPU-bound -> parallelism (processes/threads in non-GIL langs). I/O-bound -> async or many threads.
- **Thread safety**: code correct when called from multiple threads without extra synchronization.
- **Visibility** (changes seen by other threads - CPU caches/reordering), **atomicity** (indivisible ops), **ordering** (happens-before; memory model).
- Amdahl's law: speedup limited by serial fraction: `1 / (s + (1-s)/N)`.

## 2. Problems
Race condition, deadlock, livelock, starvation, priority inversion, false sharing, lost update, check-then-act, double-checked locking bugs.

## 3. Primitives
Mutex/lock, read-write lock, semaphore, condition variable, monitor, barrier, latch, atomic/CAS (compare-and-swap, lock-free), spinlock, thread-local storage.

## 4. Patterns
- **Thread pool / executor** (reuse threads; bounded queue + rejection policy; size ~ cores for CPU-bound, larger for I/O-bound: `N * (1 + wait/compute)`).
- **Producer-consumer** with blocking queue. **Fork-join** (divide & conquer). **Pipeline**. **Future/Promise**. **Actor model** (message passing, no shared state). **Immutable objects**. **Thread confinement**. **Copy-on-write**. **Lock striping** (ConcurrentHashMap). **Async/await + event loop**. **Reactive streams** with backpressure.

## 5. Java examples
```java
// 1. Thread pool + futures
ExecutorService pool = Executors.newFixedThreadPool(4);
Future<Integer> f = pool.submit(() -> compute());
int r = f.get(); pool.shutdown();

// 2. CompletableFuture pipeline
CompletableFuture.supplyAsync(() -> fetchUser(id))
    .thenApply(User::getEmail)
    .thenCombine(CompletableFuture.supplyAsync(() -> fetchOrders(id)), (e, o) -> new View(e, o))
    .exceptionally(ex -> View.empty());

// 3. Producer-consumer
BlockingQueue<Task> q = new ArrayBlockingQueue<>(100);
// producer: q.put(t);   consumer: Task t = q.take();

// 4. Thread-safe counter
AtomicInteger c = new AtomicInteger(); c.incrementAndGet();

// 5. wait/notify bounded buffer (guard with while, not if)
synchronized (lock) { while (queue.size() == cap) lock.wait(); queue.add(x); lock.notifyAll(); }
```
- **Java Memory Model**: `volatile` write happens-before subsequent read; `synchronized` unlock happens-before next lock; `final` fields safe publication.
- **Deadlock avoidance**: global lock order, `tryLock(timeout)`, minimize lock scope, avoid calling unknown code while holding locks.
- **Virtual threads (Java 21)**: cheap threads for blocking I/O style code.

## 6. Python examples
```python
from concurrent.futures import ThreadPoolExecutor, ProcessPoolExecutor
with ThreadPoolExecutor(8) as ex: results = list(ex.map(fetch, urls))     # I/O bound
with ProcessPoolExecutor() as ex: results = list(ex.map(cpu_task, data))  # CPU bound

import asyncio
async def fetch(u): await asyncio.sleep(1); return u
async def main(): print(await asyncio.gather(*(fetch(u) for u in range(5))))
asyncio.run(main())

import threading
lock = threading.Lock()
with lock: counter += 1
```

## 7. JavaScript/Node
Single thread + event loop; `Promise.all` for concurrency; `worker_threads` for CPU; `cluster` for multi-process; avoid blocking the loop (sync fs, heavy JSON, crypto loops).

## 8. Distributed concurrency (preview)
Distributed locks (Redis `SET key val NX PX`, Redlock debates, ZooKeeper/etcd), optimistic concurrency with version numbers, idempotent consumers, exactly-once myths, leader election.

# Interview Q&A
**Q1. Concurrency vs parallelism?** Interleaving on one core vs simultaneous on many.
**Q2. What is a race condition? How to fix?** Unsynchronized shared mutable state; use locks/atomics/immutability/confinement.
**Q3. `synchronized` vs `volatile` vs atomic?** Mutual exclusion + visibility; visibility only; lock-free atomic compound ops on single variable.
**Q4. What is deadlock; how detect/prevent?** See OS. Thread dumps (`jstack`) reveal lock cycles.
**Q5. Why use thread pools?** Avoid creation cost, bound resources, queue work, manage lifecycle.
**Q6. How do you choose pool size?** CPU-bound ~ cores (+1); I/O-bound ~ cores x (1 + wait/compute); measure.
**Q7. What is CAS? ABA problem?** Atomic compare-and-set of memory; ABA = value changed A->B->A unnoticed; fix with versioned/stamped references.
**Q8. wait/notify vs Lock/Condition?** Intrinsic monitor with one wait set vs multiple conditions per lock.
**Q9. Why `while` not `if` around `wait()`?** Spurious wakeups and changed conditions.
**Q10. ConcurrentHashMap vs synchronizedMap?** Fine-grained vs single global lock; compound ops via `compute/merge`.
**Q11. What is a ThreadLocal and its risks?** Per-thread storage; leaks with pools if not removed.
**Q12. Async vs multithreading?** Async multiplexes many I/O waits on few threads; threads parallelize and block.
**Q13. Explain happens-before.** Guarantee that one action's effects are visible to another.
**Q14. Design a thread-safe bounded blocking queue.** Lock + two conditions (notFull, notEmpty) + circular buffer.
**Q15. How do you debug concurrency bugs?** Reproduce with stress tests, thread dumps, logging with thread ids, race detectors (ThreadSanitizer), deterministic tests, reduce shared state.

# Exercises
1. Write a bank-transfer simulation with 100 threads; show a deadlock; fix with lock ordering.
2. Implement a bounded blocking queue (lock + conditions) in Java/Python; test with 5 producers + 5 consumers.
3. Implement a thread pool from scratch (worker threads + task queue + shutdown).
4. Build a rate limiter safe under concurrency (token bucket with lock/atomic).
5. Implement read-write lock semantics; test reader starvation vs writer starvation.
6. Web scraper: sequential vs thread pool vs asyncio - measure speedup.
7. Dining philosophers with 5 threads without deadlock.
8. Parallel merge sort using fork-join / ProcessPool.
