# Web / Full Stack - Exercises

## JavaScript coding drills (implement from scratch)
1. `debounce(fn, ms)` and `throttle(fn, ms)`.
2. `memoize(fn)`; `curry(fn)`; `compose(...fns)`.
3. Deep clone (handle arrays, objects, dates, cycles).
4. `Function.prototype.bind` polyfill; `call/apply`.
5. `Promise.all`, `Promise.race` polyfills; a promise-based `sleep`; retry with exponential backoff.
6. A tiny event emitter (`on/off/emit/once`).
7. Flatten nested array (`flat` without using it); group-by; unique by key.
8. LRU cache in JS using `Map`.
9. Predict output of event-loop snippets (write 5 of your own mixing setTimeout, Promise, async/await, process.nextTick).
10. Implement `useDebounce` and `useFetch` custom React hooks.

## Frontend mini-projects
1. Todo app (CRUD, filter, localStorage, tests).
2. Search with debounced API calls, loading/error states, and pagination/infinite scroll.
3. Form with validation (React Hook Form + zod), accessible error messages.
4. Dashboard with charts + responsive Grid layout + dark mode.
5. Build a modal, dropdown, tabs and an autocomplete component from scratch (keyboard accessible).
6. Convert a CSR page to Next.js SSR/SSG and compare Lighthouse scores.

## Backend mini-projects
1. REST API (Node/Express or your stack) for blog: users, posts, comments; JWT auth with refresh tokens; validation; pagination; error middleware; Postgres + ORM; migrations; tests.
2. URL shortener service with Redis cache, rate limiting, click analytics via a queue.
3. Real-time chat with WebSockets + persistence + online presence.
4. File upload via presigned S3 URLs (or local MinIO) with image thumbnail background job.
5. Add OAuth login (Google/GitHub) to your API.
6. Document the API in OpenAPI/Swagger and generate a client.

## Security lab
1. Build a deliberately vulnerable endpoint (string-concat SQL), exploit it with `' OR 1=1 --`, then fix with parameters.
2. Create an XSS via `innerHTML`, then fix with escaping + CSP.
3. Demonstrate CSRF against a cookie-auth form, then fix with SameSite + token.
4. Run `npm audit` and OWASP ZAP baseline scan on your app.

## Capstone (portfolio - the best interview asset)
Full stack app with: auth, role-based access, relational DB with 4+ tables, REST/GraphQL API, caching, background jobs, tests (>=60% meaningful), Docker compose, CI, deployed link, architecture diagram + README. Be ready to explain every design choice, what breaks at 100x scale, and what you'd do differently.
