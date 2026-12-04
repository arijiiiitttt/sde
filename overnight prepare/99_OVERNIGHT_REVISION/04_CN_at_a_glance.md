# CN at a glance
- **OSI**: Physical, Data link (MAC, switch, frame), Network (IP, router, packet), Transport (TCP/UDP, port, segment), Session, Presentation, Application. **TCP/IP**: Link, Internet, Transport, Application.
- **TCP**: reliable, ordered, handshake (SYN, SYN-ACK, ACK), flow control (rwnd), congestion control (slow start, AIMD), 4-way close, TIME_WAIT. **UDP**: fast, no guarantees (DNS, streaming, QUIC).
- **IP**: IPv4 32-bit, IPv6 128-bit, CIDR (/24 = 256 addr, 254 hosts), private ranges 10/8, 172.16/12, 192.168/16, NAT, DHCP (DORA), ARP (IP->MAC), ICMP (ping, traceroute via TTL).
- **DNS**: resolver -> root -> TLD -> authoritative; records A, AAAA, CNAME, MX, NS, TXT; TTL caching; UDP 53.
- **HTTP**: methods (GET safe/idempotent, POST, PUT idempotent, PATCH, DELETE), status (2xx/3xx/4xx/5xx; 401 vs 403; 301 vs 302; 429; 502/503/504), headers (Cache-Control, ETag, Authorization, Cookie), stateless. HTTP/1.1 keep-alive, HTTP/2 multiplexing, HTTP/3 QUIC (UDP).
- **HTTPS/TLS**: cert chain verify -> ECDHE key exchange -> symmetric AES; gives confidentiality, integrity, authentication.
- **Cookies/session/JWT**; **CORS** (browser enforced, preflight OPTIONS); **WebSocket** (bi-directional), **SSE**, **long polling**, **gRPC**.
- **Infra**: load balancer (L4/L7), reverse proxy, forward proxy, CDN, API gateway, firewall, VPN.
- **URL -> page**: cache -> DNS -> TCP -> TLS -> HTTP -> server -> response -> parse DOM/CSSOM -> render.
- Ports: 22 SSH, 53 DNS, 80, 443, 25 SMTP, 3306 MySQL, 5432 Postgres, 6379 Redis, 27017 Mongo.
Top mistakes: saying switches use IP (they use MAC); mixing flow vs congestion control; 401 vs 403; claiming CORS is a server-side security.
