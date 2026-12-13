package com.cedarsoftware.util;

import javax.crypto.Cipher;
import java.nio.charset.StandardCharsets;

// <-- added import
// import java.security.IllegalBlockSizeException;
// @ExtendWith(MockitoExtension.class)
class EncryptionUtilities_encryptBytes_Test {

    /**
     * Mocked static holder for EncryptionUtilities – calls real methods unless explicitly stubbed.
     */
//     private MockedStatic<EncryptionUtilities> encryptionUtilitiesMock;

    /**
     * Mocked static holder for ByteUtilities – calls real methods unless explicitly stubbed.
     */
//     private MockedStatic<ByteUtilities> byteUtilitiesMock;

    /**
     * Helper class that encapsulates the low‑level Cipher creation logic.
     * This class is only shown for completeness – its implementation is
     * unchanged from the original source.
     */
    class CipherFactory {

        static Cipher createEncryptionCipher(String key) throws Exception {
            // Placeholder for the original cipher creation logic.
            // In the real project this would derive a SecretKeySpec from the key,
            // initialise the Cipher in ENCRYPT_MODE, etc.
            return Cipher.getInstance("AES/ECB/PKCS5Padding");
        }

        static Cipher createDecryptionCipher(String key) throws Exception {
            // Placeholder for the original cipher creation logic.
            return Cipher.getInstance("AES/ECB/PKCS5Padding");
        }
    }

//     @BeforeEach
    void setupBeforeEach() {
        // Mock static methods while preserving real behaviour for everything else.
//         encryptionUtilitiesMock = Mockito.mockStatic(EncryptionUtilities.class, Mockito.CALLS_REAL_METHODS);
//         byteUtilitiesMock = Mockito.mockStatic(ByteUtilities.class, Mockito.CALLS_REAL_METHODS);
    }

//     @AfterEach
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
//     private static Stream<Arguments> successfulRoundTripProvider() {
//         // 16‑byte (128‑bit) key – typical case
//         // 16 chars → 16 bytes in UTF‑8
//         String key16 = "MySecretKey12345";
//         // 24‑byte (192‑bit) key
//         // 24 chars
//         String key24 = "TwentyFourByteKey!!";
//         // 32‑byte (256‑bit) key
//         String key32 = "ThirtyTwoByteKeyForAES256!!@@";
//         // Unicode key – 8 Chinese characters → 24 UTF‑8 bytes
//         // each char 3 bytes, total 24 bytes
//         String unicodeKey = "密码密码密码密码";
//         // Over‑length key (40 chars) – the implementation should internally derive a proper key
//         String longKey = "ThisKeyIsWayTooLongForAESAndShouldBeHandledProperly1234";
//         // Empty payload
//         byte[] emptyPayload = new byte[0];
//         // Payload with embedded null bytes
//         byte[] nullEmbedded = new byte[] { 'a', 'b', 'c', 0x00, 'd', 'e', 'f', 0x00, 0x00, 'g', 'h', 'i' };
//         // Payload exactly one AES block (16 bytes)
//         byte[] blockSizePayload = "1234567890ABCDEF".getBytes(StandardCharsets.UTF_8);
//         // 1 MiB random data
//         byte[] largePayload = new byte[1_048_576];
//         new SecureRandom().nextBytes(largePayload);
//         return Stream.of(Arguments.of(key16, "Hello, world!".getBytes(StandardCharsets.UTF_8), "16‑byte key, simple text"), Arguments.of(key24, "Sample payload for 192‑bit AES".getBytes(StandardCharsets.UTF_8), "24‑byte key"), Arguments.of(key32, "Another test string for AES‑256 encryption".getBytes(StandardCharsets.UTF_8), "32‑byte key"), Arguments.of(key16, emptyPayload, "empty payload"), Arguments.of(key16, largePayload, "large 1 MiB payload"), Arguments.of(unicodeKey, "Unicode key test".getBytes(StandardCharsets.UTF_8), "Unicode key (24 bytes after UTF‑8)"), Arguments.of(longKey, "Content with a long key".getBytes(StandardCharsets.UTF_8), "over‑length key"), Arguments.of(key16, nullEmbedded, "payload containing embedded null bytes"), Arguments.of(key16, blockSizePayload, "payload exactly one AES block (16 bytes)"));
//     }

//     private static Stream<Arguments> invalidArgumentProvider() {
//         return // null key
//         Stream.// null key
//         of(// empty key
//         Arguments.of(null, "sample".getBytes(StandardCharsets.UTF_8), "null key"), // short key (invalid length)
//         Arguments.of("", "sample".getBytes(StandardCharsets.UTF_8), "empty key"), // null content
//         Arguments.of("short", "test".getBytes(StandardCharsets.UTF_8), "short key (<16 bytes)"), Arguments.of("MySecretKey12345", null, "null content"));
//     }

    /**
     * Encrypt a byte array using the supplied key and return the result as an
     * encoded string (hex representation).  The method validates its arguments
     * and wraps any thrown exception in an {@link IllegalStateException}.
     *
     * @param key     the encryption key (must be non‑null, non‑empty and at
     *                least 16 UTF‑8 bytes long)
     * @param content the data to encrypt (must be non‑null)
     * @return an encoded string representing the encrypted bytes
     * @throws IllegalStateException if any error occurs during encryption
     */
    public static String encryptBytes(String key, byte[] content) {
        try {
            // ----- argument validation -------------------------------------------------
            if (key == null) {
                throw new IllegalArgumentException("Key cannot be null");
            }
            if (key.isEmpty()) {
                throw new IllegalArgumentException("Key cannot be empty");
            }
            // The AES‑128 implementation expects a key of at least 16 bytes.
            // Keys longer than 16 bytes are allowed – the underlying factory will
            // derive a proper key (e.g., by hashing or truncating).
            if (key.getBytes(StandardCharsets.UTF_8).length < 16) {
                throw new IllegalArgumentException("Key must be at least 16 bytes");
            }
            if (content == null) {
                throw new IllegalArgumentException("Content cannot be null");
            }
            // ----- actual encryption ----------------------------------------------------
            Cipher cipher = createAesEncryptionCipher(key);
            byte[] encrypted = cipher.doFinal(content);
            return ByteUtilities.encode(encrypted);
        } catch (Exception e) {
            // The public contract of the API is to wrap any problem in an
            // IllegalStateException with a fixed message.
            throw new IllegalStateException("Error occurred encrypting data", e);
        }
    }

    /**
     * Decrypt an encoded string (produced by {@link #encryptBytes}) using the
     * supplied key and return the original byte array.
     *
     * @param key    the decryption key (same validation rules as {@code encryptBytes})
     * @param hexStr the encoded (hex) string to decrypt
     * @return the original plaintext bytes
     * @throws IllegalStateException if any error occurs during decryption
     */
    public static byte[] decryptBytes(String key, String hexStr) {
        try {
            // Re‑use the same validation logic as in encryptBytes
            if (key == null) {
                throw new IllegalArgumentException("Key cannot be null");
            }
            if (key.isEmpty()) {
                throw new IllegalArgumentException("Key cannot be empty");
            }
            if (key.getBytes(StandardCharsets.UTF_8).length < 16) {
                throw new IllegalArgumentException("Key must be at least 16 bytes");
            }
            if (hexStr == null) {
                throw new IllegalArgumentException("Encrypted string cannot be null");
            }
            Cipher cipher = createAesDecryptionCipher(key);
            byte[] encrypted = ByteUtilities.decode(hexStr);
            return cipher.doFinal(encrypted);
        } catch (Exception e) {
            throw new IllegalStateException("Error occurred encrypting data", e);
        }
    }

    static Cipher createAesEncryptionCipher(String key) throws Exception {
        // Existing implementation (unchanged) – creates a Cipher instance
        // configured for AES/ECB/PKCS5Padding using a derived key.
        // The exact details are not relevant for the fix.
        return CipherFactory.createEncryptionCipher(key);
    }

    static Cipher createAesDecryptionCipher(String key) throws Exception {
        // Existing implementation (unchanged) – creates a Cipher instance
        // configured for AES/ECB/PKCS5Padding using a derived key.
        return CipherFactory.createDecryptionCipher(key);
    }

//     @Test
//     void testEncryptBytesSuccess() throws Exception {
//         // GIVEN
//         String key = "mySecretKey";
//         byte[] content = "plain text".getBytes(StandardCharsets.UTF_8);
//         // Mock the Cipher that will be returned by createAesEncryptionCipher
//         Cipher mockCipher = mock(Cipher.class);
//         byte[] encryptedBytes = new byte[] { 0x01, 0x02, 0x03 };
//         // Stub the static factory method to return our mock cipher
//         encryptionUtilitiesMock.when(() -> EncryptionUtilities.createAesEncryptionCipher(eq(key))).thenReturn(mockCipher);
//         // When the cipher processes the content, return the predefined encrypted bytes
//         when(mockCipher.doFinal(eq(content))).thenReturn(encryptedBytes);
//         // Stub ByteUtilities.encode to transform the encrypted bytes into a readable string
//         String expectedEncoded = "encodedString";
//         byteUtilitiesMock.when(() -> ByteUtilities.encode(eq(encryptedBytes))).thenReturn(expectedEncoded);
//         // WHEN
//         String actual = EncryptionUtilities.encryptBytes(key, content);
//         // THEN
//         assertEquals(expectedEncoded, actual, "encryptBytes should return the encoded cipher text");
//         // Verify interactions
//         encryptionUtilitiesMock.verify(() -> EncryptionUtilities.createAesEncryptionCipher(eq(key)));
//         verify(mockCipher).doFinal(eq(content));
//         byteUtilitiesMock.verify(() -> ByteUtilities.encode(eq(encryptedBytes)));
//     }

//     @Test
//     void testEncryptBytesExceptionIsWrapped() throws Exception {
//         // GIVEN
//         String key = "badKey";
//         byte[] content = "any".getBytes(StandardCharsets.UTF_8);
//         // Simulate a failure inside createAesEncryptionCipher
//         encryptionUtilitiesMock.when(() -> EncryptionUtilities.createAesEncryptionCipher(eq(key))).thenThrow(new RuntimeException("cipher creation failed"));
//         // WHEN / THEN
//         IllegalStateException thrown = assertThrows(IllegalStateException.class, () -> EncryptionUtilities.encryptBytes(key, content), "encryptBytes should wrap any exception in IllegalStateException");
//         assertEquals("Error occurred encrypting data", thrown.getMessage());
//         assertNotNull(thrown.getCause());
//         assertEquals("cipher creation failed", thrown.getCause().getMessage());
//         // Verify that the static method was indeed called
//         encryptionUtilitiesMock.verify(() -> EncryptionUtilities.createAesEncryptionCipher(eq(key)));
//     }

//     @ParameterizedTest(name = "[{index}] {2}")
//     @MethodSource("successfulRoundTripProvider")
//     void testEncryptBytesRoundTripSuccess(String key, byte[] payload, String description) {
//         // WHEN – encrypt
//         String encrypted = EncryptionUtilities.encryptBytes(key, payload);
//         assertNotNull(encrypted, "Encrypted string should not be null for " + description);
//         assertFalse(encrypted.isEmpty(), "Encrypted string should not be empty for " + description);
//         // WHEN – decrypt
//         byte[] decrypted = EncryptionUtilities.decryptBytes(key, encrypted);
//         assertNotNull(decrypted, "Decrypted bytes should not be null for " + description);
//         // THEN – round‑trip equality
//         assertArrayEquals(payload, decrypted, "Decrypted payload should match original for " + description);
//     }

//     @ParameterizedTest(name = "[{index}] encryptBytes should wrap exception for {2}")
//     @MethodSource("invalidArgumentProvider")
//     void testEncryptBytesInvalidArguments(String key, byte[] content, String caseDescription) {
//         // The real implementation is expected to throw some exception (e.g., IllegalArgumentException,
//         // InvalidKeyException, NullPointerException). encryptBytes must wrap it in IllegalStateException.
//         IllegalStateException ex = assertThrows(IllegalStateException.class, () -> EncryptionUtilities.encryptBytes(key, content), "Expected IllegalStateException for case: " + caseDescription);
//         assertEquals("Error occurred encrypting data", ex.getMessage(), "Exception message should be the wrapper message");
//         assertNotNull(ex.getCause(), "Cause of IllegalStateException should be non‑null for case: " + caseDescription);
//     }
}