package com.sd.hld.microservices;

import com.sd.common.T;
import com.sd.hld.ratelimit.*;
import java.util.*;
import java.util.function.*;

/** API Gateway: single entry point = filter chain (request-id -> authN -> rate limit -> route -> backend). Cross-cutting concerns live here, not in every service. */
public class ApiGateway {
    record Request(String path, Map<String, String> headers) {}
    record Response(int status, String body) {}
    interface Handler { Response handle(Request r); }
    interface Filter { Response apply(Request r, Handler next); }
    private final List<Filter> filters = new ArrayList<>(); private final Map<String, Handler> routes = new LinkedHashMap<>();
    ApiGateway use(Filter f) { filters.add(f); return this; } ApiGateway route(String prefix, Handler h) { routes.put(prefix, h); return this; }
    Response handle(Request req) {
        Handler terminal = r -> routes.entrySet().stream().filter(e -> r.path().startsWith(e.getKey())).findFirst().map(e -> e.getValue().handle(r)).orElse(new Response(404, "no route"));
        Handler chain = terminal; for (int i = filters.size() - 1; i >= 0; i--) { Filter f = filters.get(i); Handler nxt = chain; chain = r -> f.apply(r, nxt); }
        return chain.handle(req);
    }
    public static void main(String[] args) {
        Set<String> validTokens = Set.of("tok-ann"); Map<String, RateLimiters.Limiter> limiters = new HashMap<>(); long[] now = {0};
        ApiGateway gw = new ApiGateway()
            .use((r, n) -> n.handle(new Request(r.path(), new HashMap<>(r.headers()) {{ put("X-Request-Id", "req-1"); }})))
            .use((r, n) -> validTokens.contains(r.headers().getOrDefault("Authorization", "")) ? n.handle(r) : new Response(401, "unauthorized"))
            .use((r, n) -> limiters.computeIfAbsent(r.headers().get("Authorization"), k -> new RateLimiters.TokenBucket(2, 1, () -> now[0])).allow() ? n.handle(r) : new Response(429, "slow down"))
            .route("/users", r -> new Response(200, "users-svc:" + r.headers().get("X-Request-Id"))).route("/orders", r -> new Response(200, "orders-svc"));
        Map<String, String> auth = Map.of("Authorization", "tok-ann");
        T.eq(401, gw.handle(new Request("/users/1", Map.of())).status(), "no token"); T.eq("users-svc:req-1", gw.handle(new Request("/users/1", auth)).body(), "routed + request id propagated");
        T.eq(404, gw.handle(new Request("/nope", auth)).status(), "unknown route"); T.eq(429, gw.handle(new Request("/orders", auth)).status(), "3rd call in same instant is rate limited");
    }
}
