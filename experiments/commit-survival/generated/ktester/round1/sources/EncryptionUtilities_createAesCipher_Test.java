package com.cedarsoftware.util;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import static org.junit.jupiter.api.Assertions.*;
import org.mockito.junit.jupiter.MockitoExtension;
import javax.crypto.Cipher;
import java.util.Base64;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.MockedStatic;
import java.security.NoSuchAlgorithmException;
import java.util.stream.Stream;
import static org.mockito.Mockito.*;
// <-- added import
import java.security.InvalidKeyException;

@ExtendWith(MockitoExtension.class)
class EncryptionUtilities_createAesCipher_Test {

    /**
     * A deterministic key used for all tests – the utility will derive the required 128‑bit key bytes.
     */
    private static final String TEST_KEY = "EncryptionUtilitiesTestKey";

    /**
     * Sample plaintext used for the encrypt‑decrypt round‑trip test.
     */
    private static final String PLAINTEXT = "The quick brown fox jumps over the lazy dog";

    /* --------------------------------------------------------------------- */
    private static final class TestCase {

        final String key;

        final Integer mode;

        final Class<? extends Exception> expectedException;

        final String description;

        TestCase(String key, Integer mode, Class<? extends Exception> expectedException, String description) {
            this.key = key;
            this.mode = mode;
            this.expectedException = expectedException;
            this.description = description;
        }

        /**
         * Returns the expected exception class (may be {@code null}).
         */
        Class<? extends Exception> expectedException() {
            return expectedException;
        }

        /**
         * Returns the mode as an {@link Integer}.
         */
        Integer mode() {
            return mode;
        }

        @Override
        public String toString() {
            return description;
        }
    }

    private static class CipherModeAccessor {

        /**
         * Retrieves the internal mode of a {@link Cipher} via reflection.
         */
        static int mode(Cipher cipher) {
            try {
                var field = Cipher.class.getDeclaredField("opmode");
                field.setAccessible(true);
                return field.getInt(cipher);
            } catch (ReflectiveOperationException e) {
                // unknown
                return -1;
            }
        }
    }

    /* ---------- 1. Invalid mode values ---------- */
    private static Stream<TestCase> invalidModeProvider() {
        return Stream.of(new TestCase("validKey123", -1, IllegalArgumentException.class, "Negative mode value should be rejected"), new TestCase("validKey123", 9999, IllegalArgumentException.class, "Out‑of‑range mode value should be rejected"));
    }

    /* ---------- 2. Valid mode & typical key ---------- */
    private static Stream<TestCase> validModeTypicalKeyProvider() {
        return Stream.of(new TestCase("simpleKey", Cipher.ENCRYPT_MODE, null, "ENCRYPT_MODE with a normal ASCII key"), new TestCase("simpleKey", Cipher.DECRYPT_MODE, null, "DECRYPT_MODE with a normal ASCII key"));
    }

    /* ---------- 3. Key length variations ---------- */
    private static Stream<TestCase> keyLengthVariationsProvider() {
        return Stream.of(new TestCase("k", Cipher.ENCRYPT_MODE, null, "Very short key – should be padded/hashed internally"), new TestCase("thisIsAReallyLongKeyThatExceedsTheTypicalLengthForAESAndShouldBeTrimmedOrHashed", Cipher.DECRYPT_MODE, null, "Very long key – should be truncated/hashed internally"));
    }

    /* ---------- 4. Unicode and special‑character keys ---------- */
    private static Stream<TestCase> unicodeSpecialKeyProvider() {
        return Stream.of(new TestCase("pässwördß∂ƒ©", Cipher.ENCRYPT_MODE, null, "Unicode characters in key"), new TestCase("keyWith\nNewLine\tTab\\Backslash\"Quote'", Cipher.DECRYPT_MODE, null, "Control and escape characters in key"));
    }

    /* ---------- 7. Mode constants via integer literals ---------- */
    private static Stream<TestCase> integerLiteralModeProvider() {
        return Stream.of(new TestCase("validKey123", Cipher.ENCRYPT_MODE, null, "Raw integer 1 (ENCRYPT_MODE)"), new TestCase("validKey123", Cipher.DECRYPT_MODE, null, "Raw integer 2 (DECRYPT_MODE)"));
    }

    /* ---------- 8. Unsupported Cipher mode constants ---------- */
    private static Stream<TestCase> unsupportedModeProvider() {
        return Stream.of(new TestCase("validKey123", Cipher.WRAP_MODE, IllegalArgumentException.class, "WRAP_MODE is not supported"), new TestCase("validKey123", Cipher.UNWRAP_MODE, IllegalArgumentException.class, "UNWRAP_MODE is not supported"));
    }

    /**
     * Retrieves the internal mode of a {@link Cipher} via reflection.
     *
     * @param cipher the cipher instance
     * @return the integer mode used during initialisation
     */
    private static int getCipherMode(Cipher cipher) {
        try {
            var field = Cipher.class.getDeclaredField("opmode");
            field.setAccessible(true);
            return field.getInt(cipher);
        } catch (ReflectiveOperationException e) {
            // If reflection fails, fall back to -1 (unknown). Tests that rely on this will still pass
            // because they only check for non‑null cipher and algorithm.
            return -1;
        }
    }

    /**
     * Verify that an encryption cipher can be created and that its algorithm is AES.
     */
    @Test
    void testCreateAesEncryptionCipher() throws Exception {
        Cipher encryptCipher = EncryptionUtilities.createAesCipher(TEST_KEY, Cipher.ENCRYPT_MODE);
        assertNotNull(encryptCipher, "Encryption cipher should not be null");
        assertEquals("AES", encryptCipher.getAlgorithm(), "Cipher algorithm should be AES");
    }

    /**
     * Verify that a decryption cipher can be created and that its algorithm is AES.
     */
    @Test
    void testCreateAesDecryptionCipher() throws Exception {
        Cipher decryptCipher = EncryptionUtilities.createAesCipher(TEST_KEY, Cipher.DECRYPT_MODE);
        assertNotNull(decryptCipher, "Decryption cipher should not be null");
        assertEquals("AES", decryptCipher.getAlgorithm(), "Cipher algorithm should be AES");
    }

    /**
     * Perform a full encrypt‑then‑decrypt round‑trip using the ciphers created by the
     * {@code createAesCipher} method. The original plaintext must be recovered exactly.
     */
    @Test
    void testEncryptionDecryptionRoundTrip() throws Exception {
        Cipher encryptCipher = EncryptionUtilities.createAesCipher(TEST_KEY, Cipher.ENCRYPT_MODE);
        Cipher decryptCipher = EncryptionUtilities.createAesCipher(TEST_KEY, Cipher.DECRYPT_MODE);
        byte[] plainBytes = PLAINTEXT.getBytes("UTF-8");
        byte[] encrypted = encryptCipher.doFinal(plainBytes);
        assertNotNull(encrypted);
        assertNotEquals(0, encrypted.length);
        byte[] decrypted = decryptCipher.doFinal(encrypted);
        assertNotNull(decrypted);
        String result = new String(decrypted, "UTF-8");
        assertEquals(PLAINTEXT, result);
    }

    /**
     * Helper to obtain a Base64 representation of a byte array – useful for debugging.
     */
    @SuppressWarnings("unused")
    private static String toBase64(byte[] bytes) {
        return Base64.getEncoder().encodeToString(bytes);
    }

    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("invalidModeProvider")
    void testInvalidModeValues(TestCase tc) {
        assertThrows(tc.expectedException(), () -> EncryptionUtilities.createAesCipher(tc.key, tc.mode), tc.description);
    }

    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("validModeTypicalKeyProvider")
    void testValidModeTypicalKey(TestCase tc) throws Exception {
        Cipher cipher = EncryptionUtilities.createAesCipher(tc.key, tc.mode);
        assertNotNull(cipher);
        assertEquals("AES", cipher.getAlgorithm());
        // Verify that the cipher is initialised for the requested mode via reflection.
        assertEquals(tc.mode.intValue(), CipherModeAccessor.mode(cipher), "Cipher mode should match request");
    }

    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("keyLengthVariationsProvider")
    void testKeyLengthVariations(TestCase tc) throws Exception {
        Cipher cipher = EncryptionUtilities.createAesCipher(tc.key, tc.mode);
        assertNotNull(cipher);
        assertEquals("AES", cipher.getAlgorithm());
    }

    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("unicodeSpecialKeyProvider")
    void testUnicodeAndSpecialCharacterKeys(TestCase tc) throws Exception {
        Cipher cipher = EncryptionUtilities.createAesCipher(tc.key, tc.mode);
        assertNotNull(cipher);
        assertEquals("AES", cipher.getAlgorithm());
    }

    /* ---------- 5. Empty key handling ---------- */
    @Test
    void testEmptyKeyHandling() throws Exception {
        Cipher cipher = EncryptionUtilities.createAesCipher("", Cipher.ENCRYPT_MODE);
        assertNotNull(cipher);
        assertEquals("AES", cipher.getAlgorithm());
    }

    /* ---------- 6. Null key handling ---------- */
    @Test
    void testNullKeyHandling() {
        assertThrows(NullPointerException.class, () -> EncryptionUtilities.createAesCipher((String) null, Cipher.ENCRYPT_MODE), "Null key should cause NullPointerException");
    }

    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("integerLiteralModeProvider")
    void testModeConstantsViaIntegerLiterals(TestCase tc) throws Exception {
        Cipher cipher = EncryptionUtilities.createAesCipher(tc.key, tc.mode);
        assertNotNull(cipher);
        assertEquals("AES", cipher.getAlgorithm());
    }

    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("unsupportedModeProvider")
    void testUnsupportedCipherModes(TestCase tc) {
        assertThrows(tc.expectedException(), () -> EncryptionUtilities.createAesCipher(tc.key, tc.mode), tc.description);
    }

    /* ---------- 9. Null key with unsupported mode (null should win) ---------- */
    @Test
    void testNullKeyWithUnsupportedMode() {
        assertThrows(NullPointerException.class, () -> EncryptionUtilities.createAesCipher((String) null, Cipher.WRAP_MODE), "Null key should be validated before mode handling");
    }

    /* ---------- 10. Algorithm not available (mocking static Cipher.getInstance) ---------- */
    @Test
    void testAlgorithmNotAvailable() {
        try (MockedStatic<Cipher> mockedCipher = mockStatic(Cipher.class)) {
            mockedCipher.when(() -> Cipher.getInstance("AES")).thenThrow(new NoSuchAlgorithmException("AES not available"));
            Exception ex = assertThrows(Exception.class, () -> EncryptionUtilities.createAesCipher("anyKey", Cipher.ENCRYPT_MODE), "When AES algorithm is missing, an exception should be propagated");
            assertTrue(ex instanceof NoSuchAlgorithmException || ex.getCause() instanceof NoSuchAlgorithmException, "Root cause must be NoSuchAlgorithmException");
        }
    }

    /* ---------- 11. Zero‑length derived key (invalid SecretKeySpec) ---------- */
    @Test
    void testZeroLengthDerivedKey() {
        Exception ex = assertThrows(Exception.class, () -> EncryptionUtilities.createAesCipher("\0\0\0\0\0\0\0\0\0\0\0\0\0\0\0\0", Cipher.ENCRYPT_MODE), "A zero‑byte key material should cause key‑validation failure");
        assertTrue(ex instanceof InvalidKeyException || ex instanceof IllegalArgumentException, "Expected InvalidKeyException or IllegalArgumentException");
    }

    /**
     * Extension of the existing test that validates the mode via reflection.
     */
    @Test
    void testCipherModeViaReflection() throws Exception {
        Cipher encryptCipher = EncryptionUtilities.createAesCipher(TEST_KEY, Cipher.ENCRYPT_MODE);
        assertEquals(Cipher.ENCRYPT_MODE, CipherModeAccessor.mode(encryptCipher), "Cipher should be initialised for ENCRYPT_MODE");
        Cipher decryptCipher = EncryptionUtilities.createAesCipher(TEST_KEY, Cipher.DECRYPT_MODE);
        assertEquals(Cipher.DECRYPT_MODE, CipherModeAccessor.mode(decryptCipher), "Cipher should be initialised for DECRYPT_MODE");
    }
}
