package mac.crypto.pgp.domain;

/**
 * Data sent by the user to create a key pair.
 */
public record KeyGenerationRequest(String name, String email, Integer keySize) {
}
