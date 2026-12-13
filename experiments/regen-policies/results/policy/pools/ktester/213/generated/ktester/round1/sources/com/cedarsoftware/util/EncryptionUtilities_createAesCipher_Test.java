package com.cedarsoftware.util;

import org.junit.jupiter.api.*;
import javax.crypto.Cipher;
import java.nio.charset.StandardCharsets;
import java.security.Key;
import java.util.Base64;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.*;
import javax.crypto.IllegalBlockSizeException;
import javax.crypto.BadPaddingException;
import java.security.InvalidKeyException;
import java.util.stream.Stream;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class EncryptionUtilities_createAesCipher_Test {

    /**
     * Sample key used for all tests – any non‑null string works.
     */
    private static final String SAMPLE_KEY = "MySuperSecretKey123";

    /**
     * Plain text used for encryption/decryption round‑trip verification.
     */
    private static final String PLAINTEXT = "The quick brown fox jumps over the lazy dog";

    /**
     * Provides a stream of valid (key, mode) pairs covering all groups from the JSON spec.
     */
    private static Stream<Arguments> validKeyAndModeProvider() {
        return Stream.of(// Valid parameters – encryption mode
        Arguments.of("mySecretKey12345", Cipher.ENCRYPT_MODE), // Valid parameters – decryption mode
        Arguments.of("anotherSecretKey", Cipher.DECRYPT_MODE), // Boundary case – key length exactly 16 characters (128‑bit)
        Arguments.of("1234567890ABCDEF", Cipher.ENCRYPT_MODE), // Boundary case – key longer than needed
        Arguments.of("ThisKeyIsLongerThanSixteenCharsAndWillBeHashed", Cipher.DECRYPT_MODE), // Unicode key handling
        Arguments.of("pässwördÜñïçødé", Cipher.ENCRYPT_MODE), Arguments.of("🔑🗝️🔐", Cipher.DECRYPT_MODE), // Whitespace handling (leading/trailing)
        Arguments.of("   leadingSpace", Cipher.ENCRYPT_MODE), Arguments.of("trailingSpace   ", Cipher.DECRYPT_MODE), // Short key lengths
        Arguments.of("a", Cipher.ENCRYPT_MODE), Arguments.of("123456789012345", Cipher.DECRYPT_MODE), // Exact 32‑character key (256‑bit source)
        Arguments.of("1234567890ABCDEF1234567890ABCDEF", Cipher.ENCRYPT_MODE));
    }

    /**
     * Verify that a Cipher created for {@link Cipher#ENCRYPT_MODE} is correctly configured
     * (AES/CBC/PKCS5Padding) and can encrypt data that can be decrypted with a matching
     * decryption Cipher.
     */
    @Test
    void testCreateAesCipher_EncryptionMode_RoundTrip() throws Exception {
        // Create encryption Cipher
        Cipher encryptCipher = EncryptionUtilities.createAesCipher(SAMPLE_KEY, Cipher.ENCRYPT_MODE);
        assertNotNull(encryptCipher, "Encryption Cipher should not be null");
        assertEquals("AES/CBC/PKCS5Padding", encryptCipher.getAlgorithm(), "Cipher algorithm should be AES/CBC/PKCS5Padding");
        // Encrypt the sample plaintext
        byte[] encryptedBytes = encryptCipher.doFinal(PLAINTEXT.getBytes(StandardCharsets.UTF_8));
        assertNotNull(encryptedBytes, "Encrypted bytes should not be null");
        assertTrue(encryptedBytes.length > 0, "Encrypted output should contain data");
        // Create a matching decryption Cipher
        Cipher decryptCipher = EncryptionUtilities.createAesCipher(SAMPLE_KEY, Cipher.DECRYPT_MODE);
        assertNotNull(decryptCipher, "Decryption Cipher should not be null");
        assertEquals("AES/CBC/PKCS5Padding", decryptCipher.getAlgorithm(), "Cipher algorithm should be AES/CBC/PKCS5Padding");
        // Decrypt and verify round‑trip
        byte[] decryptedBytes = decryptCipher.doFinal(encryptedBytes);
        String result = new String(decryptedBytes, StandardCharsets.UTF_8);
        assertEquals(PLAINTEXT, result, "Decrypted text must match original plaintext");
    }

    /**
     * Verify that a Cipher created for {@link Cipher#DECRYPT_MODE} can be used to
     * decrypt data that was encrypted with the corresponding encryption Cipher.
     */
    @Test
    void testCreateAesCipher_DecryptionMode_RoundTrip() throws Exception {
        // First encrypt using the convenience method (which internally calls createAesCipher)
        Cipher encryptCipher = EncryptionUtilities.createAesCipher(SAMPLE_KEY, Cipher.ENCRYPT_MODE);
        byte[] encrypted = encryptCipher.doFinal(PLAINTEXT.getBytes(StandardCharsets.UTF_8));
        // Now obtain a decryption Cipher directly
        Cipher decryptCipher = EncryptionUtilities.createAesCipher(SAMPLE_KEY, Cipher.DECRYPT_MODE);
        byte[] decrypted = decryptCipher.doFinal(encrypted);
        String roundTrip = new String(decrypted, StandardCharsets.UTF_8);
        assertEquals(PLAINTEXT, roundTrip, "Decrypted text must equal the original plaintext");
    }

    /**
     * Ensure that passing a {@code null} key results in an exception (the underlying
     * {@code SecretKeySpec} constructor will throw a {@link NullPointerException} or
     * {@link IllegalArgumentException}). The exact exception type is not part of the
     * contract, so we assert that *some* exception is thrown.
     */
    @Test
    void testCreateAesCipher_NullKey_ThrowsException() {
        // Cast null to String to avoid ambiguous overload resolution
        assertThrows(Exception.class, () -> EncryptionUtilities.createAesCipher((String) null, Cipher.ENCRYPT_MODE), "Null key must cause an exception");
    }

    /**
     * Verify that an unsupported mode (e.g., {@code Cipher.WRAP_MODE}) still creates a Cipher,
     * but attempting to use it for encryption/decryption will fail. This demonstrates that
     * the method does not validate the mode value itself.
     */
    @Test
    void testCreateAesCipher_UnsupportedMode_BehavesAsExpected() throws Exception {
        // Use a mode value that is not ENCRYPT_MODE or DECRYPT_MODE
        int unsupportedMode = Cipher.WRAP_MODE;
        Cipher cipher = EncryptionUtilities.createAesCipher(SAMPLE_KEY, unsupportedMode);
        assertNotNull(cipher, "Cipher should be created even for an unsupported mode");
        assertEquals("AES/CBC/PKCS5Padding", cipher.getAlgorithm(), "Cipher algorithm should still be AES/CBC/PKCS5Padding");
        // Attempting to encrypt/decrypt with this mode should throw an IllegalStateException
        assertThrows(IllegalStateException.class, () -> cipher.doFinal(PLAINTEXT.getBytes(StandardCharsets.UTF_8)), "Using an unsupported mode should result in IllegalStateException");
    }

    /**
     * Valid keys with ENCRYPT_MODE or DECRYPT_MODE.
     *
     * The test creates a Cipher, verifies the algorithm string and performs a
     * round‑trip encryption/decryption to ensure the Cipher is correctly initialised.
     */
    @ParameterizedTest(name = "[{index}] key=\"{0}\" mode={1}")
    @MethodSource("validKeyAndModeProvider")
    void testCreateAesCipher_ValidParameters_RoundTrip(String key, int mode) throws Exception {
        // Create the Cipher under test
        Cipher cipher = EncryptionUtilities.createAesCipher(key, mode);
        assertNotNull(cipher, "Cipher should not be null");
        assertEquals("AES/CBC/PKCS5Padding", cipher.getAlgorithm(), "Cipher algorithm must be AES/CBC/PKCS5Padding");
        // Perform a round‑trip using the complementary mode
        if (mode == Cipher.ENCRYPT_MODE) {
            byte[] encrypted = cipher.doFinal(PLAINTEXT.getBytes(StandardCharsets.UTF_8));
            Cipher decryptCipher = EncryptionUtilities.createAesCipher(key, Cipher.DECRYPT_MODE);
            byte[] decrypted = decryptCipher.doFinal(encrypted);
            assertEquals(PLAINTEXT, new String(decrypted, StandardCharsets.UTF_8), "Decrypted text must match original plaintext");
        } else if (mode == Cipher.DECRYPT_MODE) {
            // Need an encryption cipher first to generate ciphertext
            Cipher encryptCipher = EncryptionUtilities.createAesCipher(key, Cipher.ENCRYPT_MODE);
            byte[] encrypted = encryptCipher.doFinal(PLAINTEXT.getBytes(StandardCharsets.UTF_8));
            byte[] decrypted = cipher.doFinal(encrypted);
            assertEquals(PLAINTEXT, new String(decrypted, StandardCharsets.UTF_8), "Decrypted text must match original plaintext");
        } else {
            // For WRAP/UNWRAP we only verify creation – functional tests are in separate method
            assertTrue(mode == Cipher.WRAP_MODE || mode == Cipher.UNWRAP_MODE, "Unexpected mode for this test");
        }
    }

    /**
     * Supported Cipher mode constants WRAP_MODE and UNWRAP_MODE.
     *
     * The method should return a Cipher instance initialised with the requested mode.
     * Attempting to use {@code doFinal} with these modes is illegal and should throw
     * {@link IllegalStateException}.
     */
//     @ParameterizedTest(name = "[{index}] mode={0}")
//     @EnumSource(value = CipherMode.class)
//     void testCreateAesCipher_SupportedWrapUnwrapModes(CipherMode mode) throws Exception {
//         String key = "validKeyForWrapUnwrap";
//         Cipher cipher = EncryptionUtilities.createAesCipher(key, mode.value);
//         assertNotNull(cipher, "Cipher should be created for mode " + mode);
//         assertEquals("AES/CBC/PKCS5Padding", cipher.getAlgorithm(), "Cipher algorithm must be AES/CBC/PKCS5Padding");
//         // Using doFinal with WRAP/UNWRAP should fail
//         assertThrows(IllegalStateException.class, () -> cipher.doFinal(PLAINTEXT.getBytes(StandardCharsets.UTF_8)), "Calling doFinal on a WRAP/UNWRAP mode should throw IllegalStateException");
//     }

    /**
     * Empty key leads to an {@link InvalidKeyException} during Cipher initialisation.
     */
    @Test
    void testCreateAesCipher_EmptyKey_ThrowsInvalidKeyException() {
        assertThrows(InvalidKeyException.class, () -> EncryptionUtilities.createAesCipher("", Cipher.ENCRYPT_MODE), "Empty key should result in InvalidKeyException");
    }

    /**
     * Whitespace‑only key is considered invalid and should also throw {@link InvalidKeyException}.
     */
    @Test
    void testCreateAesCipher_WhitespaceOnlyKey_ThrowsInvalidKeyException() {
        assertThrows(InvalidKeyException.class, () -> EncryptionUtilities.createAesCipher("   ", Cipher.ENCRYPT_MODE), "Whitespace‑only key should result in InvalidKeyException");
    }

    /**
     * Unsupported numeric mode values (negative or zero) must cause an exception
     * during Cipher initialisation.
     */
    @ParameterizedTest(name = "[{index}] mode={0}")
    @ValueSource(ints = { -1, 0, 9999 })
    void testCreateAesCipher_UnsupportedNumericMode_ThrowsException(int unsupportedMode) {
        assertThrows(Exception.class, () -> EncryptionUtilities.createAesCipher("validKey", unsupportedMode), "Unsupported mode " + unsupportedMode + " should cause an exception");
    }

    /**
     * Unsupported mode (e.g., a random integer) that is not a defined Cipher constant.
     * The implementation may throw {@link IllegalArgumentException} or {@link NoSuchAlgorithmException}.
     */
    @Test
    void testCreateAesCipher_RandomUnsupportedMode_ThrowsException() {
        int randomMode = 12345;
        assertThrows(Exception.class, () -> EncryptionUtilities.createAesCipher("validKey", randomMode), "Random unsupported mode should cause an exception");
    }
}