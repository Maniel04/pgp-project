package mac.crypto.pgp.service;

import mac.crypto.pgp.domain.KeyGenerationRequest;
import mac.crypto.pgp.domain.KeyGenerationResult;
import mac.crypto.pgp.domain.KeyGenerationStep;
import mac.crypto.pgp.domain.PgpKey;
import mac.crypto.pgp.utils.Fingerprint;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.NullSource;
import org.junit.jupiter.params.provider.ValueSource;

import java.math.BigInteger;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class KeyServiceTest {

    private final KeyService service = new KeyService();

    @Test
    void generatesAKeyAndAddsItToTheKeyRing() {
        KeyGenerationResult result = service.generateKey(new KeyGenerationRequest(" Ana Pop ", " ana@example.org ", 1024));

        PgpKey key = service.getKey(result.key().keyId());
        assertEquals("Ana Pop <ana@example.org>", key.userId());
        assertEquals(1024, key.keySize());
        assertEquals(1024, key.n().bitLength());
        assertEquals(Fingerprint.of(key.n(), key.e(), key.createdAt()), key.fingerprint());
        assertTrue(key.fingerprint().endsWith(key.keyId()));
        assertEquals(List.of(key), service.getKeys());
    }

    @Test
    void theStepsShowTheNumbersOfTheKey() {
        KeyGenerationResult result = service.generateKey(new KeyGenerationRequest("Ana", "ana@example.org", 1024));
        PgpKey key = service.getKey(result.key().keyId());
        List<KeyGenerationStep> steps = result.steps();

        assertEquals(List.of(1, 2, 3, 4, 5, 6, 7, 8), steps.stream().map(KeyGenerationStep::n).toList());
        BigInteger p = new BigInteger(steps.get(0).value());
        BigInteger q = new BigInteger(steps.get(1).value());
        assertEquals(key.n(), p.multiply(q));
        assertEquals(key.n().toString(), steps.get(2).value());
        assertEquals(p.subtract(BigInteger.ONE).multiply(q.subtract(BigInteger.ONE)).toString(), steps.get(3).value());
        assertEquals("65537", steps.get(4).value());
        assertEquals(key.d().toString(), steps.get(5).value());
        assertEquals("42", steps.get(6).value());
        assertEquals(key.fingerprint(), steps.get(7).value());
        assertEquals(List.of(1, 2, 4, 6),
                steps.stream().filter(KeyGenerationStep::secret).map(KeyGenerationStep::n).toList());
    }

    @ParameterizedTest
    @NullSource
    @ValueSource(ints = {0, -2048, 512, 2047, 4096})
    void refusesOtherKeySizes(Integer keySize) {
        KeyGenerationRequest request = new KeyGenerationRequest("Ana", "ana@example.org", keySize);
        assertThrows(IllegalArgumentException.class, () -> service.generateKey(request));
        assertTrue(service.getKeys().isEmpty());
    }

    @ParameterizedTest
    @CsvSource({
            ", ana@example.org",
            "'   ', ana@example.org",
            "Ana <x>, ana@example.org",
            "Ana,",
            "Ana, ''",
            "Ana, ana",
            "Ana, ana@example",
            "Ana, a na@example.org",
            "Ana, ana@@example.org",
            "Ana, ana@example.org.",
            "Ana, ana@example..org",
            "Ana, ana@.org",
            "'A\nna', ana@example.org",
            "'A\u2028na', ana@example.org",
            "Ana, 'a\u0001na@example.org'"
    })
    void refusesInvalidUserIds(String name, String email) {
        KeyGenerationRequest request = new KeyGenerationRequest(name, email, 1024);
        assertThrows(IllegalArgumentException.class, () -> service.generateKey(request));
    }

    @Test
    void acceptsNamesWithDiacritics() {
        KeyGenerationResult result = service.generateKey(new KeyGenerationRequest("Ștefăniță Țîru", "s@example.org", 1024));
        assertEquals("Ștefăniță Țîru <s@example.org>", result.key().userId());
    }

    @Test
    void deletesAKey() {
        String keyId = service.generateKey(new KeyGenerationRequest("Ana", "ana@example.org", 1024)).key().keyId();
        service.deleteKey(keyId);

        assertTrue(service.getKeys().isEmpty());
        assertThrows(KeyNotFoundException.class, () -> service.getKey(keyId));
        assertThrows(KeyNotFoundException.class, () -> service.deleteKey(keyId));
    }

    @Test
    void theTextOfAKeyDoesNotContainThePrivateExponent() {
        String keyId = service.generateKey(new KeyGenerationRequest("Ana", "ana@example.org", 1024)).key().keyId();
        PgpKey key = service.getKey(keyId);
        assertFalse(key.toString().contains(key.d().toString()));
    }
}
