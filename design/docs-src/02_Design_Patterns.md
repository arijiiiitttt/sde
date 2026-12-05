% Design Patterns
% All 23 Gang-of-Four patterns + modern Java extras, with trade-offs and runnable code
% Book 02 of 12  |  Level: Basic to Intermediate  |  Code: com.sd.lld.patterns
# 1. Why patterns?
A design pattern is a **named, reusable solution to a recurring design problem in a given context**, together with its consequences. Patterns are a shared vocabulary ("use a Strategy here") and a catalogue of trade-offs, not code templates to paste.

> Rule of thumb: introduce a pattern when you feel the *pain* it removes (repeated `switch`, constructor with 9 parameters, tangled notifications). Patterns used for decoration are over-engineering.

| Category | Concern | Patterns |
|---|---|---|
| Creational (6 here) | How objects are created | Singleton, Factory Method, Abstract Factory, Builder, Prototype, Object Pool |
| Structural (7) | How objects are composed | Adapter, Bridge, Composite, Decorator, Facade, Flyweight, Proxy |
| Behavioral (11 + 3 extras) | How objects interact and distribute responsibility | Chain of Responsibility, Command, Interpreter, Iterator, Mediator, Memento, Observer, State, Strategy, Template Method, Visitor (+ Null Object, Specification, Repository/DI) |

## Quick chooser: problem to pattern
| If your problem is... | Use |
|---|---|
| Many algorithms for one job, chosen at runtime | **Strategy** |
| Behaviour depends on lifecycle state | **State** |
| Notify many parties of changes | **Observer** |
| Construction with many optional parameters | **Builder** |
| Decide which subclass to instantiate | **Factory Method** / static factory |
| Families of products that must match | **Abstract Factory** |
| Add behaviour without subclass explosion | **Decorator** |
| Incompatible interface | **Adapter** |
| Simplify a complex subsystem | **Facade** |
| Tree structures, uniform treatment | **Composite** |
| Undo/redo, queue requests | **Command** (+ **Memento** for snapshots) |
| Pass request along handlers | **Chain of Responsibility** |
| Control access / lazy load / log | **Proxy** |
| Share large numbers of similar objects | **Flyweight** |
| Fixed algorithm skeleton, varying steps | **Template Method** |
| New operations on stable class hierarchy | **Visitor** (or sealed + switch) |
| Many-to-many object chatter | **Mediator** |
| Avoid `null` checks | **Null Object** |
| Composable business rules | **Specification** |

# 2. Creational patterns
## 2.1 Singleton (`SingletonPattern.java`)
**Intent**: one instance with global access. **Problem it solves**: shared resources (config, connection pool, registry).
Java variants:
- **Enum singleton**: simplest and safest (serialization and reflection proof).
- **Initialization-on-demand holder**: lazy, thread-safe via class loading, no locks.
- **Double-checked locking**: requires `volatile`, otherwise another thread may see a partially constructed object.

Pitfalls: hidden global state, hard to test, tight coupling, multiple instances across class loaders/JVMs (a "singleton" is per JVM, not per cluster). Prefer **dependency injection with a single-scope bean** and keep the singleton to the composition root.

## 2.2 Factory Method (`FactoryMethodPattern.java`)
**Intent**: define an interface for creating an object, let subclasses decide which class. Creator has `createTransport()`, and template logic `plan()` uses the product.
- **Static factory method** (`List.of`, `Integer.valueOf`) is the everyday variant: named constructors, can cache, can return subtypes.
- Use when the exact class is decided by configuration/input, or you need to centralise creation rules.

## 2.3 Abstract Factory (`AbstractFactoryPattern.java`)
**Intent**: create **families** of related objects that must be used together (DarkButton + DarkCheckbox). The client depends only on `UiFactory`. Good for cross-platform UI, DB dialect families (connection + statement + dialect), cloud provider SDK families.
Trade-off: adding a new *product type* touches every factory; adding a new *family* is easy.

## 2.4 Builder (`BuilderPattern.java`)
**Intent**: separate construction of a complex object from its representation; step-by-step with validation in `build()`.
- Solves the **telescoping constructor** problem and yields immutable objects (`HttpRequest`).
- Required fields go in the builder constructor, optional ones in fluent setters, cross-field validation in `build()`.
- Lombok `@Builder` and records with compact constructors cover simple cases.

## 2.5 Prototype (`PrototypePattern.java`)
**Intent**: create new objects by copying a prototype. Use **copy constructors**, not `Cloneable` (shallow copy trap, broken contract). A **prototype registry** holds pre-configured templates (game enemies, document templates). Remember deep copy for mutable fields.

## 2.6 Object Pool (`ObjectPoolPattern.java`)
**Intent**: reuse expensive objects (DB connections, threads, big buffers). Needs: bounded size, timeout on acquire, safe release (try/finally), validation of returned objects. Real pools: HikariCP, Apache Commons Pool. Do **not** pool cheap objects: the JVM allocates faster than your pool synchronises.

# 3. Structural patterns
## 3.1 Adapter (`AdapterPattern.java`)
Convert one interface into another clients expect. `BankAdapter` turns `makePaymentInCents(long)` into `pay(double dollars)`. Variants: object adapter (composition, preferred) and class adapter (inheritance). JDK: `InputStreamReader`, `Arrays.asList`.

## 3.2 Bridge (`BridgePattern.java`)
Decouple an **abstraction** from its **implementation** so both vary independently (Remote x Device). Turns an M x N class explosion into M + N. Difference from Adapter: Bridge is designed *up front*; Adapter retrofits.

## 3.3 Composite (`CompositePattern.java`)
Tree of part-whole hierarchies treated uniformly: `Node.size()` works on `FileNode` and `Dir`. Used in file systems, UI components, organisation charts, expression trees. Decide where child-management methods live (on the component for transparency, on the composite for safety).

## 3.4 Decorator (`DecoratorPattern.java`)
Attach responsibilities dynamically by wrapping; each decorator implements the same interface and delegates. Avoids subclass explosion (Espresso+Milk+Caramel). JDK: `BufferedInputStream(new FileInputStream(...))`, `Collections.synchronizedList`. Watch: many small wrapper objects, order of wrapping can matter, identity checks break.

## 3.5 Facade (`FacadePattern.java`)
One simple entry point over a complex subsystem (`OrderFacade.placeOrder` orchestrates inventory, payment, shipping). Reduces coupling to the subsystem; does not forbid direct access. Beware of the facade becoming a god class.

## 3.6 Flyweight (`FlyweightPattern.java`)
Share **intrinsic** (immutable, context-free) state among many objects; pass **extrinsic** state from outside. 10,000 trees share 2 `TreeType` objects. JDK: `Integer.valueOf` cache, `String` interning. Use when object count is huge and most state is shareable.

## 3.7 Proxy (`ProxyPattern.java`)
A stand-in controlling access. Kinds:
- **Virtual** (lazy load expensive object), **Protection** (access control), **Remote** (RPC stub), **Caching**, **Logging/AOP**.
- JDK **dynamic proxy** (`java.lang.reflect.Proxy`) creates proxies for interfaces at runtime: the basis of Spring AOP, transactions (`@Transactional`) and mock libraries.
Proxy vs Decorator: same shape, different intent (control access vs add behaviour). Proxy vs Adapter: proxy keeps the same interface.

# 4. Behavioral patterns
## 4.1 Chain of Responsibility (`ChainOfResponsibilityPattern.java`)
Pass a request along a chain until a handler processes it (approval levels, ATM note dispensers, servlet filters, middleware, logging levels). Decouples sender from receiver. Risk: request falls off the end unhandled; debugging long chains.

## 4.2 Command (`CommandPattern.java`)
Encapsulate a request as an object: parameterise, queue, log, **undo/redo**. `Command.execute()/undo()`, `History` with two stacks. Used in editors, job queues, transactional systems, macro recording, GUI actions. Pairs with **Memento** when undo needs a snapshot instead of an inverse operation.

## 4.3 Interpreter (`InterpreterPattern.java`)
Represent a small grammar as a class hierarchy (AST) and evaluate it. We implement a recursive-descent parser for `2 + 3 * 4` with precedence. Use only for small DSLs (rules engines, filters, regex-like matchers). For large languages, use parser generators.

## 4.4 Iterator (`IteratorPattern.java`)
Traverse a collection without exposing its internals. Java's `Iterable`/`Iterator` is built-in; implement it for custom structures (in-order tree traversal using an explicit stack). Beware **fail-fast** (`ConcurrentModificationException`) vs **weakly consistent** (concurrent collections) iterators.

## 4.5 Mediator (`MediatorPattern.java`)
Objects communicate through a hub instead of N^2 direct references (chat room, air-traffic control, UI dialogs, event buses, workflow orchestrators). Reduces coupling between colleagues but centralises complexity in the mediator.

## 4.6 Memento (`MementoPattern.java`)
Capture and restore an object's internal state without violating encapsulation: originator creates opaque snapshots, caretaker stores them. Used for undo, checkpoints, transaction rollback. Cost: memory per snapshot; consider incremental diffs.

## 4.7 Observer (`ObserverPattern.java`)
One-to-many dependency: when the subject changes, observers are notified. Implementation tips: return an **unsubscribe handle** to avoid leaks (lapsed listener problem), iterate over a **copy** so observers can unsubscribe during notification, decide sync vs async delivery, define ordering and error isolation. Evolved forms: event bus, reactive streams (`Flow`), pub/sub brokers (Book 06).

## 4.8 State (`StatePattern.java`)
Object behaviour changes when its state changes; each state is an object that decides the next state. Eliminates large `switch(state)` blocks and makes illegal transitions explicit. Alternatives: enum with transition table (compact), state machine libraries. See `VendingMachine`, `FoodDelivery`, `TrafficSignal`.

## 4.9 Strategy (`StrategyPattern.java`)
A family of interchangeable algorithms behind an interface, selected at runtime (routing: fastest/shortest/balanced; pricing; compression; payment). In modern Java a strategy is often just a **lambda** (`RouteStrategy FASTEST = (km, min) -> min`). Strategy vs State: Strategy is chosen by the client, State transitions itself.

## 4.10 Template Method (`TemplateMethodPattern.java`)
Skeleton algorithm in a base class with `final` template method, subclass implements steps, optional **hooks** have defaults ("Hollywood principle": don't call us, we'll call you). JDK: `AbstractList`, `HttpServlet.doGet`, `InputStream.read(byte[])`. Prefer Strategy when you want runtime variation without inheritance.

## 4.11 Visitor (`VisitorPattern.java`)
Add new operations to a stable class hierarchy without modifying it, via **double dispatch** (`shape.accept(visitor)` then `visitor.visit(circle)`). Trade-off: adding a new element type forces every visitor to change. **Java 21 alternative**: sealed interfaces + pattern-matching `switch` give exhaustiveness checking with far less code (see `area(Sh)` in the demo).

## 4.12 Extras used constantly in real code
- **Null Object** (`NullObjectPattern`): a no-op implementation instead of `null` (`Logger NOOP`). Removes null checks; careful not to hide errors.
- **Specification** (`SpecificationPattern`): composable predicates with `and/or/not`; ideal for search filters and validation rules.
- **Repository + Dependency Injection** (`DependencyInjectionAndRepository`): hide persistence behind an interface; wire in a composition root; inject `Clock` for determinism.
- **Dependency Injection** types: constructor (preferred), setter, interface; avoid service locator.
- **Object Mother / Test Data Builder**: Builder for tests.
- **Event Bus / Pub-Sub**: observer at system scale.
- **Unit of Work, Data Mapper, Active Record**: persistence patterns (enterprise).

# 5. Pattern comparisons (interview favourites)
| Pair | Difference |
|---|---|
| Strategy vs State | Strategy: client picks algorithm, states unaware of each other. State: states know successors and drive transitions. |
| Decorator vs Proxy | Decorator adds behaviour (stackable); Proxy controls access (usually one layer). |
| Adapter vs Facade | Adapter converts one interface; Facade simplifies many. |
| Adapter vs Bridge | Adapter retrofits existing incompatible code; Bridge is designed to let two hierarchies vary. |
| Factory Method vs Abstract Factory | One product via inheritance vs families of products via composition. |
| Command vs Strategy | Command = a request (who/what/when, undoable); Strategy = how to compute. |
| Observer vs Mediator | Observer: broadcast, subject unaware of who listens. Mediator: centralised coordination of known colleagues. |
| Template Method vs Strategy | Inheritance (compile time) vs composition (runtime). |
| Composite vs Decorator | Composite: many children, same interface. Decorator: one wrapped child adding behaviour. |
| Flyweight vs Singleton | Many shared immutable instances keyed by state vs exactly one instance. |
| Builder vs Factory | Builder: step-wise construction of one complex object. Factory: which class to create. |

# 6. Patterns in the JDK and frameworks
| Pattern | Where you have already used it |
|---|---|
| Singleton | `Runtime.getRuntime()`, Spring beans (default scope) |
| Factory Method | `Calendar.getInstance()`, `List.of`, `NumberFormat.getInstance()` |
| Builder | `StringBuilder`, `Stream.Builder`, `HttpClient.newBuilder()`, `ProcessBuilder` |
| Prototype | `Object.clone()` (discouraged) |
| Adapter | `Arrays.asList`, `InputStreamReader` |
| Decorator | `BufferedReader`, `Collections.unmodifiableList` |
| Proxy | `java.lang.reflect.Proxy`, Spring AOP, Hibernate lazy loading |
| Facade | `javax.faces.context.FacesContext`, SLF4J |
| Flyweight | `Integer.valueOf`, `String.intern` |
| Composite | `java.awt.Container`, DOM `Node` |
| Iterator | `java.util.Iterator`, `for-each` |
| Observer | `PropertyChangeListener`, `Flow.Subscriber`, Spring `ApplicationEvent` |
| Command | `Runnable`, `Callable`, `ExecutorService.submit` |
| Strategy | `Comparator`, `Collections.sort`, `ThreadPoolExecutor.RejectedExecutionHandler` |
| Template Method | `AbstractMap`, `HttpServlet`, `JdbcTemplate` |
| Chain of Responsibility | Servlet `Filter` chain, Spring Security filters, `Logger` handlers |
| State | `Thread.State` (informal), workflow engines |
| Visitor | `FileVisitor` (`Files.walkFileTree`), annotation processors |
| Memento | Serialization-based checkpoints |
| Mediator | `java.util.Timer`, `ExecutorService` (decouples submitters and workers) |

# 7. Anti-patterns to recognise
| Anti-pattern | Description | Better |
|---|---|---|
| God Object | One class knows and does everything | Split by responsibility |
| Singleton abuse | Global mutable state | DI with scoped beans |
| Anemic domain model | Entities only hold data; logic in services | Put behaviour where data lives |
| Spaghetti code | Tangled control flow | Layering, small functions |
| Golden hammer | Using one pattern/technology everywhere | Choose by problem |
| Premature optimisation / abstraction | Complexity before need | YAGNI, measure |
| Service locator | Hidden dependencies | Constructor injection |
| Over-engineered factories | Factory of factories for 2 classes | Plain constructor |
| Copy-paste programming | Duplicated logic diverges | Extract and reuse |
| Magic numbers/strings | Unnamed constants | Enums, constants |
| Leaky abstraction | Implementation details seep through the API | Redesign boundary |
| Lava flow | Dead code nobody dares remove | Delete with tests |

# 8. Modern Java language features that change pattern implementations
- **Lambdas / functional interfaces**: Strategy, Command, Observer, Template Method callbacks collapse into one-liners.
- **Records**: value objects, DTOs, Flyweight keys, Specification inputs.
- **Sealed classes + pattern matching `switch`**: Visitor/State alternatives with compile-time exhaustiveness.
- **Enums with behaviour**: strategy/state in compact form.
- **Default methods**: Template Method and mix-ins in interfaces (`Spec.and`).
- **`Optional`**, **streams**: Null Object / Iterator alternatives.
- **Virtual threads** (Java 21): change Object Pool/thread-pool decisions for blocking I/O.

# 9. Exercises
1. Convert the `RouteStrategy` demo to an enum-based strategy with a `ToIntBiFunction` field.
2. Add an `Undo` stack of `Memento` to `CommandPattern.Editor` for non-invertible commands.
3. Implement `Observer` with weak references to avoid the lapsed-listener leak.
4. Replace `VisitorPattern` with sealed types for three new shapes and compare the diff size.
5. Build a validation pipeline using Specification + Chain of Responsibility returning *all* failures.
6. Identify three patterns in the code of `RaftConsensus` or `ApiGateway`.

# 10. Where to go next
Book 04 uses these patterns in context (for example Strategy in `ParkingLot` fees and `RideSharing` matching, State in `VendingMachine`, Command in editors, Chain of Responsibility in `AtmMachine`). Outside reading: *Design Patterns* (Gamma et al.), *Head First Design Patterns*, *Refactoring to Patterns* (Kerievsky), refactoring.guru.
