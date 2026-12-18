package de.ityreh.vilicus.identity.internal.support;

import org.junit.jupiter.api.Test;

import java.util.Base64;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class TokenHasherTest {

    @Test
    void tokensAreUrlSafeAndUnique() {
        String first = TokenHasher.newToken();
        String second = TokenHasher.newToken();

        assertNotEquals(first, second);
        assertTrue(first.matches("[A-Za-z0-9_-]+"), first);
        assertEquals(43, first.length()); // 256 bits, base64url without padding
        assertEquals(32, Base64.getUrlDecoder().decode(first).length);
    }

    @Test
    void hashesAreDeterministicSha256Hex() {
        String token = "some-token";

        assertEquals(TokenHasher.hash(token), TokenHasher.hash(token));
        assertNotEquals(TokenHasher.hash(token), TokenHasher.hash("other-token"));
        assertTrue(TokenHasher.hash(token).matches("[0-9a-f]{64}"));
    }
}
