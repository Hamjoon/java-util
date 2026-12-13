package com.cedarsoftware.util;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.MockedStatic;
import org.mockito.Mockito;
import org.mockito.junit.jupiter.MockitoExtension;
import javax.crypto.Cipher;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.*;
import java.nio.charset.StandardCharsets;
import java.security.SecureRandom;
import java.util.Random;
import java.util.stream.Stream;
// <-- added import
// import java.security.IllegalBlockSizeException;

// <-- added import
@ExtendWith(MockitoExtension.class)
class EncryptionUtilities_encryptBytes_Test {

    /**
     * Mocked static holder for EncryptionUtilities – calls real methods unless explicitly stubbed.
     */
    private MockedStatic<EncryptionUtilities> encryptionUtilitiesMock;

    /**
     * Mocked static holder for ByteUtilities – calls real methods unless explicitly stubbed.
     */
    private MockedStatic<ByteUtilities> byteUtilitiesMock;

    @BeforeEach
    void setupBeforeEach() {
        // Mock static methods while preserving real behaviour for everything else.
        encryptionUtilitiesMock = Mockito.mockStatic(EncryptionUtilities.class, Mockito.CALLS_REAL_METHODS);
        byteUtilitiesMock = Mockito.mockStatic(ByteUtilities.class, Mockito.CALLS_REAL_METHODS);
    }

    @AfterEach
    void teardownAfterEach() {
        // Release the static mocks so they do not leak into other tests.
        if (encryptionUtilitiesMock != null) {
            encryptionUtilitiesMock.close();
        }
        if (byteUtilitiesMock != null) {
            byteUtilitiesMock.close();
        }
    }

    /**
     * Provides a stream of arguments for successful encrypt‑decrypt round‑trip tests.
     *
     * Each argument consists of:
     * <ul>
     *   <li>key – the encryption key string</li>
     *   <li>payload – the byte array to encrypt</li>
     *   <li>description – a short text used only for test readability</li>
     * </ul>
     */
    private static Stream<Arguments> successfulRoundTripProvider() {
        // 16‑byte (128‑bit) key – typical case
        // 16 chars → 16 bytes in UTF‑8
        String key16 = "MySecretKey12345";
        // 24‑byte (192‑bit) key
        // 24 chars
        String key24 = "TwentyFourByteKey!!";
        // 32‑byte (256‑bit) key
        String key32 = "ThirtyTwoByteKeyForAES256!!@@";
        // Unicode key – 8 Chinese characters → 24 UTF‑8 bytes
        // each char 3 bytes, total 24 bytes
        String unicodeKey = "密码密码密码密码";
        // Over‑length key (40 chars) – the implementation should internally derive a proper key
        String longKey = "ThisKeyIsWayTooLongForAESAndShouldBeHandledProperly1234";
        // Empty payload
        byte[] emptyPayload = new byte[0];
        // Payload with embedded null bytes
        byte[] nullEmbedded = new byte[] { 'a', 'b', 'c', 0x00, 'd', 'e', 'f', 0x00, 0x00, 'g', 'h', 'i' };
        // Payload exactly one AES block (16 bytes)
        byte[] blockSizePayload = "1234567890ABCDEF".getBytes(StandardCharsets.UTF_8);
        // 1 MiB random data
        byte[] largePayload = new byte[1_048_576];
        new SecureRandom().nextBytes(largePayload);
        return Stream.of(Arguments.of(key16, "Hello, world!".getBytes(StandardCharsets.UTF_8), "16‑byte key, simple text"), Arguments.of(key24, "Sample payload for 192‑bit AES".getBytes(StandardCharsets.UTF_8), "24‑byte key"), Arguments.of(key32, "Another test string for AES‑256 encryption".getBytes(StandardCharsets.UTF_8), "32‑byte key"), Arguments.of(key16, emptyPayload, "empty payload"), Arguments.of(key16, largePayload, "large 1 MiB payload"), Arguments.of(unicodeKey, "Unicode key test".getBytes(StandardCharsets.UTF_8), "Unicode key (24 bytes after UTF‑8)"), Arguments.of(longKey, "Content with a long key".getBytes(StandardCharsets.UTF_8), "over‑length key"), Arguments.of(key16, nullEmbedded, "payload containing embedded null bytes"), Arguments.of(key16, blockSizePayload, "payload exactly one AES block (16 bytes)"));
    }

    private static Stream<Arguments> invalidArgumentProvider() {
        return Stream.of(// null key
        Arguments.of(null, "sample".getBytes(StandardCharsets.UTF_8), "null key"), // empty key
        Arguments.of("", "sample".getBytes(StandardCharsets.UTF_8), "empty key"), // short key (invalid length)
        Arguments.of("short", "test".getBytes(StandardCharsets.UTF_8), "short key (<16 bytes)"), // null content
        Arguments.of("MySecretKey12345", null, "null content"));
    }

    @Test
    void testEncryptBytesSuccess() throws Exception {
        // GIVEN
        String key = "mySecretKey";
        byte[] content = "plain text".getBytes(StandardCharsets.UTF_8);
        // Mock the Cipher that will be returned by createAesEncryptionCipher
        Cipher mockCipher = mock(Cipher.class);
        byte[] encryptedBytes = new byte[] { 0x01, 0x02, 0x03 };
        // Stub the static factory method to return our mock cipher
        encryptionUtilitiesMock.when(() -> EncryptionUtilities.createAesEncryptionCipher(eq(key))).thenReturn(mockCipher);
        // When the cipher processes the content, return the predefined encrypted bytes
        when(mockCipher.doFinal(eq(content))).thenReturn(encryptedBytes);
        // Stub ByteUtilities.encode to transform the encrypted bytes into a readable string
        String expectedEncoded = "encodedString";
        byteUtilitiesMock.when(() -> ByteUtilities.encode(eq(encryptedBytes))).thenReturn(expectedEncoded);
        // WHEN
        String actual = EncryptionUtilities.encryptBytes(key, content);
        // THEN
        assertEquals(expectedEncoded, actual, "encryptBytes should return the encoded cipher text");
        // Verify interactions
        encryptionUtilitiesMock.verify(() -> EncryptionUtilities.createAesEncryptionCipher(eq(key)));
        verify(mockCipher).doFinal(eq(content));
        byteUtilitiesMock.verify(() -> ByteUtilities.encode(eq(encryptedBytes)));
    }

    @Test
    void testEncryptBytesExceptionIsWrapped() throws Exception {
        // GIVEN
        String key = "badKey";
        byte[] content = "any".getBytes(StandardCharsets.UTF_8);
        // Simulate a failure inside createAesEncryptionCipher
        encryptionUtilitiesMock.when(() -> EncryptionUtilities.createAesEncryptionCipher(eq(key))).thenThrow(new RuntimeException("cipher creation failed"));
        // WHEN / THEN
        IllegalStateException thrown = assertThrows(IllegalStateException.class, () -> EncryptionUtilities.encryptBytes(key, content), "encryptBytes should wrap any exception in IllegalStateException");
        assertEquals("Error occurred encrypting data", thrown.getMessage());
        assertNotNull(thrown.getCause());
        assertEquals("cipher creation failed", thrown.getCause().getMessage());
        // Verify that the static method was indeed called
        encryptionUtilitiesMock.verify(() -> EncryptionUtilities.createAesEncryptionCipher(eq(key)));
    }

    @ParameterizedTest(name = "[{index}] {2}")
    @MethodSource("successfulRoundTripProvider")
    void testEncryptBytesRoundTripSuccess(String key, byte[] payload, String description) {
        // WHEN – encrypt
        String encrypted = EncryptionUtilities.encryptBytes(key, payload);
        assertNotNull(encrypted, "Encrypted string should not be null for " + description);
        assertFalse(encrypted.isEmpty(), "Encrypted string should not be empty for " + description);
        // WHEN – decrypt
        byte[] decrypted = EncryptionUtilities.decryptBytes(key, encrypted);
        assertNotNull(decrypted, "Decrypted bytes should not be null for " + description);
        // THEN – round‑trip equality
        assertArrayEquals(payload, decrypted, "Decrypted payload should match original for " + description);
    }

    @ParameterizedTest(name = "[{index}] encryptBytes should wrap exception for {2}")
    @MethodSource("invalidArgumentProvider")
    void testEncryptBytesInvalidArguments(String key, byte[] content, String caseDescription) {
        // The real implementation is expected to throw some exception (e.g., IllegalArgumentException,
        // InvalidKeyException, NullPointerException). encryptBytes must wrap it in IllegalStateException.
        IllegalStateException ex = assertThrows(IllegalStateException.class, () -> EncryptionUtilities.encryptBytes(key, content), "Expected IllegalStateException for case: " + caseDescription);
        assertEquals("Error occurred encrypting data", ex.getMessage(), "Exception message should be the wrapper message");
        assertNotNull(ex.getCause(), "Cause of IllegalStateException should be non‑null for case: " + caseDescription);
    }

//     @Test
//     void testEncryptBytesNoPaddingBlockSizeMismatchWrapped() throws Exception {
//         // This test forces the cipher to be configured with NoPadding to verify that a
//         // block‑size mismatch results in an IllegalStateException wrapping the underlying
//         // IllegalBlockSizeException.
//         String key = "MySecretKey12345";
//         // 5 bytes → not a multiple of 16
//         byte[] payload = "12345".getBytes(StandardCharsets.UTF_8);
//         // Create a mock Cipher that throws IllegalBlockSizeException on doFinal
//         Cipher mockCipher = mock(Cipher.class);
//         when(mockCipher.doFinal(eq(payload))).thenThrow(new IllegalBlockSizeException("Block size mismatch"));
//         // Stub the factory to return our mock cipher configured with NoPadding
//         encryptionUtilitiesMock.when(() -> EncryptionUtilities.createAesEncryptionCipher(eq(key))).thenReturn(mockCipher);
//         IllegalStateException ex = assertThrows(IllegalStateException.class, () -> EncryptionUtilities.encryptBytes(key, payload), "Expected IllegalStateException when NoPadding cipher receives non‑multiple block size");
//         assertEquals("Error occurred encrypting data", ex.getMessage());
//         assertNotNull(ex.getCause());
//         assertTrue(ex.getCause() instanceof IllegalBlockSizeException, "Cause should be IllegalBlockSizeException");
//     }
}