package com.cedarsoftware.util;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import java.nio.charset.StandardCharsets;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.stream.Stream;
import static org.junit.jupiter.params.provider.Arguments.arguments;

@ExtendWith(MockitoExtension.class)
class EncryptionUtilities_decryptBytes_Test {

    private static final String KEY = "testKey123";

    private static final String WRONG_KEY = "wrongKey456";

    private static final byte[] ORIGINAL_BYTES = "Hello World!".getBytes(StandardCharsets.UTF_8);

    // will hold the encrypted representation of ORIGINAL_BYTES
    private static String encryptedHex;

    // Additional data used by the JSON‑driven test cases
    private static final String JSON_KEY = "mySecretKey12345";

    private static final byte[] JSON_PLAINTEXT = "Hello".getBytes(StandardCharsets.UTF_8);

    // encrypted form of "Hello" with JSON_KEY
    private static String jsonEncryptedHex;

    @BeforeAll
    static void setupBeforeAll() {
        // Produce a valid encrypted hex string for the generic tests.
        encryptedHex = EncryptionUtilities.encryptBytes(KEY, ORIGINAL_BYTES);
        assertNotNull(encryptedHex, "Encryption of test data should not return null");
        // Produce the encrypted hex needed for the JSON “Successful decryption” case.
        jsonEncryptedHex = EncryptionUtilities.encryptBytes(JSON_KEY, JSON_PLAINTEXT);
        assertNotNull(jsonEncryptedHex, "Encryption for JSON test case should not return null");
    }

    private static Stream<Arguments> provideSuccessfulDecryption() {
        return Stream.of(arguments(JSON_KEY, jsonEncryptedHex, JSON_PLAINTEXT));
    }

    private static Stream<Arguments> provideNullKey() {
        return Stream.of(arguments(null, "00112233445566778899AABBCCDDEEFF"));
    }

    private static Stream<Arguments> provideNullHex() {
        return Stream.of(arguments(JSON_KEY, null));
    }

    private static Stream<Arguments> provideInvalidHex() {
        return Stream.of(// non‑hex characters
        arguments(JSON_KEY, "GHIJKL"), // odd length
        arguments(JSON_KEY, "ABC"));
    }

    private static Stream<Arguments> provideInvalidKeyLength() {
        return Stream.of(arguments("short", "00112233445566778899AABBCCDDEEFF"));
    }

    private static Stream<Arguments> provideCorruptedCiphertext() {
        // 32 hex chars = 16 bytes, a size that matches a single AES block.
        return Stream.of(arguments(JSON_KEY, "FFFFFFFFFFFFFFFFFFFFFFFFFFFFFFFF"));
    }

    @Test
    @DisplayName("decryptBytes returns original bytes when correct key and valid hex are supplied")
    void testDecryptBytesSuccess() {
        byte[] decrypted = EncryptionUtilities.decryptBytes(KEY, encryptedHex);
        assertArrayEquals(ORIGINAL_BYTES, decrypted, "Decrypted bytes should match the original payload");
    }

    @Test
    @DisplayName("decryptBytes throws IllegalStateException for malformed hex input")
    void testDecryptBytesMalformedHex() {
        String malformedHex = "ZZZ_not_a_hex_string";
        IllegalStateException ex = assertThrows(IllegalStateException.class, () -> EncryptionUtilities.decryptBytes(KEY, malformedHex), "Malformed hex should cause an IllegalStateException");
        assertNotNull(ex.getCause(), "The thrown IllegalStateException should wrap the underlying exception");
    }

    @Test
    @DisplayName("decryptBytes throws IllegalStateException when using a different key")
    void testDecryptBytesWrongKey() {
        IllegalStateException ex = assertThrows(IllegalStateException.class, () -> EncryptionUtilities.decryptBytes(WRONG_KEY, encryptedHex), "Decrypting with a wrong key should result in an IllegalStateException");
        assertNotNull(ex.getCause(), "The thrown IllegalStateException should wrap the underlying exception");
    }

    /**
     * Successful decryption of a known payload.
     */
    @ParameterizedTest(name = "[{index}] Successful decryption with key=''{0}''")
    @MethodSource("provideSuccessfulDecryption")
    void testSuccessfulDecryption(String key, String hex, byte[] expected) {
        byte[] actual = EncryptionUtilities.decryptBytes(key, hex);
        assertArrayEquals(expected, actual, "Decrypted bytes should equal the expected UTF‑8 payload");
    }

    /**
     * Null key handling – should be wrapped in IllegalStateException.
     */
    @ParameterizedTest(name = "[{index}] Null key")
    @MethodSource("provideNullKey")
    void testDecryptBytesNullKey(String key, String hex) {
        IllegalStateException ex = assertThrows(IllegalStateException.class, () -> EncryptionUtilities.decryptBytes(key, hex), "A null key must cause IllegalStateException");
        assertNotNull(ex.getCause(), "The thrown IllegalStateException should wrap the underlying exception");
    }

    /**
     * Null hex string handling – should be wrapped in IllegalStateException.
     */
    @ParameterizedTest(name = "[{index}] Null hex string")
    @MethodSource("provideNullHex")
    void testDecryptBytesNullHex(String key, String hex) {
        IllegalStateException ex = assertThrows(IllegalStateException.class, () -> EncryptionUtilities.decryptBytes(key, hex), "A null hex string must cause IllegalStateException");
        assertNotNull(ex.getCause(), "The thrown IllegalStateException should wrap the underlying exception");
    }

    /**
     * Invalid hex format – non‑hex characters or odd length.
     */
    @ParameterizedTest(name = "[{index}] Invalid hex format: {1}")
    @MethodSource("provideInvalidHex")
    void testDecryptBytesInvalidHex(String key, String hex) {
        IllegalStateException ex = assertThrows(IllegalStateException.class, () -> EncryptionUtilities.decryptBytes(key, hex), "Invalid hex input must cause IllegalStateException");
        assertNotNull(ex.getCause(), "The thrown IllegalStateException should wrap the underlying exception");
    }

    /**
     * Invalid key length – AES expects 16/24/32 bytes.
     */
    @ParameterizedTest(name = "[{index}] Invalid key length")
    @MethodSource("provideInvalidKeyLength")
    void testDecryptBytesInvalidKeyLength(String key, String hex) {
        IllegalStateException ex = assertThrows(IllegalStateException.class, () -> EncryptionUtilities.decryptBytes(key, hex), "Key with invalid length must cause IllegalStateException");
        assertNotNull(ex.getCause(), "The thrown IllegalStateException should wrap the underlying exception");
    }

    /**
     * Corrupted ciphertext – well‑formed hex that does not represent valid encrypted data.
     */
    @ParameterizedTest(name = "[{index}] Corrupted ciphertext")
    @MethodSource("provideCorruptedCiphertext")
    void testDecryptBytesCorruptedCiphertext(String key, String hex) {
        IllegalStateException ex = assertThrows(IllegalStateException.class, () -> EncryptionUtilities.decryptBytes(key, hex), "Corrupted ciphertext must cause IllegalStateException");
        assertNotNull(ex.getCause(), "The thrown IllegalStateException should wrap the underlying exception");
    }
}
