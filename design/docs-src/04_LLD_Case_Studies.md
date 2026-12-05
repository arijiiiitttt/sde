% LLD Case Studies
% 29 fully implemented machine-coding problems with requirements, design decisions, algorithms, edge cases and extensions
% Book 04 of 12  |  Level: Intermediate to Advanced  |  Code: com.sd.lld.cases
# How to use this book
Each case has the same layout: **Requirements**, **Entities**, **Design and patterns**, **Key algorithm / complexity**, **Edge cases**, **Extensions**. The code path is `src/main/java/com/sd/lld/cases/<Name>.java`; every file has a `main` that asserts behaviour. Try to design each one yourself for 15 minutes before reading.

| # | Case | Core idea | Patterns |
|---|---|---|---|
| 1 | Parking Lot | spot allocation + fee policy | Strategy |
| 2 | Elevator System | SCAN scheduling + dispatch cost | State |
| 3 | LRU Cache | HashMap + doubly linked list | n/a |
| 4 | LFU Cache | freq buckets + minFreq | n/a |
| 5 | Tic-Tac-Toe | O(1) win detection counters | n/a |
| 6 | Snake & Ladder | board jumps, injectable dice | Strategy (dice) |
| 7 | Vending Machine | state machine + change making | State |
| 8 | ATM | cash dispenser chain, PIN lockout | Chain of Responsibility |
| 9 | Library Management | copies vs titles, reservations | Queue |
| 10 | BookMyShow | seat hold + confirm, concurrency | Two-phase |
| 11 | Splitwise | split strategies, min cash flow | Strategy |
| 12 | Logger Framework | levels, appenders, async | Observer-like, Strategy |
| 13 | Notification Service | channels + fallback | Strategy |
| 14 | Pub/Sub | per-subscriber executor | Observer, Actor |
| 15 | Chess | piece rules in enum | Polymorphism |
| 16 | Hotel Booking | interval overlap | TreeMap |
| 17 | Ride Sharing | matching + surge | Strategy |
| 18 | Food Delivery | order state machine | State, Strategy |
| 19 | In-memory File System | tree of nodes | Composite |
| 20 | Order Book | price-time matching | Heap |
| 21 | DAG Job Scheduler | topological sort + parallel run | Graph |
| 22 | KV Store with TTL | lazy + active expiry | Heap |
| 23 | Shopping Cart | stackable promotions | Strategy chain |
| 24 | Traffic Signal | conflict-free phases | State |
| 25 | Blackjack | hand value, dealer policy | Strategy |
| 26 | Spreadsheet | formula graph, cycle detection | DFS |
| 27 | Meeting Rooms | min rooms + best-fit booking | Sweep/heap |
| 28 | Social Feed (Twitter-lite) | k-way merge | Heap |
| 29 | Custom HashMap | chaining, resize | n/a |

# 1. Parking Lot (`ParkingLot`)
**Requirements**: multi-floor lot; bike/car/truck spots; issue ticket at entry, compute fee at exit; reject when full.
**Entities**: `Spot(floor,no,type,free)`, `Ticket(id,plate,type,floor,spot,entry)`, `FeePolicy`, `ParkingLot`.
**Design**: spot allocation = first fit in a list sorted by (size, floor, number) so the **smallest fitting, nearest** spot wins. Fee is a `FeePolicy` **Strategy** (hourly ceiling with minimum 1 hour); time is injected via `LongSupplier` for deterministic tests.
**Algorithm**: linear scan O(S). For large lots keep a `TreeSet` of free spots per type: O(log S).
**Edge cases**: invalid or reused ticket, vehicle already parked, lot full, concurrent entry gates (park/unpark synchronized).
**Extensions**: EV charging spots, reservations, per-floor locks, display board, dynamic pricing (peak hours), multiple entrances with nearest-spot-to-gate strategy, payment integration.

# 2. Elevator System (`ElevatorSystem`)
**Requirements**: N elevators, hall calls (floor + direction), cabin calls (destination), minimise waiting.
**Design**: each `Elevator` is a state machine (IDLE/UP/DOWN) with two `TreeSet`s: stops above (`up`) and below (`down`). **SCAN/LOOK**: keep direction while stops exist ahead, then reverse. The `Controller` dispatches a hall call to the elevator with the lowest **cost**: distance, plus a penalty if the elevator is moving away or must finish its sweep. A tick-driven simulation keeps tests deterministic.
**Complexity**: O(log k) per stop insertion.
**Edge cases**: request for the current floor, a request on the way merges into the current sweep (demo shows floor 1 served before 3, 5, 7), overload/weight, door timing, maintenance mode.
**Extensions**: destination dispatch (group elevators), peak-time modes (up-peak parking at ground), priority/VIP, energy saving, fault tolerance.

# 3. LRU Cache (`LruCache`)
**Requirements**: `get`/`put` in O(1), evict least recently used at capacity.
**Design**: `HashMap<K,Node>` + doubly linked list with **sentinel head/tail**; every access moves the node to the front; eviction removes `tail.prev`. `synchronized` methods make it thread-safe.
**Interview shortcut**: `LinkedHashMap(cap, .75f, true)` + `removeEldestEntry`.
**Edge cases**: capacity 1, updating an existing key (counts as use), `null` values, concurrency (reads mutate order, so a read lock is insufficient).
**Extensions**: TTL, size-based (weights), segmented LRU, sharded locks (N independent LRUs by key hash), statistics (hit ratio), write-behind.

# 4. LFU Cache (`LfuCache`)
**Requirements**: O(1) get/put; evict least frequently used, tie-break by least recent.
**Design**: `vals`, `freq`, `buckets: freq -> LinkedHashSet<key>` (insertion order = recency) and `minFreq` pointer. On access move key from bucket f to f+1; if bucket f empties and `minFreq == f`, increment `minFreq`. New key sets `minFreq = 1`.
**Gotchas**: frequency aging (an old hot key blocks the cache forever: use decay or TinyLFU), capacity 0.
**Extensions**: TinyLFU admission with a count-min sketch (see `CountMinSketch`), W-TinyLFU as in Caffeine.

# 5. Tic-Tac-Toe (`TicTacToe`)
**Design**: NxN board; counters `rows[]`, `cols[]`, `diag`, `anti` with +1 for X and -1 for O; a player wins when an absolute counter reaches N. **O(1) per move** (not O(N^2) scanning).
**Edge cases**: occupied cell, out of bounds, move after game over, draw detection (moves == N*N).
**Extensions**: AI (minimax with alpha-beta), undo (Command), K-in-a-row (Connect-4 / Gomoku), networked play.

# 6. Snake & Ladder (`SnakeAndLadder`)
**Design**: board as `Map<Integer,Integer> jumps` (snakes and ladders are the same abstraction); `Dice` injected as `IntSupplier` (seeded random for tests); rule variant "must land exactly on last square" implemented.
**Edge cases**: jump chains (a ladder ending at a snake head) must be defined, validation that last cell has no snake, multiple dice, extra turn on six, three sixes penalty.
**Extensions**: rules engine as strategies, persistence of games, multiplayer over network.

# 7. Vending Machine (`VendingMachine`)
**Design**: states `IDLE` and `HAS_MONEY` with guarded transitions; inventory `Map<item,qty>`; **greedy change-making** with canonical coin sets (not optimal for arbitrary denominations: use DP then).
**Edge cases**: sold out, insufficient funds, exact change unavailable (check coin inventory before accepting), cancel refund.
**Extensions**: multiple payment types, maintenance mode, telemetry, restock events (Observer).

# 8. ATM (`AtmMachine`)
**Design**: **Chain of Responsibility** of note dispensers (2000, 500, 100): each takes as many notes as possible and passes the remainder. Pre-validate the whole dispense **before debiting** the account (dispense failure must not lose money). PIN attempts with lockout after 3 failures; daily withdrawal limit.
**Edge cases**: amount not a multiple of note denominations, not enough notes of a type (greedy may fail where a different mix would work: use DP/backtracking), concurrent withdrawals on the same account (lock account), power failure mid-transaction (write-ahead log + reconciliation).
**Extensions**: deposit flow, receipts, card block events, inter-bank switch.

# 9. Library Management (`LibraryManagement`)
**Design**: separate **title** (ISBN) from **copy** (physical item). Member lending limit, due dates, per-day fine, **reservation queue** that blocks others from taking a returned copy.
**Edge cases**: reserved but not collected within N days (expiry), lost/damaged copies, renewals, multi-branch transfer.
**Extensions**: search (index by author/title), notifications on availability, membership tiers.

# 10. BookMyShow (`BookMyShow`)
**The problem**: two users select the same seat. **Solution**: two-phase booking.
1. `hold(user, seats, ttl)` is **atomic all-or-nothing**: either every requested seat is free (not booked, no live hold by someone else) and all are held, or none.
2. `confirm(user, seats)` succeeds only if the user's holds are still valid (not expired) then marks seats booked.
Expired holds are released lazily (checked by timestamp). Demo proves 50 concurrent users race for one seat and exactly one wins.
**Production variants**: relational DB `UNIQUE(show_id, seat)` with insert-then-pay, Redis `SET key user NX PX 300000` for holds, row-level `SELECT ... FOR UPDATE`.
**Extensions**: seat maps, pricing tiers, payment timeouts and compensation, waitlist, theatre-level sharding.

# 11. Splitwise (`Splitwise`)
**Design**: money as `long` cents. `EQUAL` split distributes the remainder one cent at a time so shares sum exactly; `EXACT` validates sum; `PERCENT` allocates rounding remainder to the first participant. A net balance per user (+ owed to them, - they owe).
**Debt simplification**: two heaps (max creditors, max debtors); repeatedly settle the largest debtor with the largest creditor: at most n-1 transfers. (Minimum transfers in general is NP-hard; the greedy is the standard answer.)
**Edge cases**: payer not in participants, zero or negative amounts, rounding, currencies.
**Extensions**: groups, recurring expenses, multi-currency, settle-up history, audit log (append-only ledger).

# 12. Logger Framework (`LoggerFramework`)
**Design**: levels (DEBUG<INFO<WARN<ERROR), `Appender` per destination with its own minimum level and `Formatter`; `AsyncAppender` decouples producers from slow I/O with a bounded queue and a **drop policy** so logging never blocks business threads.
**Edge cases**: shutdown flush, back-pressure, log rotation, structured logging (JSON), MDC (thread-local context).
**Extensions**: hierarchical loggers (`com.app.db` inherits config), sampling, remote shipping.

# 13. Notification Service (`NotificationService`)
**Design**: `Channel` strategy (push, SMS, email); per-user preference order and opt-outs; templates with placeholders; retry per channel then **fallback** to the next.
**Edge cases**: all channels fail (DLQ), duplicates (idempotency key), rate limit per user, quiet hours, localisation.
**Extensions**: priority queues, batching/digests, delivery receipts, provider failover (see Book 10 notification system).

# 14. Pub/Sub (`PubSubSystem`)
**Design**: topic to subscribers; each subscriber gets its own **single-thread executor**: preserves per-subscriber order and isolates slow consumers; exceptions in a handler never kill the subscriber.
**Edge cases**: poison messages, unsubscribe during delivery, back-pressure (bounded queues), at-least-once vs at-most-once.
**Extensions**: persistent log + offsets (see `MiniKafka`), consumer groups, filtering.

# 15. Chess (`ChessGame`)
**Design**: `enum Type` with an abstract `ok(...)` rule per piece (polymorphism without class explosion); `clear()` checks path blocking; `legal()` verifies turn, bounds, own-piece capture; `move()` applies and **rolls back if own king is in check**; `inCheck()` scans opponent attacks.
**Omitted (state clearly in interviews)**: castling, en passant, promotion, checkmate/stalemate, draw rules.
**Extensions**: move history (Command) for undo/PGN, game clock, AI, networked play.

# 16. Hotel Booking (`HotelBooking`)
**Design**: per room `TreeMap<checkIn, checkOut>`; interval `[in, out)` is half-open so same-day checkout/check-in is allowed. Availability test uses `floorEntry/ceilingEntry` in O(log n).
**Edge cases**: overlapping bookings, cancel, modification, overbooking policy (airlines/hotels sometimes allow it deliberately).
**Extensions**: room types and upgrades, pricing calendar, payments with hold, search across hotels (needs HLD: inventory counts per date).

# 17. Ride Sharing (`RideSharing`)
**Design**: `Matcher` strategy (nearest available driver within 3 km); trip state machine (REQUESTED, ACCEPTED, STARTED, COMPLETED, CANCELLED); atomic driver claim; **surge** = demand/supply ratio capped at 3x.
**Algorithm**: linear scan here; production uses a geospatial index (geohash/quadtree: see `ProximityService`).
**Edge cases**: driver rejects, rider cancels, driver goes offline, double assignment (atomic claim).
**Extensions**: ETA via road graph (Dijkstra/A*), pooling, scheduled rides, fare splitting.

# 18. Food Delivery (`FoodDelivery`)
**Design**: order lifecycle validated by a **transition table**; coupon **Strategy**; nearest delivery partner assignment.
**Edge cases**: restaurant rejects, partner unavailable, cancellation window, partial refunds.
**Extensions**: batching orders, ETA prediction, ratings, surge fees.

# 19. In-memory File System (`InMemoryFileSystem`)
**Design**: tree of nodes (**Composite**): directory = `TreeMap<String,Node>` for sorted `ls`; file = content buffer. Path parsing, `mkdir -p`, append, read, `rm`.
**Extensions**: permissions, symlinks, size quotas, `find`/glob, trie-based search, journaling.

# 20. Order Book / Matching Engine (`OrderBook`)
**Design**: bids max-heap, asks min-heap; priority = price then arrival sequence (**price-time priority**). A crossing order trades at the **resting order's price**; partial fills supported; cancel is lazy (flag, skip on pop).
**Complexity**: O(log n) per insert, O(1) amortised matching per fill.
**Edge cases**: market orders, IOC/FOK, self-trade prevention, tick size, circuit breakers.
**Extensions**: per-symbol single-threaded matcher (determinism), event-sourced order log (see Book 08), market data feeds.

# 21. DAG Job Scheduler (`DagScheduler`)
**Design**: Kahn's algorithm for topological order and **cycle detection** (output smaller than node count). Parallel run: each task is a `CompletableFuture` that starts when all dependency futures complete.
**Extensions**: retries and timeouts per task, resource limits, cron triggers, persistence of run state (Airflow/Argo style), critical-path analysis.

# 22. KV Store with TTL (`KvStoreWithTtl`)
**Design**: `ConcurrentHashMap` with expiry timestamps; **lazy expiry** on read plus **active expiry** via a min-heap of expiry times that a janitor drains. The heap record is ignored if the key was overwritten with a newer expiry (versioned check).
**Extensions**: LRU eviction when memory is full, persistence (snapshot + WAL, see `LsmTree`), pub/sub on expiry.

# 23. Shopping Cart and Pricing (`ShoppingCart`)
**Design**: promotions as a list of `Promotion` strategies applied in order on the remaining total (never below zero); BOGO, percentage over threshold; stock check on add; money in minor units; tax last.
**Edge cases**: promotion ordering and stacking rules, coupon limits, price changes between add and checkout (price snapshot), inventory reservation timeouts.
**Extensions**: rule engine, A/B pricing, multi-currency.

# 24. Traffic Signal (`TrafficSignal`)
**Design**: phases = sets of non-conflicting directions with green durations; constructor validates **no conflicting greens**; yellow clearance between phases; tick-driven state.
**Extensions**: pedestrian phase, sensors/adaptive timing, emergency pre-emption, green wave across intersections.

# 25. Blackjack (`Blackjack`)
**Design**: `Deck` with seeded shuffle; hand value with **soft aces** (demote 11 to 1 while busting); dealer hits below 17 (policy).
**Extensions**: split, double down, insurance, multiple decks, betting and bankroll.

# 26. Spreadsheet Engine (`SpreadsheetEngine`)
**Design**: cells hold raw text; formulas like `=A1+B1*2`; evaluation by DFS with memoisation and a **visiting set** to detect circular references.
**Production**: dependency graph with dirty propagation (recompute only dependents of changed cells, topological order); parser for functions (`SUM(A1:A5)`).

# 27. Meeting Room Scheduler (`MeetingRoomScheduler`)
**Algorithms**: minimum rooms = sort by start, min-heap of end times (O(n log n)); booking = best-fit smallest room that fits capacity and is free.
**Extensions**: recurring meetings, calendar integration, equipment constraints, fairness.

# 28. Social Feed Lite (`SocialFeedLite`)
**Design**: user posts list; `feed(user, n)` = **k-way merge** of followees' lists with a max-heap keyed by tweet id (time) in O(k + n log k). This is the *pull* model; Book 10 explains push/hybrid fan-out at scale (`NewsFeedFanout`).

# 29. Custom HashMap (`CustomHashMap`)
**Design**: power-of-two table, `index = hash & (n-1)`, **hash spreading** (`h ^ (h >>> 16)`) so high bits affect low bits, separate chaining, resize at load factor 0.75 by doubling and rehashing.
**Discuss**: treeification of long chains (Java 8+ HashMap uses red-black trees at 8 collisions), open addressing alternative, resizing under concurrency (`ConcurrentHashMap` design), `equals/hashCode` contract.

# 30. Twenty more practice problems (design them yourself)
| Problem | Hint |
|---|---|
| Tetris / Snake game | Grid model, game loop tick, collision rules, Command for input |
| Stack Overflow / Quora | Users, questions, answers, votes, reputation; Observer for notifications |
| Online shopping cart + inventory | Reservation with TTL, order state machine |
| Bowling / Cricket scoreboard | Frame scoring rules; Strategy for formats |
| Calendar (Google) | Recurring events (RRULE), conflicts, time zones, free/busy |
| Airline reservation | Seat inventory, fare classes, holds, overbooking |
| Movie recommendation (simple) | Similarity strategies, cold start |
| Ticket/issue tracker (Jira-lite) | Workflow state machine, permissions, audit log |
| Text editor with undo/redo | Command + Memento, gap buffer / rope |
| Version control (mini-Git) | Content-addressed objects (Merkle DAG), commit graph, diff |
| Rate limiter library | 5 algorithms, per-key state: see `RateLimiters` |
| Dependency injection container | Reflection, scopes, cycle detection |
| Regex / expression evaluator | Parser + AST (Interpreter) |
| Web server request router | Trie of path segments, middleware chain |
| Payment gateway | Strategy per provider, retries, idempotency |
| Event ticketing flash sale | Queue admission, holds, fairness |
| Online auction | Bid increments, anti-sniping, concurrent bids |
| Smart home / IoT hub | Observer, command queue, device state |
| Stock portfolio tracker | Observer on prices, P&L calculation |
| Task manager with reminders | Scheduler (`DelayedScheduler`), recurring tasks |

# 31. Review checklist before you declare "done"
- [ ] Requirements and assumptions written down.
- [ ] Every entity has one clear purpose; no `Manager` god class.
- [ ] Things that vary are behind interfaces; the rest are concrete.
- [ ] Invalid states are impossible or throw clear exceptions.
- [ ] Money is integral, time and randomness injected.
- [ ] Concurrency story: what is shared, what protects it, how it is tested.
- [ ] A driver or tests demonstrate each requirement.
- [ ] You can explain the complexity of the main operations and one scaling step beyond a single JVM.
