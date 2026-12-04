# Computer Networks - Concepts

## 1. Models
**OSI (7)**: Physical, Data Link, Network, Transport, Session, Presentation, Application.
**TCP/IP (4)**: Link, Internet, Transport, Application.
| Layer | Unit (PDU) | Examples | Addressing |
|---|---|---|---|
| Application | data/message | HTTP, DNS, SMTP, FTP, SSH | - |
| Transport | segment (TCP) / datagram (UDP) | TCP, UDP, QUIC | port |
| Network | packet | IP, ICMP, routers | IP address |
| Data link | frame | Ethernet, Wi-Fi, switches, ARP | MAC address |
| Physical | bits | cables, signals | - |
Encapsulation: each layer adds its header on the way down.

## 2. IP addressing
- IPv4 32-bit (e.g., 192.168.1.10), IPv6 128-bit. CIDR: `/24` = 256 addresses (254 usable hosts). Subnet mask separates network and host bits.
- Private ranges: 10.0.0.0/8, 172.16.0.0/12, 192.168.0.0/16. Loopback 127.0.0.1.
- **NAT**: maps private IPs to a public IP (port translation) -> conserves IPv4 addresses.
- **DHCP**: auto-assigns IP, gateway, DNS (DORA: Discover, Offer, Request, Ack).
- **ARP**: resolves IP -> MAC on local network.
- Routing: longest-prefix match; routing protocols: RIP/OSPF (interior), BGP (between ASes, the internet's glue).
- **ICMP**: ping, traceroute (TTL expiry).

## 3. Transport layer: TCP vs UDP
| | TCP | UDP |
|---|---|---|
| Connection | connection-oriented (handshake) | connectionless |
| Reliability | ACKs, retransmit, ordering | none |
| Flow/congestion control | yes | no |
| Speed/overhead | slower, heavier header (20 B) | faster, 8 B header |
| Use | HTTP(S), SSH, email, DB | DNS, video/voice streaming, gaming, QUIC/HTTP3 |

- **3-way handshake**: SYN -> SYN-ACK -> ACK. **Teardown**: FIN, ACK, FIN, ACK (4-way). TIME_WAIT state ensures delayed packets die.
- **Flow control**: receiver window (rwnd) prevents overwhelming receiver. **Congestion control**: cwnd - slow start (exponential), congestion avoidance (additive increase), on loss multiplicative decrease (AIMD); fast retransmit/recovery; algorithms: Reno, CUBIC, BBR.
- Sliding window protocols: Go-Back-N vs Selective Repeat.
- Sockets: (src IP, src port, dst IP, dst port) uniquely identify a connection. Well-known ports: 22 SSH, 53 DNS, 80 HTTP, 443 HTTPS, 25 SMTP, 3306 MySQL, 5432 Postgres, 6379 Redis, 27017 MongoDB.

## 4. DNS
Hierarchy: root -> TLD (.com) -> authoritative. Resolution: browser/OS cache -> recursive resolver -> root -> TLD -> authoritative -> IP. Records: A (IPv4), AAAA (IPv6), CNAME (alias), MX (mail), NS, TXT, SOA. TTL controls caching. Mostly UDP/53 (TCP for large responses). DNS load balancing, GeoDNS, DNS over HTTPS.

## 5. HTTP
- Request: method + path + headers + body. Response: status + headers + body. Stateless.
- Methods: GET (safe, idempotent), POST (create, not idempotent), PUT (replace, idempotent), PATCH (partial), DELETE (idempotent), HEAD, OPTIONS (CORS preflight).
- Status: 1xx info, 2xx success (200, 201, 204), 3xx redirect (301 permanent, 302/307 temporary, 304 not modified), 4xx client (400, 401 unauthenticated, 403 forbidden, 404, 405, 409 conflict, 429 too many requests), 5xx server (500, 502 bad gateway, 503, 504 gateway timeout).
- Headers: `Content-Type`, `Authorization`, `Cookie/Set-Cookie`, `Cache-Control`, `ETag`, `If-None-Match`, `Accept`, `User-Agent`, `Host`, `Origin`, `Location`.
- Versions: HTTP/1.1 (persistent connections, head-of-line blocking), HTTP/2 (multiplexing, header compression, binary framing), HTTP/3 (QUIC over UDP, no TCP HOL blocking).
- **Cookies** (server-set, sent automatically; flags HttpOnly, Secure, SameSite) vs **sessions** (server state keyed by session id) vs **tokens/JWT** (stateless).
- **Caching**: browser/CDN/proxy; `Cache-Control: max-age`, validation via ETag/Last-Modified.
- **CORS**: browser blocks cross-origin requests unless server sends `Access-Control-Allow-Origin` etc.; preflight OPTIONS for non-simple requests.
- **REST**: resources + HTTP verbs, stateless, uniform interface. **WebSocket**: full-duplex over one TCP connection (upgrade from HTTP). **SSE**: server -> client stream. **Long polling**: simulated push. **gRPC**: HTTP/2 + protobuf, great for microservices.

## 6. HTTPS / TLS
- TLS gives confidentiality, integrity, authentication. Handshake: client hello (ciphers) -> server hello + certificate -> verify cert chain (CA) -> key exchange (ECDHE) -> derive symmetric session key -> encrypted traffic. TLS 1.3 = 1-RTT (0-RTT resumption).
- Asymmetric crypto for key exchange/auth (RSA/ECDSA), symmetric (AES-GCM) for bulk data, hashes (SHA-256) for integrity, certificates (X.509) bind public key to domain.
- Man-in-the-middle protected by certificate validation. HSTS forces HTTPS.

## 7. What happens when you type a URL (classic!)
1. Browser checks cache/HSTS; parses URL. 2. DNS resolution -> IP. 3. TCP handshake to IP:443. 4. TLS handshake. 5. HTTP request sent (maybe via CDN / load balancer / reverse proxy). 6. Server processes (app + DB), returns response. 7. Browser parses HTML -> builds DOM/CSSOM -> fetches CSS/JS/images (HTTP/2 multiplex) -> render, run JS. 8. Connection kept alive / closed.

## 9. Infrastructure pieces
- **Load balancer** (L4 by IP/port vs L7 by HTTP content), algorithms: round robin, least connections, IP hash, consistent hashing.
- **Reverse proxy** (nginx): TLS termination, caching, compression, routing. **Forward proxy**: client-side (VPN/anonymity). **CDN**: edge caches static content near users. **API gateway**: auth, rate limit, routing.
- **Firewall**: packet filter by rules. **VPN**: encrypted tunnel. **Proxy vs VPN**.
- **LAN/WAN/MAN**, switch (L2, MAC table) vs router (L3) vs hub (dumb, L1) vs bridge.
- **Latency vs bandwidth vs throughput**; RTT. 
- **Wi-Fi/Ethernet**: CSMA/CD (wired, historical), CSMA/CA (wireless); MAC address 48-bit.
- **Error detection**: parity, checksum, CRC. **Subnetting**: split a network by borrowing host bits.
- **Network security**: DDoS (rate limiting, WAF, CDN), SQL injection, XSS/CSRF are app-level (see Web). Ports scanning, SYN flood.

## 10. Socket programming basics
Server: `socket -> bind -> listen -> accept -> recv/send -> close`. Client: `socket -> connect -> send/recv -> close`. Multiplexing: select/poll/epoll.
