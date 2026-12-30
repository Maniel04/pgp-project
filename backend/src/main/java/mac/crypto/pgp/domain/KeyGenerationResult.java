package mac.crypto.pgp.domain;

import java.util.List;

/**
 * The new public key and the steps that produced it. For teaching purposes the steps also contain
 * the secret numbers: this is the only answer of the server that does.
 */
public record KeyGenerationResult(PublicKeyInfo key, List<KeyGenerationStep> steps) {
}
