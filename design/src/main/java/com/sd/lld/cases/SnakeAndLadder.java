package com.sd.lld.cases;

import com.sd.common.T;
import java.util.*;
import java.util.function.IntSupplier;

/** LLD: Snake & Ladder. Board = map of jumps (snakes/ladders), Dice injected (deterministic tests), exact-100 rule. */
public class SnakeAndLadder {
    private final int size; private final Map<Integer, Integer> jumps; private final List<String> players; private final Map<String, Integer> pos = new HashMap<>(); private final IntSupplier dice;
    SnakeAndLadder(int size, Map<Integer, Integer> jumps, List<String> players, IntSupplier dice) {
        this.size = size; this.jumps = jumps; this.players = players; this.dice = dice; players.forEach(p -> pos.put(p, 0));
        for (var e : jumps.entrySet()) if (e.getKey() == size) throw new IllegalArgumentException("no jump on last cell");
    }
    String play() {
        while (true) for (String p : players) {
            int next = pos.get(p) + dice.getAsInt();
            if (next > size) continue;                              // must land exactly on last square
            next = jumps.getOrDefault(next, next); pos.put(p, next);
            if (next == size) return p;
        }
    }
    public static void main(String[] args) {
        Random rnd = new Random(7);                                  // seeded => reproducible game
        SnakeAndLadder g = new SnakeAndLadder(30, Map.of(3, 22, 27, 1, 5, 8), List.of("A", "B"), () -> rnd.nextInt(6) + 1);
        String winner = g.play(); T.check(winner.equals("A") || winner.equals("B"), "someone wins: " + winner);
        T.eq(30, g.pos.get(winner), "winner on last square");
    }
}
