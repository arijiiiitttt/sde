package com.sd.hld.distributed;

import com.sd.common.T;
import java.util.*;

/**
 * Basic (single-decree) Paxos. Phase 1 (prepare/promise): proposer asks a majority to promise ignoring lower proposal numbers and reports any value already accepted.
 * Phase 2 (accept): proposer must propose the value with the HIGHEST accepted number it learned (else its own). Once a majority accepts, the value is chosen FOREVER.
 * This is why a later proposer with a different value ends up re-proposing the chosen one.
 */
public class PaxosSingleDecree {
    record Promise(boolean ok, int acceptedN, String acceptedV) {}
    static class Acceptor {
        int promised = -1, acceptedN = -1; String acceptedV; boolean up = true;
        Promise prepare(int n) { if (n > promised) { promised = n; return new Promise(true, acceptedN, acceptedV); } return new Promise(false, -1, null); }
        boolean accept(int n, String v) { if (n >= promised) { promised = n; acceptedN = n; acceptedV = v; return true; } return false; }
    }
    static String propose(List<Acceptor> as, int n, String value) {
        int promises = 0, bestN = -1; String bestV = null;
        for (Acceptor a : as) if (a.up) { Promise p = a.prepare(n); if (p.ok()) { promises++; if (p.acceptedN() > bestN) { bestN = p.acceptedN(); bestV = p.acceptedV(); } } }
        if (promises <= as.size() / 2) return null;
        String v = bestV != null ? bestV : value; int acks = 0; for (Acceptor a : as) if (a.up && a.accept(n, v)) acks++;
        return acks > as.size() / 2 ? v : null;
    }
    public static void main(String[] args) {
        List<Acceptor> as = new ArrayList<>(); for (int i = 0; i < 5; i++) as.add(new Acceptor());
        T.eq("A", propose(as, 1, "A"), "first proposer's value is chosen"); T.eq("A", propose(as, 2, "B"), "later proposer is FORCED to re-propose the chosen value A");
        List<Acceptor> bs = new ArrayList<>(); for (int i = 0; i < 5; i++) bs.add(new Acceptor());
        for (Acceptor a : bs) a.prepare(1); for (Acceptor a : bs) a.prepare(2);                                   // dueling proposers: P2's prepare arrives after P1's
        int acks = 0; for (Acceptor a : bs) if (a.accept(1, "P1")) acks++; T.eq(0, acks, "P1's accept rejected (promised n=2) - no livelock-free guarantee, hence leader-based Multi-Paxos");
        int acks2 = 0; for (Acceptor a : bs) if (a.accept(2, "P2")) acks2++; T.eq(5, acks2, "P2 succeeds");
        List<Acceptor> cs = new ArrayList<>(); for (int i = 0; i < 5; i++) cs.add(new Acceptor()); cs.get(0).up = cs.get(1).up = cs.get(2).up = false; T.eq(null, propose(cs, 1, "X"), "no majority => no progress (safety over liveness)");
    }
}
