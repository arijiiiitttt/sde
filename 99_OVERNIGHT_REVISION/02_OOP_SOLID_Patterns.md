# OOP, SOLID & Patterns at a glance

**4 pillars:** Encapsulation (hide data) | Abstraction (hide complexity) | Inheritance (is-a reuse) | Polymorphism (one interface, many forms; overload=compile time, override=runtime).
**Abstract class** = shared state + partial code, single inheritance. **Interface** = contract, multiple implementation.
**Composition > inheritance.** Association (uses) < Aggregation (has, independent life) < Composition (has, dies together).
**Equals/hashCode contract:** equal objects => equal hash.
**Immutability** => thread-safe. **DI** => loose coupling + testable. **Coupling low, cohesion high.**
**Pass by value of reference.** Shallow vs deep copy. Stack (frames, locals) vs heap (objects, GC).

## SOLID in one line each
S: one reason to change | O: extend, don't modify | L: subtype substitutable | I: small interfaces | D: depend on abstractions.

## Patterns cheat table
| Pattern | Use when | Example |
|---|---|---|
| Singleton | exactly one instance | config, logger |
| Factory | creation logic hidden | NotificationFactory |
| Builder | many optional params | HttpRequest.builder() |
| Adapter | incompatible interfaces | legacy payment API |
| Decorator | add behaviour dynamically | coffee add-ons, IO streams |
| Facade | simplify subsystem | OrderFacade |
| Proxy | control access/lazy/cache | auth proxy |
| Strategy | swap algorithm | pricing, payment, routing |
| Observer | notify on change | events, pub/sub |
| State | behaviour per state | vending machine, order status |
| Command | encapsulate action | undo/redo, queue |
| Chain of Responsibility | pipeline of handlers | middleware, ATM notes |
| Template Method | fixed skeleton, variable steps | data import pipeline |

## Top mistakes
Inheritance for code reuse only; god classes; static/global state; switch on type; forgetting thread safety in singletons.
