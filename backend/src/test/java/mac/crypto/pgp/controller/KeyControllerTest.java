package mac.crypto.pgp.controller;

import mac.crypto.pgp.service.KeyService;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;

import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.hasSize;
import static org.hamcrest.Matchers.not;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
class KeyControllerTest {

    private static final String VALID = """
            {"name": "Ana Pop", "email": "ana@example.org", "keySize": 1024}""";

    @Autowired
    private MockMvc mvc;

    @Autowired
    private KeyService keyService;

    @AfterEach
    void emptyTheKeyRing() {
        keyService.getKeys().forEach(key -> keyService.deleteKey(key.keyId()));
    }

    private ResultActions generate(String body) throws Exception {
        return mvc.perform(post("/api/keys").contentType(MediaType.APPLICATION_JSON).content(body));
    }

    @Test
    void generatesListsAndDeletesAKey() throws Exception {
        generate(VALID)
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.key.userId").value("Ana Pop <ana@example.org>"))
                .andExpect(jsonPath("$.key.e").value("65537"))
                .andExpect(jsonPath("$.steps", hasSize(8)));
        String keyId = keyService.getKeys().get(0).keyId();

        mvc.perform(get("/api/keys"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(1)))
                .andExpect(jsonPath("$[0].keyId").value(keyId));

        mvc.perform(delete("/api/keys/" + keyId)).andExpect(status().isNoContent());
        mvc.perform(get("/api/keys")).andExpect(jsonPath("$", hasSize(0)));
    }

    @Test
    void theListNeverContainsThePrivateExponent() throws Exception {
        generate(VALID);
        String d = keyService.getKeys().get(0).d().toString();

        mvc.perform(get("/api/keys"))
                .andExpect(jsonPath("$[0].d").doesNotExist())
                .andExpect(content().string(not(containsString(d))));
    }

    @Test
    void explainsWhatIsWrongWithTheRequest() throws Exception {
        generate("""
                {"name": "Ana", "email": "ana", "keySize": 1024}""")
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("The email address is not valid"));
        generate("""
                {"name": "Ana", "email": "ana@example.org", "keySize": 100}""")
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message", containsString("key size")));
        generate("not json")
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("The request body is not valid"));
    }

    @Test
    void answersNotFoundForAnUnknownKey() throws Exception {
        mvc.perform(delete("/api/keys/0000000000000000"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.message", containsString("0000000000000000")));
    }
}
