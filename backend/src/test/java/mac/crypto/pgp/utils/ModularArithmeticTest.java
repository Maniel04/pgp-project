package mac.crypto.pgp.utils;

import mac.crypto.pgp.utils.ModularArithmetic.Bezout;
import org.junit.jupiter.api.Test;

import java.math.BigInteger;
import java.util.Random;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class ModularArithmeticTest {

    private static BigInteger big(long value) {
        return BigInteger.valueOf(value);
    }

    @Test
    void extendedEuclidGivesTheExampleFromTheLecture() {
        // 7 = 21 * 1547 - 58 * 560
        assertEquals(new Bezout(big(7), big(21), big(-58)), ModularArithmetic.extendedEuclid(big(1547), big(560)));
    }

    @Test
    void modInverseGivesTheExamplesFromTheLecture() {
        assertEquals(big(3), ModularArithmetic.modInverse(big(77), big(5)));
        assertEquals(big(6), ModularArithmetic.modInverse(big(55), big(7)));
        assertEquals(big(7), ModularArithmetic.modInverse(big(4), big(9)));
    }

    @Test
    void modInverseFailsWhenThereIsNoInverse() {
        assertThrows(ArithmeticException.class, () -> ModularArithmetic.modInverse(big(8), big(18)));
        assertThrows(ArithmeticException.class, () -> ModularArithmetic.modInverse(big(0), big(7)));
    }

    @Test
    void modPowGivesTheExampleFromTheLecture() {
        assertEquals(big(17), ModularArithmetic.modPow(big(42), big(51), big(73)));
    }

    @Test
    void modPowHandlesTheEdgeCases() {
        assertEquals(big(1), ModularArithmetic.modPow(big(5), big(0), big(7)));
        assertEquals(big(0), ModularArithmetic.modPow(big(5), big(0), big(1)));
        assertEquals(big(0), ModularArithmetic.modPow(big(0), big(5), big(7)));
        assertThrows(IllegalArgumentException.class, () -> ModularArithmetic.modPow(big(2), big(-1), big(7)));
    }

    @Test
    void agreesWithTheJavaLibraryOnLargeNumbers() {
        Random random = new Random(2026);
        for (int i = 0; i < 200; i++) {
            BigInteger n = new BigInteger(512, random).setBit(511).setBit(0);
            BigInteger a = new BigInteger(600, random);
            BigInteger k = new BigInteger(512, random);

            assertEquals(a.modPow(k, n), ModularArithmetic.modPow(a, k, n));

            Bezout bezout = ModularArithmetic.extendedEuclid(a, n);
            assertEquals(a.gcd(n), bezout.d());
            assertEquals(bezout.d(), a.multiply(bezout.u()).add(n.multiply(bezout.v())));
            if (bezout.d().equals(BigInteger.ONE)) {
                assertEquals(a.modInverse(n), ModularArithmetic.modInverse(a, n));
            }
        }
    }
}
