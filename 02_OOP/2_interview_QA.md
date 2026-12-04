# OOP - Interview Questions & Answers

**Q1. Explain the four pillars with a real example.**
Bank account: *encapsulation* - balance private, changed only via deposit/withdraw. *Abstraction* - `PaymentMethod` interface hides card/UPI details. *Inheritance* - `SavingsAccount extends Account`. *Polymorphism* - `account.calculateInterest()` behaves differently for each subtype.

**Q2. Abstract class vs interface - when to use which?**
Interface for a capability/contract that unrelated classes can share (Comparable, Runnable). Abstract class when subclasses share state/behaviour and have an is-a relationship.

**Q3. Why prefer composition over inheritance?**
Inheritance creates tight coupling (fragile base class), breaks encapsulation, and is static. Composition is flexible (swap behaviour at runtime), easier to test.

**Q4. Overloading vs overriding?** Compile-time vs runtime polymorphism (see concepts).

**Q5. Can we override static or private methods?** No. Static methods are hidden, not overridden; private are not visible to subclasses.

**Q6. What is the diamond problem?** Ambiguity when a class inherits from two classes that share a common base. Java avoids with single class inheritance (interfaces with default methods require explicit resolution); C++ uses virtual inheritance; Python uses MRO (C3 linearization).

**Q7. What is a virtual function/vtable?** Per-class table of function pointers used for runtime dispatch.

**Q8. Shallow vs deep copy?** See concepts - shallow copies references, deep clones nested objects.

**Q9. `==` vs `equals()`; why override hashCode with equals?** Contract: equal objects must have equal hash codes, otherwise HashMap/HashSet break.

**Q10. What is immutability and why useful?** State can't change after construction -> thread safe, safe to share/cache, simpler reasoning. Example: String, `final` fields, frozen dataclasses.

**Q11. What are SOLID principles?** Single Responsibility, Open/Closed, Liskov, Interface Segregation, Dependency Inversion (details + examples in LLD).

**Q12. What is dependency injection / inversion of control?** Dependencies are supplied from outside (constructor/setter) rather than constructed internally. IoC containers (Spring) automate. Benefit: loose coupling, mockable tests.

**Q13. What is a design pattern? Name some.** Reusable solution to a recurring design problem. Creational (Singleton, Factory, Builder), Structural (Adapter, Decorator, Facade, Proxy), Behavioral (Observer, Strategy, Command, State).

**Q14. Checked vs unchecked exceptions?** Checked must be declared/handled at compile time (IOException); unchecked (RuntimeException) represent programming errors.

**Q15. What does `final`/`const` mean?** Final variable can't be reassigned; final method can't be overridden; final class can't be extended.

**Q16. What is method hiding vs overriding?** Static method in subclass with same signature hides parent's static method.

**Q17. How does garbage collection work?** Reachability from GC roots; mark-and-sweep, generational (young/old) collection; compaction. Reference counting (Python) + cycle collector.

**Q18. Stack vs heap memory?** See concepts. Stack overflow = deep recursion; OutOfMemory = heap exhausted.

**Q19. Pass by value or reference in Java/Python/JS?** Always by value of the reference; mutating an object inside a function is visible outside, reassigning the parameter is not.

**Q20. What is the GIL in Python?** Global Interpreter Lock lets only one thread execute Python bytecode at a time in CPython; use multiprocessing or async for CPU/IO parallelism.

**Q21. What is a closure?** Function that captures variables from its enclosing scope even after the outer function returned.

**Q22. Interface default methods / why were they added?** To evolve interfaces without breaking implementers.

**Q23. What is polymorphism in terms of Liskov?** Subtypes must be usable wherever the base type is expected without altering correctness (don't strengthen preconditions, don't throw unexpected exceptions).

**Q24. What is coupling and cohesion?** Coupling: dependency between modules (want low). Cohesion: how related a module's responsibilities are (want high).

**Q25. Singleton - how to make it thread-safe?** Eager init, double-checked locking with `volatile`, static holder idiom, or enum singleton (Java). Downsides: global state, hard to test.
