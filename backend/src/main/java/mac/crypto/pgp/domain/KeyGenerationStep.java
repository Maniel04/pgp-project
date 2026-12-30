package mac.crypto.pgp.domain;

/**
 * One step of the key generation, shown to the user.
 * @param n Step number
 * @param title What is computed
 * @param explanation How it is computed
 * @param value The result
 * @param secret True if a real program would never show the value
 */
public record KeyGenerationStep(int n, String title, String explanation, String value, boolean secret) {
}
