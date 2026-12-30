package mac.crypto.pgp.service;

import mac.crypto.pgp.domain.KeyGenerationRequest;
import mac.crypto.pgp.domain.KeyGenerationResult;
import mac.crypto.pgp.domain.KeyGenerationStep;
import mac.crypto.pgp.domain.PgpKey;
import mac.crypto.pgp.domain.PublicKeyInfo;
import mac.crypto.pgp.utils.Fingerprint;
import mac.crypto.pgp.utils.ModularArithmetic;
import mac.crypto.pgp.utils.PrimeGenerator;
import mac.crypto.pgp.utils.RsaKeyGenerator;
import mac.crypto.pgp.utils.RsaKeyGenerator.RsaNumbers;
import org.springframework.stereotype.Service;

import java.math.BigInteger;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.regex.Pattern;

/**
 * Creates key pairs and keeps them in the key ring. The key ring lives in memory,
 * so it is empty again after a restart.
 */
@Service
public class KeyService {

    public static final List<Integer> KEY_SIZES = List.of(1024, 2048, 3072);

    private static final int MAX_LENGTH = 100;
    /** No angle brackets, control characters or line separators. */
    private static final Pattern NAME = Pattern.compile("[^<>\\p{Cc}\\p{Zl}\\p{Zp}]+");
    /** Something like user@domain.tld, where no part of the domain is empty. */
    private static final Pattern EMAIL = Pattern.compile(
            "[^\\s<>@\\p{Cc}]+@[^\\s<>@.\\p{Cc}]+(\\.[^\\s<>@.\\p{Cc}]+)+", Pattern.UNICODE_CHARACTER_CLASS);

    private final RsaKeyGenerator keyGenerator = new RsaKeyGenerator();
    private final Map<String, PgpKey> keyRing = new ConcurrentHashMap<>();

    /**
     * Generate a key pair and add it to the key ring.
     * @throws IllegalArgumentException if the request is not valid
     */
    public KeyGenerationResult generateKey(KeyGenerationRequest request) {
        String userId = buildUserId(request);
        if (request.keySize() == null || !KEY_SIZES.contains(request.keySize())) {
            throw new IllegalArgumentException("The key size must be 1024, 2048 or 3072 bits");
        }

        RsaNumbers rsa = keyGenerator.generate(request.keySize());
        // OpenPGP keeps the creation time in whole seconds
        Instant createdAt = Instant.now().truncatedTo(ChronoUnit.SECONDS);
        String fingerprint = Fingerprint.of(rsa.n(), rsa.e(), createdAt);

        PgpKey key = new PgpKey(Fingerprint.keyId(fingerprint), fingerprint, userId, request.keySize(), createdAt,
                rsa.n(), rsa.e(), rsa.d());
        keyRing.put(key.keyId(), key);

        return new KeyGenerationResult(PublicKeyInfo.from(key), buildSteps(rsa, fingerprint));
    }

    /** All the keys, the newest first. */
    public List<PgpKey> getKeys() {
        return keyRing.values().stream()
                .sorted(Comparator.comparing(PgpKey::createdAt).reversed().thenComparing(PgpKey::keyId))
                .toList();
    }

    /**
     * Find a key pair, including its private exponent.
     * @throws KeyNotFoundException if the key ring does not contain it
     */
    public PgpKey getKey(String keyId) {
        PgpKey key = keyRing.get(keyId);
        if (key == null) {
            throw new KeyNotFoundException(keyId);
        }
        return key;
    }

    /**
     * Remove a key pair from the key ring.
     * @throws KeyNotFoundException if the key ring does not contain it
     */
    public void deleteKey(String keyId) {
        if (keyRing.remove(keyId) == null) {
            throw new KeyNotFoundException(keyId);
        }
    }

    /** The PGP user ID has the form: Name &lt;email&gt;. */
    private String buildUserId(KeyGenerationRequest request) {
        String name = request.name() == null ? "" : request.name().strip();
        String email = request.email() == null ? "" : request.email().strip();

        if (name.length() > MAX_LENGTH || !NAME.matcher(name).matches()) {
            throw new IllegalArgumentException("The name is required, with at most 100 characters and without < or >");
        }
        if (email.length() > MAX_LENGTH || !EMAIL.matcher(email).matches()) {
            throw new IllegalArgumentException("The email address is not valid");
        }
        return name + " <" + email + ">";
    }

    private List<KeyGenerationStep> buildSteps(RsaNumbers rsa, String fingerprint) {
        BigInteger check = ModularArithmetic.modPow(
                ModularArithmetic.modPow(BigInteger.valueOf(42), rsa.e(), rsa.n()), rsa.d(), rsa.n());

        return List.of(
                new KeyGenerationStep(1, "Prime p", primeExplanation(rsa.candidatesP()), rsa.p().toString(), true),
                new KeyGenerationStep(2, "Prime q", primeExplanation(rsa.candidatesQ()), rsa.q().toString(), true),
                new KeyGenerationStep(3, "Modulus n", "n = p · q", rsa.n().toString(), false),
                new KeyGenerationStep(4, "Euler's function φ(n)", "φ(n) = (p − 1)(q − 1)", rsa.phi().toString(), true),
                new KeyGenerationStep(5, "Public exponent e", "Fixed value 2¹⁶ + 1, with gcd(e, φ(n)) = 1",
                        rsa.e().toString(), false),
                new KeyGenerationStep(6, "Private exponent d",
                        "d = e⁻¹ mod φ(n), from the extended Euclidean algorithm", rsa.d().toString(), true),
                new KeyGenerationStep(7, "Check on m = 42", "(mᵉ)ᵈ mod n must give m back", check.toString(), false),
                new KeyGenerationStep(8, "Fingerprint", "SHA-1 of the public key; its last 16 digits are the key ID",
                        fingerprint, false));
    }

    private String primeExplanation(int candidates) {
        return "Random odd number no. " + candidates + " passed " + PrimeGenerator.MILLER_RABIN_ROUNDS
                + " Miller-Rabin rounds";
    }
}
