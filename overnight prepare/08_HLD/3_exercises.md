# HLD - Exercises

## A. Estimation drills (paper)
1. Twitter-like: 300M MAU, 100M DAU, each posts 2 tweets/day and reads 100 tweets/day. Compute write QPS, read QPS (avg/peak), storage per year for text (300 B) + 10% with 200 KB images.
2. URL shortener: 100M new URLs/month, 100:1 read:write, keep 5 years. QPS, storage, cache size for 20% hot data.
3. Video platform: 500 hours uploaded per minute, avg 1 GB/hour raw. Daily storage; with 3 transcoded copies.
4. Chat: 500M users, 40 msgs/user/day, 100 B/msg. QPS, per-year storage.

## B. Design these (practice each in 45 min on paper/whiteboard; then compare with a reference from system-design-primer, ByteByteGo, or YouTube)
Beginner: URL shortener, Pastebin, Rate limiter, Key-value store, Unique ID generator, Web crawler.
Intermediate: News feed, Chat app, Notification system, Typeahead/autocomplete, File storage (Dropbox), Photo sharing (Instagram), Ticket booking.
Advanced: YouTube/Netflix, Uber, Google Docs, Distributed message queue, Payment system, Metrics/monitoring system, Distributed cache, Search engine.

For each, produce a one-page note with:
1. Requirements + assumptions  2. Estimates  3. API  4. Schema  5. Diagram  6. Deep-dive (2 topics)  7. Bottlenecks + trade-offs.

## C. Tiny coding labs
1. Implement consistent hashing with virtual nodes; add/remove nodes and measure key movement.
2. Implement a Bloom filter (bit array + k hash functions); measure false-positive rate.
3. Build a token-bucket rate limiter backed by Redis (INCR + Lua).
4. Build a simple pub/sub with Redis or an in-memory broker; add consumer groups.
5. Run 2 app instances behind nginx (round robin) via docker-compose; kill one and observe behaviour.
6. Add a Redis cache-aside layer to a CRUD API and measure latency with/without cache (use `wrk` or `ab`).

## D. Reading list (in order)
1. System Design Primer (GitHub) 2. ByteByteGo / Alex Xu Vol.1 3. DDIA chapters 1-3, 5-7 4. Company engineering blogs (Uber, Netflix, Discord, Meta, Cloudflare) 5. "Scaling to your first 10 million users" (AWS talk).

## E. Self-check rubric
- Did I ask clarifying questions? Did I do estimates? Did I discuss at least 2 trade-offs and 1 failure scenario? Did I mention monitoring and security? Did I keep it simple first and scale later?
