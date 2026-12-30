package mac.crypto.pgp.utils;

import java.math.BigInteger;

/**
 * Generates the RSA numbers of a PGP key pair.
 */
public class RsaKeyGenerator {

    /** The usual public exponent, 2^16 + 1: it is prime and has only two bits set, so it is fast. */
    public static final BigInteger PUBLIC_EXPONENT = BigInteger.valueOf(65537);

    private final PrimeGenerator primeGenerator = new PrimeGenerator();

    /**
     * @param p First prime (secret)
     * @param q Second prime (secret)
     * @param n Modulus p * q (public)
     * @param phi Euler's function of n, (p - 1) * (q - 1) (secret)
     * @param e Public exponent
     * @param d Private exponent, the inverse of e modulo phi (secret)
     * @param candidatesP Numbers tried in the search that found p
     * @param candidatesQ Numbers tried in the search that found q
     */
    public record RsaNumbers(BigInteger p, BigInteger q, BigInteger n, BigInteger phi, BigInteger e, BigInteger d,
                             int candidatesP, int candidatesQ) {
    }

    /**
     * Generate an RSA key pair.
     * @param keySize Size of the modulus n in bits (even)
     */
    public RsaNumbers generate(int keySize) {
        int primeSize = keySize / 2;

        PrimeGenerator.PrimeResult p = generateFactor(primeSize);
        PrimeGenerator.PrimeResult q = generateFactor(primeSize);
        // Primes that are too close would let Fermat's method factor n
        while (areTooClose(p.prime(), q.prime(), primeSize)) {
            q = generateFactor(primeSize);
        }

        BigInteger n = p.prime().multiply(q.prime());
        BigInteger phi = p.prime().subtract(BigInteger.ONE).multiply(q.prime().subtract(BigInteger.ONE));
        BigInteger d = ModularArithmetic.modInverse(PUBLIC_EXPONENT, phi);

        return new RsaNumbers(p.prime(), q.prime(), n, phi, PUBLIC_EXPONENT, d, p.candidates(), q.candidates());
    }

    /** A prime p for which gcd(e, p - 1) = 1, so that e can be inverted modulo phi. */
    private PrimeGenerator.PrimeResult generateFactor(int bits) {
        PrimeGenerator.PrimeResult result;
        do {
            result = primeGenerator.generatePrime(bits);
        } while (result.prime().mod(PUBLIC_EXPONENT).equals(BigInteger.ONE));
        return result;
    }

    /** The rule from FIPS 186: |p - q| must be larger than 2^(primeSize - 100). */
    static boolean areTooClose(BigInteger p, BigInteger q, int primeSize) {
        return p.subtract(q).abs().bitLength() <= primeSize - 100;
    }
}
