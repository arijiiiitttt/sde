# Operating Systems - Concepts

## 1. What an OS does
Resource manager (CPU, memory, I/O), abstraction layer, protection. Kernel vs user space; system calls (`read`, `fork`, `mmap`) are the controlled entry into the kernel. Monolithic kernel (Linux) vs microkernel (Minix, QNX) vs hybrid (Windows, macOS).

## 2. Process vs Thread
- **Process**: program in execution, own address space (code, data, heap, stack), PCB holds PID, state, registers, open files, page table.
- **Thread**: lightweight unit of execution inside a process; shares code/data/heap/files, has own stack + registers + PC.
- Thread creation and context switch are cheaper; but shared memory needs synchronization.
- Process states: new -> ready -> running -> waiting (blocked) -> terminated. Zombie = finished but parent has not `wait()`ed; orphan = parent died (adopted by init).
- **Context switch**: save state of current process into PCB, load next. Pure overhead; TLB/cache effects.
- **IPC**: pipes, named pipes (FIFO), message queues, shared memory (fastest), sockets, signals.
- `fork()` clones process (copy-on-write); `exec()` replaces image.

## 3. CPU Scheduling
- Goals: throughput, turnaround, waiting, response time, fairness.
- **FCFS** (convoy effect), **SJF** (optimal avg waiting, starvation, needs burst estimate), **SRTF** (preemptive SJF), **Round Robin** (time quantum; too small -> overhead, too big -> FCFS), **Priority** (starvation -> aging), **Multilevel Feedback Queue** (what modern OSes approximate; Linux uses CFS - Completely Fair Scheduler).
- Preemptive vs non-preemptive.

## 4. Synchronization
- **Race condition**: outcome depends on interleaving. **Critical section**: code accessing shared resource.
- Requirements: mutual exclusion, progress, bounded waiting.
- Tools: mutex (ownership, lock/unlock by same thread), semaphore (counter; binary or counting; any thread can signal), monitor/condition variables, spinlock (busy wait; short critical sections on multi-core), read-write lock, atomic ops / CAS.
- Classic problems: producer-consumer (bounded buffer: `empty`, `full`, `mutex` semaphores), readers-writers, dining philosophers.
- **Producer-consumer pseudo:**
```
producer: wait(empty); wait(mutex); add(item); signal(mutex); signal(full)
consumer: wait(full);  wait(mutex); take();    signal(mutex); signal(empty)
```

## 5. Deadlock
Four **Coffman conditions** (all needed): mutual exclusion, hold and wait, no preemption, circular wait.
- Prevention: break one condition (e.g., global lock ordering breaks circular wait).
- Avoidance: Banker's algorithm (safe state).
- Detection + recovery: wait-for graph cycle; kill process / preempt resources.
- Ignore (ostrich algorithm) - what most general OSes do.
- **Livelock**: threads keep changing state but make no progress. **Starvation**: a thread never gets resources.

## 6. Memory management
- Logical (virtual) vs physical address; MMU translates.
- **Contiguous allocation**: first/best/worst fit; external fragmentation (fix: compaction), internal fragmentation (fixed partitions).
- **Paging**: fixed-size pages/frames; page table maps page -> frame; no external fragmentation. **TLB** caches translations; **multi-level page tables** save space.
- **Segmentation**: logical units (code, stack); can have external fragmentation. Modern systems: paging (with segmentation largely flat).
- **Virtual memory**: process may be larger than RAM; demand paging; page fault -> OS loads page from disk.
- **Page replacement**: FIFO (Belady's anomaly), Optimal (theoretical), LRU (good, costly), Clock/second-chance (practical approx.), LFU.
- **Thrashing**: too many page faults, CPU waiting on I/O; fix: reduce multiprogramming, working-set model.
- Effective access time: `EAT = (1-p)*mem + p*page_fault_time`.
- Copy-on-write, memory-mapped files, swapping.

## 7. Process address space
Text (code) | Data (globals) | Heap (grows up) | ... | Stack (grows down). Stack overflow = too deep recursion; heap fragmentation/leaks are separate.

## 8. File systems & I/O
- Inode stores metadata + block pointers (not name). Directory maps name -> inode. Hard link (extra directory entry to same inode) vs symbolic link (file containing a path).
- Allocation: contiguous, linked, indexed (inode with direct + indirect blocks).
- Journaling (ext4) protects consistency after crash. 
- Disk scheduling: FCFS, SSTF, SCAN (elevator), C-SCAN. SSDs make seek time irrelevant.
- I/O: polling vs interrupts vs DMA. Buffering, caching, spooling.
- Blocking vs non-blocking vs async I/O; `epoll/kqueue` (event-driven servers, e.g., Node, nginx).

## 9. Concurrency models (important for full stack)
- Multi-process (Nginx workers), multi-thread (Java servers), event loop (Node.js - single thread + non-blocking I/O), coroutines/async-await.
- Thread pool avoids per-request thread creation cost. CPU-bound -> threads/processes; I/O-bound -> async.

## 10. Boot & misc
BIOS/UEFI -> bootloader -> kernel -> init/systemd. Interrupt vs trap vs exception. Dual-mode (user/kernel). Daemon = background process. Signals: SIGINT, SIGTERM (graceful), SIGKILL (cannot be caught).
