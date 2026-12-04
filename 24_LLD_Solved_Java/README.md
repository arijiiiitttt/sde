# LLD Solved in Java (runnable, self-testing)

Run: `java -ea ParkingLot.java` (any file). Each prints `<Name> OK` when its assertions pass.

| File | Problem | Key ideas |
|---|---|---|
| `ParkingLot.java` | Parking lot | Strategy (pricing, allocation), `ReentrantLock` for safe allocation, records/enums |
| `TicTacToe.java` | N x N Tic-Tac-Toe | O(1) win check with counters |
| `Splitwise.java` | Expense sharing | Strategy (equal/percent/exact), two heaps to minimize transfers |
| `VendingMachine.java` | Vending machine | State pattern with default interface methods |
| `RateLimiter.java` | Rate limiter | Token bucket + sliding window log, per-key locking with ConcurrentHashMap |
| `MovieBooking.java` | BookMyShow | Seat hold with TTL, all-or-nothing, 20-thread race test |
| `Elevator.java` | Elevator | Nearest-car dispatch + LOOK ordering with `TreeSet` |
| `LoggerFramework.java` | Logger | Chain of Responsibility, double-checked singleton |
| `PubSub.java` | Message broker | Topics, consumer groups, blocking queues + worker threads |
| `LibraryManagement.java` | Library | Loans, limits, fines with `java.time` |
| `MoreLLD.java` | ATM, Snake & Ladder, File System, Text Editor undo/redo, Notification service, Task scheduler | Chain, Composite, Command, Strategy+Factory, PriorityQueue |

## How to practise
1. Write requirements + class diagram first. 2. Code without peeking. 3. Add tests. 4. Compare. 5. Add extensions (EV spots, groups/currencies, VIP elevator, payments, async logging).
## Java LLD interview tips
- Prefer interfaces + constructor injection; use `enum` for fixed sets, `record` for immutable value objects (Java 16+).
- Make invariants explicit: validate in constructors; throw `IllegalArgumentException/IllegalStateException`.
- Concurrency: guard shared state with one clear lock (or `ConcurrentHashMap` + per-key lock), keep critical sections short, avoid calling alien code while holding locks.
- Use `Clock`/`long now` parameters so time-based logic is testable.
