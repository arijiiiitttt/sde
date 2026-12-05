% Reliability, Security & Operations
% SLOs, resilience patterns, observability, capacity, disaster recovery, authentication and authorisation, encryption, OWASP, cost
% Book 09 of 12  |  Level: Intermediate to Advanced  |  Code: com.sd.hld.resilience, hld.ratelimit
# 1. Reliability engineering
## 1.1 SLI, SLO, SLA and error budgets
- **SLI** (indicator): a measurement, e.g., fraction of requests under 300 ms and non-5xx.
- **SLO** (objective): target for an SLI over a window, e.g., 99.9% over 30 days.
- **SLA**: contractual promise with penalties (set looser than the internal SLO).
- **Error budget** = 1 - SLO. 99.9% over 30 days allows 43.2 minutes of unreliability. If budget remains, ship features faster; if exhausted, freeze risky changes and invest in reliability. This turns the reliability-vs-velocity argument into data.
Choose SLIs from the user's perspective: availability (success ratio), latency (percentile), correctness/freshness, durability. Use **multi-window, multi-burn-rate alerts** (page when burning budget 14x over 1 hour *and* 5 minutes; ticket for slow burns).

## 1.2 The four golden signals
**Latency** (separate successful and failed requests), **Traffic**, **Errors**, **Saturation**. Pair with RED for services (Rate, Errors, Duration) and USE for resources (Utilisation, Saturation, Errors).

## 1.3 Failure is normal: design assumptions
Disks die, networks partition, dependencies slow down, deploys break things, humans make mistakes. Target **graceful degradation** over perfection.

# 2. Resilience patterns (`hld/resilience`)
| Pattern | Purpose | Key parameters | Code |
|---|---|---|---|
| **Timeouts** | Never wait forever; free resources | Per-call and end-to-end deadline propagation | `BulkheadAndTimeout` |
| **Retries** | Recover from transient faults | Max attempts, exponential backoff, **jitter**, retry only idempotent + transient errors, retry budgets (<10% extra load) | `RetryPolicy` |
| **Circuit breaker** | Stop hammering a failing dependency; fail fast; allow recovery probes | Failure threshold, cool-down, half-open probes | `CircuitBreaker` |
| **Bulkhead** | Isolate resources per dependency/tenant | Concurrency limit per pool | `BulkheadAndTimeout` |
| **Rate limiting / quotas** | Protect from overload and abuse | Token bucket per key | `RateLimiters` |
| **Load shedding** | Drop low-priority work under overload to keep core alive | Priority classes, queue-length/latency thresholds | n/a |
| **Backpressure** | Propagate "slow down" upstream | Bounded queues, reactive streams, 429/503 | `CustomThreadPool` rejection |
| **Hedged requests** | Cut tail latency: send a second request after P95 delay | Hedge delay, only for idempotent reads | `BulkheadAndTimeout.hedged` |
| **Idempotency keys** | Make retries safe | Key store with TTL | `IdempotencyKeys` |
| **Fallbacks / graceful degradation** | Serve cached/default content when dependency fails | Staleness bounds | `CircuitBreaker` fallback |
| **Health checks** | Remove bad instances from rotation | Shallow (liveness) vs deep (readiness) | `LoadBalancers` |
| **Redundancy & failover** | Survive component loss | N+1, multi-AZ | Book 05 |

## 2.1 Retry storms and metastable failures
Naive retries multiply load exactly when a dependency is struggling: with 3 layers each retrying 3 times, one failing call can become **27 requests**. Countermeasures: retry at **one layer only**, use **jitter** (avoids synchronised waves), **retry budgets**, circuit breakers, and deadline propagation so work already abandoned by the caller is cancelled. **Metastable failure**: a system stays overloaded even after the trigger is gone because retries/queued work sustain the load; fix with load shedding, queue limits, and shedding stale requests.

## 2.2 Timeouts and deadlines
Set the timeout shorter than the caller's remaining deadline; propagate a deadline (`grpc-timeout`) through the call chain; choose values from measured latency percentiles (P99.9 + margin), not guesses. Total retries x timeout must fit the user's patience budget.

## 2.3 Graceful degradation examples
Recommendations fail: show popular items. Search down: show cached trending. Payment provider A down: route to provider B. Read-only mode during DB failover. Disable expensive features via feature flags when saturated.

## 2.4 Overload control
Little's Law and queueing: queues grow without bound when arrival rate > service rate. Use **bounded queues**, reject early (fail fast), adaptive concurrency limits (Netflix Gradient, TCP Vegas-style), **priority-based admission**, CoDel-style queue delay control, and autoscaling with sufficient lead time (autoscaling is too slow for sudden spikes: keep headroom).

# 3. Observability
## 3.1 Three pillars (plus events)
| Pillar | What | Tools | Tips |
|---|---|---|---|
| Metrics | Aggregated numbers over time | Prometheus, Datadog, CloudWatch | Low cardinality labels; histograms for latency; RED/USE |
| Logs | Discrete events | ELK/OpenSearch, Loki, Splunk | Structured JSON, correlation id, no PII, sampling |
| Traces | Request path across services | OpenTelemetry, Jaeger, Tempo | Propagate context headers (W3C `traceparent`); sample (head/tail) |
| Profiles | CPU/memory hot spots | pprof, JFR, Pyroscope | Continuous profiling |
Time-series storage and downsampling (see `MetricsMonitoring`): store raw for days, rollups for months.

## 3.2 Alerting principles
Alert on **symptoms** (user-visible SLO burn), not causes (CPU 80%). Every page must be urgent, actionable, and need a human. Include runbook links, dashboards, recent deploys. Reduce noise: aggregation, deduplication, grouping, flapping suppression (require N consecutive windows: `MetricsMonitoring.alert`). Distinguish **page** (wake someone) from **ticket** (business hours).

## 3.3 Debugging playbook
1. Is it affecting users (SLO dashboard)? 2. What changed (deploys, flags, config, traffic)? 3. Which layer (edge, service, DB, dependency) using traces? 4. Mitigate first (rollback, failover, shed load), root-cause later. 5. Capture evidence (logs, heap/thread dumps, `jstack`, flame graphs).

## 3.4 Incident management and postmortems
Roles: incident commander, communications lead, operations lead. Severity levels, status page updates, timeline. **Blameless postmortem**: impact, timeline, root causes (multiple contributing factors), what went well/badly, action items with owners and dates. Track **MTTD, MTTR**, repeat incidents.

# 4. Capacity planning and autoscaling
- Model demand (growth, seasonality, launches) and **per-instance capacity** from load tests (find the knee where latency rises).
- Provision for **peak + headroom** (30-50%) and **N+1/N+2** failure tolerance; consider a whole AZ loss (capacity must handle it: with 3 AZs run at <= 66% utilisation).
- **Autoscaling**: reactive (CPU/QPS/queue depth), scheduled (known peaks), predictive. Tune cool-downs, scale-out faster than scale-in; watch downstream limits (DB connections); warm-up time for JVMs and caches.
- **Load testing** (k6, Gatling, Locust): baseline, stress (break point), soak (leaks), spike; use production-like data; test failure modes too.
- Cost-aware: right-size, spot/preemptible for stateless batch, reserved/savings plans for steady load, autoscale to zero where possible.

# 5. Backup, disaster recovery and multi-region
## 5.1 Backups
Follow **3-2-1** (3 copies, 2 media types, 1 offsite/immutable). Point-in-time recovery via WAL archiving. **A backup that has never been restored is not a backup**: rehearse restores. Protect against ransomware with immutable/air-gapped copies and separate credentials.

## 5.2 DR tiers (RTO/RPO)
| Strategy | RTO | RPO | Cost |
|---|---|---|---|
| Backup and restore | Hours | Hours | $ |
| Pilot light (minimal core always on) | 10s of minutes | Minutes | $$ |
| Warm standby (scaled-down copy) | Minutes | Seconds-minutes | $$$ |
| Active-active multi-region | Seconds | ~0 | $$$$ |

## 5.3 Multi-region design questions
- **Routing**: GeoDNS/anycast, health-based failover, regional isolation (cells).
- **Data**: single-writer region with async replicas (simpler; failover RPO > 0), multi-leader with conflict resolution (`Crdts`), or globally consistent DB (Spanner/CockroachDB) at higher write latency. Pin user data to a **home region** (also for residency laws).
- **State and sessions**: stateless services; replicate caches or tolerate cold start.
- **Failover testing**: game days; automated runbooks; avoid dependencies that exist in only one region (global control plane, DNS, auth) - the "hidden global dependency".
- **Cell-based architecture**: partition customers into independent cells so a failure hits a bounded fraction (blast radius).

## 5.4 Safe change management
Small, frequent, reversible changes; canary + automatic rollback on SLO regression; feature flags; schema expand-contract; **change freeze** around peak events; peer review and automated checks; staged rollout across regions (one region at a time).

# 6. Security fundamentals
## 6.1 Principles
**Defence in depth**, **least privilege**, **secure by default**, **fail closed**, **zero trust** (never trust the network; authenticate and authorise every request, including service-to-service), minimise attack surface, **assume breach** (detection, containment), separate duties, and **threat modelling** early (STRIDE: Spoofing, Tampering, Repudiation, Information disclosure, Denial of service, Elevation of privilege).

## 6.2 Authentication (who are you?)
- **Passwords**: store only salted, slow hashes (**Argon2id**, scrypt, bcrypt); never encryption or fast hashes (SHA-256). Enforce breach-password checks, rate limit attempts, lockout/backoff.
- **MFA**: TOTP, WebAuthn/passkeys (phishing-resistant), push (fatigue risk), SMS (weak).
- **Sessions**: opaque random session ids in `HttpOnly; Secure; SameSite` cookies; rotate on login; expire; server-side revocation. Good for browsers.
- **Tokens (JWT)**: signed claims (`sub`, `exp`, `aud`, `iss`, roles). Stateless verification scales well but **revocation is hard**: use short lifetimes (5-15 min) + refresh tokens (rotating, stored server-side, revocable). Pitfalls: accepting `alg: none`, algorithm confusion (HS256 vs RS256), not validating `aud/iss/exp`, storing in localStorage (XSS exposure), putting sensitive data in claims (payload is only base64-encoded).
- **API keys**: identify applications; hash at rest, scope, rotate, prefix for leak detection.
- **mTLS**: both sides present certificates; ideal for service-to-service identity (SPIFFE/SPIRE).

## 6.3 OAuth 2.0 and OpenID Connect
OAuth 2.0 = **delegated authorisation** (access tokens for APIs); OIDC adds **authentication** (ID token). Prefer **Authorization Code flow with PKCE** for SPAs/mobile/web; **Client Credentials** for service-to-service; avoid Implicit and Resource Owner Password flows. Scopes limit access. Validate `state` (CSRF) and `nonce`; exact-match redirect URIs. Components: authorisation server (Keycloak, Auth0, Okta, Cognito), resource server (your API), client, resource owner. **SSO/SAML** for enterprise identity federation.

## 6.4 Authorisation (what can you do?)
| Model | Description | Use |
|---|---|---|
| ACL | Per-resource list of principals | Files, simple systems |
| **RBAC** | Roles to permissions | Most apps |
| **ABAC / policy-based** | Decisions from attributes (user dept, resource owner, time, risk) | Fine-grained, contextual (OPA, Cedar) |
| ReBAC | Relationship graph ("viewer of folder implies viewer of doc") | Google Zanzibar, SpiceDB, OpenFGA |
Enforce on the **server** at every endpoint and **object level** (BOLA/IDOR: user 5 must not fetch `/orders/9` belonging to user 6). Centralise policy decision, distribute enforcement; log decisions.

## 6.5 Transport and data protection
- **TLS 1.2+ (prefer 1.3)** everywhere, including internal traffic; HSTS; certificate automation (ACME), short-lived certs; pin or validate properly.
- **Encryption at rest**: disk/DB/object-store encryption; **envelope encryption**: data key encrypts data, master key (in KMS/HSM) encrypts data keys; rotate keys; per-tenant keys for isolation; client-side/field-level encryption for most sensitive fields (card numbers, SSNs).
- **Secrets management**: Vault/KMS/Secrets Manager; short-lived dynamic credentials; no secrets in code, images, logs, or env dumps; scan repos.
- **Hashing vs encryption vs signing vs encoding** (do not confuse): hash = one-way integrity/fingerprint (`SHA-256`); encryption = reversible confidentiality (`AES-GCM`); signature/MAC = authenticity (`HMAC`, as in presigned URLs in `BlobStoreS3Lite`; compare MACs in constant time); base64 = encoding, no security.
- **PII and privacy**: minimise collection, classify data, mask in logs, retention limits, deletion workflows (GDPR/CCPA: access, erasure, portability), consent, data residency, pseudonymisation/tokenisation (PCI scope reduction: tokenise card numbers with a vault provider).

## 6.6 Application security: OWASP Top 10 mapping
| Risk | Prevention |
|---|---|
| Broken access control (IDOR/BOLA) | Server-side authorisation on every object; deny by default |
| Cryptographic failures | TLS, strong algorithms, key management, no custom crypto |
| **Injection** (SQL, NoSQL, OS, LDAP) | **Parameterised queries**/prepared statements, ORM binding, input validation, least-privilege DB user |
| Insecure design | Threat modelling, abuse cases, rate limits, secure defaults |
| Security misconfiguration | Hardened baselines, IaC scanning, disable debug endpoints, least-privilege cloud IAM |
| Vulnerable components / supply chain | SCA scanning, SBOM, pinned dependencies and verified artifacts, minimal base images, signed builds |
| Authentication failures | MFA, password hashing, session management, brute-force protection |
| Integrity failures | Signed updates, verify deserialised data, avoid unsafe deserialisation |
| Logging/monitoring failures | Audit trails, alert on auth anomalies, tamper-resistant logs |
| **SSRF** | Allow-list outbound destinations, block metadata IPs (169.254.169.254), egress filtering |
Also: **XSS** (output encoding, CSP, no `innerHTML` with untrusted data), **CSRF** (SameSite cookies, CSRF tokens, verify Origin), **clickjacking** (frame-ancestors), **path traversal**, **mass assignment** (whitelist bindable fields), **race conditions/TOCTOU** (atomic checks: see `BookMyShow`, `WalletLedger`), **business-logic abuse** (coupon replay, enumeration; rate limits and idempotency).

## 6.7 Network and platform security
VPC segmentation with private subnets; security groups default-deny; WAF and bot protection at the edge; **DDoS** mitigation (CDN/anycast absorption, rate limiting, SYN cookies, scrubbing); bastionless access (SSM/Identity-Aware Proxy); container security (non-root, read-only filesystem, image scanning, admission policies, network policies); cloud IAM least privilege and short-lived credentials; audit logs centralised and immutable; secrets rotation; vulnerability patching SLAs.

## 6.8 Secure multi-tenant and API design
Tenant id derived from the authenticated principal, never from client input; row-level security; per-tenant quotas; avoid sequential ids (enumeration) or protect with authorisation; validate and size-limit inputs (payload size, depth, pagination limits); return generic errors externally; idempotency + signatures for webhooks (HMAC with timestamp to prevent replay).

# 7. Cost and efficiency (FinOps)
- Tag resources by team/service; show cost per request/tenant; set budgets and alerts.
- Biggest levers: **right-size** instances, autoscale, use spot for fault-tolerant work, reserved/committed use for baselines, **storage tiering/lifecycle** (hot, warm, archive), **compress/dedupe** (`FileSyncDropbox`), cache more at the edge, reduce cross-AZ/region/egress traffic, delete orphaned resources, choose efficient data formats (Parquet, Protobuf).
- Architecture-level cost drivers: fan-out on write (storage + writes), chatty microservices (network), always-on multi-region active-active, high-cardinality metrics, verbose logging.
- Make cost a **non-functional requirement** in design reviews.

# 8. Operational excellence checklist (production readiness review)
- [ ] SLOs defined, dashboards and alerts on SLO burn; runbooks linked.
- [ ] Timeouts, retries with jitter, circuit breakers on every remote call.
- [ ] Health/readiness probes; graceful shutdown (drain in-flight requests).
- [ ] Load tested at 2x expected peak; autoscaling tested; capacity headroom.
- [ ] Backups restored in a drill; DR plan with RTO/RPO; failover rehearsed.
- [ ] Rollback plan; canary + auto-rollback; feature flags for risky features.
- [ ] Idempotent consumers and APIs; dead-letter queues monitored.
- [ ] AuthN/Z on every endpoint; secrets in vault; dependencies scanned; TLS everywhere.
- [ ] Logs structured with correlation ids, PII scrubbed; traces sampled.
- [ ] On-call rota, escalation, incident process, postmortem template.
- [ ] Cost dashboard, budgets, tagging.
- [ ] Data retention/deletion policy and compliance mapping.

# 9. Exercises
1. For a checkout API choose SLIs and an SLO; compute the monthly error budget and design burn-rate alerts.
2. A service has 3 downstream dependencies at 99.9% each. Compute its availability ceiling; add fallbacks to improve it.
3. Draw the retry amplification across a 4-tier call chain and redesign with retries at one layer plus budgets.
4. Threat-model a file-sharing service with STRIDE; list the top 5 mitigations.
5. Implement HMAC-signed webhooks with timestamp replay protection and constant-time verification (compare with `BlobStoreS3Lite.verify`).
6. Design a multi-region failover for a payments API with RPO=0: what replication is required, and what is the latency cost?

# 10. Where to go next
Book 10 designs 30 systems and calls on all of these ideas; Book 11 collects them as cheat sheets. Outside reading: *Site Reliability Engineering* and *The SRE Workbook* (Google), *Release It!* (Nygard), *Security Engineering* (Anderson), OWASP Top 10 and ASVS, *Chaos Engineering* (Rosenthal and Jones), AWS Well-Architected Framework.
