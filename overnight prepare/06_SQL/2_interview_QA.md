# SQL - Interview Questions & Answers

**Q1. RANK vs DENSE_RANK vs ROW_NUMBER?** Salaries 100,100,90: ROW_NUMBER 1,2,3; RANK 1,1,3; DENSE_RANK 1,1,2.

**Q2. Find the second highest salary.**
```sql
SELECT MAX(salary) FROM employees WHERE salary < (SELECT MAX(salary) FROM employees);
-- or: SELECT salary FROM (SELECT salary, DENSE_RANK() OVER (ORDER BY salary DESC) r FROM employees) t WHERE r = 2 LIMIT 1;
```

**Q3. Find duplicate emails.** `SELECT email, COUNT(*) FROM users GROUP BY email HAVING COUNT(*) > 1;`

**Q4. Employees earning more than their manager.** `SELECT e.name FROM employees e JOIN employees m ON e.manager_id = m.id WHERE e.salary > m.salary;`

**Q5. Customers who never ordered.** LEFT JOIN + `WHERE o.id IS NULL` or `NOT EXISTS`.

**Q6. Department-wise highest salary employee(s).** Window `RANK() OVER (PARTITION BY dept_id ORDER BY salary DESC)` filter rank = 1.

**Q7. Running total of daily sales.** `SUM(amount) OVER (ORDER BY order_date)`.

**Q8. Month over month growth.** `LAG(total) OVER (ORDER BY month)` then `(total - prev)/prev`.

**Q9. IN vs EXISTS?** EXISTS short-circuits on first match, better for correlated checks and NULL-safe; IN compares to a list/subquery set. Modern optimizers often treat them the same.

**Q10. WHERE vs HAVING?** Filter rows vs groups.

**Q11. UNION vs UNION ALL?** UNION dedups (sort/hash cost); UNION ALL keeps duplicates, faster.

**Q12. How to delete duplicate rows keeping one?** CTE with `ROW_NUMBER() OVER (PARTITION BY email ORDER BY id)` and delete rn > 1.

**Q13. Explain joins with Venn semantics + a sample question.** Inner = intersection; left = left set + intersection; full = union; also "find all products and their sales count, including those never sold" -> LEFT JOIN + COUNT(o.id) (not COUNT(*)).

**Q14. Top 3 salaries per department?** DENSE_RANK partitioned by department, filter <= 3.

**Q15. Users active 3 consecutive days (gaps & islands)?** `d - ROW_NUMBER() OVER (PARTITION BY user ORDER BY d)` gives constant group key for consecutive dates; group and `HAVING COUNT(*) >= 3`.

**Q16. Pivot rows to columns?** `SUM(CASE WHEN month='Jan' THEN amt END) AS jan, ...` grouped by key.

**Q17. How to get the median?** `PERCENTILE_CONT(0.5) WITHIN GROUP (ORDER BY x)` (Postgres) or ROW_NUMBER from both ends.

**Q18. What happens with NOT IN and NULL?** If subquery returns any NULL, comparison becomes unknown -> no rows returned. Use NOT EXISTS.

**Q19. What is a CTE and when use recursive CTE?** Named temporary result set for readability/reuse; recursive for hierarchies (org chart, category trees, graph walks).

**Q20. Difference between COUNT(*), COUNT(col), COUNT(DISTINCT col)?** All rows; non-null values; distinct non-null values.

**Q21. Explain transactions in SQL with SAVEPOINT.** `BEGIN; ...; SAVEPOINT s1; ...; ROLLBACK TO s1; COMMIT;`

**Q22. How does `GROUP BY` handle NULLs?** NULLs form one group.

**Q23. Self join use case?** Hierarchies (employee-manager), comparing rows in the same table (find pairs).

**Q24. How would you paginate 10 million rows?** Keyset pagination with indexed order column.

**Q25. LIKE '%abc%' performance?** Can't use B-tree index; use trigram (pg_trgm) or full-text search.
