package mac.crypto.pgp.utils;

import java.io.ByteArrayOutputStream;
import java.math.BigInteger;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.time.Instant;
import java.util.HexFormat;

/**
 * Fingerprint of a public key, computed as in OpenPGP version 4 (RFC 4880, section 12.2).
 */
public final class Fingerprint {

    private static final int VERSION = 4;
    private static final int RSA = 1;

    private Fingerprint() {
    }

    /**
     * SHA-1 over: 0x99, the length of the body (2 bytes), then the body itself, which holds
     * the version, the creation time (4 bytes), the algorithm, n and e.
     * @return 40 hexadecimal digits
     */
    public static String of(BigInteger n, BigInteger e, Instant createdAt) {
        ByteArrayOutputStream body = new ByteArrayOutputStream();
        body.write(VERSION);
        writeNumber(body, createdAt.getEpochSecond(), 4);
        body.write(RSA);
        writeMpi(body, n);
        writeMpi(body, e);

        ByteArrayOutputStream packet = new ByteArrayOutputStream();
        packet.write(0x99);
        writeNumber(packet, body.size(), 2);
        packet.writeBytes(body.toByteArray());

        return HexFormat.of().withUpperCase().formatHex(sha1(packet.toByteArray()));
    }

    /** The key ID is the end of the fingerprint: its last 64 bits (16 hexadecimal digits). */
    public static String keyId(String fingerprint) {
        return fingerprint.substring(fingerprint.length() - 16);
    }

    /** OpenPGP multiprecision integer: the length in bits (2 bytes), then the number itself. */
    private static void writeMpi(ByteArrayOutputStream out, BigInteger number) {
        writeNumber(out, number.bitLength(), 2);
        byte[] bytes = number.toByteArray();
        // toByteArray() may add a leading zero byte for the sign, which is not part of the number
        int start = bytes[0] == 0 ? 1 : 0;
        out.write(bytes, start, bytes.length - start);
    }

    /** Write a number on a fixed count of bytes, the most significant byte first. */
    private static void writeNumber(ByteArrayOutputStream out, long number, int bytes) {
        for (int i = bytes - 1; i >= 0; i--) {
            out.write((int) (number >>> (8 * i)));
        }
    }

    private static byte[] sha1(byte[] data) {
        try {
            return MessageDigest.getInstance("SHA-1").digest(data);
        } catch (NoSuchAlgorithmException ex) {
            throw new IllegalStateException("SHA-1 is not available", ex);
        }
    }
}
