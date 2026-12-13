package com.cedarsoftware.util;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.*;
import java.util.stream.Stream;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.api.extension.ExtendWith;

// Mockito is not required for these tests but kept to match the template
@ExtendWith(MockitoExtension.class)
class EncryptionUtilities_encrypt_Test {

    private static Stream<Arguments> successfulEncryptionProvider() {
        return Stream.of(// normal ASCII
        Arguments.of("mySecretKey12345", "The quick brown fox jumps over the lazy dog"), // empty content (AES still returns a padded block)
        Arguments.of("1234567890abcdef", ""), // Unicode key and content
        Arguments.of("特殊字符键🔑", "含有Unicode字符的内容🚀"));
    }

    private static Stream<Arguments> exceptionHandlingProvider() {
        return Stream.of(// empty key – leads to InvalidKeyException inside cipher creation
        Arguments.of("", "any content", java.security.InvalidKeyException.class), // null key – NullPointerException when the cipher is built
        Arguments.of(null, "any content", NullPointerException.class), // null content – NullPointerException when getBytes() is invoked
        Arguments.of("validKey12345678", null, NullPointerException.class));
    }

    private static Stream<Arguments> keyLengthVariationsProvider() {
        return Stream.of(// short key – the utility is expected to pad / hash it internally
        Arguments.of("short", "Sample content"), // overly long key – the utility should truncate / hash it internally
        Arguments.of("thisIsAVeryLongKeyThatExceedsTheTypicalAESKeyLengthAndShouldBeTruncatedOrHashedProperly", "Another sample text"));
    }

    private static Stream<Arguments> contentVariationsProvider() {
        // a string containing embedded null‑bytes
        String nullByteContent = "abc\u0000def\u0000ghi";
        // a large payload (~50 KB) – generated programmatically to avoid an enormous literal
        StringBuilder sb = new StringBuilder(50_000);
        for (int i = 0; i < 5_000; i++) {
            sb.append("Lorem ipsum dolor sit amet, consectetur adipiscing elit. ");
        }
        String largeContent = sb.toString();
        return Stream.of(Arguments.of("validKey12345678", nullByteContent), Arguments.of("largeContentKey1234", largeContent));
    }

    /**
     * Basic happy‑path test: encrypt a string and then decrypt it back.
     * The decrypted value must be identical to the original content.
     */
    @Test
    void encrypt_thenDecrypt_returnsOriginalContent() {
        // given
        // 16‑character key (128‑bit) works for AES
        String key = "mySecretKey12345";
        String content = "Hello World! This is a test.";
        // when
        String encrypted = EncryptionUtilities.encrypt(key, content);
        // then
        assertNotNull(encrypted, "Encrypted string should not be null");
        assertFalse(encrypted.isEmpty(), "Encrypted string should not be empty");
        // when decrypting the previously encrypted value
        String decrypted = EncryptionUtilities.decrypt(key, encrypted);
        // then the original content must be recovered
        assertEquals(content, decrypted, "Decrypted content must match the original");
    }

    /**
     * Verify that encrypting an empty string still produces a valid (non‑null) result
     * and that decrypting it yields an empty string.
     */
    @Test
    void encryptEmptyContent_returnsValidHexAndDecryptsToEmpty() {
        // given
        String key = "anotherSecretKey!";
        String content = "";
        // when
        String encrypted = EncryptionUtilities.encrypt(key, content);
        // then
        assertNotNull(encrypted, "Encrypted string for empty content should not be null");
        assertFalse(encrypted.isEmpty(), "Encrypted string for empty content should not be empty");
        // when
        String decrypted = EncryptionUtilities.decrypt(key, encrypted);
        // then
        assertEquals(content, decrypted, "Decrypting an empty payload should return an empty string");
    }

    /**
     * Ensure that a null key results in an IllegalStateException.
     * The method catches any underlying exception and wraps it.
     */
    @Test
    void encryptWithNullKey_throwsIllegalStateException() {
        // given
        String key = null;
        String content = "some data";
        // when / then
        IllegalStateException ex = assertThrows(IllegalStateException.class, () -> EncryptionUtilities.encrypt(key, content), "Encrypting with a null key should throw IllegalStateException");
        assertNotNull(ex.getCause(), "The wrapped cause should not be null");
    }

    /**
     * Ensure that a null content results in an IllegalStateException.
     */
    @Test
    void encryptWithNullContent_throwsIllegalStateException() {
        // given
        String key = "validKey12345678";
        String content = null;
        // when / then
        IllegalStateException ex = assertThrows(IllegalStateException.class, () -> EncryptionUtilities.encrypt(key, content), "Encrypting null content should throw IllegalStateException");
        assertNotNull(ex.getCause(), "The wrapped cause should not be null");
    }

    /* -------------------------------------------------------------
     *  Successful encryption scenarios
     * ------------------------------------------------------------- */
    @ParameterizedTest(name = "[{index}] encrypt(key=''{0}'', content=''{1}'')")
    @MethodSource("successfulEncryptionProvider")
    void encrypt_successful_returnsValidCipher(String key, String content) {
        // when
        String encrypted = EncryptionUtilities.encrypt(key, content);
        // then – basic sanity checks
        assertNotNull(encrypted, "Encrypted string must not be null");
        assertFalse(encrypted.isEmpty(), "Encrypted string must not be empty");
        assertTrue(encrypted.matches("[0-9A-Fa-f]+"), "Encrypted string should be a hex representation");
        // the ciphertext must be different from the plain text (unless the plain text is empty,
        // in which case AES still produces a non‑empty block)
        assertNotEquals(content, encrypted, "Ciphertext should not be identical to the original content");
        // round‑trip decryption must recover the original content
        String decrypted = EncryptionUtilities.decrypt(key, encrypted);
        assertEquals(content, decrypted, "Decrypted content must match the original input");
    }

    /* -------------------------------------------------------------
     *  Exception handling – invalid parameters
     * ------------------------------------------------------------- */
    @ParameterizedTest(name = "[{index}] encrypt(key=''{0}'', content=''{1}'') => expect {2}")
    @MethodSource("exceptionHandlingProvider")
    void encrypt_invalidParameters_throwsIllegalStateException(String key, String content, Class<? extends Throwable> expected) {
        IllegalStateException ex = assertThrows(IllegalStateException.class, () -> EncryptionUtilities.encrypt(key, content), "encrypt() should wrap any failure in IllegalStateException");
        assertNotNull(ex.getCause(), "Wrapped cause must not be null");
        assertTrue(expected.isInstance(ex.getCause()), () -> "Expected cause of type " + expected.getSimpleName() + " but got " + ex.getCause().getClass().getSimpleName());
    }

    /* -------------------------------------------------------------
     *  Key length variations (short / long keys)
     * ------------------------------------------------------------- */
    @ParameterizedTest(name = "[{index}] encrypt(key length={0})")
    @MethodSource("keyLengthVariationsProvider")
    void encrypt_keyLengthVariations_returnsValidCipher(String key, String content) {
        String encrypted = EncryptionUtilities.encrypt(key, content);
        assertNotNull(encrypted);
        assertFalse(encrypted.isEmpty());
        assertTrue(encrypted.matches("[0-9A-Fa-f]+"), "Encrypted output should be hex");
        // round‑trip check
        String decrypted = EncryptionUtilities.decrypt(key, encrypted);
        assertEquals(content, decrypted, "Decrypted content must equal the original for varied key lengths");
    }

    /* -------------------------------------------------------------
     *  Content variations (null bytes, large payload)
     * ------------------------------------------------------------- */
    @ParameterizedTest(name = "[{index}] encrypt(content length={1})")
    @MethodSource("contentVariationsProvider")
    void encrypt_contentVariations_returnsValidCipher(String key, String content) {
        String encrypted = EncryptionUtilities.encrypt(key, content);
        assertNotNull(encrypted);
        assertFalse(encrypted.isEmpty());
        assertTrue(encrypted.matches("[0-9A-Fa-f]+"), "Encrypted output should be hex");
        // round‑trip decryption
        String decrypted = EncryptionUtilities.decrypt(key, encrypted);
        assertEquals(content, decrypted, "Decrypted payload must match the original content");
    }

    /* -------------------------------------------------------------
     *  Combined null parameters (both key and content are null)
     * ------------------------------------------------------------- */
    @Test
    void encrypt_bothParametersNull_throwsIllegalStateException() {
        IllegalStateException ex = assertThrows(IllegalStateException.class, () -> EncryptionUtilities.encrypt(null, null), "Both null parameters must be wrapped in IllegalStateException");
        assertNotNull(ex.getCause(), "Wrapped cause must not be null");
        // The exact cause may be NullPointerException from either argument; we only assert it's a NPE.
        assertTrue(ex.getCause() instanceof NullPointerException, "Expected NullPointerException as the root cause");
    }
}