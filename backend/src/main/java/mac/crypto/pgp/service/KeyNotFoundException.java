package mac.crypto.pgp.service;

public class KeyNotFoundException extends RuntimeException {

    public KeyNotFoundException(String keyId) {
        super("There is no key with ID " + keyId);
    }
}
