package com.sd.hld.algo;

import com.sd.common.T;
import java.security.MessageDigest;
import java.util.*;

/** Merkle tree: hash tree for efficient replica comparison (Dynamo/Cassandra anti-entropy, Git, blockchain). Compare roots; descend only into differing subtrees. */
public class MerkleTree {
    private final List<byte[][]> levels = new ArrayList<>();       // levels.get(0) = leaves
    static byte[] sha(byte[]... parts) { try { MessageDigest md = MessageDigest.getInstance("SHA-256"); for (byte[] p : parts) md.update(p); return md.digest(); } catch (Exception e) { throw new RuntimeException(e); } }
    MerkleTree(List<String> data) {
        int n = 1; while (n < data.size()) n <<= 1; byte[][] cur = new byte[n][];
        for (int i = 0; i < n; i++) cur[i] = sha(i < data.size() ? data.get(i).getBytes() : new byte[0]);
        levels.add(cur);
        while (cur.length > 1) { byte[][] nx = new byte[cur.length / 2][]; for (int i = 0; i < nx.length; i++) nx[i] = sha(cur[2 * i], cur[2 * i + 1]); levels.add(nx); cur = nx; }
    }
    byte[] root() { return levels.get(levels.size() - 1)[0]; }
    static List<Integer> diff(MerkleTree a, MerkleTree b) {
        List<Integer> out = new ArrayList<>(); walk(a, b, a.levels.size() - 1, 0, out); return out;
    }
    private static void walk(MerkleTree a, MerkleTree b, int level, int idx, List<Integer> out) {
        if (Arrays.equals(a.levels.get(level)[idx], b.levels.get(level)[idx])) return;           // identical subtree -> skip whole range
        if (level == 0) { out.add(idx); return; }
        walk(a, b, level - 1, 2 * idx, out); walk(a, b, level - 1, 2 * idx + 1, out);
    }
    public static void main(String[] args) {
        List<String> a = new ArrayList<>(), b; for (int i = 0; i < 1000; i++) a.add("row" + i); b = new ArrayList<>(a); b.set(7, "CORRUPT"); b.set(900, "STALE");
        MerkleTree ta = new MerkleTree(a), tb = new MerkleTree(b); T.check(!Arrays.equals(ta.root(), tb.root()), "roots differ");
        T.eq(List.of(7, 900), diff(ta, tb), "found exactly the 2 divergent rows among 1000"); T.eq(List.of(), diff(ta, new MerkleTree(a)), "identical");
    }
}
