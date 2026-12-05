package com.sd.lld.concurrency;

import com.sd.common.T;
import java.util.*;
import java.util.concurrent.*;
import java.util.concurrent.atomic.*;

/** Java 21 virtual threads: cheap threads for blocking I/O. 10,000 concurrent sleeping tasks finish quickly. */
public class VirtualThreadsDemo {
    public static void main(String[] args) throws Exception {
        AtomicInteger done = new AtomicInteger();
        try (ExecutorService ex = Executors.newVirtualThreadPerTaskExecutor()) {
            for (int i = 0; i < 10_000; i++) ex.submit(() -> { T.sleep(50); done.incrementAndGet(); });
        }                                                           // close() waits for all tasks
        T.eq(10_000, done.get(), "10k virtual threads completed");
        // Structured rule of thumb: virtual threads for blocking I/O; platform pools for CPU-bound work (cores threads).
    }
}
