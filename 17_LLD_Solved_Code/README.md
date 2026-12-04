# LLD Solved Code (runnable Python)

Run any file: `python3 parking_lot.py`. Each file is a compact reference solution you should be able to re-write from scratch in 30-40 minutes.

| File | Problem | Patterns / key idea |
|---|---|---|
| `parking_lot.py` | Parking lot | Strategy (pricing, allocation), lock to prevent double allocation |
| `tic_tac_toe.py` | N x N Tic-Tac-Toe | O(1) win check with row/col/diag counters |
| `splitwise.py` | Expense sharing | Strategy for splits, two heaps to minimize transfers |
| `vending_machine.py` | Vending machine | State pattern |
| `elevator.py` | Elevator system | Nearest-car dispatch + LOOK stop ordering |
| `rate_limiter.py` | Rate limiter | Token bucket + sliding window log behind one interface |
| `movie_booking.py` | BookMyShow seats | Seat hold with TTL + lock, confirm/expire |
| `logger_framework.py` | Logger | Chain of Responsibility, singleton, levels |
| `pubsub.py` | Message broker | Topics, consumer groups, worker threads |
| `lru_cache_dll.py` | LRU cache | HashMap + doubly linked list, O(1) |
| `library_management.py` | Library | Entities, loan limits, fine calculation |

## How to practise
1. Read the problem name only; write your own requirements + class diagram.
2. Code it without looking; run it; write 3 tests.
3. Compare with this solution; note what you missed (error log).
4. Add an extension: e.g., parking lot -> EV spots + reservation; Splitwise -> groups + currencies; elevator -> priority/VIP; booking -> payments + seat map; logger -> async buffered writes.
5. Re-implement in your interview language (Java/C++/JS) if different.
