package com.sd.hld.algo;

import com.sd.common.T;
import java.io.*;
import java.nio.file.*;
import java.util.*;
import java.util.zip.CRC32;

/**
 * LSM-tree storage engine (LevelDB / RocksDB / Cassandra / HBase core idea):
 *   write path: WAL append (durability) -> MemTable (sorted, in RAM) -> flush to immutable sorted SSTable when full
 *   read path : MemTable -> newest SSTable ... oldest SSTable (Bloom filter skips tables that can't contain the key)
 *   delete    : tombstone marker;  compaction: merge SSTables, newest wins, drop tombstones.
 * Writes are sequential I/O => very high write throughput; reads pay for multiple lookups (mitigated by Bloom filters + compaction).
 */
public class LsmTree {
    private static final String TOMB = "\u0000__TOMBSTONE__";
    private static class SsTable { final TreeMap<String, String> data; final BloomFilter bloom; SsTable(TreeMap<String, String> d) { data = d; bloom = new BloomFilter(Math.max(16, d.size()), 0.01); d.keySet().forEach(bloom::add); } }
    private TreeMap<String, String> mem = new TreeMap<>(); private final List<SsTable> tables = new ArrayList<>(); private final Wal wal; private final int memLimit; int bloomSkips;
    LsmTree(Path walFile, int memLimit) throws IOException { this.memLimit = memLimit; wal = new Wal(walFile); for (String[] kv : wal.replay()) mem.put(kv[0], kv[1]); }   // crash recovery
    void put(String k, String v) throws IOException { wal.append(k, v); mem.put(k, v); if (mem.size() >= memLimit) flush(); }
    void delete(String k) throws IOException { put(k, TOMB); }
    String get(String k) {
        String v = mem.get(k); if (v != null) return TOMB.equals(v) ? null : v;
        for (int i = tables.size() - 1; i >= 0; i--) { SsTable t = tables.get(i); if (!t.bloom.mightContain(k)) { bloomSkips++; continue; } v = t.data.get(k); if (v != null) return TOMB.equals(v) ? null : v; }
        return null;
    }
    private void flush() throws IOException { tables.add(new SsTable(mem)); mem = new TreeMap<>(); wal.truncate(); }
    void compact() { TreeMap<String, String> merged = new TreeMap<>(); for (SsTable t : tables) merged.putAll(t.data); merged.values().removeIf(TOMB::equals); tables.clear(); tables.add(new SsTable(merged)); }
    int tableCount() { return tables.size(); }

    /** Write-ahead log: length-free line format "crc,key,value" (hex-encoded to keep it binary-safe); replay stops at first corrupt (torn) record. */
    static class Wal {
        private final Path file; private BufferedWriter out;
        Wal(Path f) throws IOException { file = f; out = Files.newBufferedWriter(f, StandardOpenOption.CREATE, StandardOpenOption.APPEND); }
        private static String hex(String s) { return HexFormat.of().formatHex(s.getBytes()); } private static String unhex(String s) { return new String(HexFormat.of().parseHex(s)); }
        void append(String k, String v) throws IOException { String body = hex(k) + "," + hex(v); CRC32 c = new CRC32(); c.update(body.getBytes()); out.write(c.getValue() + "," + body + "\n"); out.flush(); /* real: fsync (group commit) */ }
        List<String[]> replay() throws IOException {
            List<String[]> r = new ArrayList<>(); for (String line : Files.readAllLines(file)) { String[] p = line.split(",", 2); if (p.length < 2) break; CRC32 c = new CRC32(); c.update(p[1].getBytes()); if (c.getValue() != Long.parseLong(p[0])) break;
                String[] kv = p[1].split(",", -1); r.add(new String[]{unhex(kv[0]), unhex(kv[1])}); } return r;
        }
        void truncate() throws IOException { out.close(); Files.writeString(file, ""); out = Files.newBufferedWriter(file, StandardOpenOption.APPEND); }
    }
    public static void main(String[] args) throws Exception {
        Path wal = Files.createTempFile("lsm", ".wal"); LsmTree db = new LsmTree(wal, 100);
        for (int i = 0; i < 1000; i++) db.put("k" + i, "v" + i); db.delete("k5"); db.put("k6", "new");
        T.eq("v999", db.get("k999"), "read"); T.eq(null, db.get("k5"), "tombstone hides old value"); T.eq("new", db.get("k6"), "newest wins"); T.eq(null, db.get("nope"), "absent");
        T.check(db.tableCount() >= 9 && db.bloomSkips > 0, "flushed " + db.tableCount() + " sstables, bloom skipped " + db.bloomSkips + " lookups");
        db.compact(); T.eq(1, db.tableCount(), "compacted"); T.eq("v10", db.get("k10"), "data intact after compaction"); T.eq(null, db.get("k5"), "tombstone purged");
        // crash recovery: un-flushed writes are rebuilt from the WAL
        LsmTree a = new LsmTree(wal = Files.createTempFile("lsm2", ".wal"), 1000); a.put("x", "1"); a.put("y", "2"); LsmTree recovered = new LsmTree(wal, 1000);
        T.eq("2", recovered.get("y"), "WAL replay after crash");
        Files.writeString(wal, Files.readString(wal) + "garbage-torn-write"); T.eq(2, new Wal(wal).replay().size(), "torn tail ignored via checksum");
    }
}
