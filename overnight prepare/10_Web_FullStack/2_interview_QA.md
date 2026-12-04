# Web / Full Stack - Interview Questions & Answers

## JavaScript
**Q1. var vs let vs const?** var: function-scoped, hoisted (undefined), re-declarable. let/const: block-scoped, TDZ; const can't be reassigned (object contents can still mutate).

**Q2. What is a closure? Example?** A function remembering variables from its defining scope.
```js
function counter(){ let c=0; return ()=>++c; }  const next=counter(); next(); // 1
```
Classic bug: `for(var i=0;i<3;i++) setTimeout(()=>console.log(i))` prints 3,3,3; fix with `let` or IIFE.

**Q3. Explain `this`.** Determined at call time; arrow functions capture outer `this`; use `bind/call/apply` to set it.

**Q4. Explain the event loop.** Call stack runs sync code; async callbacks wait in queues; microtasks (promises) drain before the next macrotask (timers, I/O). Output order of `setTimeout 0` vs `Promise.then`: promise first.

**Q5. Promises vs async/await? Promise.all vs allSettled?** async/await is syntactic sugar for promise chains with cleaner flow/try-catch. `all` rejects on first failure; `allSettled` waits and reports each result.

**Q6. `==` vs `===`; `null` vs `undefined`?** `==` coerces types; `===` strict. undefined = not assigned; null = intentional empty.

**Q7. What is prototypal inheritance?** Objects have a hidden `[[Prototype]]`; property lookup walks the chain; `class` is sugar.

**Q8. Debounce vs throttle?** Debounce: run after calls stop for N ms (search input). Throttle: run at most once per N ms (scroll).

**Q9. What is event delegation/bubbling?** Events bubble up from target to ancestors; attach one listener on the parent and check `event.target` (efficient for dynamic lists).

**Q10. localStorage vs sessionStorage vs cookies?** See concepts. Cookies are sent to server each request; web storage is client-only; none for secrets (XSS).

**Q11. Shallow vs deep copy in JS?** Spread/`Object.assign` shallow; `structuredClone` or JSON (lossy) for deep.

**Q12. What are modules (ESM vs CJS)?** ESM: static `import/export`, async, tree-shakable; CJS: `require`, synchronous, Node legacy.

## React
**Q13. What is the virtual DOM?** In-memory tree; React diffs old vs new and applies minimal real DOM updates (reconciliation).

**Q14. Why `key` in lists?** Lets React match elements between renders; wrong keys (index on reorder) cause bugs/perf issues.

**Q15. useEffect vs useLayoutEffect? Dependency array?** useEffect after paint (async); useLayoutEffect before paint (measure DOM). `[]` once; `[a]` when a changes; none every render. Return cleanup function.

**Q16. useMemo vs useCallback vs React.memo?** Memoize computed value / function identity / component render. Use only when profiling shows need.

**Q17. Controlled vs uncontrolled components?** Controlled: value in React state; uncontrolled: DOM holds state (ref).

**Q18. How to avoid unnecessary re-renders?** Lift/colocate state properly, `React.memo`, stable props (useCallback/useMemo), split contexts, virtualize long lists, avoid creating objects inline in props for memoized children.

**Q19. State vs props? Prop drilling solutions?** Props passed from parent (immutable); state is internal. Use Context, composition, or state library.

**Q20. CSR vs SSR vs SSG?** See concepts. Choose SSR/SSG for SEO and fast first paint.

**Q21. Why does `setState` not update immediately?** Updates are batched/asynchronous; use functional update or effect to read new value.

## Backend/API
**Q22. REST principles?** Stateless, client-server, cacheable, uniform interface, layered system, resources identified by URIs.

**Q23. PUT vs PATCH vs POST?** PUT replace (idempotent), PATCH partial update, POST create/non-idempotent action.

**Q24. How does Node.js handle many requests with a single thread?** Non-blocking I/O + event loop; heavy CPU blocks it, so offload to workers/queues; scale with cluster/PM2 or multiple containers.

**Q25. What is middleware in Express?** Functions in the request pipeline with access to req/res/next: logging, auth, parsing, validation, error handling; order matters.

**Q26. How do you handle errors centrally?** Async wrapper/try-catch passes to error middleware that maps to status codes and JSON; log with correlation id; don't leak stack traces in prod.

**Q27. How would you implement pagination?** Offset (simple, slow deep pages) vs cursor/keyset (stable and fast). Return `nextCursor`, `hasMore`.

**Q28. How do you secure a REST API?** HTTPS, authN (JWT/session), authZ checks on every resource, input validation, parameterized queries, rate limiting, CORS config, helmet, secrets mgmt, audit logs, dependency scanning.

**Q29. JWT vs session? Where store tokens?** Session: server state, easy revoke; JWT: stateless scaling but hard revoke. Prefer HttpOnly+Secure+SameSite cookies over localStorage to mitigate XSS theft; use short access + refresh rotation.

**Q30. Explain OAuth 2.0 (Login with Google).** App redirects user to provider -> user consents -> provider returns code -> app backend exchanges code (+PKCE) for tokens -> reads profile via ID token/userinfo.

**Q31. XSS vs CSRF vs SQL injection and fixes?** See Part G.

**Q32. What is CORS preflight?** Browser sends OPTIONS before certain cross-origin requests (non-simple methods/headers) asking permission; server responds with Allow-* headers.

**Q33. REST vs GraphQL?** GraphQL: client chooses fields, single endpoint, fewer round trips; costs: caching complexity, query cost control, N+1. REST: simpler, HTTP caching.

**Q34. Microservices communication & consistency in a full stack app?** REST/gRPC for sync; events for async; saga/outbox for cross-service consistency; API gateway for clients.

**Q35. How do you improve frontend performance?** Code splitting, lazy loading, image optimization, caching/CDN, minification, SSR/SSG, memoization, virtualization, reducing JS, monitoring web vitals.

**Q36. How do you handle file upload at scale?** Presigned URL direct to S3, validate type/size, virus scan async, process via queue, store metadata in DB.

**Q37. Websockets in a full stack app?** Use for real-time (chat, live updates); handle reconnect, auth on connect, scaling with pub/sub; fallback to SSE/polling.

**Q38. What testing do you write?** Unit (functions/components), integration (API + test DB), e2e (critical flows with Playwright), run in CI.

**Q39. Optimistic UI updates?** Update UI immediately assuming success, roll back on failure; improves perceived speed (React Query mutations).

**Q40. How do you structure a full stack project?** Monorepo or separate repos; `client/` and `server/`; server layered (routes/controllers/services/repos), shared types/validation, env configs, Docker compose for local dev, CI pipeline.
