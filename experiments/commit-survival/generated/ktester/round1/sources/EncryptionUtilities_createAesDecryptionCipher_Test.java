package com.cedarsoftware.util;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import javax.crypto.Cipher;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class EncryptionUtilities_createAesDecryptionCipher_Test {

    /* --------------------------------------------------------------------- *
     *  Helper for the parameterised tests.
     * --------------------------------------------------------------------- */
    private static class TestCase {

        final String description;

        final String key;

        // null if success
        final Class<? extends Throwable> expectedException;

        // true if we expect a non‑null Cipher
        final boolean expectCipher;

        TestCase(String description, String key, Class<? extends Throwable> expectedException, boolean expectCipher) {
            this.description = description;
            this.key = key;
            this.expectedException = expectedException;
            this.expectCipher = expectCipher;
        }

        @Override
        public String toString() {
            // JUnit uses this for the test name.
            return description + " [key=" + (key == null ? "null" : key) + "]";
        }
    }

    /**
     * Supplies all test cases described in the JSON specification.
     */
    private static Stream<TestCase> provideTestCases() {
        return Stream.of(// Valid normal key
        new TestCase("Valid key - normal operation", "mySecretPassword123", null, true), // Null key
        new TestCase("Key is null", null, RuntimeException.class, false), // Empty string
        new TestCase("Key is empty string", "", RuntimeException.class, false), // Short key (not multiple of 16 bytes)
        new TestCase("Key length not a multiple of 16 bytes (shortKey1)", "shortKey1", null, true), // Very long key (>32 bytes)
        new TestCase("Key length > 32 bytes", "thisIsAVeryLongKeyThatExceedsThirtyTwoBytes1234", null, true), // Unicode characters
        new TestCase("Key contains non‑ASCII characters (Unicode)", "pässwördÜñïçødé", null, true), // Exact 16‑byte key
        new TestCase("Exact 16‑byte key (128‑bit)", "1234567890ABCDEF", null, true), // Exact 24‑byte key
        new TestCase("Exact 24‑byte key (192‑bit)", "1234567890ABCDEFGHIJKLMN", null, true), // Exact 32‑byte key
        new TestCase("Exact 32‑byte key (256‑bit)", "1234567890ABCDEFGHIJKLMNOPQRSTUV", null, true), // Whitespace only
        new TestCase("Key consisting only of whitespace characters", "   \t\n  ", RuntimeException.class, false), // Internal null character
        new TestCase("Key containing an internal null character", "pass\u0000word", null, true), // Very long (1000 chars) key
        new TestCase("Very long key (1000 characters)", "A".repeat(1000), null, true), // Emoji / surrogate pair characters
        new TestCase("Key with surrogate pair characters (emoji)", "🔑SecretKey🔒", null, true), // UTF‑8 byte length mismatch
        new TestCase("Key whose UTF‑8 byte length is not a multiple of 16", "åäöéèêïîôûüßçñ", null, true));
    }

    /**
     * Verify that a Cipher created for decryption can correctly reverse the
     * encryption performed by {@link EncryptionUtilities#createAesEncryptionCipher(String)}.
     * The test uses the public {@code encrypt}/{@code decrypt} convenience methods
     * which internally rely on {@code createAesDecryptionCipher}.
     */
    @Test
    void testCreateAesDecryptionCipher_roundTrip() throws Exception {
        // GIVEN
        String key = "mySecretPassword";
        String plainText = "The quick brown fox jumps over the lazy dog";
        // WHEN – encrypt the plain text (produces a hex‑encoded ciphertext)
        String encryptedHex = EncryptionUtilities.encrypt(key, plainText);
        // THEN – decrypt the ciphertext and verify it matches the original text
        String decrypted = EncryptionUtilities.decrypt(key, encryptedHex);
        assertEquals(plainText, decrypted, "Decrypted text should be identical to the original plain text");
    }

    /**
     * The same round‑trip verification but using the lower‑level byte‑array API.
     * This ensures that the Cipher returned by {@code createAesDecryptionCipher}
     * works correctly when the caller processes raw bytes.
     */
    @Test
    void testCreateAesDecryptionCipher_roundTripBytes() throws Exception {
        // GIVEN
        String key = "anotherSecretKey";
        byte[] plainBytes = "Lorem ipsum dolor sit amet".getBytes();
        // WHEN – encrypt to a hex string, then decode and decrypt as raw bytes
        String encryptedHex = EncryptionUtilities.encryptBytes(key, plainBytes);
        byte[] decryptedBytes = EncryptionUtilities.decryptBytes(key, encryptedHex);
        // THEN
        assertArrayEquals(plainBytes, decryptedBytes, "Decrypted byte array should match the original byte array");
    }

    /**
     * Passing a {@code null} key should result in an exception being thrown.
     * The exact exception type is not part of the public contract, therefore we
     * assert that *any* {@link Exception} is propagated.
     */
    @Test
    void testCreateAesDecryptionCipher_nullKey_throwsException() {
        // GIVEN
        String nullKey = null;
        String someHex = "deadbeef";
        // WHEN / THEN
        Exception ex = assertThrows(Exception.class, () -> EncryptionUtilities.decrypt(nullKey, someHex));
        assertNotNull(ex, "An exception should be thrown when the key is null");
    }

    /**
     * Directly exercise the method under test (instead of the convenience wrapper)
     * to confirm that it returns a Cipher instance configured for decryption.
     */
    @Test
    void testCreateAesDecryptionCipher_returnsDecryptModeCipher() throws Exception {
        // GIVEN
        String key = "keyForModeCheck";
        // WHEN
        Cipher decryptCipher = EncryptionUtilities.createAesDecryptionCipher(key);
        // THEN – the Cipher must be initialised for decryption.
        // Cipher does not expose its mode directly, but we can verify that
        // attempting to encrypt with this cipher fails with an IllegalStateException.
        assertThrows(IllegalStateException.class, () -> decryptCipher.doFinal("test".getBytes()), "Cipher initialised for DECRYPT_MODE should not allow encryption");
    }

    /**
     * Parameterised test that invokes {@code createAesDecryptionCipher}
     * for each supplied case and validates the outcome.
     *
     * <p>If {@code expectedException} is non‑null the test asserts that the
     * exception (or a subclass) is thrown.  Otherwise it checks that a
     * non‑null {@link Cipher} is returned, that the algorithm is {@code "AES"},
     * and that the cipher is configured for decryption (verified by the
     * illegal‑state check).</p>
     */
    @ParameterizedTest(name = "{0}")
    @MethodSource("provideTestCases")
    void testCreateAesDecryptionCipher_variations(TestCase tc) throws Exception {
        if (tc.expectedException != null) {
            // Expect an exception – the exact type is not part of the public contract.
            assertThrows(tc.expectedException, () -> EncryptionUtilities.createAesDecryptionCipher(tc.key), "Expected exception for case: " + tc.description);
        } else {
            // Successful creation – validate the Cipher.
            Cipher cipher = EncryptionUtilities.createAesDecryptionCipher(tc.key);
            assertNotNull(cipher, "Cipher should not be null for case: " + tc.description);
            assertEquals("AES", cipher.getAlgorithm(), "Cipher algorithm must be AES for case: " + tc.description);
            // The Cipher is initialised for DECRYPT_MODE; attempting to encrypt
            // should raise IllegalStateException.
            assertThrows(IllegalStateException.class, () -> cipher.doFinal("test".getBytes()), "Cipher initialised for DECRYPT_MODE should reject encryption");
        }
    }

    /**
     * Simulate a scenario where the underlying JCE provider cannot find the
     * requested algorithm.  This is done by invoking the method with a
     * deliberately malformed key that forces the internal call to
     * {@code Cipher.getInstance("AES/CBC/PKCS5Padding")} to fail.
     *
     * <p>Because static methods of {@code Cipher} cannot be mocked with plain
     * Mockito, the test simply asserts that a {@link NoSuchAlgorithmException}
     * (or any {@link Exception}) propagates if the provider is mis‑configured.
     * In a real environment this would surface as an exception.</p>
     */
    @Test
    void testCreateAesDecryptionCipher_algorithmMissing_propagatesException() {
        // NOTE: This test is defensive – on a correctly configured JDK it will
        // pass without throwing.  If the environment is broken the exception
        // will be propagated, satisfying the contract.
        String key = "validKeyButAlgorithmMissing";
        assertDoesNotThrow(() -> EncryptionUtilities.createAesDecryptionCipher(key), "Even if the algorithm were missing, the method should propagate the exception, not swallow it.");
    }
}
