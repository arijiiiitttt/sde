# Microservices, API Gateway, Resilience & Observability

## Microservices fundamentals
- Small services around business capabilities (bounded contexts, DDD), owned by teams, own their data (database per service), independently deployable.
- **Benefits:** scale/deploy independently, tech freedom, fault isolation. **Costs:** distributed system complexity (latency, partial failure, data consistency, testing, ops).
- **Communication:** sync REST/gRPC; async messaging/events. Prefer async for cross-service workflows; sync for queries needing immediate answers.
- **Decomposition:** by business capability/subdomain; strangler fig pattern for migrating a monolith.
- **Data consistency:** no cross-service ACID -> Saga (choreography vs orchestration), outbox, idempotency, eventual consistency, CQRS for reads (materialized views).
- **API Gateway:** single entry: routing, auth, rate limit, aggregation, TLS. **BFF** (backend for frontend). **Service mesh** (Istio/Linkerd): mTLS, retries, traffic shaping via sidecars.
- **Service discovery:** client-side (Eureka/Consul) or server-side (K8s DNS/Services).
- **Config:** externalized (Consul, K8s ConfigMaps, Spring Cloud Config), feature flags.
- **Resilience:** timeouts, retries with exponential backoff + jitter (idempotent ops only), **circuit breaker** (closed/open/half-open), **bulkhead** (isolate pools), **rate limiting**, **fallbacks**, load shedding, health checks, graceful degradation.
- **Observability (3 pillars):** logs (structured JSON, correlation/trace IDs), metrics (RED: rate, errors, duration; USE: utilization, saturation, errors; Prometheus + Grafana), traces (OpenTelemetry, Jaeger). Alerting on SLO burn rate.
- **Security:** zero trust, mTLS between services, JWT propagation, secrets manager, least privilege.
- **Testing:** unit, contract tests (Pact), integration with Testcontainers, e2e minimal, chaos testing.
- **Deployment:** containers + K8s, CI/CD per service, canary/blue-green, versioned APIs, backward-compatible changes.
- **When NOT to:** small team/early product -> modular monolith first.

## API design details
- **Versioning:** URI `/v1`, header, or media-type; avoid breaking changes (add fields, don't remove/rename).
- **Pagination/filtering/sorting**, **idempotency keys**, **rate-limit headers** (`X-RateLimit-*`, `Retry-After`), consistent errors (RFC 7807 problem+json).
- **gRPC**: protobuf contracts, HTTP/2 streaming, codegen; **GraphQL**: schema-first, resolvers, DataLoader batching, query depth/complexity limits.
- **Webhooks**: sign payloads (HMAC), retry with backoff, idempotent receiver.
- **Long-running operations:** return 202 + status URL; or events.
- **Bulk APIs, partial responses, ETags + conditional requests (`If-None-Match`).**

## Event-driven patterns
Event notification vs event-carried state transfer vs event sourcing; CQRS; saga; outbox; dead letter queue; idempotent consumer; schema evolution (backward/forward compatibility); ordering via keys; replay.

## Saga example (e-commerce)
Order Service creates order (PENDING) -> emits `OrderCreated` -> Payment Service charges -> `PaymentSucceeded` -> Inventory reserves -> `InventoryReserved` -> Order marks CONFIRMED. On failure: `PaymentFailed` -> Order cancels; `InventoryFailed` -> Payment refunds (compensation).

# Q&A
**Q1. Monolith vs microservices - when to move?** When team/scaling/deploy coupling hurts; start modular monolith.
**Q2. How do microservices handle transactions?** Saga with compensations + outbox; avoid distributed 2PC.
**Q3. What is an API gateway vs service mesh?** North-south edge entry vs east-west service-to-service networking features.
**Q4. How do you avoid cascading failures?** Timeouts, circuit breakers, bulkheads, backpressure, rate limits, retries with jitter.
**Q5. How do you trace a request across services?** Propagate trace/correlation IDs (W3C traceparent), OpenTelemetry, centralized tracing + logs.
**Q6. How do services find each other?** DNS/K8s service discovery or registry.
**Q7. Choreography vs orchestration?** Events with no central coordinator (decoupled, harder to follow) vs a coordinator (clear flow, central dependency).
**Q8. How do you version APIs/events safely?** Backward-compatible additions, deprecation windows, consumer-driven contract tests, schema registry.
**Q9. What is CQRS and when?** Separate read/write models when read and write loads/shapes differ greatly; accept eventual consistency and complexity.
**Q10. How do you manage config/secrets?** Env/ConfigMaps for config; Vault/Secrets Manager for secrets; rotate; no secrets in git.

## Exercises
1. Split a small e-commerce monolith into user, product, order, payment services; communicate via REST then via Kafka events.
2. Implement an orchestrated saga and test the failure paths.
3. Add circuit breaker (resilience4j/pybreaker/opossum) around a flaky dependency; show behaviour in each state.
4. Add OpenTelemetry tracing + Prometheus metrics + Grafana dashboard with docker-compose.
5. Implement the outbox pattern: DB insert + outbox row in one transaction; relay publishes to Kafka; consumer is idempotent.
6. Build an API gateway (nginx/Kong/Express) with JWT validation and rate limiting.
