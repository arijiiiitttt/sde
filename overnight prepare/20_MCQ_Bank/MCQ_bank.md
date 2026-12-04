# MCQ Bank (with answers and 1-line explanations)

Answer first, then check. Cover the answer lines.

## Operating Systems

**1. Which is NOT a necessary condition for deadlock?**  
- A) Mutual exclusion
- B) Hold and wait
- C) Preemption
- D) Circular wait

*Answer: C* - Deadlock needs NO preemption; preemption removes it.

**2. Which scheduling algorithm gives minimum average waiting time (non-preemptive)?**  
- A) FCFS
- B) SJF
- C) Round Robin
- D) Priority

*Answer: B* - SJF is optimal for average waiting time.

**3. Belady's anomaly occurs in:**  
- A) LRU
- B) Optimal
- C) FIFO
- D) Clock only

*Answer: C* - FIFO page replacement can fault more with more frames.

**4. Threads of the same process do NOT share:**  
- A) Heap
- B) Code
- C) Stack
- D) Open files

*Answer: C* - Each thread has its own stack and registers.

**5. Which gives the fastest IPC?**  
- A) Pipe
- B) Message queue
- C) Shared memory
- D) Socket

*Answer: C* - Shared memory avoids kernel copying after setup.

**6. A process that has finished but whose entry remains in the process table:**  
- A) Orphan
- B) Zombie
- C) Daemon
- D) Idle

*Answer: B* - Zombie until parent calls wait().

**7. TLB stores:**  
- A) Page table entries
- B) Process list
- C) File inodes
- D) Interrupt vectors

*Answer: A* - TLB caches recent page translations.

**8. Thrashing is caused by:**  
- A) Too few processes
- B) Excessive paging
- C) Large page size
- D) Fast disk

*Answer: B* - Too many page faults.

**9. Which structure stores file metadata in Unix?**  
- A) Directory
- B) Inode
- C) Superblock
- D) FAT

*Answer: B* - Inode holds metadata and block pointers.

**10. fork() returns what to the child process?**  
- A) PID of parent
- B) 0
- C) -1
- D) PID of child

*Answer: B* - Child gets 0, parent gets child's PID.

**11. Semaphore operation that may block:**  
- A) signal
- B) wait (P)
- C) post
- D) V

*Answer: B* - wait/P decrements and blocks at zero.

**12. Which is non-preemptive?**  
- A) SRTF
- B) Round Robin
- C) FCFS
- D) Preemptive priority

*Answer: C* - FCFS runs to completion.

**13. Internal fragmentation occurs in:**  
- A) Paging
- B) Segmentation
- C) Variable partitions
- D) Dynamic loading

*Answer: A* - Last page may be partly unused.

**14. Banker's algorithm is used for:**  
- A) Deadlock prevention
- B) Deadlock avoidance
- C) Deadlock detection
- D) Scheduling

*Answer: B* - It keeps the system in a safe state.

**15. The mode in which the kernel executes:**  
- A) User mode
- B) Kernel (privileged) mode
- C) Guest mode
- D) Safe mode

*Answer: B* - Privileged instructions run in kernel mode.

**16. Which is true for a mutex?**  
- A) Any thread can unlock
- B) Only the owner should unlock
- C) It is a counter
- D) It never blocks

*Answer: B* - Mutex has ownership.

**17. Context switch time is:**  
- A) Useful work
- B) Pure overhead
- C) Zero
- D) Same as I/O time

*Answer: B* - No useful work is done.

**18. Which page replacement is impractical but optimal?**  
- A) LRU
- B) FIFO
- C) OPT
- D) Clock

*Answer: C* - OPT needs future knowledge.

**19. Round Robin with a very large quantum behaves like:**  
- A) SJF
- B) FCFS
- C) Priority
- D) MLFQ

*Answer: B* - Large quantum = FCFS.

**20. Starvation can be solved by:**  
- A) Aging
- B) Spooling
- C) Paging
- D) Swapping

*Answer: A* - Aging raises priority with waiting time.


## DBMS & SQL

**21. Which normal form removes transitive dependency?**  
- A) 1NF
- B) 2NF
- C) 3NF
- D) BCNF only

*Answer: C* - 3NF removes transitive dependencies of non-prime attributes.

**22. In ACID, 'D' ensures:**  
- A) Data types
- B) Committed data survives crashes
- C) Data deletion
- D) Dirty reads

*Answer: B* - Durability via WAL.

**23. Which isolation level allows phantom reads but not non-repeatable reads (standard)?**  
- A) Read Uncommitted
- B) Read Committed
- C) Repeatable Read
- D) Serializable

*Answer: C* - Repeatable Read per SQL standard.

**24. Which index type is best for range queries?**  
- A) Hash
- B) B+ tree
- C) Bitmap
- D) None

*Answer: B* - B+ tree leaves are linked in order.

**25. Which clause filters groups?**  
- A) WHERE
- B) HAVING
- C) ORDER BY
- D) LIMIT

*Answer: B* - HAVING runs after GROUP BY.

**26. COUNT(*) vs COUNT(col):**  
- A) Same
- B) COUNT(col) ignores NULLs
- C) COUNT(*) ignores NULLs
- D) Both ignore NULLs

*Answer: B* - COUNT(col) skips NULL values.

**27. Which command removes all rows quickly and resets identity (typically)?**  
- A) DELETE
- B) TRUNCATE
- C) DROP
- D) ALTER

*Answer: B* - TRUNCATE.

**28. A foreign key enforces:**  
- A) Uniqueness
- B) Referential integrity
- C) Sorting
- D) Encryption

*Answer: B* - Links to parent key.

**29. Leftmost prefix rule applies to:**  
- A) Hash index
- B) Composite B-tree index
- C) Full-text index
- D) View

*Answer: B* - Index (a,b,c) serves a, a+b, a+b+c.

**30. Which is NOT a DDL command?**  
- A) CREATE
- B) ALTER
- C) UPDATE
- D) DROP

*Answer: C* - UPDATE is DML.

**31. RANK() on values 100,100,90 gives:**  
- A) 1,2,3
- B) 1,1,2
- C) 1,1,3
- D) 1,2,2

*Answer: C* - RANK leaves gaps after ties.

**32. CAP theorem: during a partition you choose between:**  
- A) Consistency and Availability
- B) Cost and Performance
- C) Atomicity and Durability
- D) Speed and Security

*Answer: A* - C vs A.

**33. MVCC mainly helps:**  
- A) Readers not blocking writers
- B) Smaller disk
- C) Faster joins
- D) Encryption

*Answer: A* - Snapshot reads.

**34. NOT IN with a NULL in the subquery result:**  
- A) Works normally
- B) Returns no rows
- C) Returns all rows
- D) Errors

*Answer: B* - Comparison with NULL is unknown.

**35. 2PL guarantees:**  
- A) Deadlock freedom
- B) Serializability
- C) No locks
- D) Faster commits

*Answer: B* - Two-phase locking gives conflict serializability.

**36. Which join returns all rows from the left table?**  
- A) INNER
- B) LEFT
- C) CROSS
- D) SELF only

*Answer: B* - LEFT JOIN.

**37. A candidate key that is chosen as the main identifier:**  
- A) Foreign key
- B) Primary key
- C) Super key
- D) Alternate key

*Answer: B* - Primary key.

**38. Which is a NoSQL wide-column store?**  
- A) Redis
- B) Cassandra
- C) Neo4j
- D) PostgreSQL

*Answer: B* - Cassandra.

**39. Which index is clustered by default in InnoDB?**  
- A) Secondary
- B) Primary key
- C) Hash
- D) Fulltext

*Answer: B* - Table is stored in PK order.

**40. Dirty read means reading:**  
- A) Deleted rows
- B) Uncommitted data of another transaction
- C) Old backups
- D) Cached data

*Answer: B* - Uncommitted changes.


## Computer Networks

**41. Which layer is responsible for routing?**  
- A) Data link
- B) Network
- C) Transport
- D) Session

*Answer: B* - Network layer (IP).

**42. TCP uses which mechanism to start a connection?**  
- A) 2-way
- B) 3-way handshake
- C) 4-way
- D) None

*Answer: B* - SYN, SYN-ACK, ACK.

**43. DNS primarily uses:**  
- A) TCP 80
- B) UDP 53
- C) TCP 443
- D) UDP 67

*Answer: B* - UDP 53 (TCP for large).

**44. HTTP status 404 means:**  
- A) Server error
- B) Not found
- C) Unauthorized
- D) Redirect

*Answer: B* - Resource not found.

**45. Which device operates at layer 2?**  
- A) Router
- B) Switch
- C) Hub
- D) Repeater

*Answer: B* - Switch uses MAC.

**46. Number of usable hosts in /24:**  
- A) 256
- B) 254
- C) 255
- D) 252

*Answer: B* - 256 - network - broadcast.

**47. ARP resolves:**  
- A) IP to MAC
- B) MAC to IP
- C) Name to IP
- D) Port to IP

*Answer: A* - Address Resolution Protocol.

**48. Which protocol is connectionless?**  
- A) TCP
- B) UDP
- C) FTP
- D) SMTP

*Answer: B* - UDP.

**49. HTTPS default port:**  
- A) 80
- B) 8080
- C) 443
- D) 22

*Answer: C* - 443.

**50. Which HTTP method is idempotent?**  
- A) POST
- B) PUT
- C) PATCH
- D) CONNECT only

*Answer: B* - PUT replaces; repeat is same.

**51. TLS provides all EXCEPT:**  
- A) Encryption
- B) Integrity
- C) Authentication
- D) Routing

*Answer: D* - Routing is network layer.

**52. Congestion control in TCP uses:**  
- A) rwnd
- B) cwnd
- C) MTU
- D) TTL

*Answer: B* - Congestion window.

**53. traceroute uses:**  
- A) ICMP TTL expiry
- B) ARP
- C) DHCP
- D) FTP

*Answer: A* - Increasing TTL values.

**54. Which record type maps a name to another name?**  
- A) A
- B) CNAME
- C) MX
- D) NS

*Answer: B* - Alias.

**55. NAT does:**  
- A) Encrypts traffic
- B) Translates private to public addresses
- C) Resolves DNS
- D) Assigns MACs

*Answer: B* - Address translation.

**56. HTTP/3 runs over:**  
- A) TCP
- B) QUIC/UDP
- C) SCTP
- D) ICMP

*Answer: B* - QUIC over UDP.

**57. CORS is enforced by:**  
- A) Server firewall
- B) Browser
- C) DNS
- D) Router

*Answer: B* - Browsers enforce same-origin policy.

**58. DHCP DORA stands for:**  
- A) Discover Offer Request Ack
- B) Deliver Offer Route Ack
- C) Detect Open Route Allow
- D) None

*Answer: A* - DHCP exchange.

**59. Port range for well-known ports:**  
- A) 0-1023
- B) 1024-49151
- C) 49152-65535
- D) 0-255

*Answer: A* - 0-1023.

**60. 401 vs 403: 403 means:**  
- A) Not logged in
- B) Authenticated but not allowed
- C) Server down
- D) Moved

*Answer: B* - Forbidden.


## OOP & Java/Python

**61. Method overriding is an example of:**  
- A) Compile-time polymorphism
- B) Runtime polymorphism
- C) Encapsulation
- D) Abstraction

*Answer: B* - Resolved at runtime.

**62. Which cannot be overridden in Java?**  
- A) Public method
- B) static method
- C) protected method
- D) default method

*Answer: B* - Static methods are hidden.

**63. In Java, String is:**  
- A) Mutable
- B) Immutable
- C) Primitive
- D) Thread-unsafe by design

*Answer: B* - Immutable.

**64. HashMap allows:**  
- A) No null
- B) One null key
- C) Multiple null keys
- D) No null values

*Answer: B* - One null key.

**65. Which principle: 'depend on abstractions'?**  
- A) SRP
- B) OCP
- C) LSP
- D) DIP

*Answer: D* - Dependency Inversion.

**66. Composition models:**  
- A) is-a
- B) has-a
- C) uses once
- D) extends

*Answer: B* - Has-a.

**67. Python: `a = [1]; b = a; b.append(2)` then a is:**  
- A) [1]
- B) [1,2]
- C) error
- D) [2]

*Answer: B* - Same object.

**68. Python mutable type:**  
- A) tuple
- B) str
- C) list
- D) frozenset

*Answer: C* - List.

**69. Singleton ensures:**  
- A) Many instances
- B) Single instance
- C) No instances
- D) Abstract class

*Answer: B* - One instance.

**70. Which pattern adds behaviour dynamically by wrapping?**  
- A) Adapter
- B) Decorator
- C) Facade
- D) Proxy

*Answer: B* - Decorator.

**71. Observer pattern is used for:**  
- A) Object creation
- B) Notification of state changes
- C) Algorithm swap
- D) Undo

*Answer: B* - Pub-sub.

**72. An interface in Java can contain:**  
- A) Instance state fields
- B) Constructors
- C) Default methods
- D) Private classes only

*Answer: C* - Default/static methods since Java 8.

**73. GIL in CPython:**  
- A) Allows true multi-thread CPU parallelism
- B) Limits one thread executing bytecode at a time
- C) Is a garbage collector
- D) Is a package manager

*Answer: B* - Global Interpreter Lock.

**74. equals() overridden requires overriding:**  
- A) toString
- B) hashCode
- C) clone
- D) finalize

*Answer: B* - Contract.

**75. Liskov principle violated by:**  
- A) Square extends Rectangle with changed setters
- B) Interface segregation
- C) Using DI
- D) Immutable classes

*Answer: A* - Behavioral substitution breaks.


## DSA

**76. Time complexity of binary search:**  
- A) O(n)
- B) O(log n)
- C) O(n log n)
- D) O(1)

*Answer: B* - Halves search space.

**77. Heap build time:**  
- A) O(n log n)
- B) O(n)
- C) O(log n)
- D) O(n^2)

*Answer: B* - Bottom-up heapify.

**78. Which data structure for BFS?**  
- A) Stack
- B) Queue
- C) Heap
- D) Trie

*Answer: B* - FIFO queue.

**79. Worst-case quick sort:**  
- A) O(n log n)
- B) O(n^2)
- C) O(n)
- D) O(log n)

*Answer: B* - Bad pivots.

**80. Stable sort among these:**  
- A) Quick sort
- B) Heap sort
- C) Merge sort
- D) Selection sort

*Answer: C* - Merge sort.

**81. Detect cycle in linked list uses:**  
- A) Binary search
- B) Fast-slow pointers
- C) Heap
- D) Trie

*Answer: B* - Floyd.

**82. Dijkstra fails with:**  
- A) Positive weights
- B) Negative edge weights
- C) Sparse graphs
- D) Dense graphs

*Answer: B* - Needs non-negative.

**83. Inorder traversal of BST gives:**  
- A) Random
- B) Sorted order
- C) Reverse order
- D) Level order

*Answer: B* - Sorted ascending.

**84. Hash map average lookup:**  
- A) O(1)
- B) O(n)
- C) O(log n)
- D) O(n^2)

*Answer: A* - Average O(1).

**85. Topological sort applies to:**  
- A) Any graph
- B) DAG
- C) Undirected graphs
- D) Trees only

*Answer: B* - Directed acyclic.

**86. Space complexity of recursive DFS on a tree of height h:**  
- A) O(1)
- B) O(h)
- C) O(n^2)
- D) O(log n) always

*Answer: B* - Call stack depth.

**87. Which problem is classic 0/1 knapsack?**  
- A) Coin change count ways (unbounded)
- B) Partition equal subset sum
- C) Fibonacci
- D) LIS only

*Answer: B* - Subset selection with capacity.

**88. Union-Find with path compression + rank is about:**  
- A) O(n)
- B) O(alpha(n)) amortized
- C) O(log^2 n)
- D) O(n^2)

*Answer: B* - Inverse Ackermann.

**89. Min number of comparisons to find max of n elements:**  
- A) n
- B) n-1
- C) log n
- D) 2n

*Answer: B* - n-1.

**90. Trie search time for word length L:**  
- A) O(n)
- B) O(L)
- C) O(L^2)
- D) O(log L)

*Answer: B* - Walk L nodes.


## Web / Full Stack

**91. typeof null in JS:**  
- A) null
- B) undefined
- C) object
- D) number

*Answer: C* - Historic quirk.

**92. Which runs first?**  
- A) setTimeout 0
- B) Promise.then
- C) Both same
- D) Neither

*Answer: B* - Microtasks before macrotasks.

**93. let and const are:**  
- A) Function scoped
- B) Block scoped
- C) Global only
- D) Hoisted as undefined

*Answer: B* - Block scoped with TDZ.

**94. React key prop is used for:**  
- A) Styling
- B) Identifying list items
- C) Routing
- D) State

*Answer: B* - Reconciliation.

**95. useEffect with [] runs:**  
- A) Every render
- B) Once after mount
- C) Never
- D) Before render

*Answer: B* - On mount.

**96. Safest place for refresh token in browser:**  
- A) localStorage
- B) HttpOnly Secure cookie
- C) URL
- D) Global variable

*Answer: B* - Not readable by JS.

**97. XSS is mitigated by:**  
- A) Output escaping and CSP
- B) Using GET
- C) Longer passwords
- D) Gzip

*Answer: A* - Escape + CSP.

**98. SQL injection is prevented by:**  
- A) Parameterized queries
- B) Hashing passwords
- C) CORS
- D) HTTPS only

*Answer: A* - Parameters separate data from code.

**99. CSRF is mitigated by:**  
- A) SameSite cookies / CSRF tokens
- B) Minification
- C) Caching
- D) Indexes

*Answer: A* - Prevent cross-site forged requests.

**100. JWT payload is:**  
- A) Encrypted by default
- B) Base64 encoded (readable)
- C) Hashed
- D) Compressed binary only

*Answer: B* - Signed, not encrypted.

**101. Express middleware signature:**  
- A) (req,res,next)
- B) (a,b)
- C) (err)
- D) (ctx)

*Answer: A* - Standard.

**102. REST: create resource uses:**  
- A) GET
- B) POST
- C) DELETE
- D) HEAD

*Answer: B* - POST.

**103. Which is stateless?**  
- A) HTTP
- B) FTP session
- C) Telnet
- D) SSH

*Answer: A* - HTTP is stateless.

**104. SSR advantage:**  
- A) Better SEO and first paint
- B) No server needed
- C) No JS
- D) Smaller DB

*Answer: A* - HTML pre-rendered.

**105. localStorage capacity approx:**  
- A) 4 KB
- B) 5-10 MB
- C) 1 GB
- D) Unlimited

*Answer: B* - About 5 MB.


## Docker / Git / Linux

**106. Docker containers share:**  
- A) Guest OS each
- B) Host kernel
- C) Hypervisor
- D) BIOS

*Answer: B* - Shared kernel.

**107. Command to list running containers:**  
- A) docker ps
- B) docker images
- C) docker run
- D) docker ls -a only

*Answer: A* - docker ps.

**108. Dockerfile instruction for default command:**  
- A) RUN
- B) CMD
- C) COPY
- D) FROM

*Answer: B* - CMD.

**109. git reset --hard HEAD~1 will:**  
- A) Create new commit
- B) Discard last commit and changes
- C) Push changes
- D) Merge

*Answer: B* - Destructive.

**110. Safe way to undo a pushed commit:**  
- A) reset --hard + force push
- B) git revert
- C) delete branch
- D) rebase shared

*Answer: B* - Revert adds an undo commit.

**111. chmod 644 gives:**  
- A) rw-r--r--
- B) rwxr-xr-x
- C) rw-rw-rw-
- D) r--r--r--

*Answer: A* - 6=rw,4=r.

**112. kill -9 sends:**  
- A) SIGTERM
- B) SIGKILL
- C) SIGINT
- D) SIGHUP

*Answer: B* - Cannot be caught.

**113. Which keeps data after container removal?**  
- A) Container layer
- B) Named volume
- C) tmpfs
- D) Image

*Answer: B* - Volumes persist.

**114. Kubernetes smallest deployable unit:**  
- A) Node
- B) Pod
- C) Service
- D) Deployment

*Answer: B* - Pod.

**115. CI means:**  
- A) Continuous Integration
- B) Code Inspection
- C) Central Index
- D) Container Image

*Answer: A* - Integrate and test often.

