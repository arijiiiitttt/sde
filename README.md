# SDE-PREPARE: Complete Interview Prep Pack (SDE-1 / Full Stack Developer)

Everything a fresher / 0-3 yr developer needs, in one place: **concepts -> interview Q&A -> exercises -> overnight revision**, with a PDF for every subject.

## Folder map (study in this order)
| # | Folder | What's inside |
|---|---|---|
| 00 | `00_START_HERE` | Study plans (8-week, 4-week, 1-night), curated free resources |
| 01 | `01_DSA` | Patterns, complexity, templates, 30 Q&A, ~110 curated problems |
| 02 | `02_OOP` | Pillars, SOLID basics, language notes, 25 Q&A, exercises |
| 03 | `03_OS` | Processes, scheduling, sync, deadlock, memory, files, 32 Q&A, numericals |
| 04 | `04_CN` | OSI/TCP-IP, TCP/UDP, DNS, HTTP/HTTPS/TLS, LB/CDN, 34 Q&A, labs |
| 05 | `05_DBMS` | Normalization, ACID, transactions, indexing, CAP, sharding, 38 Q&A, labs |
| 06 | `06_SQL` | Joins, window functions, CTEs, 25 Q&A, 24 query exercises |
| 07 | `07_LLD` | SOLID, 20+ patterns, classic LLD problems, 25 Q&A, 22 build exercises |
| 08 | `08_HLD` | Framework, estimation, building blocks, 15 classic designs, 30 Q&A |
| 09 | `09_Docker_Linux_Git_DevOps` | Docker, K8s basics, Linux, Git, CI/CD, cloud, 30 Q&A, labs |
| 10 | `10_Web_FullStack` | HTML/CSS, JS/TS, React, Node/Express, REST, auth, security, 40 Q&A, projects |
| 11 | `11_Behavioral_HR_Resume` | STAR, intro, project deep-dive, resume rules, HR Qs |
| 12 | `12_Aptitude_and_Misc` | Aptitude formulas, puzzles, OA strategy, GenAI/RAG awareness |
| 13 | `13_DSA_Solved_Code` | ~58 solved DSA problems with Python code + explanations (arrays, lists, trees, graphs, DP, backtracking, greedy, trie, bits) |
| 14 | `14_Java_Python_Languages` | Java deep dive (JVM, collections internals, Spring Boot) and Python deep dive + Q&A |
| 15 | `15_Concurrency_Multithreading` | Threads, locks, pools, memory model, Java/Python/JS examples, 15 Q&A, labs |
| 16 | `16_Backend_Tech_Redis_Kafka_Mongo_Microservices` | Redis, Kafka, RabbitMQ, MongoDB, Postgres, Elasticsearch, microservices, API/event patterns |
| 17 | `17_LLD_Solved_Code` | 11 runnable LLD solutions (parking lot, Splitwise, elevator, BookMyShow, rate limiter, ...) |
| 18 | `18_HLD_Case_Studies` | 25 detailed system design case studies with estimates, flows and trade-offs |
| 19 | `19_Design_Patterns_Code` | 18 design patterns as runnable code + selector table |
| 20 | `20_MCQ_Bank` | 115 MCQs with answers (OS, DBMS, CN, OOP, DSA, Web, DevOps) |
| 21 | `21_Cheat_Sheets` | Big-O, SQL, Linux, Git, Docker, HTTP codes, regex, numbers to know |
| 22 | `22_Extra_Topics` | Testing, app security, GenAI/RAG, architecture, compilers, probability, software engineering |
| 23 | `23_DSA_Solved_Java` | ~85 DSA problems solved in **Java** (3 files, self-testing) + Java tips for coding rounds |
| 24 | `24_LLD_Solved_Java` | 16 LLD problems in **Java**: parking lot, Splitwise, BookMyShow, elevator, rate limiter, ATM, file system, undo/redo... |
| 25 | `25_Design_Patterns_Java` | 20+ design patterns in Java + where the JDK/Spring use them |
| 26 | `26_Concurrency_Java` | Runnable Java concurrency labs: locks, bounded buffer, deadlock fix, CompletableFuture, mini thread pool |
| 27 | `27_Java_DataStructures_Advanced` | Own HashMap/Heap/BST/LFU/Graph + segment tree, Fenwick, KMP, MST, Bellman-Ford, bitmask DP, bridges |
| 28 | `28_Java_Interview_QA` | 74 Java interview questions (core, collections, threads, JVM, Java 8-21, Spring/Hibernate) |
| 99 | `99_OVERNIGHT_REVISION` | **Fast revision corner**: one-pager per subject, hour-by-hour plan, 100+ rapid-fire Qs |
| - | `pdfs/` | Printable PDF of every subject + one complete PDF |
| - | `PROGRESS_TRACKER.md` | Checklist to tick off topics |

Each subject folder contains:
- `1_concepts.md` - explanations in interview-ready form
- `2_interview_QA.md` - frequently asked questions with model answers
- `3_exercises.md` - problems, labs, projects (do these!)
- `<subject>.pdf` - all three combined

## Java code: run every self-test
`bash run_all_java_tests.sh` (needs Java 17+). Or `java -ea SomeFile.java` for one file. All Java files were compiled and their assertions passed before packaging.

## How to use
1. Open `00_START_HERE/study_plan.md`, pick a plan.
2. For each topic: read concepts -> answer Q&A aloud without looking -> do exercises.
3. Keep an error log of anything you miss; revise weekly.
4. Last 24 hours: only `99_OVERNIGHT_REVISION`.
5. Open `.md` files in VS Code / GitHub / Obsidian, or read the PDFs on any device.

## Honest scope note
This pack covers the core syllabus asked in SDE-1 and full stack interviews. It is a curated, structured guide, not a copy of the whole internet. Exercises point to the standard practice sites (LeetCode, NeetCode, PG Exercises, etc.) listed in `00_START_HERE/resources.md`. Verify product-specific details against official docs, and pair reading with daily coding practice - that is what actually gets offers.

Good luck!
