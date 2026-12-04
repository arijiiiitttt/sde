# CN - Interview Questions & Answers

**Q1. OSI vs TCP/IP model?** OSI is a 7-layer conceptual model; TCP/IP is the practical 4-layer one (app, transport, internet, link). Memorize layer->protocol->PDU table.

**Q2. TCP vs UDP?** TCP reliable, ordered, connection-oriented, congestion controlled; UDP unreliable, faster, no handshake. UDP for DNS, streaming, games.

**Q3. Explain TCP 3-way handshake. Why 3 and not 2?** SYN, SYN-ACK, ACK. Both sides must confirm their initial sequence numbers and that the other can send and receive; 2-way can't confirm the client's receipt and allows stale SYNs to open half connections.

**Q4. What happens when you type google.com in the browser?** (See concepts section 7: DNS -> TCP -> TLS -> HTTP -> render.)

**Q5. DNS - how does resolution work? Which protocol/port?** Recursive resolver walks root -> TLD -> authoritative; results cached by TTL. Port 53 over UDP (TCP for large/zone transfers).

**Q6. HTTP vs HTTPS?** HTTPS = HTTP over TLS: encryption, integrity, server authentication.

**Q7. How does TLS handshake work (simply)?** Hello + cert -> verify via CA chain -> key exchange (ECDHE) -> shared symmetric key -> encrypted app data.

**Q8. GET vs POST? PUT vs PATCH? What is idempotency?** GET reads (safe, cacheable), POST creates/non-idempotent action. PUT replaces whole resource, PATCH partial. Idempotent = repeating gives same server state (GET, PUT, DELETE).

**Q9. Common HTTP status codes?** 200 OK, 201 Created, 204 No Content, 301/302, 304, 400, 401, 403, 404, 409, 429, 500, 502, 503, 504.

**Q10. 401 vs 403?** 401 = not authenticated (no/invalid credentials). 403 = authenticated but not allowed.

**Q11. Cookies vs sessions vs JWT?** Cookie = client-side small data sent each request. Session = server-side state keyed by cookie id. JWT = signed self-contained token, stateless but hard to revoke; store securely (HttpOnly cookie preferable to localStorage for XSS).

**Q12. What is CORS and why does it exist?** Browser same-origin policy blocks cross-origin reads; CORS headers let server opt in. It is enforced by browsers, not servers; preflight for non-simple requests.

**Q13. HTTP/1.1 vs HTTP/2 vs HTTP/3?** 1.1 persistent but head-of-line blocking; 2 multiplexed streams + header compression over TCP; 3 over QUIC (UDP) removes TCP-level HOL blocking, faster handshake.

**Q14. What is a load balancer? L4 vs L7?** Distributes traffic across servers. L4 routes on IP/port (fast); L7 on HTTP info (path/header, smarter). Algorithms: RR, least connections, IP-hash, consistent hashing. Health checks remove dead nodes.

**Q15. Forward proxy vs reverse proxy?** Forward sits in front of clients; reverse in front of servers (nginx, TLS termination, caching).

**Q16. What is a CDN?** Geo-distributed edge caches reduce latency and origin load; cache static assets; also DDoS absorption.

**Q17. What is NAT? Why needed?** Translates private IPs to public IP:port; IPv4 shortage and basic isolation.

**Q18. IPv4 vs IPv6?** 32-bit vs 128-bit; IPv6 removes NAT need, simplifies header, built-in IPsec support.

**Q19. How does ARP work?** Broadcast "who has IP x?"; owner replies with MAC; cached in ARP table.

**Q20. Switch vs router vs hub?** Hub broadcasts to all (L1); switch forwards frames by MAC (L2); router forwards packets between networks by IP (L3).

**Q21. What is subnetting? How many hosts in /26?** Dividing network by borrowing host bits. /26 -> 2^(32-26)=64 addresses, 62 usable.

**Q22. WebSocket vs HTTP polling vs SSE?** WebSocket: bidirectional persistent; SSE: server->client only, simple, auto-reconnect; polling: repeated requests (wasteful). Choose WS for chat/games, SSE for feeds/notifications.

**Q23. What is TCP congestion control?** Sender limits in-flight data using cwnd: slow start (double each RTT), then linear growth; on loss shrink window. Prevents network collapse.

**Q24. Flow control vs congestion control?** Flow: sender vs receiver capacity (rwnd). Congestion: sender vs network capacity (cwnd).

**Q25. What is TIME_WAIT? Why many sockets in it?** After active close, socket waits 2*MSL so late packets don't corrupt new connections; many short connections from a client/proxy can exhaust ports -> use keep-alive/pooling.

**Q26. Latency vs bandwidth vs throughput?** Latency: delay for one packet; bandwidth: max capacity; throughput: actual achieved rate.

**Q27. How to secure an API over the network?** HTTPS everywhere, authN/authZ, rate limiting, input validation, CORS config, secrets in env/manager, WAF, logging.

**Q28. What is a socket? What is a port?** Socket = endpoint (IP+port+protocol) for communication; port = 16-bit number identifying a process/service on a host.

**Q29. What is a MAC address vs IP address?** MAC: hardware ID on local link; IP: logical, routable address.

**Q30. How does traceroute work?** Sends packets with increasing TTL; each router that decrements TTL to 0 returns ICMP Time Exceeded, revealing the hop.

**Q31. What is ping? Which protocol?** ICMP Echo request/reply to test reachability and RTT.

**Q32. DDoS - how to mitigate?** CDN/anycast, rate limiting, WAF, SYN cookies, autoscaling, blackhole/scrubbing services.

**Q33. What is a proxy vs VPN vs firewall?** Proxy relays app-level requests; VPN encrypts all traffic via tunnel; firewall filters traffic by rules.

**Q34. What is keep-alive?** Reuse one TCP connection for multiple HTTP requests, avoiding repeated handshakes.
