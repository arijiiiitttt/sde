# DBMS - Exercises

## Normalization practice (paper)
1. Table `Orders(order_id, customer_id, customer_name, customer_city, product_id, product_name, qty, price)`: list FDs, find the candidate key, normalize to 3NF.
2. R(A,B,C,D,E) with FDs: A->B, BC->E, ED->A. Find all candidate keys and highest normal form. (Candidate keys: ACD, BCD, CDE. Every attribute is prime so it is in 3NF, but A->B violates BCNF, so highest = 3NF.)
3. Is the decomposition R(A,B,C) -> R1(A,B), R2(B,C) lossless with FD B->C? (Yes - common attribute B is key of R2.)
4. Compute attribute closure and a minimal cover for FDs {A->BC, B->C, A->B, AB->C}.

## Schema design (draw ER diagram then DDL)
1. Library management (books, members, loans, reservations).
2. E-commerce (users, products, categories, orders, order_items, payments, reviews, addresses).
3. Ride sharing (riders, drivers, vehicles, trips, payments, ratings).
4. Social network (users, follows, posts, likes, comments) - discuss indexing for the feed query.
5. For each: write `CREATE TABLE` statements with PK/FK/constraints and 3 indexes you would add and why.

## Transactions
1. Two sessions in Postgres/MySQL: reproduce dirty read (Read Uncommitted in MySQL), non-repeatable read (Read Committed), phantom read.
2. Create a deadlock with two sessions updating two rows in opposite order. Read the error and the log.
3. Implement optimistic locking with a `version` column; simulate two concurrent updates.
4. Bank transfer with `BEGIN/COMMIT/ROLLBACK`; test rollback on constraint violation (balance >= 0).

## Indexing lab
1. Create a table with 1 million rows (use `generate_series` in Postgres). Run `EXPLAIN ANALYZE` on a filter query before/after index.
2. Create a composite index (a,b) and test queries on (a), (b), (a,b) - observe the leftmost-prefix rule.
3. Show a query where `LOWER(email)` stops using the index; fix with a functional index.
4. Compare OFFSET 100000 vs keyset pagination timing.

## Concept checks (answer in 3 sentences each)
CAP vs ACID, sharding vs partitioning vs replication, why B+ tree over binary tree on disk, when to pick MongoDB over Postgres, how Redis cache-aside works.
