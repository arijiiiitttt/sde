# OOP & Programming Fundamentals - Concepts

## 1. Four pillars
- **Encapsulation**: bundle data + methods, hide internals (private fields, public API). Benefit: invariants protected, easier change.
- **Abstraction**: expose *what*, hide *how* (interfaces/abstract classes).
- **Inheritance**: "is-a" reuse of behaviour. Prefer composition ("has-a") over inheritance when relationship is not truly is-a.
- **Polymorphism**: same interface, different behaviour. *Compile-time* (overloading, generics) vs *runtime* (overriding via dynamic dispatch / vtable).

## 2. Class vs object, constructor, static
- Class = blueprint; object = instance. Constructor initializes state. Static members belong to the class, not the instance.
- Copy constructor / shallow vs deep copy: shallow copies references; deep copies referenced objects too.

## 3. Abstract class vs interface
| | Abstract class | Interface |
|---|---|---|
| State (fields) | yes | constants only (Java) |
| Constructors | yes | no |
| Multiple inheritance | no (single) | a class can implement many |
| Use | shared base behaviour + partial implementation | contract / capability |

## 4. Overloading vs overriding
Overloading: same name, different params, resolved at compile time. Overriding: subclass redefines parent's method, resolved at runtime.

## 5. Access modifiers
private (class), protected (class+subclass(+package)), public (everywhere), default/package (Java).

## 6. Composition, aggregation, association
- Association: uses-a. Aggregation: has-a, child can exist independently (Team-Player). Composition: has-a, child dies with parent (House-Room).

## 7. SOLID (see LLD folder for examples)
S single responsibility, O open/closed, L Liskov substitution, I interface segregation, D dependency inversion.

## 8. Other key concepts
- **Coupling vs cohesion**: aim for low coupling, high cohesion.
- **Dependency injection**: pass dependencies in rather than creating inside -> testability.
- **Immutability**: immutable objects are thread-safe, cacheable (String in Java).
- **Exceptions**: checked vs unchecked (Java); try/catch/finally; never swallow exceptions silently; fail fast; custom exceptions.
- **Generics**: type-safe reuse; type erasure in Java.
- **Garbage collection**: automatic memory reclamation (mark-and-sweep, generational). Memory leaks still possible via lingering references.
- **Stack vs heap**: stack = local vars/call frames, fast, auto-freed; heap = dynamically allocated objects, GC-managed.
- **Pass by value vs reference**: Java/JS/Python pass object references *by value*.
- **Equality**: `==` identity vs `.equals()` value; override `hashCode` whenever overriding `equals`.
- **Deadlock/threads basics** -> see OS.
- **Functional programming basics**: pure functions, immutability, higher-order functions, map/filter/reduce, closures.

## 9. Language quick notes (know at least one deeply)
**Java**: JVM/JRE/JDK, String pool, HashMap internals, collections hierarchy, `final/finally/finalize`, `synchronized`, streams, Optional, records.
**Python**: GIL, mutable default args trap, list comprehension, generators, decorators, `__init__`, duck typing, `is` vs `==`.
**JavaScript**: see 10_Web_FullStack.
**C++**: RAII, pointers vs references, virtual functions/vtable, smart pointers, rule of 3/5.
