# LLD - Exercises (do each in your language; 60-90 min each)

For every problem: write requirements list -> class diagram -> code skeleton -> core flow -> unit test -> list of extensions.

## Starter set (do these first)
1. **Tic-Tac-Toe** (n x n, undo, O(1) win check).
2. **Parking Lot** (multi-floor, vehicle types, pricing strategy, ticket).
3. **LRU / LFU Cache** with pluggable eviction policy.
4. **Rate Limiter** (token bucket + sliding window) with a common interface.
5. **Logger** (levels, appenders, formatter, thread-safe).
6. **Library Management** (members, books, reservations, fines).

## Intermediate
7. **Vending Machine** (State pattern).
8. **ATM** (Chain of Responsibility for cash notes; state: card inserted, PIN verified...).
9. **Elevator System** (multiple elevators, scheduling algorithm).
10. **Splitwise** (equal/exact/percent splits, simplify debts).
11. **Snake and Ladder** (dice strategy, multiple players).
12. **Notification Service** (channels, templates, retry, user preferences).
13. **Movie Ticket Booking** (seat lock with timeout, concurrent users).
14. **Pub/Sub / Message queue (in-memory)** with topics and consumer groups.

## Advanced
15. **Chess** (piece movement rules, check/checkmate detection).
16. **Food Delivery** (restaurants, cart, order state machine, delivery assignment strategy).
17. **Ride Sharing** (driver matching strategy, fare, trip states).
18. **In-memory File System** (Composite: `mkdir`, `ls`, `addFile`, `find`).
19. **Text Editor with undo/redo** (Command + Memento).
20. **Task Scheduler** (cron-like, priority queue, worker pool).
21. **Stack Overflow / Reddit** (posts, votes, comments, reputation).
22. **Hotel Booking** (availability by date range, overlapping booking prevention).

## Pattern drills (small)
- Refactor a 5-branch `if/else` payment code into Strategy.
- Implement Decorator for a coffee shop (milk, mocha, size) pricing.
- Implement Observer for a weather station with 3 displays.
- Build a Builder for an `HttpRequest` object (url, headers, body, timeout).
- Implement a Chain of Responsibility for request validation (auth -> rate limit -> schema).

## Self-review checklist
- [ ] Are classes single-purpose? [ ] Any switch on type that polymorphism could replace?
- [ ] Is everything injectable/testable? [ ] Thread-safety of shared state?
- [ ] Is adding a new type (vehicle/payment/notification) a one-class change?
- [ ] Are invalid states unrepresentable (enums, validation in constructors)?
