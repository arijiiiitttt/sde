# LLD - Interview Questions & Answers

**Q1. Explain SOLID.** See concepts with one example each; be ready with a violation + fix for each principle.

**Q2. Strategy vs State pattern?** Both swap behaviour via composition. Strategy: client chooses algorithm, strategies are independent. State: object changes its own state, transitions between states are internal.

**Q3. Factory vs Abstract Factory vs Builder?** Factory: creates one product type by input. Abstract factory: families of related products (UI widgets for Win/Mac). Builder: constructs complex object step by step.

**Q4. Decorator vs Inheritance?** Decorator adds behaviour at runtime by wrapping and can be stacked; inheritance is static and causes class explosion.

**Q5. Observer pattern use cases?** Event systems, notifications, UI updates, pub/sub. Watch for memory leaks (unsubscribe) and ordering.

**Q6. How do you implement a thread-safe Singleton?** Static holder / enum / double-checked locking with volatile. Discuss why singletons hurt testing and alternative DI container scopes.

**Q7. Adapter vs Facade vs Proxy?** Adapter changes interface; Facade simplifies a subsystem; Proxy controls access with same interface.

**Q8. How to avoid giant if-else/switch?** Strategy, polymorphism, or lookup map of handlers; Open/Closed.

**Q9. How do you design for extensibility?** Program to interfaces, inject dependencies, use enums+strategies, keep classes small, avoid hard-coded constants.

**Q10. How do you handle concurrency (e.g., booking same seat)?** Lock at seat level (in-memory lock or DB row lock `SELECT FOR UPDATE`), optimistic version check, unique constraint, temporary hold with expiry (seat lock for 5 min), idempotent payment callback.

**Q11. Composition vs inheritance example?** `Duck` with `FlyBehavior`, `QuackBehavior` objects instead of subclasses per combination.

**Q12. Law of Demeter?** A method should only call methods of itself, its fields, parameters, created objects - avoid `a.getB().getC().doX()`.

**Q13. What makes code testable?** DI, small pure functions, no hidden globals/singletons, interfaces for IO (clock, DB, network) so fakes can be injected.

**Q14. Design a Rate Limiter class.** Interface `RateLimiter.allow(key)`. Strategies: fixed window counter, sliding window log/counter, token bucket, leaky bucket. Token bucket: tokens refill at rate r up to capacity c; each request consumes 1; thread-safe with lock/atomic; per-user map.
```python
import time, threading
class TokenBucket:
    def __init__(self, rate, cap): self.rate, self.cap, self.tokens, self.t = rate, cap, cap, time.monotonic(); self.l = threading.Lock()
    def allow(self):
        with self.l:
            now = time.monotonic(); self.tokens = min(self.cap, self.tokens + (now-self.t)*self.rate); self.t = now
            if self.tokens >= 1: self.tokens -= 1; return True
            return False
```

**Q15. Design an LRU cache class (LLD view).** Generic `Cache<K,V>` interface with `EvictionPolicy` strategy (LRU/LFU/FIFO), `Storage` abstraction; thread-safe; O(1) ops (hashmap + DLL).

**Q16. Design Tic-Tac-Toe / Chess?** Board, Cell, Piece (abstract) with `canMove`, Player, Game (state machine), MoveValidator, win-check O(1) with row/col/diag counters for TTT.

**Q17. Design Splitwise?** Entities: User, Group, Expense (payer, splits: Equal/Exact/Percent via Strategy), Balance sheet (map user->user->amount), `simplifyDebts` (min cash flow: heap of creditors/debtors).

**Q18. Design an Elevator system?** Elevator (state: idle/moving up/down, door), Request (internal/external), Scheduler strategy (SCAN/LOOK), Controller dispatching nearest elevator; State pattern + Observer for floor display.

**Q19. Design a Vending machine?** State pattern: Idle, HasMoney, Dispensing, OutOfStock; Inventory; Payment; Coin handling with change-making.

**Q20. Design BookMyShow?** Entities: City, Theatre, Screen, Show, Seat, Booking, Payment, User. Seat locking with TTL, concurrency; search by movie/city; pricing strategy.

**Q21. Design a Logger framework?** Levels (enum), `LogHandler` chain (Console, File, Remote) via Chain of Responsibility/Observer, formatter strategy, async buffered writes, singleton access.

**Q22. Design a notification system?** `Notification` interface; Email/SMS/Push channels (Strategy/Factory); templates; retries; user preferences; queue for async; Observer for events.

**Q23. How do you pick between abstract class and interface in LLD?** Interface for contract (Strategy), abstract class for shared template code (Template Method).

**Q24. What is the difference between design principles and design patterns?** Principles are guidelines (SOLID); patterns are concrete reusable templates solving common problems.

**Q25. How to explain your LLD in the interview?** Requirements -> entities -> class diagram -> key flows (sequence) -> patterns + why -> concurrency -> extension points -> tradeoffs.
