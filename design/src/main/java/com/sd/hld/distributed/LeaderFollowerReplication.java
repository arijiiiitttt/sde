package com.sd.hld.distributed;

import com.sd.common.T;
import java.util.*;

/**
 * Single-leader replication with asynchronous followers => replication LAG => anomalies, and the session guarantees that fix them:
 *  Read-your-writes : client remembers the LSN of its last write; only read from a follower whose applied LSN >= that token (else read from leader).
 *  Monotonic reads  : pin a client to one follower (or track last-seen LSN) so time never goes backwards.
 */
public class LeaderFollowerReplication {
    static class Follower { final List<String[]> applied = new ArrayList<>(); final Map<String, String> data = new HashMap<>(); int lsn() { return applied.size(); } }
    final List<String[]> leaderLog = new ArrayList<>(); final Map<String, String> leaderData = new HashMap<>(); final List<Follower> followers = new ArrayList<>();
    int write(String k, String v) { leaderLog.add(new String[]{k, v}); leaderData.put(k, v); return leaderLog.size(); }                    // returns LSN token
    void replicate(Follower f, int upTo) { while (f.lsn() < Math.min(upTo, leaderLog.size())) { String[] e = leaderLog.get(f.lsn()); f.applied.add(e); f.data.put(e[0], e[1]); } }
    String read(String k, Follower f, int minLsn) { return f.lsn() >= minLsn ? f.data.get(k) : leaderData.get(k); }                          // fall back to leader when follower is behind the token
    public static void main(String[] args) {
        LeaderFollowerReplication db = new LeaderFollowerReplication(); Follower f1 = new Follower(), f2 = new Follower(); db.followers.addAll(List.of(f1, f2));
        int token = db.write("profile", "v1"); db.replicate(f1, 1); T.eq("v1", f1.data.get("profile"), "f1 caught up"); T.eq(null, f2.data.get("profile"), "f2 lagging: naive read returns STALE (null)");
        T.eq("v1", db.read("profile", f2, token), "read-your-writes via LSN token routes to leader"); T.eq("v1", db.read("profile", f1, token), "caught-up follower is fine");
        int t2 = db.write("profile", "v2"); db.replicate(f2, 2); T.eq("v2", f2.data.get("profile"), "f2 eventually consistent"); T.eq("v1", f1.data.get("profile"), "f1 now behind => monotonic-read violation if client hops f2 -> f1");
        T.eq("v2", db.read("profile", f1, t2), "monotonic reads: session token prevents going back in time");
    }
}
