package com.sd.lld.patterns.creational;

import com.sd.common.T;
import java.util.*;

/** Builder: construct complex immutable objects step by step; validate in build(). */
public class BuilderPattern {
    static final class HttpRequest {
        private final String method, url; private final Map<String, String> headers; private final String body; private final int timeoutMs;
        private HttpRequest(Builder b) { method = b.method; url = b.url; headers = Map.copyOf(b.headers); body = b.body; timeoutMs = b.timeoutMs; }
        static Builder builder(String url) { return new Builder(url); }
        public String toString() { return method + " " + url + " " + headers + " timeout=" + timeoutMs; }

        static final class Builder {
            private final String url; private String method = "GET", body; private int timeoutMs = 3000;
            private final Map<String, String> headers = new LinkedHashMap<>();
            private Builder(String url) { this.url = Objects.requireNonNull(url); }
            Builder method(String m) { this.method = m; return this; }
            Builder header(String k, String v) { headers.put(k, v); return this; }
            Builder body(String b) { this.body = b; return this; }
            Builder timeoutMs(int t) { this.timeoutMs = t; return this; }
            HttpRequest build() {
                if (body != null && method.equals("GET")) throw new IllegalStateException("GET cannot have body");
                return new HttpRequest(this);
            }
        }
    }

    public static void main(String[] args) {
        HttpRequest r = HttpRequest.builder("https://x.io").method("POST").header("A", "b").body("{}").timeoutMs(500).build();
        T.check(r.toString().startsWith("POST https://x.io"), "builder output");
        try { HttpRequest.builder("u").body("x").build(); T.check(false, "invalid"); } catch (IllegalStateException ok) { }
    }
}
