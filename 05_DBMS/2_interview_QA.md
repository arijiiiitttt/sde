# DBMS - Interview Questions & Answers

**Q1. What is ACID? Explain each with example.** Transfer 100 from A to B: atomic (both debit/credit or none), consistent (total money invariant, constraints hold), isolated (concurrent transfers don't see partial states), durable (after commit, survives crash via WAL).

**Q2. Normalization - what and why? Explain 1NF/2NF/3NF/BCNF.** See concepts. Reduces redundancy/anomalies; BCNF is stricter than 3NF (every determinant must be a super key).

**Q3. Denormalization - when?** Read-heavy/analytics workloads where joins are costly; accept redundant data and extra update logic.

**Q4. Primary key vs unique key vs foreign key?** PK: unique + not null, one per table. Unique: allows one NULL (DB dependent), many per table. FK: references PK/unique of another table to enforce referential integrity (with ON DELETE CASCADE / SET NULL / RESTRICT).

**Q5. Clustered vs non-clustered index?** Clustered defines physical order (one per table); non-clustered separate structure with pointers; secondary lookups need extra hop to PK/row.

**Q6. How does an index speed queries? Data structure?** B+ tree: O(log n) lookup, leaf nodes linked for range scans; high fan-out -> shallow tree (few disk reads).

**Q7. Composite index and leftmost prefix?** Index (a,b,c) supports filters/sorts on prefixes (a), (a,b), (a,b,c). Put equality columns first, then range column.

**Q8. When not to create an index?** Small tables, low-selectivity columns (boolean), write-heavy tables with rarely-read columns.

**Q9. Why would a query not use an index?** Function on the indexed column, leading wildcard LIKE, implicit type cast, low selectivity, outdated statistics, OR across columns, planner decides full scan is cheaper.

**Q10. Isolation levels and anomalies?** See table in concepts. Higher isolation = fewer anomalies but less concurrency.

**Q11. Dirty read vs non-repeatable read vs phantom read?** Dirty: read uncommitted data. Non-repeatable: row value changes between two reads in same tx. Phantom: new rows matching a predicate appear on re-query.

**Q12. What is MVCC?** Keeps multiple row versions; each transaction reads a consistent snapshot; writers don't block readers. Old versions cleaned by vacuum/purge.

**Q13. Pessimistic vs optimistic locking?** Pessimistic: lock rows up front (`SELECT ... FOR UPDATE`), good for high contention. Optimistic: no locks, check version at update (`WHERE id=? AND version=?`), retry on conflict - good for low contention.

**Q14. What is a deadlock in DB and how to avoid?** Two txns hold locks the other needs. DB detects and aborts one. Avoid by consistent access order, short transactions, proper indexes (fewer locks).

**Q15. What is WAL?** Changes are first appended to a sequential log (flushed) before data pages are written, enabling redo/undo after crashes and fast commits.

**Q16. SQL vs NoSQL - how to choose?** Relational data + transactions + complex queries -> SQL. Massive scale writes, flexible schema, simple access patterns, low-latency key access -> NoSQL. Often polyglot persistence.

**Q17. Explain CAP theorem.** In a distributed store, when a network partition happens you can't have both consistency and availability. Most systems tune between them (Cassandra AP-tunable, Zookeeper CP).

**Q18. What is sharding? Strategies and problems?** Splitting data across nodes. Range (hotspots), hash (even but range queries hard), directory. Issues: rebalancing (use consistent hashing), cross-shard joins/transactions, hot keys.

**Q19. Replication - sync vs async? Replication lag?** Sync = stronger durability but higher latency/availability risk; async = faster but may lose last writes on failover and cause stale reads.

**Q20. What is eventual consistency?** If no new updates, all replicas eventually converge. Used with conflict resolution (LWW, vector clocks, CRDTs).

**Q21. DELETE vs TRUNCATE vs DROP?** See concepts.

**Q22. WHERE vs HAVING?** WHERE filters rows before GROUP BY; HAVING filters groups after aggregation.

**Q23. INNER vs LEFT vs RIGHT vs FULL OUTER vs CROSS join?** Inner: matches only. Left: all left + matches. Full: all rows of both. Cross: Cartesian product. Self join: table joined to itself.

**Q24. What is a view vs materialized view?** View = saved query (virtual). Materialized = stored result, must be refreshed, faster reads.

**Q25. What is a stored procedure/trigger? pros/cons?** Server-side logic. Pros: fewer round trips, centralised logic. Cons: harder to version/test, vendor lock-in, hidden side effects (triggers).

**Q26. N+1 problem?** Fetching a list (1 query) then querying related data per row (N queries). Fix: JOIN/eager fetch/batch (`IN`) / DataLoader.

**Q27. How to design a schema for X (e.g., e-commerce)?** Identify entities (users, products, orders, order_items, payments, addresses), relationships, PK/FK, indexes on lookup columns, store price snapshot in order_items, status enums, timestamps, soft deletes; discuss normalization vs read patterns.

**Q28. UUID vs auto-increment?** Auto-inc: compact, ordered, but reveals counts and hard to shard. UUID: globally unique, generation anywhere, but larger and random (index fragmentation) - UUIDv7/ULID mitigate.

**Q29. What is connection pooling?** Pre-opened reusable DB connections; avoids costly connect/auth per request; limit max connections to protect DB.

**Q30. How do you optimize a slow query?** `EXPLAIN ANALYZE`; add/adjust indexes (covering, composite); avoid `SELECT *`; fix N+1; paginate with keyset instead of OFFSET; rewrite subqueries to joins; update stats; denormalize/cache; partition large tables.

**Q31. OFFSET pagination vs keyset pagination?** OFFSET scans and discards rows (slow for deep pages, unstable on inserts); keyset uses `WHERE id > last_id ORDER BY id LIMIT n` (fast, stable).

**Q32. 2PC vs Saga?** 2PC coordinates atomic commit across resources (blocking, coordinator failure risk). Saga: sequence of local transactions with compensations (eventual consistency, scalable, used in microservices).

**Q33. What is Redis and when to use it?** In-memory data store for cache, sessions, rate limiters, leaderboards (sorted sets), queues, pub/sub. Persistence via RDB/AOF.

**Q34. Cache strategies?** Cache-aside (app loads on miss - most common), read-through, write-through (write cache+DB), write-back (async DB write), write-around. Invalidation: TTL, explicit delete. Beware stampede (use locking/early refresh) and stale data.

**Q35. What is a transaction? How are they begun/ended in SQL?** Unit of work: `BEGIN; ...; COMMIT;` or `ROLLBACK;` plus SAVEPOINTs.

**Q36. What are database constraints?** NOT NULL, UNIQUE, PRIMARY KEY, FOREIGN KEY, CHECK, DEFAULT.

**Q37. Difference between OLTP and OLAP?** OLTP: many small transactions, row-oriented, normalized. OLAP: analytical queries over large data, column-oriented, denormalized (star schema).

**Q38. What is a candidate key? Find candidate keys for R(A,B,C,D) with A->B, B->C, C->D?** Compute closures: A+ = {A,B,C,D} so A is the only candidate key.
