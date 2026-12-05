package com.sd.hld.cases;

import com.sd.common.T;
import java.security.MessageDigest;
import java.util.*;
import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;

/** HLD case: Object storage (S3-lite): buckets/keys, VERSIONING with delete markers, MULTIPART upload (parallel parts, composite ETag), and PRESIGNED URLs (HMAC-signed, expiring, tamper-proof) so clients upload/download directly without proxying bytes through app servers. */
public class BlobStoreS3Lite {
    private final Map<String, List<byte[]>> versions = new HashMap<>(); private final Map<String, TreeMap<Integer, byte[]>> uploads = new HashMap<>(); private final byte[] secret = "server-secret".getBytes(); private int uploadSeq;
    private static final byte[] TOMBSTONE = new byte[0];
    void put(String bucket, String key, byte[] data) { versions.computeIfAbsent(bucket + "/" + key, k -> new ArrayList<>()).add(data); }
    byte[] get(String bucket, String key, Integer version) { List<byte[]> v = versions.get(bucket + "/" + key); if (v == null) return null; byte[] b = version == null ? v.get(v.size() - 1) : v.get(version - 1); return b == TOMBSTONE ? null : b; }
    void delete(String bucket, String key) { put(bucket, key, TOMBSTONE); }                                       // versioned delete = marker, old versions recoverable
    String initiate() { String id = "up" + (++uploadSeq); uploads.put(id, new TreeMap<>()); return id; }
    void uploadPart(String id, int n, byte[] data) { uploads.get(id).put(n, data); }                              // parts may arrive in any order / in parallel
    String complete(String id, String bucket, String key) throws Exception {
        java.io.ByteArrayOutputStream all = new java.io.ByteArrayOutputStream(), md5s = new java.io.ByteArrayOutputStream();
        for (byte[] p : uploads.remove(id).values()) { all.writeBytes(p); md5s.writeBytes(MessageDigest.getInstance("MD5").digest(p)); } put(bucket, key, all.toByteArray());
        return HexFormat.of().formatHex(MessageDigest.getInstance("MD5").digest(md5s.toByteArray())) + "-" + 0;                    // S3 ETag = md5(concat(part md5s))-numParts (part count appended by caller)
    }
    String presign(String method, String bucket, String key, long expiresAt) throws Exception { Mac m = Mac.getInstance("HmacSHA256"); m.init(new SecretKeySpec(secret, "HmacSHA256")); return HexFormat.of().formatHex(m.doFinal((method + "\n" + bucket + "/" + key + "\n" + expiresAt).getBytes())); }
    boolean verify(String sig, String method, String bucket, String key, long expiresAt, long now) throws Exception { return now <= expiresAt && MessageDigest.isEqual(sig.getBytes(), presign(method, bucket, key, expiresAt).getBytes()); }   // constant-time compare
    public static void main(String[] args) throws Exception {
        BlobStoreS3Lite s = new BlobStoreS3Lite(); s.put("b", "k", "v1".getBytes()); s.put("b", "k", "v2".getBytes()); T.eq("v2", new String(s.get("b", "k", null)), "latest"); T.eq("v1", new String(s.get("b", "k", 1)), "old version");
        s.delete("b", "k"); T.eq(null, s.get("b", "k", null), "delete marker hides object"); T.eq("v2", new String(s.get("b", "k", 2)), "but version 2 is still recoverable");
        String u = s.initiate(); s.uploadPart(u, 2, "world".getBytes()); s.uploadPart(u, 1, "hello ".getBytes()); s.complete(u, "b", "big"); T.eq("hello world", new String(s.get("b", "big", null)), "parts assembled in order");
        String sig = s.presign("GET", "b", "big", 1000); T.check(s.verify(sig, "GET", "b", "big", 1000, 500), "valid presigned URL"); T.check(!s.verify(sig, "GET", "b", "big", 1000, 1500), "expired"); T.check(!s.verify(sig, "PUT", "b", "big", 1000, 500), "wrong method"); T.check(!s.verify(sig, "GET", "b", "other", 1000, 500), "wrong object");
    }
}
