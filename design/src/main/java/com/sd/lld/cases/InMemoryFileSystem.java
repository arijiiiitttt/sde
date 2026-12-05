package com.sd.lld.cases;

import com.sd.common.T;
import java.util.*;

/** LLD: In-memory file system. Composite pattern (Dir/File), path parsing, mkdir -p, ls (sorted; file => itself), append/read. */
public class InMemoryFileSystem {
    private static class Node { final TreeMap<String, Node> kids = new TreeMap<>(); StringBuilder content; boolean isFile() { return content != null; } }
    private final Node root = new Node();
    private Node walk(String path, boolean create) {
        Node cur = root;
        for (String p : path.split("/")) { if (p.isEmpty()) continue; Node nxt = cur.kids.get(p); if (nxt == null) { if (!create) throw new NoSuchElementException(path); nxt = new Node(); cur.kids.put(p, nxt); } cur = nxt; }
        return cur;
    }
    void mkdir(String path) { walk(path, true); }
    List<String> ls(String path) {
        Node n = walk(path, false); if (n.isFile()) return List.of(path.substring(path.lastIndexOf('/') + 1));
        return new ArrayList<>(n.kids.keySet());
    }
    void addContentToFile(String path, String text) { Node n = walk(path, true); if (n.content == null) n.content = new StringBuilder(); n.content.append(text); }
    String read(String path) { Node n = walk(path, false); if (!n.isFile()) throw new IllegalArgumentException("is a directory"); return n.content.toString(); }
    void rm(String path) { int i = path.lastIndexOf('/'); Node parent = walk(path.substring(0, Math.max(i, 0)), false); if (parent.kids.remove(path.substring(i + 1)) == null) throw new NoSuchElementException(path); }
    public static void main(String[] args) {
        InMemoryFileSystem fs = new InMemoryFileSystem(); fs.mkdir("/a/b/c"); fs.addContentToFile("/a/b/c/d.txt", "hello"); fs.addContentToFile("/a/b/c/d.txt", " world");
        T.eq(List.of("b"), fs.ls("/a"), "ls dir"); T.eq(List.of("d.txt"), fs.ls("/a/b/c/d.txt"), "ls file"); T.eq("hello world", fs.read("/a/b/c/d.txt"), "append");
        fs.rm("/a/b/c/d.txt"); T.eq(List.of(), fs.ls("/a/b/c"), "removed");
    }
}
