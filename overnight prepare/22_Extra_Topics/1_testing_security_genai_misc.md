# Extra Topics Interviewers Ask (Testing, Security, GenAI, Architecture, Compilers, Math)

# A. Testing & Quality Engineering
- **Types:** unit, integration, contract, end-to-end, smoke, regression, load/performance, security, accessibility, snapshot, mutation testing.
- **Test pyramid** (many unit, fewer integration, few e2e) vs trophy. **AAA** (Arrange-Act-Assert). **F.I.R.S.T** (Fast, Isolated, Repeatable, Self-validating, Timely).
- **Test doubles:** dummy, stub (canned answers), fake (working lightweight impl), mock (verifies interactions), spy.
- **TDD** red-green-refactor; **BDD** (Given-When-Then). Code coverage != quality; test behaviour not implementation.
- **Flaky tests:** causes (time, ordering, shared state, network); fix by isolation, deterministic clocks, retries only as last resort.
- **Tools:** JUnit/Mockito, pytest, Jest/RTL, Playwright/Cypress, Postman/Newman, k6/JMeter/Locust, Testcontainers, Pact.
- Q: *How do you test a function that calls an external API?* Inject the client, use a fake/mock, plus a contract/integration test against a sandbox.
- Q: *Unit vs integration test?* Unit isolates a unit with doubles; integration verifies units + real dependencies (DB, queue).
- Q: *How do you decide what to test?* Business-critical paths, edge cases, bugs found (regression), public interfaces.

# B. Application Security (deeper)
- **OWASP Top 10 (themes):** broken access control, cryptographic failures, injection, insecure design, security misconfiguration, vulnerable components, auth failures, integrity failures, logging/monitoring gaps, SSRF.
- **Crypto basics:** hashing (SHA-256, one-way; passwords need salted slow hashes: bcrypt/scrypt/argon2), symmetric (AES-GCM), asymmetric (RSA/ECC), digital signatures (sign with private, verify with public), HMAC (integrity + shared secret), key exchange (Diffie-Hellman/ECDHE), certificates/PKI, salting, nonces/IVs, never roll your own crypto.
- **Authentication flows:** session cookies, JWT access+refresh, OAuth2 (authorization code + PKCE), OIDC, SAML SSO, MFA (TOTP/WebAuthn/passkeys), password reset tokens (single-use, expiring), brute-force protection.
- **Common attacks:** XSS (stored/reflected/DOM), CSRF, SQLi, command injection, path traversal, SSRF, IDOR, open redirect, clickjacking, MITM, replay, DoS/DDoS, session fixation, deserialization, dependency confusion/supply chain.
- **Defence in depth:** validate input (allow-list), encode output, least privilege, secure defaults, secrets management, rotate keys, dependency scanning (npm audit, Dependabot, Snyk), SAST/DAST, WAF, security headers (CSP, HSTS, X-Content-Type-Options, X-Frame-Options), audit logs, rate limits.
- **Secure SDLC:** threat modelling (STRIDE), code review, pen tests, incident response.
- Q: *Why hash passwords instead of encrypting?* Hashes are one-way; breach doesn't reveal passwords; use salt + slow KDF to resist rainbow tables/brute force.
- Q: *Symmetric vs asymmetric?* Same key (fast, bulk data) vs key pair (key exchange, signatures); TLS uses both.
- Q: *What is a JWT's weakness?* Revocation, algorithm confusion (`alg: none`), token theft; mitigate with short TTL, rotation, strict alg checks, HttpOnly cookies.

# C. Generative AI / LLM Awareness for Developers (increasingly asked)
- **LLM**: transformer model predicting next tokens; context window limit; temperature/top-p control randomness; hallucinations; non-determinism.
- **Prompting:** clear instructions, role + context + examples (few-shot), output format (JSON), step-by-step reasoning, guardrails; system vs user messages.
- **Embeddings & vector search:** text -> vector; cosine similarity; vector DBs (pgvector, Pinecone, Weaviate, Qdrant, FAISS); chunking strategy.
- **RAG:** retrieve relevant chunks -> add to prompt -> generate grounded answer; evaluate retrieval (recall@k) and answers (faithfulness).
- **Agents/tools:** LLM calls functions/tools (function calling), loops of plan-act-observe; MCP-style tool integrations; risks: prompt injection, over-permissioned tools.
- **Fine-tuning vs RAG vs prompting:** prompting first, RAG for fresh/private knowledge, fine-tuning for style/behaviour/format.
- **Production concerns:** latency, cost per token, caching, rate limits, evals/regression tests, PII handling, logging, fallback models, safety filters.
- Q: *What is RAG and why?* Grounding LLM in your data without retraining, reducing hallucination, easy updates.
- Q: *What is prompt injection?* Malicious instructions in untrusted content that hijack the model; mitigate with input isolation, least-privilege tools, output validation, human confirmation for sensitive actions.
- Q: *How do you evaluate LLM features?* Golden datasets, automated metrics + LLM-as-judge with spot checks, human review, A/B tests, regression suites.
- *Using AI coding assistants:* review every line, write tests, don't paste secrets, understand what you ship.

# D. Computer Architecture & Systems Basics
- CPU: fetch-decode-execute, registers, ALU, pipeline, branch prediction, out-of-order execution, cores/threads (SMT/hyper-threading).
- **Memory hierarchy:** registers -> L1/L2/L3 cache -> RAM -> SSD -> HDD; locality (temporal/spatial); cache line (64 B); cache hit/miss, write-through vs write-back; **false sharing** (threads writing different variables on the same cache line).
- Endianness (little vs big), two's complement, floating point IEEE 754 (precision errors), bit width overflow.
- Interrupts, DMA, buses; RISC vs CISC; 32 vs 64-bit; virtualization (hypervisor, VT-x).
- **Why arrays beat linked lists in practice:** cache locality.
- Q: *Why is a row-major matrix traversal faster than column-major?* Sequential memory access uses cache lines efficiently.

# E. Compilers & Programming Language Basics
- Phases: lexing -> parsing (AST) -> semantic analysis -> IR -> optimization -> code generation. Interpreter vs compiler vs JIT; AOT; bytecode/VM.
- Static vs dynamic typing; strong vs weak typing; type inference; garbage collection vs manual memory vs ownership (Rust).
- Linking (static vs dynamic), loaders, symbol tables, stack frames/calling convention, tail-call optimization.
- Paradigms: procedural, OOP, functional, declarative, reactive.
- Q: *Compiled vs interpreted?* Translate ahead of time to machine code vs execute/translate at runtime; JIT blends them.

# F. Discrete Math, Probability & Puzzles for Interviews
- Combinatorics: nPr, nCr, pigeonhole, inclusion-exclusion, Catalan numbers (balanced parentheses count).
- Probability: independent events multiply; expectation `E[X]=sum x*p`; linearity of expectation; Bayes `P(A|B)=P(B|A)P(A)/P(B)`; birthday paradox (~23 people for 50%).
- Modular arithmetic: `(a+b)%m`, `(a*b)%m`, modular inverse via Fermat (`a^(m-2)` for prime m); gcd/lcm; primes & sieve.
- Graph theory: bipartite check (2-coloring), Euler/Hamilton paths, trees have n-1 edges, planar basics.
- Logic: truth tables, De Morgan's laws, induction proofs.
- Classic questions: reservoir sampling (pick random item from stream: keep item i with prob 1/i), shuffle (Fisher-Yates), random from biased coin (von Neumann), expected tosses for first head (2).

# G. Software Engineering Practices
- SDLC models (Waterfall, Agile, Scrum, Kanban), sprints, user stories, estimation, definition of done, retros.
- Code review: small PRs, readability, tests, naming, no secrets, consider edge cases; give kind specific feedback.
- Clean code: meaningful names, small functions, DRY, avoid deep nesting, comments explain *why*, consistent formatting (linters/formatters).
- Technical debt, refactoring (safe with tests), documentation (README, ADRs, runbooks), logging levels, feature flags, semantic versioning, changelogs, release management, on-call and incident postmortems (blameless).
- Estimation & communication with non-technical stakeholders; managing scope; prioritization.

# H. Exercises
1. Write unit + integration + e2e tests for a small CRUD API; measure coverage; inject a bug and see which tests catch it.
2. Scan your project with `npm audit`/`pip-audit` and ZAP; fix one finding.
3. Build a tiny RAG app: chunk a PDF, embed into pgvector/FAISS, answer questions with citations; add 10 evaluation questions.
4. Write a one-page threat model (STRIDE) for your capstone project.
5. Implement reservoir sampling and Fisher-Yates; verify uniformity by simulation.
6. Explain in 2 minutes each: cache line/false sharing, JIT compilation, why password hashes are slow on purpose.
