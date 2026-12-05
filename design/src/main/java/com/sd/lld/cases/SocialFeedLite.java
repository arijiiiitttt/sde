package com.sd.lld.cases;

import com.sd.common.T;
import java.util.*;

/** LLD: Twitter-lite. follow/unfollow/post/feed. Feed = k-way merge (max-heap) of followees' tweet lists - O(k + n log k). Pull model. */
public class SocialFeedLite {
    record Tweet(long id, String user, String text) {}
    private final Map<String, List<Tweet>> tweets = new HashMap<>(); private final Map<String, Set<String>> follows = new HashMap<>(); private long clock;
    void post(String u, String text) { tweets.computeIfAbsent(u, k -> new ArrayList<>()).add(new Tweet(++clock, u, text)); }
    void follow(String a, String b) { follows.computeIfAbsent(a, k -> new HashSet<>()).add(b); }
    void unfollow(String a, String b) { follows.getOrDefault(a, Set.of()).remove(b); }
    List<String> feed(String u, int n) {
        Set<String> src = new HashSet<>(follows.getOrDefault(u, Set.of())); src.add(u);
        List<String> users = new ArrayList<>(src); this.u = users;                       // comparator reads this.u
        PriorityQueue<int[]> pq = new PriorityQueue<>((x, y) -> Long.compare(tweetAt(y).id(), tweetAt(x).id()));    // [userIdx, tweetIdx]
        for (int i = 0; i < users.size(); i++) { List<Tweet> l = tweets.get(users.get(i)); if (l != null) pq.add(new int[]{i, l.size() - 1}); }
        List<String> out = new ArrayList<>();
        while (!pq.isEmpty() && out.size() < n) { int[] top = pq.poll(); Tweet t = tweetAt(top); out.add(t.text()); if (top[1] > 0) pq.add(new int[]{top[0], top[1] - 1}); }
        return out;
    }
    private List<String> u; private Tweet tweetAt(int[] p) { return tweets.get(u.get(p[0])).get(p[1]); }
    public static void main(String[] args) {
        SocialFeedLite s = new SocialFeedLite(); s.post("a", "a1"); s.post("b", "b1"); s.post("a", "a2"); s.post("c", "c1"); s.follow("a", "b");
        T.eq(List.of("a2", "b1", "a1"), s.feed("a", 10), "merged by recency, c not followed"); T.eq(List.of("a2"), s.feed("a", 1), "limit");
        s.unfollow("a", "b"); T.eq(List.of("a2", "a1"), s.feed("a", 10), "unfollow");
    }
}
