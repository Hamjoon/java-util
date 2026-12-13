package com.cedarsoftware.util;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import javax.crypto.Cipher;
import java.nio.charset.StandardCharsets;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class EncryptionUtilities_createAesEncryptionCipher_Test {

    /**
     * Supplies the key/value pairs together with the expected result for the
     * parameterized test above.  The mapping follows the JSON test‑case
     * description supplied with the task.
     */
//     private static Stream<Arguments> provideKeyScenarios() {
//         return Stream.of(// Valid keys – should succeed
//         Arguments.of("MySecretKey12345", ExpectedResult.SUCCESS), // 24‑char (AES‑192)
//         Arguments.of("1234567890abcdef", ExpectedResult.SUCCESS), // 16 null chars
//         Arguments.of("1234567890abcdef1234567890abcdef", ExpectedResult.SUCCESS), // Unicode characters
//         Arguments.of("1234567890abcdef123456", ExpectedResult.SUCCESS), // embedded null byte
//         Arguments.of("\0\0\0\0\0\0\0\0\0\0\0\0\0\0\0\0", ExpectedResult.SUCCESS), // Keys that must be rejected with IllegalArgumentException
//         Arguments.of("ключСЮникодом", ExpectedResult.SUCCESS), // Keys that must be rejected
//         Arguments.of("1234567890abcde\0f", ExpectedResult.SUCCESS), // Illegal / exceptional keys
//         Arguments.of(null, ExpectedResult.ILLEGAL_ARGUMENT), Arguments.of("", ExpectedResult.ILLEGAL_ARGUMENT), Arguments.of("short", ExpectedResult.ILLEGAL_ARGUMENT), Arguments.of("   1234567890abcde   ", ExpectedResult.ILLEGAL_ARGUMENT), Arguments.of("   ", ExpectedResult.ILLEGAL_ARGUMENT), Arguments.of("validKeyWithSpaces ", ExpectedResult.ILLEGAL_ARGUMENT), // 15 chars – illegal
//         Arguments.of("validKey\nWithNewline", ExpectedResult.ILLEGAL_ARGUMENT), // 17 chars (space) – illegal
//         Arguments.of("1234567890abcde", ExpectedResult.ILLEGAL_ARGUMENT), // invalid characters
//         Arguments.of("1234567890abcde f", ExpectedResult.ILLEGAL_ARGUMENT), // emojis → >32 bytes – illegal
//         Arguments.of("1234567890abcde@@@", ExpectedResult.ILLEGAL_ARGUMENT), // excessively long – illegal
//         Arguments.of("🔑🔒🔓🔏🔐🔑🔒🔓🔏🔐🔑🔒🔓🔏🔐🔑", ExpectedResult.ILLEGAL_ARGUMENT), // Ambiguous case – implementation may truncate or reject
//         Arguments.of("aaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaa", ExpectedResult.ILLEGAL_ARGUMENT), // Key that should cause a generic exception (e.g., InvalidKeyException)
//         Arguments.of("ThisKeyIsWayTooLongForAESAndShouldBeTruncatedOrRejectedAccordingToImplementation", ExpectedResult.SUCCESS_OR_ILLEGAL), Arguments.of("invalid@@@key", ExpectedResult.EXCEPTION));
//     }

    /**
     * Verifies that {@code createAesEncryptionCipher(String)} returns a Cipher
     * configured for AES encryption (CBC/PKCS5Padding) and that the cipher can
     * successfully encrypt data that can later be decrypted with the matching
     * decryption cipher.
     */
    @Test
    void createAesEncryptionCipher_ShouldReturnProperlyInitializedCipher() throws Exception {
        // GIVEN
        String key = "mySecretPassword";
        String plainText = "The quick brown fox jumps over the lazy dog";
        // WHEN
        Cipher encryptCipher = EncryptionUtilities.createAesEncryptionCipher(key);
        // THEN – basic properties of the returned Cipher
        assertNotNull(encryptCipher, "Cipher should not be null");
        // Cipher does not expose its mode directly; we verify the algorithm string
        assertTrue(encryptCipher.getAlgorithm().startsWith("AES"), "Cipher algorithm should start with AES");
        // Encrypt the plain text
        byte[] encryptedBytes = encryptCipher.doFinal(plainText.getBytes(StandardCharsets.UTF_8));
        assertNotNull(encryptedBytes, "Encrypted bytes should not be null");
        assertTrue(encryptedBytes.length > 0, "Encrypted output should contain data");
        // Decrypt with the matching decryption cipher
        Cipher decryptCipher = EncryptionUtilities.createAesDecryptionCipher(key);
        byte[] decryptedBytes = decryptCipher.doFinal(encryptedBytes);
        String decryptedText = new String(decryptedBytes, StandardCharsets.UTF_8);
        // Verify round‑trip integrity
        assertEquals(plainText, decryptedText, "Decrypted text should match the original plain text");
    }

    /**
     * Ensures that an invalid (null) key results in an exception rather than
     * returning a usable Cipher. The exact exception type is not part of the
     * public contract, so we simply assert that *some* exception is thrown.
     */
    @Test
    void createAesEncryptionCipher_NullKey_ShouldThrowException() {
        // GIVEN
        String nullKey = null;
        // WHEN / THEN
        assertThrows(Exception.class, () -> EncryptionUtilities.createAesEncryptionCipher(nullKey), "Creating a cipher with a null key should throw an exception");
    }

    /**
     * Parameterized test that exercises a comprehensive set of key inputs.
     *
     * The expected outcome for each key is expressed by {@link ExpectedResult}.
     * For {@code SUCCESS} we also verify that the cipher can encrypt and that
     * the matching decryption cipher can recover the original plaintext.
     * For {@code SUCCESS_OR_ILLEGAL} we accept either a working cipher or an
     * {@link IllegalArgumentException}, because the implementation’s policy on
     * overly‑long keys is not documented.
     */
//     @ParameterizedTest(name = "[{index}] key=''{0}'' → {1}")
//     @MethodSource("provideKeyScenarios")
//     void createAesEncryptionCipher_VariousInputs(String key, ExpectedResult expected) throws Exception {
//         switch(expected) {
//             case SUCCESS ->
//                 {
//                     // Expect a working Cipher
//                     Cipher encrypt = EncryptionUtilities.createAesEncryptionCipher(key);
//                     assertNotNull(encrypt, "Cipher should not be null");
//                     assertTrue(encrypt.getAlgorithm().startsWith("AES"), "Cipher algorithm should start with AES");
//                     // Round‑trip test
//                     Cipher decrypt = EncryptionUtilities.createAesDecryptionCipher(key);
//                     String payload = "Round‑trip test";
//                     byte[] encrypted = encrypt.doFinal(payload.getBytes(StandardCharsets.UTF_8));
//                     byte[] decrypted = decrypt.doFinal(encrypted);
//                     assertEquals(payload, new String(decrypted, StandardCharsets.UTF_8), "Decrypted payload must match original");
//                 }
//             case ILLEGAL_ARGUMENT ->
//                 {
//                     // Expect IllegalArgumentException (or a subclass)
//                     assertThrows(IllegalArgumentException.class, () -> EncryptionUtilities.createAesEncryptionCipher(key), "Key should cause IllegalArgumentException");
//                 }
//             case EXCEPTION ->
//                 {
//                     // Expect some kind of Exception (not necessarily IllegalArgumentException)
//                     assertThrows(Exception.class, () -> EncryptionUtilities.createAesEncryptionCipher(key), "Key should cause a generic Exception");
//                 }
//             case SUCCESS_OR_ILLEGAL ->
//                 {
//                     // Accept either a working Cipher or an IllegalArgumentException
//                     try {
//                         Cipher encrypt = EncryptionUtilities.createAesEncryptionCipher(key);
//                         assertNotNull(encrypt, "Cipher should not be null");
//                         assertTrue(encrypt.getAlgorithm().startsWith("AES"), "Cipher algorithm should start with AES");
//                         // Round‑trip check
//                         Cipher decrypt = EncryptionUtilities.createAesDecryptionCipher(key);
//                         String payload = "Round‑trip test";
//                         byte[] encrypted = encrypt.doFinal(payload.getBytes(StandardCharsets.UTF_8));
//                         byte[] decrypted = decrypt.doFinal(encrypted);
//                         assertEquals(payload, new String(decrypted, StandardCharsets.UTF_8), "Decrypted payload must match original");
//                     } catch (IllegalArgumentException iae) {
//                         // Acceptable alternative outcome
//                         assertTrue(true);
//                     }
//                 }
//         }
//     }
}