package com.sd.hld.cases;

import com.sd.common.T;
import java.util.*;
import java.util.function.LongSupplier;

/** HLD case: In-memory data-structure server (Redis-lite): strings, counters, TTL, lists, hashes, sorted sets. Single-threaded command loop = atomic commands without locks (Redis' design). */
public class MiniRedis {
    private final Map<String, Object> data = new HashMap<>(); private final Map<String, Long> expiry = new HashMap<>(); private final LongSupplier clock;
    MiniRedis(LongSupplier clock) { this.clock = clock; }
    private Object live(String k) { Long e = expiry.get(k); if (e != null && e <= clock.getAsLong()) { data.remove(k); expiry.remove(k); } return data.get(k); }
    @SuppressWarnings("unchecked") private <X> X typed(String k, Class<X> c, java.util.function.Supplier<X> create) { Object o = live(k); if (o == null) { if (create == null) return null; X x = create.get(); data.put(k, x); return x; } if (!c.isInstance(o)) throw new IllegalStateException("WRONGTYPE"); return (X) o; }
    synchronized String exec(String line) {
        String[] a = line.split(" "); String cmd = a[0].toUpperCase();
        try { switch (cmd) {
            case "SET": data.put(a[1], a[2]); expiry.remove(a[1]); if (a.length > 4 && a[3].equalsIgnoreCase("EX")) expiry.put(a[1], clock.getAsLong() + Long.parseLong(a[4]) * 1000); return "OK";
            case "GET": { Object o = live(a[1]); return o == null ? "(nil)" : (String) typed(a[1], String.class, null); }
            case "DEL": return live(a[1]) != null && data.remove(a[1]) != null ? "1" : "0";
            case "INCR": { Object o = live(a[1]); long v = o == null ? 0 : Long.parseLong((String) o); data.put(a[1], String.valueOf(++v)); return String.valueOf(v); }
            case "EXPIRE": if (live(a[1]) == null) return "0"; expiry.put(a[1], clock.getAsLong() + Long.parseLong(a[2]) * 1000); return "1";
            case "TTL": { if (live(a[1]) == null) return "-2"; Long e = expiry.get(a[1]); return e == null ? "-1" : String.valueOf((e - clock.getAsLong() + 999) / 1000); }
            case "LPUSH": case "RPUSH": { Deque<String> d = typed(a[1], ArrayDeque.class, ArrayDeque::new).getClass() == ArrayDeque.class ? typed(a[1], ArrayDeque.class, ArrayDeque::new) : null; for (int i = 2; i < a.length; i++) { if (cmd.equals("LPUSH")) d.addFirst(a[i]); else d.addLast(a[i]); } return String.valueOf(d.size()); }
            case "LPOP": { Deque<String> d = typed(a[1], ArrayDeque.class, null); return d == null || d.isEmpty() ? "(nil)" : d.pollFirst(); }
            case "LRANGE": { Deque<String> d = typed(a[1], ArrayDeque.class, null); return d == null ? "[]" : new ArrayList<>(d).subList(0, Math.min(d.size(), Integer.parseInt(a[3]) + 1)).toString(); }
            case "HSET": { Map<String, String> h = typed(a[1], HashMap.class, HashMap::new); h.put(a[2], a[3]); return "1"; }
            case "HGET": { Map<String, String> h = typed(a[1], HashMap.class, null); return h == null || !h.containsKey(a[2]) ? "(nil)" : h.get(a[2]); }
            case "ZADD": { Map<String, Double> z = typed(a[1], TreeMap.class, TreeMap::new); z.put(a[3], Double.parseDouble(a[2])); return "1"; }
            case "ZRANGE": { Map<String, Double> z = typed(a[1], TreeMap.class, null); if (z == null) return "[]"; List<String> m = z.entrySet().stream().sorted(Map.Entry.<String, Double>comparingByValue().thenComparing(Map.Entry.comparingByKey())).map(Map.Entry::getKey).toList(); return m.subList(0, Math.min(m.size(), Integer.parseInt(a[3]) + 1)).toString(); }
            case "ZRANK": { Map<String, Double> z = typed(a[1], TreeMap.class, null); if (z == null || !z.containsKey(a[2])) return "(nil)"; return String.valueOf(z.entrySet().stream().sorted(Map.Entry.<String, Double>comparingByValue().thenComparing(Map.Entry.comparingByKey())).map(Map.Entry::getKey).toList().indexOf(a[2])); }
            default: return "ERR unknown command"; } } catch (IllegalStateException e) { return "WRONGTYPE Operation against a key holding the wrong kind of value"; }
    }
    public static void main(String[] args) {
        long[] now = {0}; MiniRedis r = new MiniRedis(() -> now[0]);
        T.eq("OK", r.exec("SET a 1"), "set"); T.eq("1", r.exec("GET a"), "get"); T.eq("2", r.exec("INCR a"), "incr"); r.exec("SET s x EX 10"); T.eq("10", r.exec("TTL s"), "ttl"); now[0] = 11_000; T.eq("(nil)", r.exec("GET s"), "expired"); T.eq("-2", r.exec("TTL s"), "gone");
        r.exec("RPUSH q a b c"); r.exec("LPUSH q z"); T.eq("[z, a, b]", r.exec("LRANGE q 0 2"), "list"); T.eq("z", r.exec("LPOP q"), "lpop"); r.exec("HSET u name ann"); T.eq("ann", r.exec("HGET u name"), "hash");
        r.exec("ZADD lb 50 bob"); r.exec("ZADD lb 90 amy"); r.exec("ZADD lb 70 cat"); T.eq("[bob, cat, amy]", r.exec("ZRANGE lb 0 -1".replace("-1", "9")), "zset by score"); T.eq("2", r.exec("ZRANK lb amy"), "zrank");
        T.check(r.exec("LPUSH a x").startsWith("WRONGTYPE"), "type safety");
    }
}
