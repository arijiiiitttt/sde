# HLD Case Studies - Exercises
1. Close the file. Re-draw the diagram for designs #1, #3, #4, #11 from memory and explain each box aloud. Compare, note gaps.
2. For each of 10 designs, write a 5-line "elevator pitch" answer to "How would you scale this 100x?".
3. Do all estimates again with different numbers (10x users, different payload size).
4. Pick 3 designs and list the top 3 failure scenarios + mitigation (e.g., cache down, DB primary fails, region outage, hot key, poison message).
5. Pair-practice: friend plays interviewer and changes requirements mid-way (add real-time, add multi-region, add 10x writes); adapt your design.
6. Implement a mini version of two designs (URL shortener with Redis + Postgres; chat with WebSocket + Redis pub/sub) and load test them.
