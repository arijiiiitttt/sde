package com.sd.lld.cases;

import com.sd.common.T;
import java.util.*;

/** LLD: Blackjack. Deck (seeded shuffle), Hand value with soft aces, dealer policy (hit < 17) as Strategy. */
public class Blackjack {
    enum Rank { TWO(2), THREE(3), FOUR(4), FIVE(5), SIX(6), SEVEN(7), EIGHT(8), NINE(9), TEN(10), JACK(10), QUEEN(10), KING(10), ACE(11); final int v; Rank(int v) { this.v = v; } }
    static int value(List<Rank> hand) {
        int sum = 0, aces = 0; for (Rank r : hand) { sum += r.v; if (r == Rank.ACE) aces++; }
        while (sum > 21 && aces-- > 0) sum -= 10;                         // demote ace 11 -> 1 as needed
        return sum;
    }
    static class Deck { final Deque<Rank> cards = new ArrayDeque<>(); Deck(long seed) { List<Rank> l = new ArrayList<>(); for (int s = 0; s < 4; s++) l.addAll(Arrays.asList(Rank.values())); Collections.shuffle(l, new Random(seed)); cards.addAll(l); } Rank draw() { return cards.pop(); } }
    interface Policy { boolean hit(List<Rank> hand); }
    static final Policy DEALER = h -> value(h) < 17;
    static String play(Deck d, Policy player) {
        List<Rank> p = new ArrayList<>(List.of(d.draw(), d.draw())), dl = new ArrayList<>(List.of(d.draw(), d.draw()));
        while (player.hit(p)) p.add(d.draw()); if (value(p) > 21) return "DEALER";
        while (DEALER.hit(dl)) dl.add(d.draw()); int pv = value(p), dv = value(dl);
        return dv > 21 || pv > dv ? "PLAYER" : pv == dv ? "PUSH" : "DEALER";
    }
    public static void main(String[] args) {
        T.eq(21, value(List.of(Rank.ACE, Rank.KING)), "blackjack"); T.eq(21, value(List.of(Rank.ACE, Rank.ACE, Rank.NINE)), "soft aces"); T.eq(22, value(List.of(Rank.TEN, Rank.TEN, Rank.TWO)), "bust");
        String r = play(new Deck(1), h -> value(h) < 15); T.check(Set.of("PLAYER", "DEALER", "PUSH").contains(r), "valid result " + r);
    }
}
