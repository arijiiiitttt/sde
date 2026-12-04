# Web / Full Stack at a glance
**JS**: var/let/const (hoisting, TDZ), closures, `this` (call-site; arrow = lexical), prototypes, `==` vs `===`, event loop (sync -> microtasks -> macrotask), promises/async-await, `Promise.all/allSettled/race`, debounce vs throttle, event delegation, ESM vs CJS, shallow vs deep copy, storage (cookie sent to server, localStorage persistent, sessionStorage per tab).
**TS**: types vanish at runtime, interface vs type, generics, unknown vs any, utility types.
**CSS**: box model, specificity, flex (1D) vs grid (2D), position values, responsive/media queries.
**React**: VDOM + diffing, keys, props down/state local, hooks (useState functional updates, useEffect deps + cleanup, useRef, useMemo/useCallback only if needed, useContext, useReducer), re-render causes, controlled inputs, CSR vs SSR vs SSG vs ISR, state libs, React Query for server state.
**Node/Express**: single-thread event loop, non-blocking I/O, workers for CPU, middleware chain, error middleware, layered architecture, validation, env config, graceful shutdown.
**REST**: nouns, verbs, status codes, pagination (cursor), versioning, idempotency, OpenAPI. GraphQL vs REST vs gRPC.
**Auth**: bcrypt/argon2, session (server state) vs JWT (stateless, short TTL + refresh), HttpOnly+Secure+SameSite cookies, OAuth2 code flow + PKCE, OIDC, RBAC.
**Security**: XSS (escape, CSP), CSRF (SameSite, tokens), SQLi (parameterize), IDOR (check ownership), CORS config, rate limit, helmet, secrets in env, dependency audit.
**Perf**: code split, lazy load, CDN, cache headers, compress, image formats, SSR/SSG, memoization, Web Vitals (LCP, INP, CLS).
**Testing**: unit > integration > e2e; mocks; CI.
