# Web / Full Stack - Concepts

# PART A - HTML & CSS
- Semantic tags (`header, nav, main, section, article, footer`), forms, accessibility (alt text, labels, ARIA, keyboard nav), SEO basics, `defer/async` scripts.
- **Box model**: content + padding + border + margin; `box-sizing: border-box`.
- **Selectors & specificity**: inline > id > class/attr/pseudo-class > element. `!important` last resort.
- **Display/position**: block/inline/inline-block, `position: static|relative|absolute|fixed|sticky`, z-index stacking context.
- **Flexbox** (1-D: `justify-content`, `align-items`, `flex-wrap`, `gap`, `flex: 1`) and **Grid** (2-D: `grid-template-columns: repeat(3, 1fr)`).
- Responsive: media queries, mobile-first, `rem/em/%/vw`, `clamp()`. CSS variables, transitions/animations, BEM, Tailwind/utility-first, CSS-in-JS.
- Centering a div: `display:grid; place-items:center` or flex center.
- Reflow vs repaint; prefer `transform/opacity` for smooth animation.

# PART B - JavaScript (most asked)
## Core
- Types: primitives (string, number, boolean, null, undefined, symbol, bigint) vs objects. `typeof null === 'object'` quirk. `==` (coercion) vs `===` (strict).
- `var` (function scope, hoisted as undefined) vs `let/const` (block scope, temporal dead zone).
- **Hoisting**, **scope chain**, **closures** (function + its lexical environment): counters, module pattern, memoization; classic loop-with-var bug.
- **`this`**: depends on call-site: method call -> object, plain function -> undefined (strict)/global, arrow -> lexical `this`, `call/apply/bind` set explicitly, `new` -> new object.
- **Prototypes**: objects inherit via prototype chain; `class` is syntactic sugar over prototypes.
- Arrow vs regular functions (no own `this`, `arguments`, can't `new`).
- Destructuring, spread/rest, template literals, optional chaining `?.`, nullish `??`, modules (ESM `import/export` vs CommonJS `require`).
- Array methods: `map, filter, reduce, find, some, every, flat, sort` (sort is lexicographic by default!). Immutability patterns. Shallow vs deep copy (`structuredClone`).
- Equality of objects by reference. `NaN !== NaN` (`Number.isNaN`). Floating point `0.1+0.2 !== 0.3`.
- Currying, debounce, throttle, memoize, deep clone, `Promise.all` polyfill: common coding questions.

## Async JS & event loop
- Single-threaded; **call stack** + **Web APIs/libuv** + **task (macrotask) queue** + **microtask queue**. Order: sync code -> all microtasks (Promise `.then`, `queueMicrotask`) -> one macrotask (`setTimeout`, I/O) -> repeat.
```js
console.log(1); setTimeout(()=>console.log(2),0); Promise.resolve().then(()=>console.log(3)); console.log(4);
// 1 4 3 2
```
- Callbacks -> Promises (`pending/fulfilled/rejected`) -> `async/await` (sugar, always returns promise; use `try/catch`). `Promise.all` (fail fast), `allSettled`, `race`, `any`.
- `fetch`, AbortController, error handling, avoiding callback hell, parallel (`Promise.all`) vs sequential `await`.
- Node.js event loop phases: timers -> pending -> poll -> check (`setImmediate`) -> close; `process.nextTick` runs before promise microtasks.
- Memory leaks: forgotten timers/listeners, global refs, detached DOM nodes.

## TypeScript essentials
Static typing, `interface` vs `type`, unions/intersections, generics, `unknown` vs `any`, enums, utility types (`Partial, Pick, Omit, Record, ReturnType`), narrowing/type guards, `strict` mode, `readonly`, discriminated unions. Types vanish at runtime.

## Browser
DOM, event bubbling/capturing, **event delegation**, `preventDefault/stopPropagation`, localStorage (5MB, persistent) vs sessionStorage (tab) vs cookies (sent with requests, 4KB) vs IndexedDB, Web Workers, Service Workers/PWA, critical rendering path, `requestAnimationFrame`, Intersection Observer, lazy loading, same-origin policy.
- **Performance**: minimize/bundle/code-split, tree-shake, lazy load, compress (gzip/brotli), caching + hashed filenames, CDN, image optimization (WebP/AVIF), avoid layout thrashing, Core Web Vitals (LCP, INP, CLS), SSR/SSG for first paint.

# PART C - React
- **Virtual DOM + reconciliation (diffing)**; `key` helps identify list items (use stable ids, not index when list reorders).
- Components, props (read-only, one-way flow), state, lifting state up, controlled vs uncontrolled inputs, composition, children, conditional rendering.
- **Hooks**: `useState` (async batched updates, use functional updates `setX(p=>p+1)`), `useEffect` (side-effects; dependency array; cleanup function; runs after paint), `useRef` (mutable ref/DOM, no re-render), `useMemo`/`useCallback` (memoize; only when needed), `useContext`, `useReducer`, `useLayoutEffect`, custom hooks, rules of hooks (top level, only in components/hooks). React 18: automatic batching, Suspense, transitions (`useTransition`), concurrent rendering; Server Components (Next.js App Router).
- Re-render causes: state/props change, parent re-render, context change. `React.memo` avoids re-render when props equal.
- State management: Context (low-frequency), Redux Toolkit/Zustand/Recoil, server-state libs (React Query/TanStack Query, SWR).
- Routing: React Router; Next.js (file-based routing, SSR/SSG/ISR, API routes).
- Testing: Jest + React Testing Library; Cypress/Playwright (e2e).
- Common bugs: stale closures in effects, missing deps, infinite effect loops, mutating state directly.
- **CSR vs SSR vs SSG vs ISR**: client render (blank HTML then JS), server render per request (SEO, TTFB cost), static at build (fastest), incremental static regeneration.

# PART D - Node.js / Express / Backend
- Node: V8 + libuv; single-threaded event loop; non-blocking I/O; great for I/O-bound; CPU-bound -> worker threads / child processes / cluster. Streams & Buffers. `npm`, `package.json`, semver, lockfile.
- **Express**: app, routes, middleware chain `(req,res,next)`, error-handling middleware `(err,req,res,next)`, `express.json()`, CORS, helmet, morgan, rate-limit. Structure: routes -> controllers -> services -> repositories (layered); validation (zod/joi); env config; logging (pino/winston).
```js
app.get('/users/:id', async (req, res, next) => {
  try { const u = await userService.get(req.params.id);
        if (!u) return res.status(404).json({ error: 'Not found' });
        res.json(u); } catch (e) { next(e); }
});
```
- Other stacks to know the vocabulary of: Spring Boot (Java), Django/Flask/FastAPI (Python), NestJS.
- **ORM/ODM**: Prisma, Sequelize, TypeORM, Mongoose; migrations; transactions; connection pooling.
- Background jobs: BullMQ/Celery/Sidekiq; cron; queues; retries; idempotency.
- File uploads: multipart, presigned S3 URLs; pagination (cursor); search/filter/sort.
- WebSockets/Socket.IO; SSE; GraphQL (schema, queries/mutations/subscriptions, N+1 -> DataLoader; pros: no over/under-fetching; cons: caching complexity).
- Caching: Redis cache-aside, HTTP cache headers, ETag.
- Graceful shutdown (handle SIGTERM, close server/DB), health endpoints, structured logs, correlation IDs.

# PART E - API Design (REST)
- Resources as nouns: `GET /users`, `GET /users/42`, `POST /users`, `PUT/PATCH /users/42`, `DELETE /users/42`; nested `/users/42/orders`.
- Correct status codes (201 + Location on create, 204 on delete, 400 validation, 401/403, 404, 409 conflict, 422, 429).
- Versioning (`/v1`, header), pagination (`?limit=&cursor=`), filtering/sorting, consistent error format `{code,message,details}`, idempotency keys, HATEOAS (rare), OpenAPI/Swagger docs, rate limiting, ETags.
- REST vs GraphQL vs gRPC: REST simple/cacheable; GraphQL flexible queries; gRPC fast internal.
- Webhooks: server -> server callbacks with signature verification + retries.

# PART F - Authentication & Authorization
- **AuthN** (who are you) vs **AuthZ** (what can you do). RBAC/ABAC.
- Passwords: hash with bcrypt/argon2 (salted, slow) - never encrypt or store plain/MD5/SHA1.
- **Session auth**: server stores session, client holds session-id cookie (HttpOnly, Secure, SameSite). Easy revoke.
- **JWT**: header.payload.signature; stateless; short-lived access token + refresh token (rotation); store in HttpOnly cookie; can't easily revoke (use deny-list/short TTL); don't put secrets in payload (it's only base64, not encrypted).
- **OAuth 2.0 / OIDC**: delegated authorization; Authorization Code flow (+PKCE for SPAs/mobile) -> access token; OIDC adds ID token (login with Google). Roles: resource owner, client, authorization server, resource server.
- MFA/TOTP, SSO/SAML, API keys, password reset flows (single-use expiring tokens), account lockout, rate limiting login.

# PART G - Web Security (OWASP Top 10 flavour)
- **XSS**: injected script runs in victim's browser -> escape output, CSP, sanitize HTML, HttpOnly cookies, frameworks auto-escape (avoid `dangerouslySetInnerHTML`/`innerHTML`).
- **CSRF**: forged request using victim's cookies -> SameSite cookies, CSRF tokens, check Origin, no state change on GET.
- **SQL injection**: use parameterized queries/ORM, never string-concat SQL.
- **Broken access control / IDOR**: verify ownership server-side on every request.
- **SSRF**, **path traversal**, **insecure deserialization**, **vulnerable dependencies** (`npm audit`), **security misconfiguration** (CORS `*` with credentials, debug on), **sensitive data exposure** (HTTPS, encrypt at rest, don't log secrets), **clickjacking** (X-Frame-Options/CSP frame-ancestors), **brute force** (rate limit), **mass assignment** (whitelist fields).
- Headers: HSTS, CSP, X-Content-Type-Options, Referrer-Policy (helmet.js). Secrets in env/secret manager, rotate keys.

# PART H - Testing & Quality
- Pyramid: many unit tests, fewer integration, few e2e. Mocks/stubs/fakes/spies. TDD, AAA (Arrange-Act-Assert). Coverage is a signal, not a goal. Test DB with containers (Testcontainers). Contract tests for services. Linting (ESLint), formatting (Prettier), type checks, pre-commit hooks, code review checklist.

# PART I - Putting it together (full stack project checklist)
Auth, CRUD with relations, validation, pagination, search, file upload, caching, background job, tests, Docker, CI, deployed URL, README with architecture diagram, env example, error handling, logging, rate limiting, basic monitoring.
