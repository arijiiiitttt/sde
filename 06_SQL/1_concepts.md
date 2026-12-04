# SQL - Concepts & Cheat Sheet

## 1. Sublanguages
DDL (CREATE, ALTER, DROP, TRUNCATE), DML (SELECT, INSERT, UPDATE, DELETE), DCL (GRANT, REVOKE), TCL (COMMIT, ROLLBACK, SAVEPOINT).

## 2. Query anatomy and logical order
```sql
SELECT   dept, COUNT(*) AS n, AVG(salary) AS avg_sal      -- 5
FROM     employees e JOIN departments d ON d.id = e.dept_id -- 1
WHERE    e.active = TRUE                                    -- 2
GROUP BY dept                                               -- 3
HAVING   COUNT(*) > 5                                       -- 4
ORDER BY avg_sal DESC                                       -- 6
LIMIT 10 OFFSET 0;                                          -- 7
```
Because SELECT runs after WHERE, you can't use a SELECT alias in WHERE (but can in ORDER BY).

## 3. Joins
```sql
INNER JOIN  -- only matches
LEFT JOIN   -- all left rows + matches (NULLs when none)
RIGHT JOIN  -- mirror
FULL OUTER JOIN
CROSS JOIN  -- cartesian
-- self join: employees e JOIN employees m ON e.manager_id = m.id
-- anti-join (rows with no match):
SELECT c.* FROM customers c LEFT JOIN orders o ON o.customer_id = c.id WHERE o.id IS NULL;
-- or NOT EXISTS (safer than NOT IN when NULLs are possible)
```

## 4. Aggregates & grouping
`COUNT, SUM, AVG, MIN, MAX`; `COUNT(DISTINCT x)`; `GROUP_CONCAT/STRING_AGG`. All non-aggregated SELECT columns must be in GROUP BY.

## 5. Subqueries, CTEs
```sql
-- correlated subquery
SELECT * FROM employees e WHERE salary > (SELECT AVG(salary) FROM employees WHERE dept_id = e.dept_id);
-- CTE
WITH dept_avg AS (SELECT dept_id, AVG(salary) a FROM employees GROUP BY dept_id)
SELECT e.* FROM employees e JOIN dept_avg d USING (dept_id) WHERE e.salary > d.a;
-- recursive CTE (hierarchies)
WITH RECURSIVE tree AS (
  SELECT id, manager_id, name, 1 AS lvl FROM employees WHERE manager_id IS NULL
  UNION ALL
  SELECT e.id, e.manager_id, e.name, t.lvl + 1 FROM employees e JOIN tree t ON e.manager_id = t.id)
SELECT * FROM tree;
```

## 6. Window functions (very frequently asked)
```sql
ROW_NUMBER() OVER (PARTITION BY dept ORDER BY salary DESC)   -- unique 1,2,3
RANK()       -- ties share rank, gaps: 1,1,3
DENSE_RANK() -- ties share rank, no gaps: 1,1,2
LAG(col,1) / LEAD(col,1) -- previous / next row
SUM(x) OVER (ORDER BY d ROWS BETWEEN UNBOUNDED PRECEDING AND CURRENT ROW) -- running total
NTILE(4), FIRST_VALUE, LAST_VALUE
```
**Top-N per group:** `SELECT * FROM (SELECT *, DENSE_RANK() OVER (PARTITION BY dept ORDER BY salary DESC) r FROM emp) t WHERE r <= 3;`

## 7. Useful functions & patterns
- `COALESCE(a,b)`, `NULLIF`, `CASE WHEN ... THEN ... ELSE ... END`, `IFNULL` (MySQL).
- Dates: `DATE_TRUNC('month', d)`, `EXTRACT(year FROM d)`, `CURRENT_DATE`, `INTERVAL '7 days'`, `DATEDIFF` (MySQL).
- Strings: `CONCAT`, `SUBSTRING`, `LIKE`, `ILIKE`, `TRIM`, `LENGTH`, regex.
- `EXISTS` vs `IN`; `UNION / UNION ALL / INTERSECT / EXCEPT`.
- Pivot with `SUM(CASE WHEN ... THEN 1 ELSE 0 END)`.
- Upsert: Postgres `INSERT ... ON CONFLICT (id) DO UPDATE SET ...`; MySQL `ON DUPLICATE KEY UPDATE`.
- Delete duplicates keeping one: `DELETE FROM t WHERE id NOT IN (SELECT MIN(id) FROM t GROUP BY email);` (MySQL needs derived table wrapper).
- Nth highest salary: `SELECT DISTINCT salary FROM emp ORDER BY salary DESC LIMIT 1 OFFSET N-1;` or `DENSE_RANK`.
- Consecutive days / gaps and islands: `date - ROW_NUMBER()` trick.

## 8. NULL gotchas
`NULL = NULL` is unknown; use `IS NULL`. `NOT IN (subquery with NULL)` returns no rows - use `NOT EXISTS`. Aggregates ignore NULLs (except `COUNT(*)`). `NULL` sorts first/last depending on DB.

## 9. Performance tips
Select only needed columns; filter early; index join/filter columns; avoid functions on indexed columns; use `EXISTS` for existence; keyset pagination; batch inserts; `EXPLAIN ANALYZE`.

## 10. Sample practice schema (use in exercises)
```sql
CREATE TABLE departments (id INT PRIMARY KEY, name VARCHAR(50));
CREATE TABLE employees (
  id INT PRIMARY KEY, name VARCHAR(50), salary INT,
  dept_id INT REFERENCES departments(id), manager_id INT, hire_date DATE);
CREATE TABLE customers (id INT PRIMARY KEY, name VARCHAR(50), city VARCHAR(50));
CREATE TABLE orders (id INT PRIMARY KEY, customer_id INT REFERENCES customers(id), order_date DATE, amount DECIMAL(10,2), status VARCHAR(20));
```
