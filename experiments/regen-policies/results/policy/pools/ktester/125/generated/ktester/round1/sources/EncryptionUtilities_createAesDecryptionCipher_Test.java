package com.cedarsoftware.util;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import javax.crypto.Cipher;
import java.nio.charset.StandardCharsets;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.mockito.MockedStatic;
import javax.crypto.NoSuchPaddingException;
import java.security.NoSuchAlgorithmException;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class EncryptionUtilities_createAesDecryptionCipher_Test {

    /**
     * Sample key used for encryption / decryption tests.
     */
    private static final String TEST_KEY = "MySecretPassword";

    /**
     * Plain‑text used in the round‑trip test.
     */
    private static final String PLAINTEXT = "The quick brown fox jumps over the lazy dog";

    /**
     * Holds the encrypted representation (hex) produced by the utility class.
     */
    private String encryptedHex;

    @BeforeEach
    void setupBeforeEach() throws Exception {
        // Produce an encrypted value that will be used by the decryption test.
        // EncryptionUtilities.encrypt returns a hex string that can later be decoded.
        encryptedHex = EncryptionUtilities.encrypt(TEST_KEY, PLAINTEXT);
        assertNotNull(encryptedHex, "Encryption should produce a non‑null hex string");
    }

    /**
     * Verify that {@code createAesDecryptionCipher(String)} returns a Cipher that can
     * correctly decrypt data that was encrypted with the matching key.
     */
    @Test
    void testCreateAesDecryptionCipher_DecryptsEncryptedData() throws Exception {
        // GIVEN – a Cipher created for decryption with the same key used for encryption
        Cipher decryptionCipher = EncryptionUtilities.createAesDecryptionCipher(TEST_KEY);
        assertNotNull(decryptionCipher, "Decryption cipher must not be null");
        // The Cipher class does not expose its mode via a public API, so we rely on
        // successful decryption as proof that it is correctly configured.
        // WHEN – the encrypted hex string is decoded and fed to the Cipher
        byte[] encryptedBytes = ByteUtilities.decode(encryptedHex);
        byte[] decryptedBytes = decryptionCipher.doFinal(encryptedBytes);
        // THEN – the resulting bytes represent the original plaintext
        String decryptedText = new String(decryptedBytes, StandardCharsets.UTF_8);
        assertEquals(PLAINTEXT, decryptedText, "Decrypted text should match the original plaintext");
    }

    /**
     * Ensure that a {@code null} key results in an exception rather than an undefined
     * Cipher instance. The exact exception type is implementation‑dependent, so we assert
     * that *any* exception is thrown.
     */
    @Test
    void testCreateAesDecryptionCipher_NullKeyThrowsException() {
        assertThrows(NullPointerException.class, () -> EncryptionUtilities.createAesDecryptionCipher(null), "Passing a null key should cause a NullPointerException");
    }

    /**
     * Parameterized test for valid hexadecimal keys of 128, 192 and 256 bits.
     *
     * The method should return a non‑null {@link Cipher} ready for decryption.
     */
    @ParameterizedTest(name = "[{index}] key length = {1} bits")
    @CsvSource({ // 128‑bit (16 bytes)
    // 192‑bit (24 bytes)
    "'00112233445566778899aabbccddeeff',128", // 256‑bit (32 bytes) – lower case
    "'00112233445566778899aabbccddeeff0011223344556677',192", // 256‑bit (32 bytes) – upper case
    "'00112233445566778899aabbccddeeff00112233445566778899aabbccddeeff',256", "'00112233445566778899AABBCCDDEEFF00112233445566778899AABBCCDDEEFF',256" })
    void testCreateAesDecryptionCipher_ValidHexKey(String hexKey, int bits) throws Exception {
        Cipher cipher = EncryptionUtilities.createAesDecryptionCipher(hexKey);
        assertNotNull(cipher, "Cipher must be created for a valid " + bits + "-bit key");
        // The transformation used by the utility is AES/CBC/PKCS5Padding (as per docs).
        assertTrue(cipher.getAlgorithm().startsWith("AES"), "Cipher algorithm should start with AES");
        // Simple functional check – encrypt a short payload with the matching encryption cipher
        // and then decrypt it with the cipher under test.
        Cipher enc = EncryptionUtilities.createAesEncryptionCipher(hexKey);
        byte[] plain = "test".getBytes(StandardCharsets.UTF_8);
        byte[] encrypted = enc.doFinal(plain);
        byte[] decrypted = cipher.doFinal(encrypted);
        assertArrayEquals(plain, decrypted, "Decrypted payload must match the original plaintext");
    }

    /**
     * Keys containing characters that are not valid hexadecimal digits must cause an
     * {@link IllegalArgumentException}.
     */
    @ParameterizedTest
    @CsvSource({ "'ZZ112233445566778899aabbccddeeff'", "'00112233GG5566778899aabbccddeeff'" })
    void testCreateAesDecryptionCipher_NonHexCharacters(String badKey) {
        assertThrows(IllegalArgumentException.class, () -> EncryptionUtilities.createAesDecryptionCipher(badKey), "Non‑hex characters should trigger IllegalArgumentException");
    }

    /**
     * An odd‑length hex string cannot be parsed into a byte array and must cause an
     * {@link IllegalArgumentException}.
     */
    @Test
    void testCreateAesDecryptionCipher_OddLengthKey() {
        // 27 chars → odd
        String oddKey = "00112233445566778899aabbcde";
        assertThrows(IllegalArgumentException.class, () -> EncryptionUtilities.createAesDecryptionCipher(oddKey), "Odd‑length hex key should trigger IllegalArgumentException");
    }

    /**
     * Keys whose byte length is not 16, 24 or 32 (i.e. not 128/192/256‑bit) are unsupported.
     */
    @ParameterizedTest
    @CsvSource({ // 8 bytes (64‑bit)
    // 20 bytes (40 hex chars)
    "'0011223344556677'", "'00112233445566778899aabbccddeeff0011'" })
    void testCreateAesDecryptionCipher_UnsupportedKeySize(String badKey) {
        assertThrows(IllegalArgumentException.class, () -> EncryptionUtilities.createAesDecryptionCipher(badKey), "Unsupported key size should trigger IllegalArgumentException");
    }

    /**
     * Empty string key is invalid and must cause an {@link IllegalArgumentException}.
     */
    @Test
    void testCreateAesDecryptionCipher_EmptyKey() {
        assertThrows(IllegalArgumentException.class, () -> EncryptionUtilities.createAesDecryptionCipher(""), "Empty key should trigger IllegalArgumentException");
    }

    /**
     * Keys containing whitespace (leading/trailing or embedded) are considered malformed.
     */
    @ParameterizedTest
    @CsvSource({ // leading/trailing
    // embedded spaces
    "' 00112233445566778899aabbccddeeff '", "'00112233 44556677 8899aabbccddeeff'" })
    void testCreateAesDecryptionCipher_WhitespaceInKey(String badKey) {
        assertThrows(IllegalArgumentException.class, () -> EncryptionUtilities.createAesDecryptionCipher(badKey), "Whitespace in key should trigger IllegalArgumentException");
    }

    /**
     * Simulate a runtime where the AES transformation is unavailable.
     *
     * By mocking {@link Cipher#getInstance(String)} to throw {@link NoSuchAlgorithmException},
     * we can verify that the utility propagates the exception.
     */
    @Test
    void testCreateAesDecryptionCipher_NoSuchAlgorithmException() {
        try (MockedStatic<Cipher> mockedCipher = mockStatic(Cipher.class)) {
            mockedCipher.when(() -> Cipher.getInstance(anyString())).thenThrow(new NoSuchAlgorithmException("AES not available"));
            assertThrows(NoSuchAlgorithmException.class, () -> EncryptionUtilities.createAesDecryptionCipher("00112233445566778899aabbccddeeff"), "Missing algorithm should propagate NoSuchAlgorithmException");
        }
    }

    /**
     * Simulate a runtime where the requested padding scheme is unavailable.
     *
     * By mocking {@link Cipher#getInstance(String)} to throw {@link NoSuchPaddingException},
     * we ensure the utility forwards the exception.
     */
    @Test
    void testCreateAesDecryptionCipher_NoSuchPaddingException() {
        try (MockedStatic<Cipher> mockedCipher = mockStatic(Cipher.class)) {
            mockedCipher.when(() -> Cipher.getInstance(anyString())).thenThrow(new NoSuchPaddingException("PKCS5Padding not available"));
            assertThrows(NoSuchPaddingException.class, () -> EncryptionUtilities.createAesDecryptionCipher("00112233445566778899aabbccddeeff"), "Missing padding should propagate NoSuchPaddingException");
        }
    }
}
