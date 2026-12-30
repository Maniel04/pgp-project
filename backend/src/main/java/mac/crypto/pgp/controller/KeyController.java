package mac.crypto.pgp.controller;

import mac.crypto.pgp.domain.KeyGenerationRequest;
import mac.crypto.pgp.domain.KeyGenerationResult;
import mac.crypto.pgp.domain.PublicKeyInfo;
import mac.crypto.pgp.service.KeyService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/keys")
public class KeyController {

    private static final Logger logger = LoggerFactory.getLogger(KeyController.class);

    private final KeyService keyService;

    public KeyController(KeyService keyService) {
        this.keyService = keyService;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public KeyGenerationResult generateKey(@RequestBody KeyGenerationRequest request) {
        KeyGenerationResult result = keyService.generateKey(request);
        logger.info("Generated a {} bit key with ID {}", result.key().keySize(), result.key().keyId());
        return result;
    }

    @GetMapping
    public List<PublicKeyInfo> getKeys() {
        return keyService.getKeys().stream().map(PublicKeyInfo::from).toList();
    }

    @DeleteMapping("/{keyId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteKey(@PathVariable String keyId) {
        keyService.deleteKey(keyId);
        logger.info("Deleted key {}", keyId);
    }
}
