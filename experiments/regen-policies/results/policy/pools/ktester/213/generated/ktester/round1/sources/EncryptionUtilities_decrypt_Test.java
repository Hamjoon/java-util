package com.cedarsoftware.util;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.*;
import java.nio.charset.StandardCharsets;
import java.util.stream.Stream;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.api.extension.ExtendWith;

@ExtendWith(MockitoExtension.class)
class EncryptionUtilities_decrypt_Test {

    /**
     * Sample key and plaintext used by several tests.
     */
    private static final String SAMPLE_KEY = "testPassword123";

    private static final String SAMPLE_PLAINTEXT = "The quick brown fox jumps over the lazy dog";

    /**
     * Encrypted representation of {@link #SAMPLE_PLAINTEXT} using {@link #SAMPLE_KEY}.
     */
    private static String encryptedHex;

    @BeforeAll
    static void setupBeforeAll() {
        // Produce a valid encrypted value once for all tests.
        // Using the public encrypt method guarantees that the encryption algorithm
        // matches the one used by decrypt.
        encryptedHex = EncryptionUtilities.encrypt(SAMPLE_KEY, SAMPLE_PLAINTEXT);
        assertNotNull(encryptedHex, "Encryption should produce a non‑null hex string");
    }

    private static Stream<Arguments> provideSuccessfulDecryption() {
        return Stream.of(// Simple ASCII
        Arguments.of("mySecretKey123", "Hello World!"), // Empty string (hexStr will be empty after encrypting empty string)
        Arguments.of("anotherKey!@#", ""), // Unicode text
        Arguments.of("UnicodeKey123456", "Привет мир"), // Short key (the utility hashes/pads the key internally)
        Arguments.of("short", "ShortKeyTest"), // Long key (truncated or hashed internally)
        Arguments.of("thisKeyIsWayTooLongAndWillBeTruncatedToFitAESRequirements", "LongKeyTest"));
    }

    @Test
    @DisplayName("decrypt() returns original plaintext for a valid key/hex pair")
    void testDecryptValidInput() {
        // GIVEN – a valid key and a previously generated encrypted hex string
        // (prepared in @BeforeAll)
        // WHEN
        String result = EncryptionUtilities.decrypt(SAMPLE_KEY, encryptedHex);
        // THEN
        assertEquals(SAMPLE_PLAINTEXT, result, "Decrypted text should match the original plaintext");
    }

    @Test
    @DisplayName("decrypt() throws IllegalStateException when hex string is malformed")
    void testDecryptInvalidHex() {
        // GIVEN – a malformed hex string (non‑hex characters)
        String malformedHex = "ZZZ_not_a_hex_string";
        // WHEN / THEN
        IllegalStateException ex = assertThrows(IllegalStateException.class, () -> EncryptionUtilities.decrypt(SAMPLE_KEY, malformedHex), "Decrypting malformed hex should result in IllegalStateException");
        // Optional: verify that the cause is a decoding exception
        assertNotNull(ex.getCause(), "Exception should have a cause");
    }

    @Test
    @DisplayName("decrypt() throws IllegalStateException when key is incorrect")
    void testDecryptWrongKey() {
        // GIVEN – a correct encrypted payload but an incorrect decryption key
        String wrongKey = "differentPassword";
        // WHEN / THEN
        IllegalStateException ex = assertThrows(IllegalStateException.class, () -> EncryptionUtilities.decrypt(wrongKey, encryptedHex), "Decrypting with the wrong key should result in IllegalStateException");
        // The underlying cause is typically a BadPaddingException or similar.
        assertNotNull(ex.getCause(), "Exception should have a cause");
    }

    @ParameterizedTest(name = "[{index}] key=''{0}'', plaintext=''{1}''")
    @MethodSource("provideSuccessfulDecryption")
    @DisplayName("decrypt() returns original plaintext for various valid inputs")
    void testDecryptSuccessful(String key, String plaintext) {
        // GIVEN a ciphertext generated with the same key
        String cipherHex = EncryptionUtilities.encrypt(key, plaintext);
        // WHEN
        String result = EncryptionUtilities.decrypt(key, cipherHex);
        // THEN
        assertEquals(plaintext, result, () -> "Decrypted text should match original plaintext for key='" + key + "'");
    }

    @Test
    @DisplayName("decrypt() returns empty string when encrypted hex is empty")
    void testDecryptEmptyHexString() {
        // Encrypt an empty string – the resulting hex should be empty (or very short but still decryptable)
        String emptyHex = EncryptionUtilities.encrypt("anyKey", "");
        assertNotNull(emptyHex);
        String result = EncryptionUtilities.decrypt("anyKey", emptyHex);
        assertEquals("", result, "Decrypting an empty ciphertext should yield an empty string");
    }

    @Test
    @DisplayName("decrypt() correctly handles non‑UTF8 decrypted bytes")
    void testDecryptNonUtf8Bytes() {
        // Prepare a byte array that is not valid UTF‑8 (contains 0xFF, 0xFE etc.)
        byte[] raw = new byte[] { (byte) 0xFF, (byte) 0xFE, 0x01, 0x02, 0x03, 0x04, 0x05, 0x06, 0x07, 0x08, 0x09, 0x0A, 0x0B, 0x0C, 0x0D, 0x0E };
        // Encrypt the raw bytes
        String cipherHex = EncryptionUtilities.encryptBytes("binaryKey1234567", raw);
        // Decrypt using the String‑based API
        String decrypted = EncryptionUtilities.decrypt("binaryKey1234567", cipherHex);
        // The method builds a String from the raw bytes using the platform default charset.
        // To obtain the expected value we construct a String in the same way.
        String expected = new String(raw);
        assertEquals(expected, decrypted, "Decrypted string should match the raw bytes interpreted with the default charset");
    }

    @ParameterizedTest(name = "[{index}] malformed hex=''{0}''")
    @ValueSource(strings = { "ZZZ_not_a_hex_string", "ZZZZ_NOT_HEX", // odd length
    "ABC", // whitespace
    "  00 11 22 33 44 55 66 77 88 99 AA BB CC DD EE FF  " })
    @DisplayName("decrypt() throws IllegalStateException for malformed hex strings")
    void testDecryptMalformedHex(String malformedHex) {
        IllegalStateException ex = assertThrows(IllegalStateException.class, () -> EncryptionUtilities.decrypt(SAMPLE_KEY, malformedHex), "Malformed hex should result in IllegalStateException");
        assertNotNull(ex.getCause(), "Exception should have a cause");
    }

    @Test
    @DisplayName("decrypt() throws IllegalStateException when hexStr is null")
    void testDecryptNullHex() {
        IllegalStateException ex = assertThrows(IllegalStateException.class, () -> EncryptionUtilities.decrypt(SAMPLE_KEY, null), "Null hexStr should result in IllegalStateException");
        assertNotNull(ex.getCause(), "Exception should have a cause");
    }

    @Test
    @DisplayName("decrypt() throws IllegalStateException when key is null")
    void testDecryptNullKey() {
        IllegalStateException ex = assertThrows(IllegalStateException.class, () -> EncryptionUtilities.decrypt(null, encryptedHex), "Null key should result in IllegalStateException");
        assertNotNull(ex.getCause(), "Exception should have a cause");
    }

    @Test
    @DisplayName("decrypt() throws IllegalStateException when key is empty")
    void testDecryptEmptyKey() {
        IllegalStateException ex = assertThrows(IllegalStateException.class, () -> EncryptionUtilities.decrypt("", encryptedHex), "Empty key should result in IllegalStateException");
        assertNotNull(ex.getCause(), "Exception should have a cause");
    }

    @Test
    @DisplayName("decrypt() throws IllegalStateException when ciphertext not produced with given key")
    void testDecryptCipherMismatch() {
        // Produce a ciphertext with a known key
        String validCipher = EncryptionUtilities.encrypt("validKey", "Some data");
        // Attempt to decrypt with a different key – should fail inside Cipher.doFinal()
        IllegalStateException ex = assertThrows(IllegalStateException.class, () -> EncryptionUtilities.decrypt("otherKey", validCipher), "Ciphertext/key mismatch should raise IllegalStateException");
        assertNotNull(ex.getCause(), "Exception should have a cause");
    }

    @Test
    @DisplayName("decrypt() throws IllegalStateException when ciphertext length is not a multiple of block size")
    void testDecryptInvalidBlockSize() {
        // 4‑byte array (not a multiple of AES 16‑byte block) encoded as hex
        String shortHex = "00112233";
        IllegalStateException ex = assertThrows(IllegalStateException.class, () -> EncryptionUtilities.decrypt(SAMPLE_KEY, shortHex), "Invalid block size should raise IllegalStateException");
        assertNotNull(ex.getCause(), "Exception should have a cause");
    }
}