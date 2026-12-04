# DBMS - Concepts

## 1. Basics
- DBMS vs file system: integrity, concurrency, security, query language, recovery.
- Data models: relational, document, key-value, column-family, graph.
- 3-schema architecture (physical, logical, view) -> data independence.
- Keys: **super key**, **candidate key**, **primary key** (unique, not null), **alternate key**, **foreign key** (references PK), **composite key**, **surrogate key** (artificial id).
- ER model: entities, attributes, relationships (1:1, 1:N, M:N -> junction table), weak entity, generalization.

## 2. Normalization
Goal: reduce redundancy and anomalies (insert/update/delete).
- **1NF**: atomic values, no repeating groups.
- **2NF**: 1NF + no partial dependency (non-key attribute depends on part of a composite key).
- **3NF**: 2NF + no transitive dependency (non-key -> non-key).
- **BCNF**: for every FD X -> Y, X is a super key.
- 4NF (multivalued dependencies), 5NF - rarely asked.
- **Functional dependency**, closure of attributes (compute candidate keys via closure), lossless join decomposition, dependency preservation.
- **Denormalization**: deliberately add redundancy for read speed (analytics, caches) - tradeoff with write complexity.

## 3. ACID
- **Atomicity** (all or nothing; undo log), **Consistency** (valid state to valid state; constraints), **Isolation** (concurrent transactions don't interfere), **Durability** (committed data survives crashes; WAL/redo log, fsync).

## 4. Transactions & concurrency
- Anomalies: **dirty read** (read uncommitted), **non-repeatable read** (same row changes between reads), **phantom read** (new rows appear in range), lost update, write skew.
- **Isolation levels**:
| Level | Dirty | Non-repeatable | Phantom |
|---|---|---|---|
| Read Uncommitted | possible | possible | possible |
| Read Committed (Postgres default) | no | possible | possible |
| Repeatable Read (MySQL InnoDB default) | no | no | possible* |
| Serializable | no | no | no |
(*InnoDB prevents most phantoms via gap locks; Postgres RR uses snapshot isolation.)
- **Locking**: shared (S) / exclusive (X), row vs table locks, intention locks; **2PL** (growing then shrinking phase) guarantees serializability; **strict 2PL** holds X locks till commit. Deadlock -> detection (wait-for graph) and abort a victim.
- **MVCC**: readers don't block writers; each transaction sees a snapshot (Postgres, MySQL InnoDB, Oracle).
- **Optimistic vs pessimistic concurrency**: version column / compare-and-swap vs locks (`SELECT ... FOR UPDATE`).
- **Serializability**: conflict serializable if precedence graph is acyclic. Recoverable/cascadeless schedules.
- **Recovery**: WAL (write-ahead logging), checkpoints, ARIES (analysis, redo, undo), shadow paging.

## 5. Indexing
- Index = auxiliary structure to speed lookups; costs write time + space.
- **B+ tree** (default; range queries, ordering), **hash index** (equality only), bitmap (low cardinality, OLAP), full-text (inverted index), GiST/GIN (Postgres), spatial.
- **Clustered index** = table data physically ordered by key (one per table; InnoDB PK). **Non-clustered/secondary** = separate structure pointing to row/PK.
- **Composite index** follows *leftmost prefix rule*: index (a,b,c) helps queries on a; a,b; a,b,c - not b alone.
- **Covering index**: contains all needed columns -> index-only scan.
- When index is NOT used: function on column (`WHERE LOWER(name)=...`), leading wildcard `LIKE '%abc'`, type mismatch, low selectivity, OR conditions, stale stats.
- Selectivity/cardinality; query planner uses statistics; `EXPLAIN`/`EXPLAIN ANALYZE` to see plan (Seq Scan vs Index Scan).
- Too many indexes slow INSERT/UPDATE/DELETE.

## 6. Query processing
Parse -> rewrite -> optimize (cost-based, choose join order/algorithms) -> execute.
Join algorithms: nested loop, hash join, sort-merge join. Order of execution of a SELECT: FROM/JOIN -> WHERE -> GROUP BY -> HAVING -> SELECT -> DISTINCT -> ORDER BY -> LIMIT.

## 7. SQL vs NoSQL
| | SQL (RDBMS) | NoSQL |
|---|---|---|
| Schema | fixed, strong | flexible |
| Scaling | vertical (+ read replicas, sharding harder) | designed for horizontal |
| Transactions | strong ACID | often eventual (BASE), varies |
| Use | relational data, complex queries, money | huge scale, flexible docs, caching, graphs |
Types: Document (MongoDB), Key-Value (Redis, DynamoDB), Wide-column (Cassandra, HBase), Graph (Neo4j), Search (Elasticsearch), Time-series (InfluxDB).

## 8. CAP & distributed data
- **CAP**: during a network Partition choose Consistency or Availability. CP (HBase, MongoDB default config), AP (Cassandra, DynamoDB). **PACELC** adds latency vs consistency tradeoff when no partition.
- **BASE**: Basically Available, Soft state, Eventually consistent.
- **Replication**: leader-follower (async/sync), multi-leader, leaderless (quorum R+W>N). Replication lag -> read-your-writes issues.
- **Sharding/partitioning**: range, hash, directory-based, consistent hashing; hotspots; cross-shard joins/transactions are hard.
- **Distributed transactions**: 2PC (blocking), saga pattern (compensating actions), outbox pattern.
- **Connection pooling**: reuse DB connections (PgBouncer, HikariCP). **N+1 query problem** -> eager loading/joins.

## 9. Misc
- Stored procedure, trigger, view, materialized view (stored result, refresh needed), cursor, CTE.
- **DELETE vs TRUNCATE vs DROP**: DELETE (DML, row by row, WHERE, rollbackable, logs), TRUNCATE (DDL-ish, fast, resets identity), DROP (removes table).
- **WHERE vs HAVING**: row filter before grouping vs group filter after aggregation.
- **UNION vs UNION ALL**: UNION removes duplicates (slower).
- **CHAR vs VARCHAR**, **NULL semantics** (NULL != NULL, use IS NULL; COUNT(col) ignores NULL, COUNT(*) doesn't).
- **ORM** (Hibernate, Sequelize, Prisma, SQLAlchemy): productivity vs hidden queries.
- **Redis**: in-memory, caching (cache-aside, write-through, write-back), TTL, eviction (LRU/LFU), data structures (string, hash, list, set, sorted set), pub/sub. Cache invalidation & cache stampede.
- **Soft delete**, auditing columns, UUID vs auto-increment (UUID v7 time-ordered is index-friendly).
