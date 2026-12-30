package mac.crypto.pgp.utils;

import mac.crypto.pgp.utils.RsaKeyGenerator.RsaNumbers;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import javax.crypto.Cipher;
import java.math.BigInteger;
import java.nio.charset.StandardCharsets;
import java.security.KeyFactory;
import java.security.PrivateKey;
import java.security.PublicKey;
import java.security.spec.RSAPrivateKeySpec;
import java.security.spec.RSAPublicKeySpec;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class RsaKeyGeneratorTest {

    private final RsaKeyGenerator generator = new RsaKeyGenerator();

    @ParameterizedTest
    @ValueSource(ints = {1024, 2048, 3072})
    void theNumbersFormAValidRsaKey(int keySize) {
        RsaNumbers rsa = generator.generate(keySize);

        assertTrue(rsa.p().isProbablePrime(100));
        assertTrue(rsa.q().isProbablePrime(100));
        assertNotEquals(rsa.p(), rsa.q());
        assertEquals(keySize, rsa.n().bitLength());
        assertEquals(rsa.p().multiply(rsa.q()), rsa.n());
        assertEquals(rsa.n().subtract(rsa.p()).subtract(rsa.q()).add(BigInteger.ONE), rsa.phi());
        assertEquals(BigInteger.valueOf(65537), rsa.e());
        assertEquals(BigInteger.ONE, rsa.e().multiply(rsa.d()).mod(rsa.phi()));
        assertTrue(rsa.d().signum() > 0 && rsa.d().compareTo(rsa.phi()) < 0);
    }

    /** The JDK's own RSA must be able to encrypt and decrypt with the generated numbers. */
    @Test
    void theKeyWorksWithTheJavaImplementationOfRsa() throws Exception {
        RsaNumbers rsa = generator.generate(1024);
        KeyFactory factory = KeyFactory.getInstance("RSA");
        PublicKey publicKey = factory.generatePublic(new RSAPublicKeySpec(rsa.n(), rsa.e()));
        PrivateKey privateKey = factory.generatePrivate(new RSAPrivateKeySpec(rsa.n(), rsa.d()));
        byte[] message = "Bună ziua, PGP!".getBytes(StandardCharsets.UTF_8);

        Cipher cipher = Cipher.getInstance("RSA/ECB/PKCS1Padding");
        cipher.init(Cipher.ENCRYPT_MODE, publicKey);
        byte[] encrypted = cipher.doFinal(message);
        cipher.init(Cipher.DECRYPT_MODE, privateKey);

        assertArrayEquals(message, cipher.doFinal(encrypted));
    }

    @Test
    void refusesPrimesThatAreTooClose() {
        BigInteger p = BigInteger.TWO.pow(511);
        assertTrue(RsaKeyGenerator.areTooClose(p, p, 512));
        assertTrue(RsaKeyGenerator.areTooClose(p, p.add(BigInteger.TWO.pow(400)), 512));
        assertFalse(RsaKeyGenerator.areTooClose(p, p.add(BigInteger.TWO.pow(420)), 512));
    }
}
