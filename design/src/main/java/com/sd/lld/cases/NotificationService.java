package com.sd.lld.cases;

import com.sd.common.T;
import java.util.*;

/** LLD: Notification service. Channels (Strategy), user preferences, templates, ordered fallback with retries. */
public class NotificationService {
    interface Channel { String name(); boolean send(String to, String body); }
    static class Fake implements Channel {
        final String name; int failures; final List<String> sent = new ArrayList<>();
        Fake(String name, int failures) { this.name = name; this.failures = failures; }
        public String name() { return name; }
        public boolean send(String to, String body) { if (failures-- > 0) return false; sent.add(to + ":" + body); return true; }
    }
    record Prefs(List<String> order, Set<String> optedOut) {}
    private final Map<String, Channel> channels = new HashMap<>(); private final Map<String, Prefs> prefs = new HashMap<>(); private final Map<String, String> templates = new HashMap<>();
    void addChannel(Channel c) { channels.put(c.name(), c); } void setPrefs(String u, Prefs p) { prefs.put(u, p); } void template(String id, String t) { templates.put(id, t); }
    String notify(String user, String templateId, Map<String, String> vars, int retriesPerChannel) {
        String body = templates.get(templateId); for (var e : vars.entrySet()) body = body.replace("{" + e.getKey() + "}", e.getValue());
        Prefs p = prefs.get(user);
        for (String ch : p.order()) {
            if (p.optedOut().contains(ch)) continue;
            for (int attempt = 0; attempt <= retriesPerChannel; attempt++) if (channels.get(ch).send(user, body)) return ch;   // real systems: exponential backoff + DLQ
        }
        return "FAILED";
    }
    public static void main(String[] args) {
        NotificationService n = new NotificationService(); Fake push = new Fake("push", 5), sms = new Fake("sms", 1), email = new Fake("email", 0);
        n.addChannel(push); n.addChannel(sms); n.addChannel(email); n.template("otp", "Your code is {code}");
        n.setPrefs("u1", new Prefs(List.of("push", "sms", "email"), Set.of()));
        T.eq("sms", n.notify("u1", "otp", Map.of("code", "42"), 1), "push exhausted -> sms succeeds after 1 retry");
        T.eq("u1:Your code is 42", sms.sent.get(0), "template rendered");
        n.setPrefs("u2", new Prefs(List.of("sms", "email"), Set.of("sms"))); T.eq("email", n.notify("u2", "otp", Map.of("code", "7"), 0), "opted-out channel skipped");
    }
}
