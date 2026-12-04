# Java Interview Q&A (74 questions)

Answer aloud first, then read. Pair with the runnable code in folders 23-27.

## Core Java

**Q1. Why is Java platform independent?**  
Source compiles to bytecode that runs on any JVM; the JVM is platform specific.

**Q2. JDK vs JRE vs JVM?**  
JVM executes bytecode; JRE = JVM + class libraries; JDK = JRE + compiler/tools.

**Q3. Explain String pool and `new String("a")`.**  
Literals are interned in the pool and reused; `new String` always creates a separate heap object. `intern()` returns the pooled instance.

**Q4. == vs equals() with Strings?**  
`==` compares references (pool literals may match); `equals` compares content. Always use equals.

**Q5. Why is String immutable?**  
Security (class names, credentials), thread safety, hash caching, pool sharing, safe map keys.

**Q6. StringBuilder vs StringBuffer?**  
Both mutable; StringBuffer is synchronized (slower), StringBuilder is not (preferred single-threaded).

**Q7. What is autoboxing and the Integer cache trap?**  
Automatic primitive<->wrapper conversion. `Integer.valueOf` caches -128..127, so `==` works there but fails beyond; use equals.

**Q8. final vs finally vs finalize?**  
final: constant/non-overridable/non-extendable; finally: block that always runs; finalize: deprecated GC hook.

**Q9. Can a constructor be overridden or private?**  
Not overridden (not inherited); can be private (singletons, factories, utility classes).

**Q10. What happens if a static block throws?**  
`ExceptionInInitializerError`; the class fails to load (subsequent use gives NoClassDefFoundError).

**Q11. Order of initialization?**  
Static fields/blocks of parent, then child; then instance fields/blocks + constructor of parent, then child.

**Q12. Overloading resolution with null/boxing?**  
Compiler picks most specific; widening beats boxing beats varargs. `f(null)` with String and Object picks String.

**Q13. What are varargs?**  
`T... xs` is syntactic sugar for an array parameter; must be last parameter.

**Q14. Pass by value or by reference?**  
Always pass by value; for objects the value is the reference, so mutations are visible but reassignment is not.

**Q15. Marker interface?**  
Interface with no methods (Serializable, Cloneable) signalling a capability; annotations are the modern alternative.

**Q16. Shallow vs deep clone?**  
`Object.clone()` is shallow; deep copy via copy constructors/serialization/libraries.

**Q17. What is `transient` and `serialVersionUID`?**  
`transient` skips field in serialization; UID is the version check between serialized and class form.

**Q18. Checked vs unchecked exceptions? Best practices?**  
Checked must be handled/declared; unchecked extend RuntimeException. Don't swallow, catch specific types, use try-with-resources, wrap with cause.

**Q19. try-with-resources?**  
Auto-closes `AutoCloseable` resources in reverse order; suppressed exceptions are attached to the primary one.

**Q20. What does `static` mean on nested class vs inner class?**  
Static nested has no outer instance; inner class holds implicit reference to outer instance (leak risk).

**Q21. What is reflection and its downsides?**  
Inspect/modify classes at runtime; slower, breaks encapsulation, no compile-time checks.


## Collections

**Q22. HashMap internals and put() steps?**  
Compute hash, index = (n-1)&hash; empty bucket -> insert; else compare keys (==/equals) -> replace or chain; treeify at 8 nodes (table >= 64); resize at load factor 0.75.

**Q23. HashMap vs Hashtable vs ConcurrentHashMap vs synchronizedMap?**  
HashMap unsafe, allows null; Hashtable fully synchronized legacy; CHM uses CAS + bin locks, no nulls, best concurrency; synchronizedMap single lock.

**Q24. Why do keys need equals/hashCode?**  
Lookup uses hash to find bucket then equals to find key; violating the contract loses entries.

**Q25. ArrayList vs LinkedList vs ArrayDeque?**  
ArrayList: array, O(1) get; LinkedList: O(1) at known node but poor cache locality; ArrayDeque: best queue/stack.

**Q26. HashSet vs LinkedHashSet vs TreeSet?**  
Hash order none; insertion order; sorted by comparator, O(log n).

**Q27. Fail-fast vs fail-safe iterators?**  
Fail-fast throws ConcurrentModificationException via modCount; concurrent collections are weakly consistent and don't throw.

**Q28. Comparable vs Comparator?**  
Natural ordering in the class vs external strategies; Comparator.comparing(...).thenComparing(...).

**Q29. How does PriorityQueue order elements?**  
Binary heap; poll gives smallest by comparator; iteration order is not sorted.

**Q30. TreeMap complexity and implementation?**  
Red-black tree; O(log n) put/get; supports floorKey/ceilingKey/subMap.

**Q31. LRU cache using LinkedHashMap?**  
Construct with accessOrder=true and override removeEldestEntry to evict when size > capacity.

**Q32. CopyOnWriteArrayList use case?**  
Read-heavy, rarely modified (listeners); each write copies the array.

**Q33. List.of vs Arrays.asList vs Collections.unmodifiableList?**  
List.of is immutable (no nulls); asList is fixed-size view backed by array; unmodifiable is a read-only view of mutable list.

**Q34. What is `WeakHashMap`?**  
Keys held weakly; entries removed when key is otherwise unreachable (caches).


## Multithreading

**Q35. Thread lifecycle?**  
NEW, RUNNABLE, BLOCKED, WAITING, TIMED_WAITING, TERMINATED.

**Q36. sleep vs wait vs yield vs join?**  
sleep pauses holding locks; wait releases the monitor until notified; yield hints scheduler; join waits for a thread to finish.

**Q37. synchronized vs ReentrantLock?**  
Lock adds tryLock, timeouts, interruptibility, fairness, multiple Conditions; synchronized auto-releases and is simpler.

**Q38. volatile vs atomic vs synchronized?**  
volatile: visibility/ordering only; atomic: lock-free atomic ops on one variable; synchronized: mutual exclusion + visibility for blocks.

**Q39. What is happens-before?**  
Java Memory Model guarantee that effects of one action are visible to another (unlock->lock, volatile write->read, thread start/join).

**Q40. Deadlock - how detect and avoid?**  
Thread dump (jstack) shows cycles; avoid with consistent lock order, tryLock with timeout, minimal lock scope.

**Q41. ExecutorService types and pool sizing?**  
Fixed, cached, single, scheduled, work-stealing, virtual-thread-per-task; CPU-bound ~ cores, I/O-bound larger; use bounded queues + rejection policy.

**Q42. Runnable vs Callable vs Future vs CompletableFuture?**  
Runnable no result; Callable returns/throws; Future blocking get; CompletableFuture composable async pipelines.

**Q43. What is ThreadLocal and its leak risk?**  
Per-thread value; in thread pools values persist, so call remove().

**Q44. CountDownLatch vs CyclicBarrier vs Semaphore?**  
One-shot wait for N events; reusable rendezvous of N threads; permits controlling concurrent access.

**Q45. Why double-checked locking needs volatile?**  
Without it another thread may see a partially constructed object due to reordering.

**Q46. What are virtual threads (Java 21)?**  
Lightweight JVM-scheduled threads; blocking calls park cheaply, enabling thread-per-request at scale.


## JVM & Memory

**Q47. JVM memory areas?**  
Heap (young: eden+survivors, old), metaspace, thread stacks, PC registers, native stack, code cache.

**Q48. How does GC work? Name collectors.**  
Reachability from GC roots; generational mark-sweep-compact; Serial, Parallel, G1 (default), ZGC, Shenandoah (low pause).

**Q49. Minor vs major vs full GC?**  
Young-gen collection; old-gen collection; whole heap (+metaspace), most disruptive.

**Q50. What causes OutOfMemoryError and StackOverflowError?**  
Heap/metaspace exhaustion or leaks; unbounded or deep recursion filling the thread stack.

**Q51. How to find a memory leak?**  
Heap dump (jmap/jcmd), analyze with MAT/VisualVM, look for growing collections, listeners, ThreadLocals, static refs.

**Q52. Strong/soft/weak/phantom references?**  
Strong prevents GC; soft cleared under memory pressure (caches); weak cleared at next GC; phantom for cleanup hooks.

**Q53. Class loading?**  
Bootstrap -> platform -> app loaders, parent-first delegation; loading, linking, initialization.

**Q54. JIT compilation?**  
Hot methods compiled to native code (C1/C2 tiers) using profiling; warm-up matters for benchmarks.


## Java 8-21 Features

**Q55. Lambda and functional interfaces?**  
Anonymous function targeting an interface with one abstract method (Function, Predicate, Consumer, Supplier).

**Q56. Stream API: intermediate vs terminal ops?**  
Intermediate (map/filter) are lazy; terminal (collect/reduce/forEach) triggers the pipeline; streams are single-use.

**Q57. map vs flatMap?**  
map transforms 1:1; flatMap flattens nested streams/Optionals.

**Q58. Collectors.groupingBy example?**  
`people.stream().collect(groupingBy(Person::city, counting()))`.

**Q59. Optional best practices?**  
Use as return type, avoid as field/parameter, don't call get() without check; prefer orElse/orElseGet/map.

**Q60. Records, sealed classes, pattern matching?**  
Records: immutable data carriers; sealed restricts subclasses; pattern matching for instanceof/switch reduces casts.

**Q61. Default and static methods in interfaces?**  
Evolve interfaces without breaking implementers; diamond conflicts resolved via explicit `Iface.super.m()`.

**Q62. parallel streams - when not to use?**  
Small data, blocking I/O, shared mutable state; common ForkJoinPool contention.


## Spring / Hibernate / Backend

**Q63. What is IoC/DI and bean scopes?**  
Container creates and injects dependencies; scopes singleton (default), prototype, request, session.

**Q64. @Component vs @Service vs @Repository vs @Controller?**  
Stereotypes of @Component; @Repository adds exception translation; @Controller for MVC.

**Q65. Constructor vs field injection?**  
Constructor makes dependencies explicit/immutable/testable; field injection hides them.

**Q66. How does Spring Boot auto-configuration work?**  
Conditional configuration classes (@ConditionalOnClass etc.) loaded from AutoConfiguration imports based on classpath and properties.

**Q67. @Transactional pitfalls?**  
Proxy-based so self-invocation and private methods bypass it; rolls back on unchecked exceptions by default; propagation/isolation matter.

**Q68. N+1 problem in Hibernate and fix?**  
Lazy association loaded per row; fix with JOIN FETCH, @EntityGraph, batch size, or projection DTOs.

**Q69. Lazy vs eager fetching; LazyInitializationException?**  
Lazy loads on first access within session; accessing after session closes throws; fetch eagerly in the query or use DTOs.

**Q70. First-level vs second-level cache?**  
Session-scoped always on vs SessionFactory-scoped optional (Ehcache/Redis).

**Q71. REST controller flow in Spring MVC?**  
DispatcherServlet -> HandlerMapping -> controller -> HttpMessageConverter (JSON) -> response; exceptions via @ControllerAdvice.

**Q72. How do you secure a Spring API with JWT?**  
Security filter validates the token, sets Authentication in SecurityContext; method security (@PreAuthorize) for roles.

**Q73. Actuator and profiles?**  
Actuator exposes health/metrics; profiles select environment-specific config (application-prod.yml).

**Q74. Testing in Spring Boot?**  
Unit with Mockito; slice tests (@WebMvcTest, @DataJpaTest); @SpringBootTest + Testcontainers for integration.


## Coding questions to prepare in Java
1. Implement HashMap / LRU / LFU / thread-safe singleton / bounded blocking queue / thread pool (all in folders 23-27).
2. Reverse words in a sentence; check balanced brackets; first non-repeating character; anagram check.
3. Find duplicates using streams: `list.stream().filter(i -> !seen.add(i)).collect(toSet())`.
4. Sort employees by dept then salary desc using `Comparator.comparing(Emp::dept).thenComparing(Emp::salary, reverseOrder())`.
5. Print even/odd alternately with two threads (wait/notify or Semaphore).
6. Implement a custom immutable class (final class, private final fields, defensive copies).
7. Write a generic method `static <T extends Comparable<T>> T max(List<T> l)`.
8. Group a list of words by length with streams and count each group.
