# OS - Exercises

## Numericals (do on paper)
1. **FCFS/SJF/RR**: processes P1(arrival 0, burst 8), P2(1,4), P3(2,9), P4(3,5). Compute average waiting & turnaround time for FCFS, SJF (non-preemptive), SRTF, RR (q=3). Draw Gantt charts.
2. **Page replacement**: reference string `7 0 1 2 0 3 0 4 2 3 0 3 2 1 2 0 1 7 0 1`, 3 frames. Count faults for FIFO, LRU, Optimal. (Expected: FIFO 15, LRU 12, OPT 9.)
3. **Belady's anomaly**: string `1 2 3 4 1 2 5 1 2 3 4 5` with FIFO, 3 vs 4 frames (9 vs 10 faults).
4. **Paging**: 32-bit logical address, 4 KB pages -> how many bits for offset and page number? Size of single-level page table with 4-byte entries? (offset 12 bits, 2^20 entries = 4 MB)
5. **EAT**: memory access 100 ns, TLB lookup 10 ns, hit ratio 90%. Compute effective access time. (10 + 0.9*100 + 0.1*200 = 120 ns)
6. **Banker's algorithm**: 5 processes, 3 resources (A=10,B=5,C=7) - make a safe/unsafe example and find a safe sequence.
7. **Deadlock**: draw a resource allocation graph with a cycle for 2 processes, 2 resources and show how lock ordering fixes it.

## Coding (any language)
1. Implement producer-consumer with a bounded buffer using mutex + condition variables (or Java `BlockingQueue`).
2. Write a program that starts 10 threads each incrementing a shared counter 100000 times: observe the lost updates, then fix with a lock and with an atomic.
3. Create a deadlock deliberately with two locks, then fix it using lock ordering.
4. Implement an LRU cache (see DSA) and a simple round-robin scheduler simulator.
5. Implement the dining philosophers solution that avoids deadlock.
6. (C/Python) Use `fork()` to create a child, `wait()` for it, and demo a zombie (don't wait, check `ps`).

## Linux practice
`ps aux`, `top/htop`, `kill -15/-9`, `strace ls`, `lsof -i`, `free -m`, `vmstat 1`, `ulimit -a`, `cat /proc/<pid>/status` - run each and describe the output in one line.

## Speak out loud (2 minutes each)
- "What happens when I open a URL and the server handles it - from the OS perspective?"
- "Explain virtual memory to a non-technical friend."
