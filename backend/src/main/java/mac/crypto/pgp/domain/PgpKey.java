package mac.crypto.pgp.domain;

import java.math.BigInteger;
import java.time.Instant;

/**
 * A full key pair, as kept in the key ring. It contains the private exponent d,
 * so controllers must return {@link PublicKeyInfo} instead.
 */
public record PgpKey(String keyId, String fingerprint, String userId, int keySize, Instant createdAt,
                     BigInteger n, BigInteger e, BigInteger d) {

    /** Hides the private exponent from logs. */
    @Override
    public String toString() {
        return "PgpKey[" + keyId + ", " + userId + "]";
    }
}
