# OS - Interview Questions & Answers

**Q1. Process vs thread?** Process: isolated address space, heavy; thread: shares memory with siblings, light, faster switch, but needs locking.

**Q2. What is a context switch and why costly?** Saving/restoring CPU state + scheduler work + cache/TLB invalidation. Pure overhead, no useful work.

**Q3. What is a deadlock? Conditions? How to prevent?** Set of processes each waiting for a resource held by another. Needs mutual exclusion + hold-and-wait + no preemption + circular wait. Prevent by breaking any (e.g., acquire locks in fixed global order, try-lock with timeout).

**Q4. Mutex vs semaphore?** Mutex: lock with ownership (only the locker unlocks), for mutual exclusion. Semaphore: signaling counter; can be released by another thread; counting semaphore controls access to N resources.

**Q5. Spinlock vs mutex?** Spinlock busy-waits (no sleep); good for very short waits on multi-core. Mutex sleeps the thread (context switch) - better for long waits.

**Q6. What is a race condition? Example?** Two threads do `counter++` (read-modify-write) concurrently -> lost update. Fix with lock or atomic.

**Q7. Explain virtual memory.** Gives every process a large contiguous private address space, mapped to physical RAM/disk via page tables. Enables isolation, over-commit, demand paging, sharing.

**Q8. What is paging vs segmentation?** Fixed-size blocks, no external fragmentation, invisible to programmer vs variable-size logical units, visible, external fragmentation.

**Q9. What is a page fault? Steps?** Access to page not in RAM -> trap -> OS finds page on disk -> finds free frame (or evicts) -> loads -> updates page table -> restarts instruction.

**Q10. What is thrashing?** System spends more time paging than executing; due to too many processes / too little memory. Fix: reduce degree of multiprogramming, add RAM, working set.

**Q11. LRU - how implemented?** Counters/timestamps, stack of pages, or approximations (clock bit). In software: HashMap + doubly linked list.

**Q12. What is Belady's anomaly?** More frames causing more faults - occurs in FIFO, not in LRU/Optimal (stack algorithms).

**Q13. What is a TLB?** Small fast cache of page-table entries; hit avoids extra memory access for translation.

**Q14. Internal vs external fragmentation?** Internal: wasted space inside allocated block. External: free memory scattered in small pieces.

**Q15. Compare scheduling algorithms.** FCFS simple but convoy; SJF optimal waiting but starvation; RR fair for time-sharing; Priority with aging; MLFQ adaptive. Choose RR/MLFQ for interactive.

**Q16. What is starvation? How to fix?** Process waits forever (e.g., low priority). Use aging.

**Q17. Zombie vs orphan process?** Zombie: terminated but entry remains until parent reads exit status. Orphan: parent exited; init adopts.

**Q18. fork() vs exec() vs thread creation?** fork duplicates process (copy-on-write); exec replaces program image; thread shares address space.

**Q19. What are system calls?** Interface between user programs and kernel services (open, read, write, fork, mmap). Triggered via software interrupt/`syscall` instruction; mode switch to kernel.

**Q20. User mode vs kernel mode?** Kernel mode can run privileged instructions and access all memory; user mode is restricted. Protects OS.

**Q21. What is IPC and its types?** See concepts. Shared memory fastest (needs sync); pipes/sockets simpler.

**Q22. What is the producer-consumer problem?** See concepts; bounded buffer with semaphores/mutex or condition variables.

**Q23. Banker's algorithm?** Deadlock avoidance: grant request only if system stays in a safe state (there exists an order where all can finish).

**Q24. Hard link vs symbolic link?** Hard link: another name for the same inode (no cross filesystem, survives original removal). Symlink: file storing path (can break, can cross filesystems).

**Q25. What is an inode?** Data structure storing file metadata (owner, permissions, size, timestamps, block pointers) but not the name.

**Q26. How does Node.js handle concurrency with a single thread?** Event loop + non-blocking I/O delegated to OS (epoll) / libuv thread pool; callbacks/promises run when ready. CPU-heavy work blocks the loop -> use worker threads.

**Q27. Blocking vs non-blocking vs async I/O?** Blocking: call waits. Non-blocking: returns immediately (EAGAIN) and you poll. Async: notified on completion (callbacks/signals/io_uring).

**Q28. What is a daemon? Signals?** Background process. Signals are async notifications (SIGTERM ask to quit, SIGKILL force kill, SIGINT Ctrl+C, SIGSEGV invalid memory).

**Q29. What happens when you type a command in a shell?** Shell parses, `fork`s child, child `exec`s binary, parent `wait`s (unless `&`), stdout/stdin possibly redirected via file descriptors.

**Q30. Why is `malloc` not thread-safe-free of cost / what is memory leak?** Allocated memory never freed or referenced forever; heap grows until OOM. Tools: valgrind, heap profilers.

**Q31. Cache memory & locality?** Temporal and spatial locality; array traversal is faster than linked list because of cache lines.

**Q32. What is a monitor / condition variable?** High-level sync construct: mutex + wait/notify on conditions, used in Java `synchronized` + `wait/notify`.
