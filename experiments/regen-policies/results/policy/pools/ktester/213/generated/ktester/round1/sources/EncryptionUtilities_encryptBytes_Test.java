package com.cedarsoftware.util;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import static org.junit.jupiter.api.Assertions.*;
import java.nio.charset.StandardCharsets;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class EncryptionUtilities_encryptBytes_Test {

    /**
     * Supplies keys that are either too short, empty, or contain non‑hex characters.
     */
    private static Stream<Arguments> invalidKeyProvider() {
        return Stream.of(Arguments.of("00112233", "Invalid length (8 hex chars → 4 bytes)"), Arguments.of("", "Empty key string"), Arguments.of("ZZZZZZZZZZZZZZZZZZZZZZZZZZZZZZZZ", "Non‑hex characters in key"));
    }

    @Test
    void encryptBytes_thenDecryptBytes_roundTrip() {
        // GIVEN
        String key = "mySecretPassword";
        byte[] original = "The quick brown fox jumps over the lazy dog".getBytes(StandardCharsets.UTF_8);
        // WHEN
        String encryptedHex = EncryptionUtilities.encryptBytes(key, original);
        // THEN
        assertNotNull(encryptedHex, "Encrypted string must not be null");
        assertFalse(encryptedHex.isEmpty(), "Encrypted string must not be empty");
        // Decrypt and verify round‑trip
        byte[] decrypted = EncryptionUtilities.decryptBytes(key, encryptedHex);
        assertArrayEquals(original, decrypted, "Decrypted bytes must match the original input");
    }

    @Test
    void encryptBytes_withEmptyContent_returnsValidHex() {
        // GIVEN
        String key = "anotherKey";
        byte[] emptyContent = new byte[0];
        // WHEN
        String encryptedHex = EncryptionUtilities.encryptBytes(key, emptyContent);
        // THEN
        assertNotNull(encryptedHex);
        assertFalse(encryptedHex.isEmpty());
        // Decrypt and verify empty array
        byte[] decrypted = EncryptionUtilities.decryptBytes(key, encryptedHex);
        assertArrayEquals(emptyContent, decrypted);
    }

    @Test
    void encryptBytes_nullKey_throwsIllegalStateException() {
        // GIVEN
        String nullKey = null;
        byte[] content = "sample".getBytes(StandardCharsets.UTF_8);
        // WHEN / THEN
        IllegalStateException ex = assertThrows(IllegalStateException.class, () -> EncryptionUtilities.encryptBytes(nullKey, content));
        assertNotNull(ex.getCause(), "The wrapped cause should not be null");
    }

    @Test
    void encryptBytes_nullContent_throwsIllegalStateException() {
        // GIVEN
        String key = "key";
        byte[] nullContent = null;
        // WHEN / THEN
        IllegalStateException ex = assertThrows(IllegalStateException.class, () -> EncryptionUtilities.encryptBytes(key, nullContent));
        assertNotNull(ex.getCause(), "The wrapped cause should not be null");
    }

    /**
     * Demonstrates that a 256‑bit (32‑character hexadecimal) key works.
     * The actual encrypted value is not asserted because it is nondeterministic
     * (it contains an IV derived from the key). The test only checks that the
     * method completes without throwing and that decryption restores the original bytes.
     */
    @Test
    void encryptBytes_256BitHexKey_roundTrip() {
        // GIVEN
        // 32 hex chars → 128‑bit key after internal processing
        String hexKey = "0123456789abcdef0123456789abcdef";
        byte[] content = "Hello, world!".getBytes(StandardCharsets.UTF_8);
        // WHEN
        String encryptedHex = EncryptionUtilities.encryptBytes(hexKey, content);
        // THEN
        assertNotNull(encryptedHex);
        assertFalse(encryptedHex.isEmpty());
        // Verify that decryption restores the original bytes
        byte[] decrypted = EncryptionUtilities.decryptBytes(hexKey, encryptedHex);
        assertArrayEquals(content, decrypted);
    }

    /**
     * Parameterised test that supplies a variety of invalid keys.
     * Each case should result in an {@link IllegalStateException}
     * because the underlying cipher creation fails.
     */
    @ParameterizedTest(name = "{index} => key=''{0}'' ({1})")
    @MethodSource("invalidKeyProvider")
    void encryptBytes_invalidKeys_throwsIllegalStateException(String key, String description) {
        // GIVEN
        byte[] content = "test".getBytes(StandardCharsets.UTF_8);
        // WHEN / THEN
        IllegalStateException ex = assertThrows(IllegalStateException.class, () -> EncryptionUtilities.encryptBytes(key, content), "Expected IllegalStateException for key: " + description);
        assertNotNull(ex.getCause(), "Wrapped cause should not be null for key: " + description);
    }
}
