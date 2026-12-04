# Design Patterns - Code + Cheat Notes

`patterns.py` contains runnable minimal examples of: Singleton, Factory, Builder, Prototype, Adapter, Decorator, Facade, Proxy, Composite, Strategy, Observer, Command, State, Chain of Responsibility, Template Method, Memento, Mediator, Iterator.

## Quick selector
| Problem you have | Pattern |
|---|---|
| Need exactly one shared instance | Singleton (but prefer DI scope) |
| Which class to instantiate depends on input | Factory / Abstract Factory |
| Object has many optional params | Builder |
| Copy existing object cheaply | Prototype |
| Incompatible interface | Adapter |
| Add features dynamically, stackable | Decorator |
| Simplify a complex subsystem | Facade |
| Control access / lazy / cache | Proxy |
| Tree of part-whole objects | Composite |
| Swap algorithms | Strategy |
| Notify many on change | Observer |
| Undo/redo, queue actions | Command |
| Behaviour depends on state | State |
| Pipeline of handlers | Chain of Responsibility |
| Same skeleton, different steps | Template Method |
| Snapshot/restore | Memento |
| Many-to-many communication via hub | Mediator |
| Traverse without exposing structure | Iterator |

## Anti-patterns to name in interviews
God object, spaghetti code, singleton abuse, premature optimization, copy-paste programming, magic numbers, anemic domain model, golden hammer, shotgun surgery.

## Exercise
For each pattern: (1) find one real example in a library you use (Java IO = Decorator, Express middleware = Chain of Responsibility, React hooks/Redux = Observer, `Collections.sort(cmp)` = Strategy, JDBC drivers = Adapter/Factory). (2) Write a 2-minute explanation with a UML sketch. (3) Refactor a messy if/else code sample using the right pattern.
