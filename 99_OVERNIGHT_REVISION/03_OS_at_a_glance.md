# OS at a glance
- **Process** (own memory, PCB) vs **Thread** (shared memory, own stack/regs). Context switch = save/restore state (overhead). States: new, ready, running, waiting, terminated; zombie/orphan.
- **IPC**: pipe, msg queue, shared memory (fastest), socket, signal.
- **Scheduling**: FCFS (convoy), SJF (optimal waiting, starvation), SRTF, RR (quantum), Priority (aging), MLFQ. Preemptive vs not.
- **Sync**: race condition, critical section; mutex (ownership) vs semaphore (counter/signaling) vs spinlock (busy wait) vs monitor. Producer-consumer, readers-writers, dining philosophers.
- **Deadlock** = mutual exclusion + hold&wait + no preemption + circular wait. Prevent: break one (lock ordering). Avoid: Banker's. Detect: wait-for graph. Livelock/starvation differ.
- **Memory**: virtual memory, paging (fixed, no external frag), segmentation, page table, TLB, multi-level tables, demand paging, page fault steps, replacement (FIFO/LRU/Optimal/Clock), Belady's anomaly (FIFO), thrashing, internal vs external fragmentation, copy-on-write.
- **Address space**: text | data | heap | ... | stack.
- **Files**: inode (metadata + block pointers, no name), hard vs soft links, journaling, disk scheduling (SSTF/SCAN).
- **I/O**: polling, interrupt, DMA; blocking vs non-blocking vs async; epoll -> event loop servers (Node/nginx).
- **Kernel/user mode**, system call, fork (copy) + exec (replace) + wait.
- **Signals**: SIGTERM graceful, SIGKILL force, SIGINT.
Numbers: EAT = (1-p)*mem + p*fault_time; page faults for classic string 3 frames: FIFO 15, LRU 12, OPT 9.
Top mistakes: confusing mutex vs semaphore; saying threads have separate heap (they share); forgetting all 4 deadlock conditions.
