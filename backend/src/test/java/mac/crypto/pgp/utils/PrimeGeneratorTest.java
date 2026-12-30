package mac.crypto.pgp.utils;

import mac.crypto.pgp.utils.PrimeGenerator.PrimeResult;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import java.math.BigInteger;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class PrimeGeneratorTest {

    private final PrimeGenerator generator = new PrimeGenerator();

    @Test
    void recognisesEveryPrimeBelow20000() {
        for (int n = -5; n < 20_000; n++) {
            assertEquals(isPrimeByDivision(n), generator.isProbablePrime(BigInteger.valueOf(n)), "n = " + n);
        }
    }

    @Test
    void millerRabinAloneRecognisesEveryOddPrimeBelow5000() {
        for (int n = 5; n < 5_000; n += 2) {
            assertEquals(isPrimeByDivision(n), generator.passesMillerRabin(BigInteger.valueOf(n)), "n = " + n);
        }
    }

    /** Carmichael numbers fool the Fermat test, but not Miller-Rabin. */
    @ParameterizedTest
    @ValueSource(longs = {561, 1105, 1729, 2465, 41041, 825265, 321197185})
    void millerRabinRejectsCarmichaelNumbers(long n) {
        assertFalse(generator.passesMillerRabin(BigInteger.valueOf(n)));
    }

    @Test
    void acceptsAMersennePrimeAndRejectsAMersenneComposite() {
        assertTrue(generator.isProbablePrime(BigInteger.TWO.pow(521).subtract(BigInteger.ONE)));
        assertFalse(generator.isProbablePrime(BigInteger.TWO.pow(523).subtract(BigInteger.ONE)));
    }

    @ParameterizedTest
    @ValueSource(ints = {16, 64, 512})
    void generatesPrimesOfTheRequestedSize(int bits) {
        for (int i = 0; i < 5; i++) {
            PrimeResult result = generator.generatePrime(bits);
            assertEquals(bits, result.prime().bitLength());
            assertTrue(result.prime().testBit(bits - 2), "the second highest bit must be set");
            assertTrue(result.prime().isProbablePrime(100), "Java's own test must agree");
            assertTrue(result.candidates() >= 1);
        }
    }

    @Test
    void refusesVerySmallSizes() {
        assertThrows(IllegalArgumentException.class, () -> generator.generatePrime(8));
    }

    private static boolean isPrimeByDivision(int n) {
        if (n < 2) {
            return false;
        }
        for (int i = 2; i * i <= n; i++) {
            if (n % i == 0) {
                return false;
            }
        }
        return true;
    }
}
