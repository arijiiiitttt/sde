package com.sd.hld.distributed;

import com.sd.common.T;
import java.util.*;

/**
 * Raft consensus (deterministic tick-based simulation): leader election + log replication + commit by majority.
 *  Safety properties checked every tick: at most ONE leader per term (Election Safety).
 *  Key rules implemented:
 *   - Terms are logical clocks; higher term => step down.      - One vote per term; vote only for candidates whose log is at least as up-to-date.
 *   - Randomised election timeouts avoid split votes.           - AppendEntries consistency check (prevLogIndex/prevLogTerm) + conflict truncation.
 *   - Leader commits an entry only when stored on a majority AND it is from the leader's current term.
 * Omitted for brevity: persistence/fsync, snapshots, membership change, pre-vote, client sessions.
 */
public class RaftConsensus {
    enum Role { FOLLOWER, CANDIDATE, LEADER }
    record Entry(int term, String cmd) {}
    record VoteResp(int term, boolean granted) {}
    record AppendResp(int term, boolean success) {}
    static class Node {
        final int id; Role role = Role.FOLLOWER; int term; Integer votedFor; final List<Entry> log = new ArrayList<>(); int commitIndex, elapsed, timeout; boolean up = true;
        final Map<Integer, Integer> next = new HashMap<>(), match = new HashMap<>();
        Node(int id) { this.id = id; }
        int lastIndex() { return log.size(); } int lastTerm() { return log.isEmpty() ? 0 : log.get(log.size() - 1).term(); } int termAt(int i) { return i == 0 ? 0 : log.get(i - 1).term(); }
    }
    static class Cluster {
        final List<Node> nodes = new ArrayList<>(); final Random rnd; final Map<Integer, Integer> leaderOfTerm = new HashMap<>(); final Map<Integer, Integer> partition = new HashMap<>();
        Cluster(int n, long seed) { rnd = new Random(seed); for (int i = 0; i < n; i++) { Node x = new Node(i); x.timeout = randTimeout(); nodes.add(x); partition.put(i, 0); } }
        int randTimeout() { return 10 + rnd.nextInt(10); }
        boolean reach(Node a, Node b) { return a.up && b.up && partition.get(a.id).equals(partition.get(b.id)); }
        void tick() {
            for (Node n : nodes) { if (!n.up) continue; if (n.role == Role.LEADER) replicate(n); else if (++n.elapsed >= n.timeout) startElection(n); }
            for (Node n : nodes) if (n.up && n.role == Role.LEADER) { Integer prev = leaderOfTerm.putIfAbsent(n.term, n.id); T.check(prev == null || prev == n.id, "SAFETY VIOLATION: two leaders in term " + n.term); }
        }
        void run(int ticks) { for (int i = 0; i < ticks; i++) tick(); }
        void stepDown(Node n, int term) { n.term = term; n.role = Role.FOLLOWER; n.votedFor = null; }
        void startElection(Node n) {
            n.role = Role.CANDIDATE; n.term++; n.votedFor = n.id; n.elapsed = 0; n.timeout = randTimeout(); int votes = 1;
            for (Node p : nodes) { if (p == n || !reach(n, p)) continue; VoteResp r = requestVote(p, n.term, n.id, n.lastIndex(), n.lastTerm());
                if (r.term() > n.term) { stepDown(n, r.term()); return; } if (r.granted()) votes++; }
            if (n.role == Role.CANDIDATE && votes > nodes.size() / 2) { n.role = Role.LEADER; for (Node p : nodes) { n.next.put(p.id, n.lastIndex() + 1); n.match.put(p.id, 0); } }
        }
        VoteResp requestVote(Node p, int term, int cand, int lastIdx, int lastTerm) {
            if (term < p.term) return new VoteResp(p.term, false); if (term > p.term) stepDown(p, term);
            boolean upToDate = lastTerm > p.lastTerm() || (lastTerm == p.lastTerm() && lastIdx >= p.lastIndex());
            if ((p.votedFor == null || p.votedFor == cand) && upToDate) { p.votedFor = cand; p.elapsed = 0; return new VoteResp(p.term, true); } return new VoteResp(p.term, false);
        }
        void replicate(Node l) {
            for (Node p : nodes) { if (p == l || !reach(l, p)) continue; int prev = l.next.get(p.id) - 1; List<Entry> es = new ArrayList<>(l.log.subList(prev, l.log.size()));
                AppendResp r = append(p, l.term, prev, l.termAt(prev), es, l.commitIndex);
                if (r.term() > l.term) { stepDown(l, r.term()); return; }
                if (r.success()) { l.match.put(p.id, prev + es.size()); l.next.put(p.id, prev + es.size() + 1); } else l.next.put(p.id, Math.max(1, prev)); }   // back off one entry and retry
            for (int N = l.lastIndex(); N > l.commitIndex; N--) { if (l.termAt(N) != l.term) break; int c = 1; for (Node p : nodes) if (p != l && l.match.get(p.id) >= N) c++; if (c > nodes.size() / 2) { l.commitIndex = N; break; } }
        }
        AppendResp append(Node f, int term, int prev, int prevTerm, List<Entry> es, int leaderCommit) {
            if (term < f.term) return new AppendResp(f.term, false); if (term > f.term) { f.term = term; f.votedFor = null; } f.role = Role.FOLLOWER; f.elapsed = 0;
            if (prev > f.lastIndex() || f.termAt(prev) != prevTerm) return new AppendResp(f.term, false);                                        // consistency check failed
            int idx = prev; for (Entry e : es) { idx++; if (f.lastIndex() >= idx) { if (f.log.get(idx - 1).term() != e.term()) { while (f.log.size() > idx - 1) f.log.remove(f.log.size() - 1); f.log.add(e); } } else f.log.add(e); }
            if (leaderCommit > f.commitIndex) f.commitIndex = Math.min(leaderCommit, prev + es.size()); return new AppendResp(f.term, true);
        }
        Optional<Node> leader() { return nodes.stream().filter(n -> n.up && n.role == Role.LEADER).max(Comparator.comparingInt(n -> n.term)); }
        int submit(String cmd) { Node l = leader().orElseThrow(() -> new IllegalStateException("no leader")); l.log.add(new Entry(l.term, cmd)); return l.lastIndex(); }
    }
    public static void main(String[] args) {
        Cluster c = new Cluster(5, 42); c.run(60); T.eq(1L, c.nodes.stream().filter(n -> n.role == Role.LEADER).count(), "exactly one leader elected");
        c.submit("x=1"); c.submit("y=2"); c.submit("z=3"); c.run(5);
        for (Node n : c.nodes) { T.eq(3, n.log.size(), "node " + n.id + " replicated log"); T.eq(3, n.commitIndex, "node " + n.id + " committed"); }
        Node old = c.leader().get(); int oldTerm = old.term; old.up = false; c.run(80);                                                         // leader crashes
        Node nl = c.leader().orElseThrow(); T.check(nl.id != old.id && nl.term > oldTerm, "new leader in higher term"); c.submit("w=4"); c.run(5);
        for (Node n : c.nodes) if (n.up) T.eq(4, n.commitIndex, "alive node commits new entry");
        old.up = true; old.role = Role.FOLLOWER; c.run(10); T.eq(4, old.log.size(), "old leader catches up after restart"); T.eq(Role.FOLLOWER, old.role, "old leader is now a follower");
        // No majority => no leader (availability sacrificed for consistency: CP)
        Cluster d = new Cluster(5, 7); d.run(60); Node ld = d.leader().get(); int downed = 0; ld.up = false; for (Node n : d.nodes) if (n.up && downed < 2) { n.up = false; downed++; }
        d.run(150); T.check(d.leader().isEmpty(), "2 of 5 alive: cannot elect a leader"); for (Node n : d.nodes) if (!n.up && n != ld) { n.up = true; break; } d.run(150); T.check(d.leader().isPresent(), "majority restored -> leader elected");
    }
}
