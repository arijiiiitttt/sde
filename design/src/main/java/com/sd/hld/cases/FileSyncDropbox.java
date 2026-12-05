package com.sd.hld.cases;

import com.sd.common.T;
import java.security.MessageDigest;
import java.util.*;

/**
 * HLD case: Dropbox/Drive sync. Split files into chunks, address chunks by SHA-256 (content-addressable store) => dedupe across files & users, upload only MISSING chunks (delta sync), resumable.
 * Fixed-size chunking breaks when bytes are inserted (everything shifts); CONTENT-DEFINED chunking (rolling hash boundaries) re-synchronises quickly. Both implemented & compared.
 */
public class FileSyncDropbox {
    static String sha(byte[] b, int from, int to) { try { MessageDigest md = MessageDigest.getInstance("SHA-256"); md.update(b, from, to - from); return HexFormat.of().formatHex(md.digest()).substring(0, 16); } catch (Exception e) { throw new RuntimeException(e); } }
    static List<String> fixedChunks(byte[] d, int size, Map<String, byte[]> store) { List<String> m = new ArrayList<>(); for (int i = 0; i < d.length; i += size) { int e = Math.min(d.length, i + size); String h = sha(d, i, e); store.putIfAbsent(h, Arrays.copyOfRange(d, i, e)); m.add(h); } return m; }
    static final long[] GEAR = new long[256]; static { Random r = new Random(1); for (int i = 0; i < 256; i++) GEAR[i] = r.nextLong(); }
    static List<String> cdcChunks(byte[] d, Map<String, byte[]> store) {                                  // gear rolling hash: boundary when low 6 bits are zero (avg ~64B), min 16, max 256
        List<String> m = new ArrayList<>(); int start = 0; long h = 0;
        for (int i = 0; i < d.length; i++) { h = (h << 1) + GEAR[d[i] & 0xff]; int len = i - start + 1; if ((len >= 16 && (h & 0x3F) == 0) || len >= 256 || i == d.length - 1) { String x = sha(d, start, i + 1); store.putIfAbsent(x, Arrays.copyOfRange(d, start, i + 1)); m.add(x); start = i + 1; } }
        return m;
    }
    static byte[] assemble(List<String> manifest, Map<String, byte[]> store) { java.io.ByteArrayOutputStream o = new java.io.ByteArrayOutputStream(); manifest.forEach(h -> o.writeBytes(store.get(h))); return o.toByteArray(); }
    public static void main(String[] args) {
        byte[] file = new byte[20_000]; new Random(5).nextBytes(file); byte[] edited = new byte[file.length + 5]; System.arraycopy(file, 0, edited, 5, file.length); System.arraycopy(new byte[]{1, 2, 3, 4, 5}, 0, edited, 0, 5);   // insert 5 bytes at the FRONT
        Map<String, byte[]> s1 = new HashMap<>(); List<String> m1 = fixedChunks(file, 64, s1); int before = s1.size(); List<String> m1b = fixedChunks(edited, 64, s1); T.eq(before, new HashSet<>(m1).size(), "fixed: unique chunks"); int fixedNew = s1.size() - before;
        Map<String, byte[]> s2 = new HashMap<>(); List<String> m2 = cdcChunks(file, s2); int b2 = s2.size(); List<String> m2b = cdcChunks(edited, s2); int cdcNew = s2.size() - b2;
        T.check(fixedNew > 0.9 * m1.size(), "fixed-size: insertion shifts every chunk, " + fixedNew + "/" + m1.size() + " chunks re-uploaded"); T.check(cdcNew <= 0.1 * m2.size(), "content-defined: only " + cdcNew + "/" + m2.size() + " chunks re-uploaded");
        T.check(Arrays.equals(file, assemble(m2, s2)) && Arrays.equals(edited, assemble(m2b, s2)) && Arrays.equals(edited, assemble(m1b, s1)), "both files reassemble byte-exact from manifests");
    }
}
