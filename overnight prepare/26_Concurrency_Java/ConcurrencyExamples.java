import java.util.*;
import java.util.concurrent.*;
import java.util.concurrent.atomic.*;
import java.util.concurrent.locks.*;

/** Java concurrency toolkit: race vs fix, bounded buffer, thread pool, CompletableFuture, deadlock fix, rate limit.
 *  Run: java -ea ConcurrencyExamples.java */
public class ConcurrencyExamples {

    // 1. Race condition and its fixes
    static int unsafeCounter = 0; static final AtomicInteger atomicCounter = new AtomicInteger(); static int lockedCounter = 0; static final Lock lock = new ReentrantLock();
    static void raceDemo() throws Exception {
        int T = 8, N = 20_000; ExecutorService ex = Executors.newFixedThreadPool(T); CountDownLatch done = new CountDownLatch(T);
        for (int t = 0; t < T; t++) ex.submit(() -> { for (int i = 0; i < N; i++) { unsafeCounter++; atomicCounter.incrementAndGet(); lock.lock(); try { lockedCounter++; } finally { lock.unlock(); } } done.countDown(); });
        done.await(); ex.shutdown();
        assert atomicCounter.get() == T * N && lockedCounter == T * N;
        System.out.println("  unsafe counter (may or may not lose updates - JIT dependent): " + unsafeCounter + " vs expected " + T * N);
    }

    // 2. Bounded blocking queue with Lock + Conditions (build your own BlockingQueue)
    static class BoundedBuffer<T> {
        private final Object[] items; private int head, tail, count; private final Lock l = new ReentrantLock(); private final Condition notFull = l.newCondition(), notEmpty = l.newCondition();
        BoundedBuffer(int cap) { items = new Object[cap]; }
        void put(T x) throws InterruptedException { l.lock(); try { while (count == items.length) notFull.await(); items[tail] = x; tail = (tail + 1) % items.length; count++; notEmpty.signal(); } finally { l.unlock(); } }
        @SuppressWarnings("unchecked") T take() throws InterruptedException { l.lock(); try { while (count == 0) notEmpty.await(); T x = (T) items[head]; head = (head + 1) % items.length; count--; notFull.signal(); return x; } finally { l.unlock(); } }
    }
    static void producerConsumer() throws Exception {
        BoundedBuffer<Integer> buf = new BoundedBuffer<>(5); AtomicLong sum = new AtomicLong(); int P = 3, C = 3, PER = 1000;
        List<Thread> ts = new ArrayList<>();
        for (int p = 0; p < P; p++) { Thread t = new Thread(() -> { try { for (int i = 1; i <= PER; i++) buf.put(i); } catch (InterruptedException ignored) {} }); ts.add(t); t.start(); }
        for (int c = 0; c < C; c++) { Thread t = new Thread(() -> { try { for (int i = 0; i < PER; i++) sum.addAndGet(buf.take()); } catch (InterruptedException ignored) {} }); ts.add(t); t.start(); }
        for (Thread t : ts) t.join();
        assert sum.get() == (long) P * PER * (PER + 1) / 2;
    }

    // 3. Deadlock created, then fixed by lock ordering
    static class Account { final int id; int balance; Account(int id, int b) { this.id = id; balance = b; } }
    static void transfer(Account from, Account to, int amt) {            // fixed: always lock lower id first
        Account first = from.id < to.id ? from : to, second = first == from ? to : from;
        synchronized (first) { synchronized (second) { from.balance -= amt; to.balance += amt; } }
    }
    static void deadlockFree() throws Exception {
        Account a = new Account(1, 1000), b = new Account(2, 1000); ExecutorService ex = Executors.newFixedThreadPool(4); List<Future<?>> fs = new ArrayList<>();
        for (int i = 0; i < 1000; i++) { fs.add(ex.submit(() -> transfer(a, b, 1))); fs.add(ex.submit(() -> transfer(b, a, 1))); }
        for (Future<?> f : fs) f.get(5, TimeUnit.SECONDS); ex.shutdown();
        assert a.balance + b.balance == 2000;
    }

    // 4. CompletableFuture pipeline (parallel calls + combine + fallback)
    static void completableFutures() throws Exception {
        CompletableFuture<String> user = CompletableFuture.supplyAsync(() -> "asha");
        CompletableFuture<Integer> orders = CompletableFuture.supplyAsync(() -> 3);
        CompletableFuture<Integer> failing = CompletableFuture.<Integer>supplyAsync(() -> { throw new RuntimeException("down"); }).exceptionally(ex -> -1);
        String view = user.thenCombine(orders, (u, o) -> u + ":" + o).get();
        assert view.equals("asha:3") && failing.get() == -1;
        List<CompletableFuture<Integer>> all = List.of(1, 2, 3).stream().map(i -> CompletableFuture.supplyAsync(() -> i * i)).toList();
        CompletableFuture.allOf(all.toArray(new CompletableFuture[0])).join();
        assert all.stream().mapToInt(CompletableFuture::join).sum() == 14;
    }

    // 5. ReadWriteLock cache + ConcurrentHashMap atomic compute
    static class Cache<K, V> {
        private final Map<K, V> map = new HashMap<>(); private final ReadWriteLock rw = new ReentrantReadWriteLock();
        V get(K k) { rw.readLock().lock(); try { return map.get(k); } finally { rw.readLock().unlock(); } }
        void put(K k, V v) { rw.writeLock().lock(); try { map.put(k, v); } finally { rw.writeLock().unlock(); } }
    }
    static void wordCount() throws Exception {
        ConcurrentHashMap<String, Integer> m = new ConcurrentHashMap<>(); ExecutorService ex = Executors.newFixedThreadPool(4); List<Future<?>> fs = new ArrayList<>();
        for (int t = 0; t < 4; t++) fs.add(ex.submit(() -> { for (int i = 0; i < 1000; i++) m.merge("x", 1, Integer::sum); }));
        for (Future<?> f : fs) f.get(); ex.shutdown(); assert m.get("x") == 4000;
    }

    // 6. Semaphore (limit concurrent access), CyclicBarrier, ScheduledExecutor
    static void semaphoreLimit() throws Exception {
        Semaphore sem = new Semaphore(2); AtomicInteger cur = new AtomicInteger(), max = new AtomicInteger(); ExecutorService ex = Executors.newFixedThreadPool(8); List<Future<?>> fs = new ArrayList<>();
        for (int i = 0; i < 16; i++) fs.add(ex.submit(() -> { try { sem.acquire(); int c = cur.incrementAndGet(); max.accumulateAndGet(c, Math::max); Thread.sleep(10); cur.decrementAndGet(); sem.release(); } catch (InterruptedException ignored) {} }));
        for (Future<?> f : fs) f.get(); ex.shutdown(); assert max.get() <= 2;
    }

    // 7. Dining philosophers (resource ordering => no deadlock)
    static void philosophers() throws Exception {
        int N = 5; Object[] forks = new Object[N]; for (int i = 0; i < N; i++) forks[i] = new Object(); AtomicInteger meals = new AtomicInteger(); List<Thread> ts = new ArrayList<>();
        for (int p = 0; p < N; p++) { final int id = p; Thread t = new Thread(() -> {
            int l = id, r = (id + 1) % N, first = Math.min(l, r), second = Math.max(l, r);
            for (int k = 0; k < 200; k++) synchronized (forks[first]) { synchronized (forks[second]) { meals.incrementAndGet(); } } }); ts.add(t); t.start(); }
        for (Thread t : ts) t.join(); assert meals.get() == N * 200;
    }

    // 8. Thread pool from scratch
    static class MiniPool {
        private final BlockingQueue<Runnable> q = new LinkedBlockingQueue<>(); private final List<Thread> workers = new ArrayList<>(); private volatile boolean stop;
        MiniPool(int n) { for (int i = 0; i < n; i++) { Thread t = new Thread(() -> { while (!stop || !q.isEmpty()) { try { Runnable r = q.poll(50, TimeUnit.MILLISECONDS); if (r != null) r.run(); } catch (InterruptedException e) { return; } } }); workers.add(t); t.start(); } }
        void submit(Runnable r) { if (stop) throw new RejectedExecutionException(); q.add(r); }
        void shutdownAndWait() throws InterruptedException { stop = true; for (Thread t : workers) t.join(); }
    }
    static void miniPool() throws Exception { MiniPool p = new MiniPool(4); AtomicInteger c = new AtomicInteger(); for (int i = 0; i < 100; i++) p.submit(c::incrementAndGet); p.shutdownAndWait(); assert c.get() == 100; }

    public static void main(String[] args) throws Exception {
        raceDemo(); producerConsumer(); deadlockFree(); completableFutures(); wordCount(); semaphoreLimit(); philosophers(); miniPool();
        Cache<String, Integer> c = new Cache<>(); c.put("a", 1); assert c.get("a") == 1;
        System.out.println("ConcurrencyExamples OK");
    }
}
