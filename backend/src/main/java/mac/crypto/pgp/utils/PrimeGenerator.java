package mac.crypto.pgp.utils;

import java.math.BigInteger;
import java.security.SecureRandom;
import java.util.stream.IntStream;

/**
 * Finds large random primes: random odd candidates, checked with the Miller-Rabin test.
 */
public class PrimeGenerator {

    /** A composite number passes all the rounds with probability at most 4^-40. */
    public static final int MILLER_RABIN_ROUNDS = 40;

    private static final int[] SMALL_PRIMES = smallPrimes(2000);

    private final SecureRandom random = new SecureRandom();

    /** A prime together with the number of candidates tried until it was found. */
    public record PrimeResult(BigInteger prime, int candidates) {
    }

    /**
     * Generate a random prime with exactly the given number of bits.
     * The two highest bits are set, so the product of two such primes has exactly 2 * bits bits.
     * @param bits Size of the prime (at least 16)
     */
    public PrimeResult generatePrime(int bits) {
        if (bits < 16) {
            throw new IllegalArgumentException("A prime must have at least 16 bits");
        }
        int candidates = 0;
        while (true) {
            BigInteger candidate = new BigInteger(bits, random)
                    .setBit(bits - 1)
                    .setBit(bits - 2)
                    .setBit(0);
            candidates++;
            if (isProbablePrime(candidate)) {
                return new PrimeResult(candidate, candidates);
            }
        }
    }

    /**
     * Check if n is prime: trial division by small primes first (fast), then Miller-Rabin.
     */
    public boolean isProbablePrime(BigInteger n) {
        if (n.compareTo(BigInteger.TWO) < 0) {
            return false;
        }
        for (int prime : SMALL_PRIMES) {
            BigInteger p = BigInteger.valueOf(prime);
            if (n.equals(p)) {
                return true;
            }
            if (n.mod(p).signum() == 0) {
                return false;
            }
        }
        return passesMillerRabin(n);
    }

    /**
     * Miller-Rabin test for an odd number n > 3.
     */
    boolean passesMillerRabin(BigInteger n) {
        BigInteger nMinusOne = n.subtract(BigInteger.ONE);

        // Write n - 1 = 2^s * t, with t odd
        int s = nMinusOne.getLowestSetBit();
        BigInteger t = nMinusOne.shiftRight(s);

        for (int round = 0; round < MILLER_RABIN_ROUNDS; round++) {
            BigInteger a = randomBase(n);
            if (isWitness(a, n, nMinusOne, s, t)) {
                return false;
            }
        }
        return true;
    }

    /** A witness a proves that n is composite. */
    private boolean isWitness(BigInteger a, BigInteger n, BigInteger nMinusOne, int s, BigInteger t) {
        // Java's modPow gives the same result as ModularArithmetic.modPow, but it is much faster,
        // and the search needs hundreds of exponentiations
        BigInteger x = a.modPow(t, n);
        if (x.equals(BigInteger.ONE) || x.equals(nMinusOne)) {
            return false;
        }
        for (int i = 1; i < s; i++) {
            x = x.multiply(x).mod(n);
            if (x.equals(nMinusOne)) {
                return false;
            }
        }
        return true;
    }

    /** Random base a with 2 <= a <= n - 2. */
    private BigInteger randomBase(BigInteger n) {
        BigInteger max = n.subtract(BigInteger.TWO);
        BigInteger a;
        do {
            a = new BigInteger(n.bitLength(), random);
        } while (a.compareTo(BigInteger.TWO) < 0 || a.compareTo(max) > 0);
        return a;
    }

    /** Sieve of Eratosthenes. */
    private static int[] smallPrimes(int limit) {
        boolean[] composite = new boolean[limit + 1];
        for (int i = 2; i * i <= limit; i++) {
            if (!composite[i]) {
                for (int j = i * i; j <= limit; j += i) {
                    composite[j] = true;
                }
            }
        }
        return IntStream.rangeClosed(2, limit).filter(i -> !composite[i]).toArray();
    }
}
