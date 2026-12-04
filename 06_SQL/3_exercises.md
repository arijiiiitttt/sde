# SQL - Exercises (write queries, then check against a real DB)

Setup: run the sample schema in `1_concepts.md` on Postgres/MySQL/SQLite (or use https://www.db-fiddle.com / sqliteonline.com) and insert ~10 rows into each table.

## Level 1 - Basics
1. List employees with salary > 50000 ordered by salary desc.
2. Count employees per department; show only departments with > 3 employees.
3. Average, min and max salary of each department.
4. Employees hired in the last 90 days.
5. Names starting with 'A' and city in ('Delhi','Mumbai').

## Level 2 - Joins & subqueries
6. Employee name with department name (inner join); include departments with no employees (right/left join).
7. Employees who earn more than the average salary of their department.
8. Customers with no orders.
9. Pairs of employees in the same department (self join, avoid duplicates and self-pairs).
10. Department with the highest total salary.
11. Employees whose manager is in a different department.

## Level 3 - Window functions
12. Rank employees by salary within each department (RANK and DENSE_RANK).
13. Top 2 earners per department.
14. Running total of order amount by date.
15. Difference between each day's sales and the previous day's.
16. Percentage contribution of each order to its customer's total.
17. Nth highest salary (parametrize N).
18. Customers with 3 consecutive monthly orders.

## Level 4 - Real interview style
19. Delete duplicate customers by email keeping the lowest id.
20. Find the first order of each customer and days since signup.
21. Retention: users who ordered in month M and again in month M+1.
22. Write a recursive CTE to show full management chain for every employee.
23. Find overlapping bookings for the same room (self join on date ranges).
24. Pivot: orders count per status as columns per month.

## Practice sites (do at least 40 problems)
- LeetCode Database: 175, 176, 177, 178, 180, 181, 182, 183, 184, 185, 196, 197, 262, 569, 570, 571, 574, 577, 584, 585, 586, 595, 601, 602, 603, 607, 608, 610, 612, 613, 614, 615, 619, 620.
- HackerRank SQL (Advanced Select, Aggregation, Joins), PG Exercises, SQLZoo, StrataScratch.

## Design + SQL combo
For the e-commerce schema in DBMS exercises, write: (a) top 5 products by revenue last month, (b) users who bought but never reviewed, (c) monthly active customers, (d) average order value by city.
