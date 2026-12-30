package mac.crypto.pgp.domain;

import java.time.Instant;

/**
 * The public part of a key. The numbers are sent as text, because JavaScript cannot hold them exactly.
 */
public record PublicKeyInfo(String keyId, String fingerprint, String userId, int keySize, Instant createdAt,
                            String n, String e) {

    public static PublicKeyInfo from(PgpKey key) {
        return new PublicKeyInfo(key.keyId(), key.fingerprint(), key.userId(), key.keySize(), key.createdAt(),
                key.n().toString(), key.e().toString());
    }
}
