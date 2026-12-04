# Design Patterns in Java

`Patterns.java` (run `java -ea Patterns.java`) contains Singleton (enum + double-checked), Factory Method, Abstract Factory, Builder, Prototype, Adapter, Decorator, Facade, Proxy, Composite, Flyweight, Bridge, Strategy, Observer, Command, State (enum with abstract method), Chain of Responsibility, Template Method, Memento, Mediator, Iterator, Visitor (with records).

## Where you already use them in the JDK / Spring
| Pattern | Example |
|---|---|
| Singleton | `Runtime.getRuntime()`, Spring beans (default scope) |
| Factory | `Calendar.getInstance()`, `List.of()`, `NumberFormat.getInstance()` |
| Builder | `StringBuilder`, `HttpRequest.newBuilder()`, Lombok `@Builder` |
| Decorator | `BufferedReader(new FileReader(..))`, `Collections.unmodifiableList` |
| Adapter | `Arrays.asList`, `InputStreamReader` |
| Proxy | Spring AOP / `@Transactional`, `java.lang.reflect.Proxy` |
| Strategy | `Comparator`, `ExecutorService` rejection policies |
| Observer | `PropertyChangeListener`, Spring events, Reactive streams |
| Iterator | `Iterable` / `Iterator` |
| Template Method | `AbstractList`, Spring `JdbcTemplate` |
| Chain of Responsibility | Servlet filters, Spring Security filter chain |
| Command | `Runnable`, `Callable` |
| Composite | Swing components, `File` trees |
