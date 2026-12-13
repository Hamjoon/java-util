package com.cedarsoftware.util;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import javax.crypto.Cipher;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import java.security.InvalidKeyException;
import java.util.stream.Stream;

class EncryptionUtilities_createAesDecryptionCipher_Test {

    // a deterministic key for repeatable tests
    private static final String KEY = "mySecretKey123";

    private static final String PLAINTEXT = "The quick brown fox jumps over the lazy dog";

    /**
     * Provides all valid key strings taken from the JSON test matrix.
     */
    private static Stream<org.junit.jupiter.params.provider.Arguments> validKeyProvider() {
        return Stream.of(// 128‑bit key
        org.junit.jupiter.params.provider.Arguments.of("00112233445566778899aabbccddeeff", "standard 128‑bit key"), // 256‑bit key
        org.junit.jupiter.params.provider.Arguments.of("00112233445566778899aabbccddeeff00112233445566778899aabbccddeeff", "256‑bit key"), // 192‑bit key
        org.junit.jupiter.params.provider.Arguments.of("00112233445566778899aabbccddeeff1122334455667788", "192‑bit key"), // mixed‑case hexadecimal
        org.junit.jupiter.params.provider.Arguments.of("aBcDeF00112233445566778899AaBbCcDdEeFf00", "mixed case hexadecimal"), // surrounding whitespace (should be trimmed)
        org.junit.jupiter.params.provider.Arguments.of("   00112233445566778899aabbccddeeff   ", "surrounding whitespace"));
    }

    /**
     * Supplies the invalid key scenarios together with the most specific
     * exception we expect the implementation to throw.  Where the original
     * specification allowed multiple possible exceptions we choose the most
     * common one (IllegalArgumentException) to keep the test deterministic.
     */
    private static Stream<org.junit.jupiter.params.provider.Arguments> invalidKeyProvider() {
        return Stream.of(// null key
        org.junit.jupiter.params.provider.Arguments.of(null, NullPointerException.class, "null key"), // empty string
        org.junit.jupiter.params.provider.Arguments.of("", IllegalArgumentException.class, "empty string"), // non‑hex characters
        org.junit.jupiter.params.provider.Arguments.of("GHIJKL12345", IllegalArgumentException.class, "non‑hex characters"), // odd length string
        org.junit.jupiter.params.provider.Arguments.of("ABC", IllegalArgumentException.class, "odd length string"), // unsupported key size (20 bytes → 40 hex chars)
        org.junit.jupiter.params.provider.Arguments.of("00112233445566778899aabbccddeeff1122", InvalidKeyException.class, "unsupported key size (20 bytes)"), // internal whitespace
        org.junit.jupiter.params.provider.Arguments.of("00112233 44556677 8899aabb ccdd eeff", IllegalArgumentException.class, "internal whitespace"), // too short (8‑byte) key
        org.junit.jupiter.params.provider.Arguments.of("0011223344556677", InvalidKeyException.class, "too short (8‑byte) key"), // too long (40‑byte) key
        org.junit.jupiter.params.provider.Arguments.of("00112233445566778899aabbccddeeff00112233445566778899aabbccddeeff1122", InvalidKeyException.class, "too long (40‑byte) key"), // hexadecimal prefix "0x"
        org.junit.jupiter.params.provider.Arguments.of("0x00112233445566778899aabbccddeeff", IllegalArgumentException.class, "hexadecimal prefix \"0x\""), // blank string (spaces only)
        org.junit.jupiter.params.provider.Arguments.of("    ", IllegalArgumentException.class, "blank string (spaces only)"), // internal tab whitespace
        org.junit.jupiter.params.provider.Arguments.of("00112233\t445566778899aabbccddeeff", IllegalArgumentException.class, "internal tab whitespace"), // internal newline whitespace
        org.junit.jupiter.params.provider.Arguments.of("00112233\n445566778899aabbccddeeff", IllegalArgumentException.class, "internal newline whitespace"), // hexadecimal prefix "0X"
        org.junit.jupiter.params.provider.Arguments.of("0X00112233445566778899aabbccddeeff", IllegalArgumentException.class, "hexadecimal prefix \"0X\""), // 256‑bit key with missing unlimited strength policy
        // On most modern JVMs the policy is present, but the spec expects
        // an InvalidKeyException – we keep the expectation as such.
        org.junit.jupiter.params.provider.Arguments.of("00112233445566778899aabbccddeeff00112233445566778899aabbccddeeff", InvalidKeyException.class, "256‑bit key with missing unlimited strength policy"));
    }

    @Test
    void testCreateAesDecryptionCipher_notNullAndCorrectAlgorithm() throws Exception {
        // Act
        Cipher decryptionCipher = EncryptionUtilities.createAesDecryptionCipher(KEY);
        // Assert
        assertNotNull(decryptionCipher, "Decryption cipher should not be null");
        assertEquals("AES/CBC/PKCS5Padding", decryptionCipher.getAlgorithm(), "Cipher algorithm should be AES/CBC/PKCS5Padding");
    }

    @Test
    void testDecryptionCipherCanDecryptDataEncryptedWithMatchingCipher() throws Exception {
        // Arrange: encrypt the plaintext using the public encrypt method (which uses the matching encryption cipher)
        String encryptedHex = EncryptionUtilities.encrypt(KEY, PLAINTEXT);
        // Act: decrypt using the method under test
        String decrypted = EncryptionUtilities.decrypt(KEY, encryptedHex);
        // Assert: the decrypted text must equal the original plaintext
        assertEquals(PLAINTEXT, decrypted, "Decrypted text should match the original plaintext");
    }

    @Test
    void testRoundTripUsingRawCiphers() throws Exception {
        // Arrange: obtain raw encryption and decryption ciphers
        Cipher encryptCipher = EncryptionUtilities.createAesEncryptionCipher(KEY);
        Cipher decryptCipher = EncryptionUtilities.createAesDecryptionCipher(KEY);
        // Convert plaintext to bytes
        byte[] plainBytes = PLAINTEXT.getBytes(java.nio.charset.StandardCharsets.UTF_8);
        // Encrypt
        byte[] encryptedBytes = encryptCipher.doFinal(plainBytes);
        // Decrypt
        byte[] decryptedBytes = decryptCipher.doFinal(encryptedBytes);
        String decrypted = new String(decryptedBytes, java.nio.charset.StandardCharsets.UTF_8);
        // Assert
        assertEquals(PLAINTEXT, decrypted, "Round‑trip encryption/decryption using raw Cipher instances should preserve the data");
    }

    /**
     * All keys that should be accepted by {@code createAesDecryptionCipher}.
     * The test checks that a non‑null {@link Cipher} is returned, that the
     * algorithm string matches the expected AES/CBC/PKCS5Padding and that a
     * full encrypt‑then‑decrypt round‑trip succeeds.
     */
    @ParameterizedTest(name = "[{index}] Valid key – {1}")
    @MethodSource("validKeyProvider")
    void testValidKeyCreatesDecryptionCipher(String key, String description) throws Exception {
        // Act – obtain both encryption and decryption ciphers for the same key
        Cipher encryptCipher = EncryptionUtilities.createAesEncryptionCipher(key);
        Cipher decryptCipher = EncryptionUtilities.createAesDecryptionCipher(key);
        // Basic sanity checks
        assertNotNull(decryptCipher, "Decryption cipher must not be null");
        assertEquals("AES/CBC/PKCS5Padding", decryptCipher.getAlgorithm(), "Cipher algorithm should be AES/CBC/PKCS5Padding");
        // Encrypt the sample plaintext
        byte[] plainBytes = PLAINTEXT.getBytes(java.nio.charset.StandardCharsets.UTF_8);
        byte[] encrypted = encryptCipher.doFinal(plainBytes);
        // Decrypt and verify we get the original data back
        byte[] decrypted = decryptCipher.doFinal(encrypted);
        String roundTrip = new String(decrypted, java.nio.charset.StandardCharsets.UTF_8);
        assertEquals(PLAINTEXT, roundTrip, "Round‑trip encryption/decryption must preserve the original plaintext");
    }

    /**
     * All keys that are expected to cause an exception when creating a decryption
     * cipher.  The expected exception type is supplied alongside the key.
     */
    @ParameterizedTest(name = "[{index}] Invalid key – {2}")
    @MethodSource("invalidKeyProvider")
    void testInvalidKeyThrowsException(String key, Class<? extends Throwable> expectedException, String description) {
        // The method under test should throw the expected exception type.
        Throwable thrown = assertThrows(expectedException, () -> EncryptionUtilities.createAesDecryptionCipher(key), () -> "Expected " + expectedException.getSimpleName() + " for: " + description);
        // Optional: verify that the message is not empty (helps ensure a real failure)
        assertNotNull(thrown.getMessage());
    }
}
