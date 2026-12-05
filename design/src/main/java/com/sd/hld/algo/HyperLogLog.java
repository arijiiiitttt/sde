package com.sd.hld.algo;

import com.sd.common.T;
import java.nio.ByteBuffer;
import java.security.MessageDigest;

/** HyperLogLog: count distinct elements with ~1.04/sqrt(m) error using m small registers (Redis PFCOUNT). p=12 => 4096 regs, ~1.6% error, 4KB. */
public class HyperLogLog {
    private final int p, m; private final byte[] reg;
    public HyperLogLog(int p) { this.p = p; m = 1 << p; reg = new byte[m]; }
    static long hash64(String s) { try { return ByteBuffer.wrap(MessageDigest.getInstance("SHA-256").digest(s.getBytes())).getLong(); } catch (Exception e) { throw new RuntimeException(e); } }
    public void add(String s) {
        long h = hash64(s); int idx = (int) (h >>> (64 - p)); long rest = h << p | (1L << (p - 1));            // sentinel bit bounds the run
        byte rank = (byte) (Long.numberOfLeadingZeros(rest) + 1); if (rank > reg[idx]) reg[idx] = rank;
    }
    public long count() {
        double alpha = 0.7213 / (1 + 1.079 / m), sum = 0; int zeros = 0;
        for (byte r : reg) { sum += Math.pow(2, -r); if (r == 0) zeros++; }
        double est = alpha * m * m / sum;
        if (est <= 2.5 * m && zeros > 0) est = m * Math.log((double) m / zeros);                          // small-range correction (linear counting)
        return Math.round(est);
    }
    public void merge(HyperLogLog o) { for (int i = 0; i < m; i++) reg[i] = (byte) Math.max(reg[i], o.reg[i]); }   // union = element-wise max => mergeable across shards
    public static void main(String[] args) {
        HyperLogLog h = new HyperLogLog(12); for (int i = 0; i < 200_000; i++) h.add("user-" + i);
        T.check(Math.abs(h.count() - 200_000) < 200_000 * 0.05, "within 5%: " + h.count());
        HyperLogLog a = new HyperLogLog(12), b = new HyperLogLog(12); for (int i = 0; i < 50_000; i++) { a.add("x" + i); b.add("x" + (i + 25_000)); } a.merge(b);
        T.check(Math.abs(a.count() - 75_000) < 75_000 * 0.05, "merged union ~75k: " + a.count());
    }
}
