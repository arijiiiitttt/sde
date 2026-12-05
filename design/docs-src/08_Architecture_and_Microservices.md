% Architecture & Microservices
% Architectural styles, DDD, microservice design, CQRS, event sourcing, sagas, service mesh, deployment and evolution
% Book 08 of 12  |  Level: Intermediate to Advanced  |  Code: com.sd.hld.microservices
# 1. Architecture: decisions that are expensive to change
Architecture is the set of **significant decisions** about structure, data, communication, and quality attributes (performance, availability, security, modifiability, cost). Good architecture **defers irreversible decisions** and makes reversible ones cheap.

## 1.1 Quality attributes and trade-offs
Every style optimises some attributes at the expense of others. Make the **priority order of quality attributes** explicit (e.g., "availability > consistency > cost for a social feed", the reverse for a ledger). Document decisions as **ADRs** (Architecture Decision Records): context, decision, alternatives, consequences.

## 1.2 Conway's Law
Systems mirror the communication structure of the organisation that builds them. Use the **inverse Conway manoeuvre**: shape teams (stream-aligned, small, owning a service end to end) to get the architecture you want.

# 2. Architectural styles
| Style | Description | Strengths | Weaknesses | Use when |
|---|---|---|---|---|
| Layered (N-tier) | Presentation, business, data layers | Familiar, simple | Layer leakage, "sinkhole" anti-pattern | Small/medium CRUD apps |
| Hexagonal / Ports & Adapters / Clean / Onion | Domain core with ports; adapters for web, DB, queues | Testable, tech-independent core | More indirection | Domain-rich apps |
| Monolith | One deployable | Simple dev/deploy/debug, in-process calls, transactions | Scaling granularity, deployment coupling, big-ball-of-mud risk | Startups, small teams |
| **Modular monolith** | One deployable with strict internal module boundaries | Most benefits of monolith + clear seams for later split | Needs discipline | Default starting point |
| SOA | Coarse services with ESB | Reuse | Heavy middleware, governance | Legacy enterprises |
| **Microservices** | Many small independently deployable services around business capabilities | Independent scaling/deploys/tech, team autonomy, fault isolation | Distributed-system complexity, ops overhead, data consistency | Many teams, high scale, mature DevOps |
| Event-driven | Components communicate via events | Loose coupling, extensibility, async | Hard to trace, eventual consistency | Integration-heavy domains |
| Serverless / FaaS | Functions on demand | No ops, pay per use, auto-scale | Cold starts, limits, vendor lock-in, hard local testing | Spiky, event-driven workloads |
| Pipe and filter | Stages connected by streams | Composable | Latency, error handling | ETL, stream pipelines |
| Space-based | In-memory data grid | Extreme scale | Complexity | High-volume, low-latency |
| CQRS + Event Sourcing | Separate models; log of events | Audit, scalability, temporal queries | Complexity, eventual consistency | Complex domains, auditable systems |

> **Guideline**: start with a **well-structured modular monolith**; extract microservices when team size, scaling needs, or deployment coupling *demonstrably* hurt. "Microservices are a solution to an organisational scaling problem as much as a technical one."

# 3. Domain-Driven Design (DDD)
## 3.1 Strategic design
- **Ubiquitous language**: the same terms in conversations and code.
- **Bounded context**: an explicit boundary within which a model and its language are consistent. "Customer" means different things in Sales, Support, and Billing; each context owns its model. **Microservice boundaries should align with bounded contexts.**
- **Subdomains**: core (competitive advantage, invest), supporting, generic (buy/outsource).
- **Context map** relationships: Shared Kernel, Customer/Supplier, Conformist, **Anti-Corruption Layer (ACL)** (translate foreign models at the boundary), Open Host Service, Published Language, Partnership.

## 3.2 Tactical design
| Building block | Meaning |
|---|---|
| Entity | Identity persists through change (Order #42) |
| Value object | Defined by attributes, immutable (Money, Address) |
| **Aggregate** | Cluster of entities/values with one **root**; the unit of consistency and transaction; reference other aggregates by id |
| Repository | Collection-like persistence abstraction per aggregate |
| Domain service | Logic that doesn't belong to one entity |
| Domain event | Something that happened (`OrderPlaced`), past tense, immutable |
| Factory | Complex creation |
**Aggregate rules**: keep aggregates small; one transaction modifies one aggregate; eventual consistency between aggregates via events. This directly determines shard/partition design.

# 4. Microservices in depth
## 4.1 Service boundaries
Split by **business capability** (Orders, Payments, Catalog, Shipping), not by technical layer. Test: can one team own it, deploy it independently, and change it without coordinating with others? Signs of wrong boundaries: chatty calls, shared database, lock-step deployments (**distributed monolith**), circular dependencies.

## 4.2 Data ownership
**Database per service**: no other service touches your tables; share data via APIs/events. Consequences: no cross-service joins or ACID transactions; use API composition, CQRS read models, sagas (Book 07). Share-nothing is what enables independent evolution.

## 4.3 Communication
| Style | Mechanism | Use | Risks |
|---|---|---|---|
| Synchronous request/response | REST, gRPC | Queries needing immediate answers | Temporal coupling, cascading failures, latency adds up |
| Asynchronous messaging | Events/commands over broker | Workflows, notifications, integration | Eventual consistency, debugging |
| Streaming | gRPC streams, Kafka | Continuous data | Backpressure |
Rules: **minimise synchronous call chains** (availability multiplies: 5 services at 99.9% = 99.5%); every remote call gets **timeout + retry (idempotent only) + circuit breaker + bulkhead** (`resilience` package); prefer events for cross-context notification; use **async-first** for non-user-blocking work.

## 4.4 Event-driven patterns
- **Event notification**: thin event ("OrderPlaced id=42"); consumers call back for details. Low coupling, extra calls.
- **Event-carried state transfer**: event contains the data; consumers keep local read copies. Fewer calls, more duplication, eventual consistency.
- **Event sourcing**: events are the source of truth (Section 6).
- **Commands vs events**: commands are requests to do something (can be rejected, addressed to one handler); events are facts (broadcast).
- **Choreography vs orchestration** (Book 07 sagas). Orchestration (Temporal, Step Functions, Camunda) gives visibility; choreography gives decoupling; mix deliberately.

## 4.5 API gateway and BFF (`ApiGateway.java`)
Gateway: single entry, authN, rate limits, routing, TLS, aggregation, caching. **Backend-for-Frontend (BFF)**: a tailored gateway per client type (mobile vs web) that aggregates and shapes responses. Keep gateways thin and avoid business rules.

## 4.6 Service discovery and configuration (`ServiceRegistry.java`)
Registry with heartbeat TTLs (Consul, Eureka, etcd) or platform DNS (Kubernetes). **Client-side load balancing** (Ribbon-style: client fetches the list, picks by round robin/P2C) vs **server-side** (LB or sidecar). Central configuration with versioning and dynamic refresh; **secrets** in a vault, never in images or repos.

## 4.7 Service mesh
A dedicated infrastructure layer (Istio, Linkerd, Consul Connect) of **sidecar proxies** (Envoy) handling cross-cutting network concerns: **mTLS**, retries, timeouts, circuit breaking, load balancing, traffic shifting/canary, observability (metrics, traces), policy. Control plane distributes configuration; data plane proxies handle traffic. Benefits: consistent policy across languages. Costs: latency overhead, operational complexity, resource usage. Consider **ambient/eBPF** meshes to avoid per-pod sidecars.

## 4.8 Versioning and contracts
- Backward-compatible evolution: add optional fields, never repurpose; tolerate unknown fields (**tolerant reader**); use expand-contract for breaking changes.
- **Consumer-driven contract tests** (Pact) so providers know who they would break.
- Schema registry for events.
- API deprecation policy with telemetry on usage.

## 4.9 Testing pyramid for microservices
Unit (many) -> component (service with fakes) -> contract -> integration (few) -> end-to-end (very few, critical journeys) + **testing in production** (canary, shadow traffic, synthetic probes). Avoid brittle end-to-end suites spanning 20 services.

## 4.10 Observability (preview)
Correlation/request id propagated across calls; distributed tracing (OpenTelemetry); RED metrics per service; structured logs. Covered in Book 09.

# 5. Strangler Fig and migration patterns
Migrating a monolith: put a **facade/proxy** in front; route a slice of functionality (by URL or feature flag) to a new service; gradually grow the new system until the old one can be removed. Use an **anti-corruption layer** to translate between legacy and new models, **branch by abstraction** for internal replacement, **change data capture** to sync data during migration, **parallel run** (shadow traffic compare) to build confidence. Extract the **least coupled, most valuable** capability first (not the core entangled domain).

# 6. CQRS and Event Sourcing (`EventSourcingCqrs.java`)
## 6.1 CQRS
Separate the **command (write) model** (validates invariants, small aggregates) from **query (read) models** (denormalised views, search indexes, caches), updated asynchronously from events. Benefits: scale reads and writes independently, optimised read shapes, simpler write logic. Costs: eventual consistency, more moving parts. Use when read and write loads/shapes differ greatly. Can be used **without** event sourcing.

## 6.2 Event sourcing
Persist the **sequence of domain events** per aggregate instead of its current state. Current state = **fold** of events. The demo's `balance(events)` is a pure fold; `withdraw` validates against rebuilt state, then appends an event with **optimistic concurrency** (`expectedVersion` prevents lost updates).
Benefits: complete audit log, time travel/temporal queries, rebuild projections, debug by replay, natural integration events. Costs: event schema evolution (upcasting), replay time (use **snapshots**), eventual-consistent read models, steeper learning curve, GDPR "right to be forgotten" (crypto-shredding or tombstones).
Design tips: events are **immutable, past-tense facts** with versioned schemas; keep aggregates small; projections must be idempotent and rebuildable; store events in a DB/append-only store with `(aggregate_id, version)` unique constraint; publish via outbox/CDC.

# 7. Deployment and delivery
## 7.1 Containers and orchestration (Kubernetes concepts)
**Image** (immutable artifact) -> **Pod** (one or more containers) -> **Deployment** (replicas, rolling updates) -> **Service** (stable virtual IP + DNS + load balancing) -> **Ingress** (HTTP routing). **HPA** autoscales on CPU/custom metrics; **readiness probes** gate traffic, **liveness probes** restart stuck containers; **ConfigMap/Secret**; **resource requests/limits**; **PodDisruptionBudget**; **namespaces** for isolation; **StatefulSet** for stable identity storage (databases, Kafka); **operators** for automation.

## 7.2 CI/CD and release strategies
| Strategy | How | Risk/benefit |
|---|---|---|
| Rolling | Replace instances gradually | Simple; old and new versions coexist (needs backward compatibility) |
| Blue-green | Two environments; switch traffic | Instant rollback; double capacity |
| **Canary** | Send 1% then 5%... to new version, watch metrics, auto-rollback | Limits blast radius |
| Shadow / mirror | Copy traffic to new version, discard responses | Safe validation |
| Feature flags / dark launch | Deploy code off; enable per cohort | Decouples deploy from release; flag debt |
| A/B experiments | Compare variants statistically | Needs experiment platform |
Database changes: **expand-contract** (add column, dual write, backfill, switch reads, remove old) so every step is backward compatible. Pipeline: build, unit tests, security scan (SAST/SCA), container build, deploy to staging, integration/contract tests, canary, promote. Infrastructure as Code (Terraform), GitOps (Argo CD).

## 7.3 Serverless
Functions-as-a-Service (AWS Lambda) + managed services (API Gateway, DynamoDB, SQS, S3 events). Pros: scale to zero, no server management, fine-grained cost. Cons: **cold starts**, execution time and memory limits, concurrency limits (protect downstream DBs), debugging/observability difficulty, vendor lock-in, per-invocation cost at high steady load. Design for idempotency (at-least-once triggers) and stateless handlers.

# 8. Multi-tenancy (SaaS)
| Model | Isolation | Cost | Notes |
|---|---|---|---|
| Silo (DB/stack per tenant) | Strongest | Highest | Regulated/enterprise tenants |
| Bridge (shared app, schema per tenant) | Medium | Medium | Per-tenant migrations |
| Pool (shared tables with `tenant_id`) | Logical (row-level security) | Lowest | Noisy-neighbour risk; mandatory tenant filter in every query |
Cross-cutting: tenant-aware **rate limiting and quotas**, per-tenant encryption keys, tenant placement via a **directory** (`ShardingStrategies`), metering, tenant-level feature flags, data export/deletion, large-tenant isolation (move whales to dedicated shards).

# 9. Data architecture styles
- **Data lake / lakehouse**: raw data in object storage with table formats (Iceberg, Delta); warehouse for BI.
- **Data mesh**: domain-owned data products with federated governance and self-serve platform.
- **Operational vs analytical separation**: never run heavy analytics on the primary OLTP DB; replicate via CDC.
- **Master data management** and reference data: single owner, published via events.
- **Polyglot persistence** and **CQRS read models** for specialised queries.

# 10. Anti-patterns
| Anti-pattern | Symptom | Fix |
|---|---|---|
| Distributed monolith | Services must deploy together; shared DB | Realign boundaries; own data; async events |
| Nano-services | Hundreds of tiny services, chatty calls | Merge around capabilities |
| Shared database | Schema changes break many teams | Database per service; APIs |
| Chatty services / N+1 across network | Latency, cascading failures | Aggregate, batch, cache, rethink boundaries |
| Synchronous call chains | Availability = product of all | Async, caching, fallbacks |
| Golden hammer (microservices everywhere) | Overhead for small product | Modular monolith |
| God service / orchestrator | Everything depends on one service | Distribute responsibilities |
| Missing observability | Can't debug production | Tracing, metrics, logs from day one |
| Ignoring data consistency | Silent divergence | Sagas, reconciliation, idempotency |
| Big-bang rewrite | Years without value | Strangler fig |

# 11. Choosing: a decision guide
1. Team < 20 engineers and product still searching for fit? **Modular monolith.**
2. Parts with very different scaling/availability/tech needs, or multiple autonomous teams? **Extract those services.**
3. Heavy audit/temporal needs, complex workflows? **Event sourcing + CQRS for that domain only.**
4. Spiky, event-triggered glue work? **Serverless.**
5. Need fast reads with different shape than writes? **CQRS read model/search index.**
6. Many cross-cutting network policies across languages? **Service mesh** (after basics are solid).

# 12. Exercises
1. Decompose an e-commerce monolith into bounded contexts; list the events crossing each boundary and the data each context owns.
2. Design the order-placement saga (reserve stock, charge, ship) with orchestration; define compensations and the idempotency key at each step.
3. Add a snapshot mechanism to `EventSourcingCqrs` (snapshot every 100 events) and a second projection (per-day totals).
4. Extend `ApiGateway` with a circuit breaker per route using `CircuitBreaker` and a fallback response.
5. Write an ADR choosing between REST and gRPC for internal calls.
6. Plan a 6-step strangler migration of a billing module with parallel-run verification.

# 13. Where to go next
Book 09 covers keeping these systems reliable, observable and secure; Book 10 uses them in 30 complete designs. Outside reading: *Building Microservices* (Newman), *Domain-Driven Design Distilled* (Vernon), *Microservices Patterns* (Richardson), *Software Architecture: The Hard Parts*, *Team Topologies*.
