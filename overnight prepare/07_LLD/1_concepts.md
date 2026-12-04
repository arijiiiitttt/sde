# Low Level Design (LLD) - Concepts

## 1. How to approach an LLD interview (45 min)
1. **Clarify requirements** (functional + non-functional, scale, what's out of scope). 
2. **Identify entities/nouns** -> classes; **verbs** -> methods.
3. **Relationships**: is-a, has-a, uses.
4. **Define interfaces/enums**, then classes with fields + methods.
5. **Apply patterns only where they solve a real problem** (Strategy, Factory, Observer, State...).
6. **Handle concurrency, extensibility, edge cases.**
7. Code the core flow; draw a class diagram (UML) if asked.

## 2. SOLID with examples
- **S - Single Responsibility**: a class has one reason to change. `Invoice` computes totals; `InvoicePrinter` prints; `InvoiceRepository` saves.
- **O - Open/Closed**: open for extension, closed for modification. New discount type = new class implementing `DiscountStrategy`, not another `if/else`.
- **L - Liskov Substitution**: subclasses must be usable as the base type (Square extends Rectangle breaks width/height contract; `Penguin extends Bird.fly()` throws).
- **I - Interface Segregation**: many small interfaces beat one fat interface (`Printer`, `Scanner` instead of `MultiFunctionDevice` forcing no-ops).
- **D - Dependency Inversion**: depend on abstractions, inject concrete implementations (`OrderService(PaymentGateway gw)`).
Others: DRY, KISS, YAGNI, Law of Demeter ("don't talk to strangers"), composition over inheritance.

## 3. Design patterns (know when + how)
### Creational
- **Singleton**: one instance (config, logger, connection pool). Thread-safe lazy init. Beware global state.
- **Factory Method / Abstract Factory**: create objects without exposing concrete class (`NotificationFactory.create("EMAIL")`).
- **Builder**: step-by-step construction of complex objects with many optional fields (`Pizza.builder().size(L).cheese().build()`).
- **Prototype**: clone existing object.
### Structural
- **Adapter**: convert one interface to another (legacy payment API -> your interface).
- **Decorator**: add behaviour dynamically by wrapping (coffee + milk + sugar, Java IO streams).
- **Facade**: simple interface over a complex subsystem.
- **Proxy**: placeholder controlling access (lazy loading, caching, auth, rate limit).
- **Composite**: tree structures (file system: file/folder).
- **Bridge, Flyweight** (share common state; game particles).
### Behavioral
- **Strategy**: swap algorithms at runtime (payment methods, pricing, sorting, routing).
- **Observer / Pub-Sub**: notify dependents on change (event listeners, stock tickers, notifications).
- **State**: behaviour changes with internal state (vending machine, order status, elevator).
- **Command**: encapsulate request as object (undo/redo, task queues).
- **Chain of Responsibility**: pass request along handlers (middleware, logging levels, ATM cash dispenser).
- **Template Method**: skeleton in base class, steps overridden.
- **Iterator, Mediator (chat room), Memento (undo snapshot), Visitor**.

## 4. Strategy pattern sample (Python)
```python
from abc import ABC, abstractmethod
class PaymentStrategy(ABC):
    @abstractmethod
    def pay(self, amount): ...
class UPI(PaymentStrategy):
    def pay(self, amount): print(f"UPI {amount}")
class Card(PaymentStrategy):
    def pay(self, amount): print(f"Card {amount}")
class Checkout:
    def __init__(self, strategy: PaymentStrategy): self.strategy = strategy
    def pay(self, amt): self.strategy.pay(amt)
Checkout(UPI()).pay(500)
```
## 5. Observer sample
```python
class Subject:
    def __init__(self): self._obs = []
    def subscribe(self, o): self._obs.append(o)
    def notify(self, data): [o.update(data) for o in self._obs]
```

## 6. Concurrency in LLD
Thread safety for shared state: locks (`synchronized`, `threading.Lock`), concurrent collections, atomic counters, immutability, avoiding check-then-act races (e.g., seat booking: lock per show/seat or DB unique constraint/optimistic lock), producer-consumer queues, thread pools.

## 7. UML cheat sheet
- Class box: name / fields / methods. `+` public, `-` private, `#` protected.
- Inheritance: hollow triangle arrow. Interface implementation: dashed + hollow triangle. Association: line. Aggregation: hollow diamond. Composition: filled diamond. Dependency: dashed arrow.
- Sequence diagram: lifelines + messages in time order.

## 8. Classic LLD problems (see exercises for requirement lists)
Parking Lot, Elevator, Vending Machine, ATM, Library Management, BookMyShow/Movie ticket booking, Splitwise, Snake & Ladder, Chess, Tic-Tac-Toe, LRU Cache, Rate Limiter, Logger framework, Notification system, Food delivery (Zomato), Ride sharing (Uber), Hotel booking, Cab booking, Stack Overflow, Social media feed, File system, In-memory key-value store, Pub/Sub system, Task scheduler, URL shortener (class level), Text editor with undo.

## 9. Worked example: Parking Lot (outline)
- Entities: `ParkingLot`, `Floor`, `ParkingSpot` (type: compact/large/bike, status), `Vehicle` (Car/Bike/Truck), `Ticket`, `Payment`, `EntryGate/ExitGate`.
- Patterns: Strategy for spot allocation (nearest, cheapest) and pricing (hourly, flat); Factory for vehicles; Singleton for lot; State for spot (free/occupied).
- Key methods: `park(vehicle) -> Ticket`, `unpark(ticket) -> Payment`, `findSpot(vehicleType)`.
- Concurrency: two cars shouldn't get the same spot -> lock/atomic assign.
- Extensibility: add EV charging spots without editing existing logic.
