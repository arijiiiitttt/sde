# Python Deep Dive (concepts + interview Q&A)

## Core
- Dynamic, strongly typed, interpreted (CPython compiles to bytecode, runs on VM). Everything is an object; variables are references.
- **Mutable**: list, dict, set, bytearray. **Immutable**: int, float, str, tuple, frozenset, bytes. Mutable default argument trap: `def f(x, a=[])`.
- `is` (identity) vs `==` (equality). Small-int caching. Truthiness: `0, "", [], {}, None` are falsy.
- **Data structures**: list (dynamic array), tuple, dict (insertion ordered, hash table, O(1)), set, `collections` (deque, Counter, defaultdict, OrderedDict, namedtuple), `heapq`, `bisect`, `itertools`, `functools`.
- Comprehensions (list/dict/set), generator expressions, slicing (`a[::-1]`), unpacking (`a, *b = x`), f-strings, walrus `:=`.
- **Functions**: `*args, **kwargs`, keyword-only args, first-class functions, closures, `nonlocal`, lambda, decorators (`@wraps`), `functools.lru_cache`, `partial`.
- **Iterators/generators**: `__iter__/__next__`, `yield`, lazy evaluation, memory-efficient pipelines; `yield from`; generator-based coroutines -> `async/await`.
- **Context managers**: `with`, `__enter__/__exit__`, `contextlib.contextmanager`.
- **OOP**: classes, `__init__`, `self`, `@classmethod`, `@staticmethod`, `@property`, dunder methods (`__str__, __repr__, __eq__, __hash__, __len__, __getitem__, __call__`), MRO (C3), `super()`, multiple inheritance, ABCs (`abc.ABC`), `dataclasses`, `__slots__`, duck typing, type hints (`typing`), Protocols.
- **Exceptions**: `try/except/else/finally`, custom exceptions, `raise from`.
- **Memory**: reference counting + cyclic GC; `sys.getrefcount`; `weakref`; copy vs deepcopy.
- **GIL**: one thread runs bytecode at a time in CPython -> threads don't speed CPU-bound code; use `multiprocessing`/native extensions; threads fine for I/O. `asyncio` = single-threaded cooperative concurrency for I/O (event loop, `await`, `gather`).
- **Modules/packaging**: `import`, `__name__ == "__main__"`, virtual envs (`venv`), `pip`, `requirements.txt`/`pyproject.toml`, `poetry`.
- **Web frameworks**: Flask (micro), Django (batteries-included ORM/admin/auth), FastAPI (async, type hints, Pydantic validation, OpenAPI docs). WSGI vs ASGI.
- **Testing**: `pytest` (fixtures, parametrize, mocking with `unittest.mock`).

## Python Q&A
**Q1. List vs tuple?** Mutable vs immutable; tuples hashable (if elements are), slightly faster/lighter.
**Q2. Dict internals?** Open-addressing hash table; keys must be hashable; ordered by insertion since 3.7; average O(1).
**Q3. What are decorators?** Functions wrapping other functions to add behaviour; `@d` equals `f = d(f)`. Use `functools.wraps`.
**Q4. Generators vs lists?** Generators yield lazily (O(1) memory); one pass only.
**Q5. `*args` and `**kwargs`?** Variable positional (tuple) and keyword (dict) arguments.
**Q6. Shallow vs deep copy?** `copy.copy` copies container only; `deepcopy` recursively.
**Q7. What is the GIL and how to work around it?** See above; multiprocessing, C extensions, asyncio for I/O.
**Q8. `__str__` vs `__repr__`?** User-friendly vs unambiguous developer representation.
**Q9. How does Python manage memory?** Reference counting, generational cycle collector, private heap, object pools.
**Q10. Mutable default argument bug?** Default evaluated once at definition; use `None` sentinel.
**Q11. Explain MRO.** Order Python searches bases (C3 linearization); `Class.__mro__`.
**Q12. `@staticmethod` vs `@classmethod`?** No implicit arg vs receives class `cls`.
**Q13. What is `lru_cache`?** Memoization decorator with LRU eviction.
**Q14. Threading vs multiprocessing vs asyncio?** Threads (I/O, GIL limits CPU), processes (CPU parallelism, IPC cost), asyncio (many I/O tasks, one thread).
**Q15. What is a context manager?** Object managing setup/cleanup with `with` (files, locks, DB sessions).
**Q16. How do you find performance problems?** `cProfile`, `timeit`, `line_profiler`, memory_profiler; choose right data structures.
**Q17. `is` vs `==` pitfalls?** `a is b` for small ints/interned strings may be True; always use `==` for values, `is` for None.
**Q18. Pythonic idioms?** EAFP over LBYL, comprehensions, `enumerate`, `zip`, `with`, unpacking, `any/all`.

## Language exercises
1. Implement a decorator that times functions and one that retries on exception with backoff.
2. Write a generator that streams lines of a large file and filters by regex.
3. Implement an LRU cache class using `OrderedDict`, then via a custom doubly linked list.
4. Build a REST API with FastAPI: CRUD + Pydantic validation + JWT auth + SQLAlchemy + pytest tests.
5. Java: implement your own HashMap (array + chaining), then add resize; write equals/hashCode for a custom key; build a Spring Boot REST API with JPA, validation, exception advice, and Testcontainers tests.
