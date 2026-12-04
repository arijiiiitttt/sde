# DBMS + SQL at a glance
- **ACID**: Atomicity (undo), Consistency (constraints), Isolation (concurrency control), Durability (WAL).
- **Keys**: super, candidate, primary, foreign, composite, surrogate.
- **Normal forms**: 1NF atomic | 2NF no partial dep | 3NF no transitive dep | BCNF every determinant is a super key. Denormalize for read speed.
- **Isolation levels**: RU -> RC -> RR -> Serializable; anomalies: dirty, non-repeatable, phantom. **MVCC**: snapshots, readers don't block writers. **2PL**. Deadlock -> detect/abort. Optimistic (version) vs pessimistic (FOR UPDATE).
- **Index**: B+ tree (range + equality), hash (equality), clustered (1/table, physical order) vs secondary; composite -> leftmost prefix; covering index; avoid function on column, leading `%` LIKE; EXPLAIN ANALYZE; indexes slow writes.
- **SQL vs NoSQL**: schema, scale, transactions, query power. Types: document, KV, column, graph.
- **CAP**: partition -> choose C or A. BASE/eventual. Replication (leader-follower, lag), sharding (hash/range, consistent hashing), 2PC vs saga. Redis cache-aside, TTL, stampede.
- **Misc**: DELETE vs TRUNCATE vs DROP; WHERE vs HAVING; UNION vs UNION ALL; view vs materialized view; N+1; connection pooling; keyset vs OFFSET pagination; OLTP vs OLAP.

## SQL snippets
```sql
-- 2nd highest salary
SELECT MAX(salary) FROM emp WHERE salary < (SELECT MAX(salary) FROM emp);
-- top 3 per dept
SELECT * FROM (SELECT *, DENSE_RANK() OVER (PARTITION BY dept ORDER BY salary DESC) r FROM emp) t WHERE r<=3;
-- duplicates
SELECT email, COUNT(*) FROM users GROUP BY email HAVING COUNT(*)>1;
-- no orders
SELECT c.* FROM customers c LEFT JOIN orders o ON o.customer_id=c.id WHERE o.id IS NULL;
-- running total
SUM(amount) OVER (ORDER BY order_date)
-- prev row
LAG(total) OVER (ORDER BY month)
```
Order of execution: FROM -> WHERE -> GROUP BY -> HAVING -> SELECT -> ORDER BY -> LIMIT.
RANK 1,1,3 | DENSE_RANK 1,1,2 | ROW_NUMBER 1,2,3. NULL: use IS NULL; NOT IN + NULL = no rows; COUNT(*) vs COUNT(col).
