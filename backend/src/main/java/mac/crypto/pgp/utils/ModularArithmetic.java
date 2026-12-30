package mac.crypto.pgp.utils;

import java.math.BigInteger;

/**
 * The number theory behind RSA, written out step by step (Lecture 1).
 */
public final class ModularArithmetic {

    private ModularArithmetic() {
    }

    /** Result of the extended Euclidean algorithm: d = gcd(a, b) = a*u + b*v. */
    public record Bezout(BigInteger d, BigInteger u, BigInteger v) {
    }

    /**
     * Extended Euclidean algorithm.
     * @param a First number (a >= 0)
     * @param b Second number (b >= 0)
     * @return d, u and v such that d = gcd(a, b) = a*u + b*v
     */
    public static Bezout extendedEuclid(BigInteger a, BigInteger b) {
        BigInteger u2 = BigInteger.ONE;
        BigInteger u1 = BigInteger.ZERO;
        BigInteger v2 = BigInteger.ZERO;
        BigInteger v1 = BigInteger.ONE;

        while (b.signum() > 0) {
            BigInteger[] division = a.divideAndRemainder(b);
            BigInteger q = division[0];
            BigInteger r = division[1];

            BigInteger u = u2.subtract(q.multiply(u1));
            BigInteger v = v2.subtract(q.multiply(v1));

            a = b;
            b = r;
            u2 = u1;
            u1 = u;
            v2 = v1;
            v1 = v;
        }
        return new Bezout(a, u2, v2);
    }

    /**
     * Inverse of a modulo n.
     * @throws ArithmeticException if gcd(a, n) != 1, because then no inverse exists
     */
    public static BigInteger modInverse(BigInteger a, BigInteger n) {
        Bezout bezout = extendedEuclid(a.mod(n), n);
        if (!bezout.d().equals(BigInteger.ONE)) {
            throw new ArithmeticException("The number is not invertible modulo n");
        }
        return bezout.u().mod(n);
    }

    /**
     * Repeated squaring modular exponentiation.
     * @param base Base b
     * @param exponent Exponent k (k >= 0)
     * @param n Modulus (n > 0)
     * @return b^k mod n
     */
    public static BigInteger modPow(BigInteger base, BigInteger exponent, BigInteger n) {
        if (exponent.signum() < 0) {
            throw new IllegalArgumentException("The exponent must not be negative");
        }
        BigInteger result = BigInteger.ONE.mod(n);
        BigInteger square = base.mod(n);

        for (int i = 0; i < exponent.bitLength(); i++) {
            if (exponent.testBit(i)) {
                result = result.multiply(square).mod(n);
            }
            square = square.multiply(square).mod(n);
        }
        return result;
    }
}
