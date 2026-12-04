# Java Deep Dive (concepts + interview Q&A)

## JVM, JRE, JDK
JDK = JRE + dev tools (javac). JRE = JVM + libraries. JVM runs bytecode; JIT compiles hot methods. **Memory areas:** heap (young: Eden + S0/S1, old gen), metaspace (class metadata), thread stacks, PC registers, native stack. **GC:** mark-sweep-compact; generational; collectors: Serial, Parallel, G1 (default), ZGC/Shenandoah (low pause). `OutOfMemoryError` (heap/metaspace), `StackOverflowError` (deep recursion).
**Class loading:** bootstrap -> platform -> application; parent delegation.

## Core language
- Primitives (byte, short, int, long, float, double, char, boolean) vs wrappers; autoboxing; `Integer` cache -128..127 (`==` pitfall).
- **String**: immutable, String pool; `new String("a")` creates a new object; `intern()`; `StringBuilder` (not thread-safe, fast) vs `StringBuffer` (synchronized).
- `final` (variable/method/class), `finally` (always runs except System.exit/crash), `finalize` (deprecated).
- `static` init order: static blocks -> instance blocks -> constructor; parent before child.
- Inner / nested / anonymous / local classes; lambdas + functional interfaces (`Function, Predicate, Consumer, Supplier, BiFunction`); method references; **Streams** (`map/filter/reduce/collect/groupingBy`, lazy, terminal ops); `Optional`; records, sealed classes, `var`; text blocks; switch expressions.
- Exceptions: checked vs unchecked; try-with-resources (`AutoCloseable`); custom exceptions; don't catch `Throwable`.
- Generics: type erasure, bounded types `<T extends Comparable<T>>`, wildcards (`? extends` read-only producer, `? super` consumer: PECS).
- `equals/hashCode/compareTo/Comparable vs Comparator`.
- Serialization (`Serializable`, `serialVersionUID`, `transient`).
- Reflection, annotations (custom/runtime), `Object` methods (`toString, equals, hashCode, clone, wait/notify`).

## Collections framework - internals
| Class | Internals | Notes |
|---|---|---|
| ArrayList | dynamic array, grows ~1.5x | O(1) get, amortized O(1) add, O(n) insert middle |
| LinkedList | doubly linked | O(1) add/remove at ends, O(n) get |
| HashMap | array of buckets; linked list -> red-black tree at 8 (and table >= 64); load factor 0.75; hash spread `h ^ (h>>>16)`; default 16 | not thread-safe; one null key |
| LinkedHashMap | HashMap + linked order (insertion/access) -> LRU via `removeEldestEntry` | |
| TreeMap | red-black tree, sorted, O(log n) | |
| HashSet/TreeSet | backed by HashMap/TreeMap | |
| PriorityQueue | binary min-heap | |
| ArrayDeque | resizable circular array | faster than Stack/LinkedList |
| ConcurrentHashMap | CAS + bucket-level synchronized (Java 8+); no null keys/values | |
| CopyOnWriteArrayList | copy on write; read-heavy | |
| Hashtable/Vector/Stack | legacy synchronized - avoid | |
- **Fail-fast** iterators throw `ConcurrentModificationException` (modCount); concurrent collections are weakly consistent.
- HashMap put steps: hash -> index -> if empty place; else compare key (`==` then `equals`) -> replace or append/treeify; resize if size > threshold.
- Why immutable keys: mutating a key changes its hash -> lost entry.

## Concurrency essentials in Java (see 15_Concurrency for more)
`Thread`, `Runnable`, `Callable/Future`, `ExecutorService`, `CompletableFuture`, `synchronized`, `volatile`, `AtomicInteger`, `ReentrantLock`, `ReadWriteLock`, `Semaphore`, `CountDownLatch`, `CyclicBarrier`, `BlockingQueue`, `ThreadLocal`, virtual threads (Java 21).

## Spring Boot essentials
- **IoC/DI**: container creates beans; `@Component/@Service/@Repository/@Controller`, `@Autowired` (prefer constructor injection), `@Configuration + @Bean`, scopes (singleton default, prototype, request).
- **Spring Boot**: auto-configuration, starters, embedded Tomcat, `application.yml`, profiles, Actuator (health/metrics).
- **REST**: `@RestController`, `@GetMapping`, `@PathVariable`, `@RequestBody`, `@Valid`, `ResponseEntity`, `@ControllerAdvice` + `@ExceptionHandler`.
- **Data**: Spring Data JPA/Hibernate, entities (`@Entity, @Id, @OneToMany, @ManyToOne`), lazy vs eager fetch, N+1 (use `JOIN FETCH`/`@EntityGraph`), `@Transactional` (proxy-based; self-invocation doesn't work; rollback on unchecked by default), first-level cache.
- **Security**: Spring Security filter chain, JWT filter, method security.
- **AOP**: cross-cutting (logging, transactions) via proxies. Testing: JUnit5, Mockito, `@SpringBootTest`, `@WebMvcTest`, Testcontainers.

## Java Interview Q&A
**Q1. HashMap vs Hashtable vs ConcurrentHashMap?** HashMap: unsynchronized, allows null. Hashtable: fully synchronized (slow), no nulls. ConcurrentHashMap: fine-grained locking/CAS, high concurrency, no nulls.
**Q2. How does HashMap handle collisions? What changed in Java 8?** Chaining; buckets with >=8 nodes treeify to red-black trees (worst O(log n)).
**Q3. `==` vs `equals`?** Reference identity vs logical equality; override both `equals`+`hashCode`.
**Q4. Why is String immutable?** Security, thread-safety, String pool, cached hash, safe as map keys.
**Q5. ArrayList vs LinkedList?** Array random access vs pointer chasing; ArrayList wins almost always due to cache locality.
**Q6. Checked vs unchecked exceptions?** Compile-time handling vs runtime errors.
**Q7. `final` vs `finally` vs `finalize`?** See above.
**Q8. What is the difference between abstract class and interface in Java 8+?** Interfaces can have default/static methods but no instance state; abstract classes have state and constructors.
**Q9. How does GC decide an object is garbage?** Unreachable from GC roots (thread stacks, statics, JNI refs).
**Q10. What is a memory leak in Java?** Objects still referenced but unused (static maps, listeners, ThreadLocals, unclosed resources).
**Q11. `volatile` meaning?** Guarantees visibility and ordering (happens-before) but not atomicity of compound ops.
**Q12. `synchronized` vs `ReentrantLock`?** Lock offers tryLock, timeout, fairness, multiple conditions, interruptible; synchronized is simpler, auto-release.
**Q13. What is `@Transactional` and common pitfalls?** Proxy-based; fails on private methods/self-invocation; checked exceptions don't roll back by default; mind propagation/isolation.
**Q14. Singleton and serialization/reflection issues?** Use enum singleton to defeat both.
**Q15. Stream vs for-loop?** Streams: declarative, lazy, easy parallelism; overhead for tiny loops; avoid side effects.
**Q16. What are functional interfaces?** Single abstract method interfaces usable with lambdas (`@FunctionalInterface`).
**Q17. Comparable vs Comparator?** Natural ordering inside class vs external custom ordering.
**Q18. What is dependency injection in Spring and why constructor injection?** Immutability, mandatory deps, easier tests.
**Q19. Bean lifecycle?** Instantiate -> populate -> aware callbacks -> `@PostConstruct` -> ready -> `@PreDestroy`.
**Q20. Lazy vs eager loading?** Fetch related entities on demand vs immediately; default lazy for collections; LazyInitializationException outside session.
