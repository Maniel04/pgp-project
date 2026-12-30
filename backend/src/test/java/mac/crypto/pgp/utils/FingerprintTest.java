package mac.crypto.pgp.utils;

import org.junit.jupiter.api.Test;

import java.math.BigInteger;
import java.time.Instant;

import static org.junit.jupiter.api.Assertions.assertEquals;

class FingerprintTest {

    /** The numbers and the fingerprint of a test key made with GnuPG 2.2. */
    @Test
    void matchesTheFingerprintComputedByGnuPg() {
        BigInteger n = new BigInteger(
                "C89B663AB854A78810690B4B86D0A1DB3A078BB400B64DA25D8AA7BD760D284A"
                        + "5F07691074717226DEAF5FEB8733F018AD2F12BDF22F36B14AFCA4F93FCD18DB"
                        + "7FF95E24752D123794B3E821DB17965AED00E6C4B43B3B8FE180AA043A5EF053"
                        + "CC2F19AEAD4AC884C09986DEDD421A2005237096813A9DFDDDAE8CD91E35B8B1", 16);
        BigInteger e = BigInteger.valueOf(65537);
        Instant createdAt = Instant.ofEpochSecond(1798655013L);

        String fingerprint = Fingerprint.of(n, e, createdAt);

        assertEquals("12B6B2EFD1D0B72EF5E1D4B09208916E86A49A51", fingerprint);
        assertEquals("9208916E86A49A51", Fingerprint.keyId(fingerprint));
    }
}
