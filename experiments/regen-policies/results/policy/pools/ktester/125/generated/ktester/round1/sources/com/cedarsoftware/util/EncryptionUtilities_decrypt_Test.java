package com.cedarsoftware.util;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.stream.Stream;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class EncryptionUtilities_decrypt_Test {

    private static final String KEY = "testPassword123";

    private static final String PLAINTEXT = "The quick brown fox jumps over the lazy dog";

    /**
     * Simple holder for successful round‑trip cases.
     */
    private static class ArgumentsHolder {

        final String key;

        final String plaintext;

        ArgumentsHolder(String key, String plaintext) {
            this.key = key;
            this.plaintext = plaintext;
        }

        @Override
        public String toString() {
            return "key='" + key + "', plaintext='" + plaintext + "'";
        }
    }

    /**
     * Holder for cases where either key or hex string is invalid.
     */
    private static class ArgumentsHolderInvalid {

        final String key;

        final String hexStr;

        ArgumentsHolderInvalid(String key, String hexStr) {
            this.key = key;
            this.hexStr = hexStr;
        }

        @Override
        public String toString() {
            return "key='" + key + "', hexStr='" + hexStr + "'";
        }
    }

    private static Stream<ArgumentsHolder> successfulDecryptionProvider() {
        return Stream.of(// normal text
        new ArgumentsHolder("mySecretKey123", "Hello World"), // empty plaintext
        new ArgumentsHolder("anotherKey!@#", ""));
    }

    private static Stream<ArgumentsHolderInvalid> invalidParametersProvider() {
        return Stream.of(// null key
        new ArgumentsHolderInvalid(null, "4a6f686e446f65"), // null hex string
        new ArgumentsHolderInvalid("validKey123", null), // empty hex string
        new ArgumentsHolderInvalid("validKey123", ""));
    }

    private static Stream<ArgumentsHolderInvalid> malformedHexProvider() {
        return Stream.of(// non‑hex characters
        new ArgumentsHolderInvalid("mySecretKey123", "ZZYYXX"), // odd length (cannot be parsed as bytes)
        new ArgumentsHolderInvalid("mySecretKey123", "ABC"));
    }

    @Test
    @DisplayName("decrypt should return the original plaintext for a valid key/hex string")
    void testDecryptReturnsOriginalString() {
        // given – encrypt a known plaintext with a known key
        String encryptedHex = EncryptionUtilities.encrypt(KEY, PLAINTEXT);
        // when – decrypt the produced hex string with the same key
        String decrypted = EncryptionUtilities.decrypt(KEY, encryptedHex);
        // then – the result must equal the original plaintext
        assertEquals(PLAINTEXT, decrypted, "Decrypted text should match the original plaintext");
    }

    @Test
    @DisplayName("decrypt should throw IllegalStateException for malformed hex input")
    void testDecryptInvalidHexThrowsException() {
        // given – a malformed hex string (non‑hex characters)
        String malformedHex = "ZZZ_not_a_hex";
        // when / then – decrypt should wrap the underlying exception in IllegalStateException
        IllegalStateException ex = assertThrows(IllegalStateException.class, () -> EncryptionUtilities.decrypt(KEY, malformedHex));
        assertNotNull(ex.getCause(), "The IllegalStateException should contain a cause");
    }

    @Test
    @DisplayName("decrypt should throw IllegalStateException when the key does not match the encryption key")
    void testDecryptWrongKeyThrowsException() {
        // given – encrypt with one key
        String encryptedHex = EncryptionUtilities.encrypt(KEY, PLAINTEXT);
        // and a different key for decryption
        String wrongKey = "differentPassword456";
        // when / then – attempting to decrypt with the wrong key results in IllegalStateException
        IllegalStateException ex = assertThrows(IllegalStateException.class, () -> EncryptionUtilities.decrypt(wrongKey, encryptedHex));
        assertNotNull(ex.getCause(), "The IllegalStateException should contain a cause");
    }

    @ParameterizedTest(name = "[{index}] key={0}, plaintext={1}")
    @MethodSource("successfulDecryptionProvider")
    @DisplayName("Successful decryption – encrypt then decrypt returns original")
    void testSuccessfulDecryption(ArgumentsHolder holder) {
        // encrypt the supplied plaintext with the supplied key
        String encryptedHex = EncryptionUtilities.encrypt(holder.key, holder.plaintext);
        // decrypt using the same key
        String decrypted = EncryptionUtilities.decrypt(holder.key, encryptedHex);
        // verify round‑trip integrity
        assertEquals(holder.plaintext, decrypted, () -> "Decrypted text should equal the original plaintext for key=" + holder.key);
    }

    @ParameterizedTest(name = "[{index}] key={0}, hexStr={1}")
    @MethodSource("invalidParametersProvider")
    @DisplayName("Invalid parameters – decrypt should wrap any exception in IllegalStateException")
    void testInvalidParameters(ArgumentsHolderInvalid holder) {
        IllegalStateException ex = assertThrows(IllegalStateException.class, () -> EncryptionUtilities.decrypt(holder.key, holder.hexStr));
        assertNotNull(ex.getCause(), "IllegalStateException must contain the original cause");
    }

    @ParameterizedTest(name = "[{index}] key={0}, malformedHex={1}")
    @MethodSource("malformedHexProvider")
    @DisplayName("Malformed hex string – should result in IllegalStateException")
    void testMalformedHexString(ArgumentsHolderInvalid holder) {
        IllegalStateException ex = assertThrows(IllegalStateException.class, () -> EncryptionUtilities.decrypt(holder.key, holder.hexStr));
        assertNotNull(ex.getCause(), "Exception cause should be present for malformed hex");
    }

    @Test
    @DisplayName("Decrypt with a different key than used for encryption should fail")
    void testDecryptWithWrongKey() {
        String correctKey = "correctKey123";
        String wrongKey = "wrongKey!@#";
        String plaintext = "SecretMessage";
        String encryptedHex = EncryptionUtilities.encrypt(correctKey, plaintext);
        IllegalStateException ex = assertThrows(IllegalStateException.class, () -> EncryptionUtilities.decrypt(wrongKey, encryptedHex));
        assertNotNull(ex.getCause(), "Wrong key should produce a wrapped exception");
    }

    @Test
    @DisplayName("Unicode characters in the key are handled correctly")
    void testUnicodeKeyRoundTrip() {
        String unicodeKey = "päßwörd😀";
        String unicodePlaintext = "Unicode test ✅";
        String encryptedHex = EncryptionUtilities.encrypt(unicodeKey, unicodePlaintext);
        String decrypted = EncryptionUtilities.decrypt(unicodeKey, encryptedHex);
        assertEquals(unicodePlaintext, decrypted, "Decryption with a Unicode key should return the original Unicode plaintext");
    }

    @Test
    @DisplayName("A 1‑character key should still allow successful encryption/decryption")
    void testOneCharKey() {
        String shortKey = "k";
        String plaintext = "short key test";
        String encryptedHex = EncryptionUtilities.encrypt(shortKey, plaintext);
        String decrypted = EncryptionUtilities.decrypt(shortKey, encryptedHex);
        assertEquals(plaintext, decrypted, "Even a single‑character key must round‑trip correctly");
    }

    @Test
    @DisplayName("Decrypt a very large payload (10,000 characters) without data loss")
    void testLargePayloadDecryption() {
        String key = "largePayloadKey";
        StringBuilder sb = new StringBuilder(10_000);
        for (int i = 0; i < 10_000; i++) sb.append('a');
        String largePlaintext = sb.toString();
        String encryptedHex = EncryptionUtilities.encrypt(key, largePlaintext);
        String decrypted = EncryptionUtilities.decrypt(key, encryptedHex);
        assertEquals(largePlaintext, decrypted, "Large payload must be decrypted to the exact original content");
    }

    @Test
    @DisplayName("Decrypt with an empty key string should fail")
    void testEmptyKeyString() {
        String validKey = "validKey123";
        String ciphertext = EncryptionUtilities.encrypt(validKey, "sample");
        String emptyKey = "";
        IllegalStateException ex = assertThrows(IllegalStateException.class, () -> EncryptionUtilities.decrypt(emptyKey, ciphertext));
        assertNotNull(ex.getCause(), "Empty key should cause cipher creation to fail and be wrapped");
    }

    @Test
    @DisplayName("Tampered ciphertext should cause decryption failure")
    void testTamperedCiphertext() {
        String key = "tamperKey!";
        String plaintext = "Secret";
        String encryptedHex = EncryptionUtilities.encrypt(key, plaintext);
        // Flip the first hex digit (simple corruption)
        char firstChar = encryptedHex.charAt(0);
        char flipped = firstChar == '0' ? '1' : '0';
        String tamperedHex = flipped + encryptedHex.substring(1);
        IllegalStateException ex = assertThrows(IllegalStateException.class, () -> EncryptionUtilities.decrypt(key, tamperedHex));
        assertNotNull(ex.getCause(), "Corrupted ciphertext must result in a wrapped exception");
    }

    @Test
    @DisplayName("Hex string prefixed with 0x should be rejected")
    void testHexStringWith0xPrefix() {
        String key = "anyKey123";
        String hexWithPrefix = "0x4a6f686e446f65";
        IllegalStateException ex = assertThrows(IllegalStateException.class, () -> EncryptionUtilities.decrypt(key, hexWithPrefix));
        assertNotNull(ex.getCause(), "Hex strings with 0x prefix must cause an exception");
    }

    @Test
    @DisplayName("Hex string containing whitespace should be rejected")
    void testHexStringContainingWhitespace() {
        String key = "whitespaceKey";
        String hexWithSpaces = "4a 6f 68 6e 44 6f 65";
        IllegalStateException ex = assertThrows(IllegalStateException.class, () -> EncryptionUtilities.decrypt(key, hexWithSpaces));
        assertNotNull(ex.getCause(), "Whitespace inside hex string must cause an exception");
    }
}