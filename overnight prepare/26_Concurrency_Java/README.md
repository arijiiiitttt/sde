# Java Concurrency - Runnable Labs

`ConcurrencyExamples.java` (run `java -ea ConcurrencyExamples.java`) covers:
1. Race condition vs `AtomicInteger` vs `ReentrantLock`.
2. Your own bounded blocking queue with `Lock` + two `Condition`s (producer/consumer test).
3. Deadlock-free money transfer using lock ordering.
4. `CompletableFuture` composition (`thenCombine`, `exceptionally`, `allOf`).
5. `ReadWriteLock` cache and `ConcurrentHashMap.merge`.
6. `Semaphore` limiting concurrent access.
7. Dining philosophers with resource ordering.
8. A mini thread pool from scratch.

## Cheat sheet
| Need | Use |
|---|---|
| Run tasks asynchronously | `ExecutorService` (`newFixedThreadPool`), `CompletableFuture` |
| Atomic counter / flag | `AtomicInteger`, `AtomicBoolean`, `LongAdder` (high contention) |
| Thread-safe map | `ConcurrentHashMap` (use `merge/compute`, not check-then-put) |
| Hand off work | `BlockingQueue` (`ArrayBlockingQueue`, `LinkedBlockingQueue`) |
| Wait for N tasks | `CountDownLatch`; reusable barrier: `CyclicBarrier`; phases: `Phaser` |
| Limit concurrency | `Semaphore` |
| Many readers, few writers | `ReadWriteLock` / `StampedLock` |
| Visibility only | `volatile` |
| Per-thread state | `ThreadLocal` (clean up with `remove()`) |
| Cheap blocking threads (Java 21) | `Executors.newVirtualThreadPerTaskExecutor()` |
Always shut down executors; never swallow `InterruptedException` (restore with `Thread.currentThread().interrupt()`).
