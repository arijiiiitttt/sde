# CN - Exercises

## Hands-on (do all - 2 hrs)
1. `ping google.com`, `traceroute google.com` (`tracert` on Windows). Explain each hop and the TTL idea.
2. `nslookup google.com` / `dig google.com +trace` - identify root, TLD, authoritative servers.
3. `curl -v https://example.com` - find: TLS version, HTTP version, status line, headers, cache headers.
4. `curl -I`, `curl -X POST -d '{"a":1}' -H "Content-Type: application/json" https://httpbin.org/post`.
5. Open browser DevTools -> Network tab: load a site, inspect timing (DNS, connect, TLS, TTFB, download), HTTP/2 vs HTTP/1.1, cache hits (304).
6. Wireshark: capture a TCP handshake (`tcp.flags.syn==1`) and a DNS query (`dns`). Identify SYN, SYN-ACK, ACK.
7. `netstat -tulpn` / `ss -tulpn`: list listening ports. `lsof -i :3000` to find a process.
8. Write a TCP echo server and client with sockets (Python/Node/Java). Then make it handle multiple clients (threads or asyncio).
9. Build a tiny HTTP server from raw sockets that returns "Hello" with correct headers (no framework).
10. Run an express/flask server and test CORS: call it from a page on another origin, see the error, then fix with proper headers.

## Numericals
1. Subnet `192.168.10.0/26`: number of subnets in a /24, hosts per subnet, network/broadcast/usable range of the 2nd subnet. (4 subnets, 62 hosts, 2nd: 192.168.10.64 - .127, usable .65-.126)
2. How long to send a 10 MB file over a 100 Mbps link (ignore overhead)? (10*8/100 = 0.8 s)
3. RTT 50 ms, TCP window 64 KB -> max throughput? (64KB/0.05s ~ 1.28 MB/s ~ 10.5 Mbps)
4. Is 172.20.5.4 private? 172.32.0.1? (yes - in 172.16/12; no)
5. A /20 has how many addresses? (4096)

## Explain out loud (90 seconds each)
- "Type a URL and press enter" end to end.
- "How does HTTPS keep my password safe?"
- "Why is a JWT not automatically more secure than a session cookie?"
- "Design a very basic load-balancing setup for 3 app servers."
