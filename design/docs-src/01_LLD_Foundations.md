% LLD Foundations
% Object-oriented design, SOLID, UML, and clean design in Java
% Book 01 of 12  |  Level: Basic  |  Code: com.sd.lld.basics
# 1. What is Low-Level Design?
Low-Level Design (LLD) turns requirements into **classes, interfaces, relationships, and method contracts** that are correct, readable, testable, and easy to extend. High-Level Design decides *which services and databases exist*; LLD decides *how the code inside one service is structured*.

A good LLD has these properties:
- **Correct**: handles edge cases, invariants always hold.
- **Extensible**: new requirements add code instead of editing stable code (Open/Closed).
- **Cohesive and loosely coupled**: each class has one purpose; classes depend on abstractions.
- **Testable**: dependencies are injectable (clock, random, IO).
- **Thread-safe where needed**: shared mutable state is protected or avoided.
- **Simple**: no pattern is used unless it removes a real problem.

## 1.1 The LLD interview/process template
1. **Clarify requirements** (5 min): actors, core use cases, out-of-scope, scale hints (single JVM? thousands of objects?).
2. **Identify entities** (nouns): candidate classes. **Identify behaviours** (verbs): candidate methods.
3. **Define relationships**: is-a (inheritance), has-a (composition/aggregation), uses (dependency).
4. **Draw class diagram** and list invariants.
5. **Choose patterns only where they pay**: Strategy for varying algorithms, State for lifecycle, Observer for events, Factory for creation variants.
6. **Write the core flow in code** (happy path first), then edge cases and concurrency.
7. **Discuss extensions**: what changes if requirement X is added?

> Tip: Start with interfaces for what varies, concrete classes for what does not. Name classes after domain concepts, not patterns (`FeePolicy`, not `FeeStrategyImpl`).

# 2. The four pillars of OOP
Code: `OopPillars.java`.

## 2.1 Encapsulation
Bundle state with behaviour and hide representation. Callers use methods that enforce **invariants** (a balance never goes negative) instead of touching fields.
- Make fields `private`, expose the minimum API.
- Validate in constructors and mutators; fail fast with clear exceptions.
- Prefer immutable objects (see Section 8) because they cannot be corrupted.

## 2.2 Abstraction
Expose *what* an object does, hide *how*. In Java: interfaces, abstract classes, records for pure data. A caller of `Shape.area()` does not care about the formula.

## 2.3 Inheritance
"is-a" reuse. Powerful but creates tight coupling between parent and child. Guidelines:
- Use inheritance for true subtype relationships and shared template behaviour (Template Method).
- Keep hierarchies shallow (2-3 levels).
- Make classes `final` unless designed for extension. Document the extension contract.
- Prefer **composition** when you only want to reuse code.

## 2.4 Polymorphism
One interface, many behaviours.
- **Subtype (runtime) polymorphism**: method resolved by the actual object (`animal.speak()`).
- **Parametric polymorphism**: generics (`List<T>`).
- **Ad hoc (compile-time)**: method overloading. Overloads are chosen by static type, a frequent interview trap.

## 2.5 Composition over inheritance
A `Car` *has an* `Engine` and delegates. You can swap the engine at runtime (see `Car.swap`). Inheritance cannot change at runtime. This is the basis of Strategy, Decorator, State, and Bridge.

| Aspect | Inheritance | Composition |
|---|---|---|
| Relationship | is-a | has-a |
| Binding time | Compile time | Runtime (swappable) |
| Coupling | Tight (fragile base class) | Loose |
| Reuse granularity | Whole class | Single behaviour |
| Testing | Hard to isolate | Easy with fakes |

# 3. Relationships and UML
## 3.1 Class diagram notation
| Relationship | Meaning | Lifetime | Example | Java shape |
|---|---|---|---|---|
| Association | A knows B | independent | Teacher - Student | field reference |
| Aggregation | A has B (shared) | B outlives A | Team - Player | list of references passed in |
| Composition | A owns B | B dies with A | House - Room | field created inside A |
| Dependency | A uses B temporarily | method scope | Service uses Logger | parameter/local variable |
| Inheritance | A is-a B | n/a | Dog extends Animal | `extends` |
| Realization | A implements B | n/a | ArrayList implements List | `implements` |

## 3.2 Text diagram example (Parking Lot)
```
 ParkingLot 1 ------ * Spot  (composition)
 ParkingLot 1 ------ * Ticket (association)
 ParkingLot ..> FeePolicy  (dependency, injected)
 FeePolicy <|.. HourlyFee   (realization)
 Ticket * ------ 1 Spot
```
## 3.3 Sequence diagrams
Use them for flows involving 3+ collaborators: `Client -> Controller -> Service -> Repository -> DB`. Draw lifelines left to right, solid arrows for calls, dashed for returns, boxes for alt/loop.

## 3.4 State diagrams
Use them for anything with a lifecycle (order, elevator, vending machine, traffic signal). List states, events, guards, and actions, then implement with the State pattern or an enum + transition table. See `StatePattern`, `VendingMachine`, `FoodDelivery`.

# 4. SOLID in depth
Code: `Solid.java` (each principle with violation described and fix implemented).

## 4.1 S: Single Responsibility Principle
A class should have **one reason to change** (one actor whose needs drive it). `Invoice` that computes totals, prints PDFs, and writes SQL has three reasons to change.
- Smell: class name with "And" or "Manager", methods that don't use most fields (low cohesion), huge classes.
- Fix: split into `Invoice` (data), `InvoicePrinter`, `InvoiceRepository`.
- Caution: SRP is about *change axes*, not "one method per class".

## 4.2 O: Open/Closed Principle
Open for extension, closed for modification. Adding a new discount must not require editing the checkout `if/else` chain.
- Fix: `DiscountPolicy` interface; each rule is a class (`Festival` was added without touching `checkout`).
- Tools: Strategy, Decorator, Template Method, plugins, dependency injection.
- Smell: `switch (type)` repeated in several places.

## 4.3 L: Liskov Substitution Principle
Objects of a subtype must be usable wherever the base type is expected **without breaking correctness**.
- Classic violation: `Penguin extends Bird` where `Bird.fly()` exists. Callers calling `fly()` on all birds crash.
- Rules: don't strengthen preconditions, don't weaken postconditions, preserve invariants, don't throw new unchecked exceptions, keep behaviour consistent with base contract.
- Rectangle/Square problem: `Square.setWidth` changing height breaks Rectangle's contract. Prefer immutable shapes or separate types.
- Fix: model capabilities with interfaces (`FlyingBird`).

## 4.4 I: Interface Segregation Principle
Clients must not depend on methods they do not use. Split fat interfaces (`Worker { work(); eat(); }`) into role interfaces (`Workable`, `Eatable`).
- Benefit: fewer unnecessary dependencies, easier mocking, easier implementation.

## 4.5 D: Dependency Inversion Principle
High-level modules should not depend on low-level modules; both depend on abstractions. `AlertService` receives a `MessageSender` rather than constructing `SmtpClient`.
- DI (dependency injection) is the technique; DIP is the principle; IoC container (Spring) is a tool.
- Constructor injection is preferred: dependencies are explicit and fields can be `final`.

## 4.6 SOLID cheat table
| Principle | Smell | Typical fix | Pattern helpers |
|---|---|---|---|
| SRP | God class | Split by actor/change axis | Facade, Repository |
| OCP | Repeated `switch` on type | Polymorphism | Strategy, Decorator, Visitor |
| LSP | `instanceof` checks, overridden methods that throw | Re-model hierarchy | Composition |
| ISP | Empty method implementations | Role interfaces | Adapter |
| DIP | `new ConcreteDep()` inside business logic | Inject interface | Factory, DI |

# 5. Other design principles
- **DRY** (Don't Repeat Yourself): one authoritative source for each piece of knowledge. Duplicate code is okay *briefly* if the duplicates may evolve differently (wrong abstraction costs more than duplication).
- **KISS**: simplest design that works.
- **YAGNI**: do not build for hypothetical futures.
- **Law of Demeter** (principle of least knowledge): talk to friends only. Avoid `a.getB().getC().doX()`; add `a.doX()`.
- **Tell, Don't Ask**: tell objects what to do instead of pulling their state and deciding outside.
- **Separation of Concerns**: UI, business logic, persistence in different layers.
- **Favor immutability**, **fail fast**, **program to interfaces**, **encapsulate what varies**.
- **Principle of Least Astonishment**: APIs behave as callers expect.
- **High cohesion, low coupling**: the two meta-goals behind everything.

## 5.1 GRASP patterns (responsibility assignment)
| GRASP | Question it answers |
|---|---|
| Information Expert | Who should do it? The class that has the data. |
| Creator | Who creates object X? The class that contains/aggregates/closely uses X. |
| Controller | Who handles system events? A use-case controller, not UI. |
| Low Coupling / High Cohesion | Evaluate alternatives by these. |
| Polymorphism | Handle variations by polymorphic operations, not conditionals. |
| Pure Fabrication | Invent a class (e.g., Repository) to keep cohesion. |
| Indirection | Add an intermediary to decouple (Adapter, Mediator). |
| Protected Variations | Wrap unstable points behind stable interfaces. |

# 6. Designing good classes and APIs
## 6.1 Naming
Classes = nouns (`ParkingLot`), methods = verbs (`park`), booleans = predicates (`isFull`). Avoid abbreviations, avoid generic names (`Manager`, `Helper`, `Util`) that attract unrelated code.

## 6.2 Method design
- Small methods (one level of abstraction), few parameters (3 or fewer; use a parameter object or builder beyond that).
- No boolean flag parameters that switch behaviour (split into two methods).
- Return `Optional` for "may be absent"; never return `null` collections (return empty).
- Command-query separation: methods either change state or return data, not both (exceptions exist, e.g., `Deque.pop`).

## 6.3 Exceptions
- Checked exceptions for recoverable conditions callers must handle; unchecked for programming errors/invariant violations.
- Never swallow exceptions silently; wrap with context (`new IllegalStateException("...", cause)`).
- Define a small domain exception hierarchy (`InsufficientFundsException extends DomainException`).
- Validate arguments at the boundary (`Objects.requireNonNull`, range checks).

## 6.4 equals, hashCode, toString
If you override `equals`, override `hashCode` (equal objects must have equal hash codes). Use **records** for value objects: they generate both. Mutable fields in hash keys cause lost map entries.

## 6.5 Enums and value objects
Use enums for closed sets (`VehicleType`), and give them behaviour (see `ChessGame.Type` with abstract method per piece). Wrap primitives in value types (`Money`, `Email`) to prevent mixing units and centralize validation. Never use `double` for money: use `long` minor units or `BigDecimal`.

## 6.6 Generics essentials
- PECS: *Producer Extends, Consumer Super* (`List<? extends Number>` to read, `List<? super Integer>` to write).
- Avoid raw types. Prefer generic methods to casts. Type erasure means no `new T[]` (see `CustomHashMap`/`SkipList` for workarounds).

# 7. Layering and project structure
```
 controller / API   -> parses input, calls service, maps result (no business rules)
 service / domain   -> business rules, orchestration, transactions
 repository / DAO   -> persistence abstraction (interface in domain, impl in infra)
 model / entity     -> data + invariants
```
- Depend inward: domain knows nothing of web or DB frameworks (Hexagonal/Clean architecture).
- Wire dependencies in one **composition root** (`main`), see `DependencyInjectionAndRepository`.
- DTOs at boundaries; entities inside. Do not leak persistence entities into API responses.

# 8. Immutability and value objects
Code: `Immutability.java`. An immutable object never changes after construction, so it is **inherently thread-safe**, safe as a map key, and easy to reason about.
Rules for an immutable class: `final` class, `private final` fields, no setters, defensive copies of mutable inputs and outputs (`List.copyOf`), validate in the constructor. Java records do most of it automatically; they are shallowly immutable (a `List` field is still mutable unless copied).
- "Wither" methods return modified copies (`point.withX(5)`).
- Cost: allocation. Usually negligible; measure before optimising.

# 9. Testing for design quality
A class that is hard to test is badly designed. Testability techniques used throughout the code base:
- **Inject time**: `LongSupplier clock` (see `ParkingLot`, `RateLimiters`, `CircuitBreaker`), so tests advance time instantly.
- **Inject randomness**: `Random(seed)` or `IntSupplier dice` (`SnakeAndLadder`).
- **Inject IO** behind interfaces (`Channel`, `Appender`, `Db`).
- **Test behaviour, not implementation**; one assertion theme per test.
- **Property checks**: conservation of money in `WalletLedger`, "result equals brute force" in `QuadTree` and `ProximityService`.
- Test doubles: stub (canned answers), fake (working lightweight impl), mock (verifies calls), spy.

# 10. Refactoring and code smells
| Smell | Why bad | Refactoring |
|---|---|---|
| Long method | Hard to understand | Extract Method |
| Large class | Multiple responsibilities | Extract Class |
| Switch on type code | Violates OCP | Replace Conditional with Polymorphism |
| Feature envy | Method uses another class's data | Move Method |
| Primitive obsession | Strings/ints for domain concepts | Introduce Value Object |
| Shotgun surgery | One change touches many classes | Move/Inline to consolidate |
| Divergent change | One class changes for many reasons | Split by responsibility |
| Data clumps | Same params travel together | Parameter Object |
| Speculative generality | Unused abstraction | Inline/Delete (YAGNI) |
| God object | Everything depends on it | Decompose by cohesion |
| Temporal coupling | Methods must be called in order | Builder / enforce in constructor |

# 11. Common LLD interview traps
1. Starting to code before clarifying requirements.
2. Overusing patterns; an `AbstractSingletonProxyFactoryBean` impresses nobody.
3. Mutable shared state without discussing threads.
4. Ignoring invalid states (can a ticket be used twice? can a seat be double booked?).
5. Floating-point money.
6. God `Manager` class holding all logic.
7. No extension story: "how would you add a new vehicle type / payment method?"
8. Not defining invariants and failure behaviour.

# 12. Exercises
1. Refactor a class with `if (type.equals("PDF")) ... else if ("CSV")` into polymorphism. Count lines changed when adding "XML".
2. Find an LSP violation in a standard library class (hint: `Collections.unmodifiableList` and `List.add`).
3. Design a `Money` value object with currency, addition, allocation of cents without losing a cent (see `Splitwise.EQUAL`).
4. Make a class immutable and prove it with a test that mutates the original input list.
5. Draw a class diagram for a library system; then implement it and compare with `LibraryManagement`.

# 13. Where to go next
Book 02 (design patterns) gives you the vocabulary for recurring solutions; Book 04 applies everything to 29 full problems. Recommended outside reading: *Effective Java* (Bloch), *Clean Architecture* (Martin), *Domain-Driven Design* (Evans), *Refactoring* (Fowler), *Head First Design Patterns*.
