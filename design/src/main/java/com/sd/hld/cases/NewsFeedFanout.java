package com.sd.hld.cases;

import com.sd.common.T;
import java.util.*;

/**
 * HLD case: News feed. Fan-out-on-write (push): on post, copy post id into every follower's feed list (fast reads, expensive writes: celebrities with 50M followers = write storm).
 * Fan-out-on-read (pull): merge followees' posts at read time (cheap writes, slow reads). HYBRID: push for normal users, pull for celebrities, merge at read time.
 */
public class NewsFeedFanout {
    static final int CELEBRITY_THRESHOLD = 3;
    record Post(long id, String author, String text) {}
    private final Map<String, Set<String>> followers = new HashMap<>(), following = new HashMap<>(); private final Map<String, Deque<Post>> feedCache = new HashMap<>(), outbox = new HashMap<>(); private long seq; int fanoutWrites;
    void follow(String a, String b) { followers.computeIfAbsent(b, k -> new LinkedHashSet<>()).add(a); following.computeIfAbsent(a, k -> new LinkedHashSet<>()).add(b); }
    boolean isCelebrity(String u) { return followers.getOrDefault(u, Set.of()).size() >= CELEBRITY_THRESHOLD; }
    void post(String author, String text) {
        Post p = new Post(++seq, author, text); outbox.computeIfAbsent(author, k -> new ArrayDeque<>()).addFirst(p);
        if (!isCelebrity(author)) for (String f : followers.getOrDefault(author, Set.of())) { feedCache.computeIfAbsent(f, k -> new ArrayDeque<>()).addFirst(p); fanoutWrites++; }   // push
    }
    List<String> feed(String user, int n) {
        List<Post> merged = new ArrayList<>(feedCache.getOrDefault(user, new ArrayDeque<>()));                                                                // precomputed part
        for (String f : following.getOrDefault(user, Set.of())) if (isCelebrity(f)) merged.addAll(outbox.getOrDefault(f, new ArrayDeque<>()));                  // pull celebrities at read time
        return merged.stream().sorted(Comparator.comparingLong(Post::id).reversed()).limit(n).map(Post::text).toList();
    }
    public static void main(String[] args) {
        NewsFeedFanout nf = new NewsFeedFanout(); for (String u : List.of("u1", "u2", "u3")) nf.follow(u, "star"); nf.follow("u1", "friend"); nf.follow("u2", "friend"); nf.follow("u1", "u2");
        nf.post("friend", "hi from friend"); T.eq(2, nf.fanoutWrites, "normal user: pushed into 2 follower feeds");
        nf.post("star", "star post 1"); nf.post("star", "star post 2"); T.eq(2, nf.fanoutWrites, "celebrity (3 followers): NO fan-out write storm");
        T.eq(List.of("star post 2", "star post 1", "hi from friend"), nf.feed("u1", 10), "hybrid read merges pushed + pulled, newest first"); T.eq(List.of("star post 2", "star post 1"), nf.feed("u3", 10), "pull-only follower");
        nf.post("u2", "u2 says"); T.eq("u2 says", nf.feed("u1", 1).get(0), "latest post first");
    }
}
