package com.sd.hld.distributed;

import com.sd.common.T;
import java.util.*;
import java.util.function.*;

/**
 * Atomicity across services/databases.
 *  2PC : coordinator asks all to PREPARE (vote), then COMMIT if all yes else ABORT. Strong atomicity, but BLOCKING: if the coordinator dies after prepare, participants hold locks "in doubt".
 *  Saga: sequence of LOCAL transactions, each with a COMPENSATING action; on failure run compensations in reverse. Eventually consistent, no global locks (microservices default).
 */
public class DistributedTransactions {
    enum PState { INIT, PREPARED, COMMITTED, ABORTED }
    static class Participant { final String name; final boolean canCommit; PState state = PState.INIT; Participant(String n, boolean ok) { name = n; canCommit = ok; }
        boolean prepare() { if (canCommit) { state = PState.PREPARED; return true; } state = PState.ABORTED; return false; } void commit() { state = PState.COMMITTED; } void abort() { state = PState.ABORTED; } }
    static boolean twoPhaseCommit(List<Participant> ps, boolean coordinatorCrashesAfterPrepare) {
        boolean allYes = true; for (Participant p : ps) allYes &= p.prepare();                                    // phase 1: voting
        if (coordinatorCrashesAfterPrepare) return false;                                                        // participants stuck PREPARED (in doubt) until coordinator recovers
        for (Participant p : ps) { if (allYes) p.commit(); else p.abort(); } return allYes;                       // phase 2: decision
    }
    record Step(String name, Runnable action, Runnable compensation) {}
    static boolean saga(List<Step> steps, List<String> log) {
        Deque<Step> done = new ArrayDeque<>();
        for (Step s : steps) { try { s.action().run(); log.add("do:" + s.name()); done.push(s); } catch (RuntimeException e) { log.add("fail:" + s.name()); while (!done.isEmpty()) { Step d = done.pop(); d.compensation().run(); log.add("undo:" + d.name()); } return false; } }
        return true;
    }
    public static void main(String[] args) {
        List<Participant> ok = List.of(new Participant("db1", true), new Participant("db2", true)); T.check(twoPhaseCommit(ok, false), "all voted yes"); T.check(ok.stream().allMatch(p -> p.state == PState.COMMITTED), "all committed");
        List<Participant> bad = List.of(new Participant("db1", true), new Participant("db2", false)); T.check(!twoPhaseCommit(bad, false), "one NO"); T.check(bad.stream().allMatch(p -> p.state == PState.ABORTED), "all aborted");
        List<Participant> stuck = List.of(new Participant("db1", true), new Participant("db2", true)); twoPhaseCommit(stuck, true); T.check(stuck.stream().allMatch(p -> p.state == PState.PREPARED), "coordinator crash => participants blocked in PREPARED");
        List<String> log = new ArrayList<>(); int[] stock = {10}, wallet = {100};
        List<Step> order = List.of(new Step("reserve", () -> stock[0]--, () -> stock[0]++), new Step("charge", () -> wallet[0] -= 40, () -> wallet[0] += 40),
            new Step("ship", () -> { throw new IllegalStateException("courier down"); }, () -> {}));
        T.check(!saga(order, log), "saga failed"); T.eq(List.of("do:reserve", "do:charge", "fail:ship", "undo:charge", "undo:reserve"), log, "compensations run in reverse"); T.eq(10, stock[0], "stock restored"); T.eq(100, wallet[0], "money refunded");
    }
}
