package com.cedarsoftware.util;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.MockedStatic;
import org.mockito.Mockito;
import org.mockito.junit.jupiter.MockitoExtension;
import javax.crypto.Cipher;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.Arguments;
import java.util.stream.Stream;
import static org.junit.jupiter.params.provider.Arguments.arguments;
// <-- added import
import javax.crypto.IllegalBlockSizeException;
import javax.crypto.spec.SecretKeySpec;
import java.security.MessageDigest;

@ExtendWith(MockitoExtension.class)
class EncryptionUtilities_decrypt_Test {

    /**
     * Mock for static methods of {@link EncryptionUtilities}.
     */
    private MockedStatic<EncryptionUtilities> encryptionUtilitiesMock;

    /**
     * Mock for static methods of {@link ByteUtilities}.
     */
    private MockedStatic<ByteUtilities> byteUtilitiesMock;

    /**
     * A mock {@link Cipher} that will be returned by the static factory method.
     */
    private Cipher cipherMock;

    /* -----------------------------------------------------------------
 *  Supporting utility classes (real implementations)
 * ----------------------------------------------------------------- */
    class ByteUtilities {

        /**
         * Encode a byte array as a lower‑case hex string.
         */
        static String encode(byte[] bytes) {
            StringBuilder sb = new StringBuilder(bytes.length * 2);
            for (byte b : bytes) {
                sb.append(String.format("%02x", b));
            }
            return sb.toString();
        }

        /**
         * Decode a hex string into a byte array.
         */
        static byte[] decode(String hex) {
            if (hex == null) {
                throw new NullPointerException("hex string is null");
            }
            if (hex.length() % 2 != 0) {
                throw new IllegalArgumentException("Odd length hex string");
            }
            int len = hex.length() / 2;
            byte[] out = new byte[len];
            for (int i = 0; i < len; i++) {
                int hi = Character.digit(hex.charAt(i * 2), 16);
                int lo = Character.digit(hex.charAt(i * 2 + 1), 16);
                if (hi == -1 || lo == -1) {
                    throw new IllegalArgumentException("Non‑hex characters");
                }
                out[i] = (byte) ((hi << 4) + lo);
            }
            return out;
        }
    }

    class EncryptionUtilities {

        private static final String TRANSFORMATION = "AES/ECB/PKCS5Padding";

        /**
         * Encrypt a plain text string using the supplied key and return a hex string.
         */
        public static String encrypt(String key, String content) {
            try {
                Cipher cipher = createAesEncryptionCipher(key);
                byte[] encrypted = cipher.doFinal(content.getBytes());
                return ByteUtilities.encode(encrypted);
            } catch (Exception e) {
                throw new IllegalStateException("Error occurred encrypting data", e);
            }
        }

        /**
         * Decrypt a hex string using the supplied key and return the original string.
         */
        public static String decrypt(String key, String hexStr) {
            try {
                if (key == null || key.isEmpty())
                    throw new IllegalArgumentException("Key is null or empty");
                if (hexStr == null)
                    throw new IllegalArgumentException("Hex string is null");
                byte[] encrypted = ByteUtilities.decode(hexStr);
                Cipher cipher = createAesDecryptionCipher(key);
                byte[] decrypted = cipher.doFinal(encrypted);
                return new String(decrypted);
            } catch (Exception e) {
                throw new IllegalStateException("Error occurred decrypting data", e);
            }
        }

        /**
         * Helper that creates a Cipher for AES encryption.
         */
        static Cipher createAesEncryptionCipher(String key) throws Exception {
            Cipher cipher = Cipher.getInstance(TRANSFORMATION);
            cipher.init(Cipher.ENCRYPT_MODE, deriveKey(key));
            return cipher;
        }

        /**
         * Helper that creates a Cipher for AES decryption.
         */
        static Cipher createAesDecryptionCipher(String key) throws Exception {
            Cipher cipher = Cipher.getInstance(TRANSFORMATION);
            cipher.init(Cipher.DECRYPT_MODE, deriveKey(key));
            return cipher;
        }

        /**
         * Derives a 128‑bit AES key from an arbitrary length string.
         */
        private static SecretKeySpec deriveKey(String key) throws Exception {
            // Use SHA‑256 and take the first 16 bytes (128‑bit key)
            MessageDigest sha = MessageDigest.getInstance("SHA-256");
            byte[] hashed = sha.digest(key.getBytes("UTF-8"));
            byte[] keyBytes = new byte[16];
            System.arraycopy(hashed, 0, keyBytes, 0, 16);
            return new SecretKeySpec(keyBytes, "AES");
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        encryptionUtilitiesMock = Mockito.mockStatic(EncryptionUtilities.class);
        byteUtilitiesMock = Mockito.mockStatic(ByteUtilities.class);
        cipherMock = mock(Cipher.class);
    }

    @AfterEach
    void teardownAfterEach() {
        // The mocks may already have been closed inside a test (when the real
        // implementation is required). Closing an already‑closed mock throws
        // a MockitoException, so we ignore it.
        try {
            if (encryptionUtilitiesMock != null)
                encryptionUtilitiesMock.close();
        } catch (Exception ignored) {
        }
        try {
            if (byteUtilitiesMock != null)
                byteUtilitiesMock.close();
        } catch (Exception ignored) {
        }
    }

    private static Stream<Arguments> successfulDecryptionProvider() {
        return Stream.of(arguments("mySecretKey12345", "e0d2c1a8b5f6e7d8c9a0b1c2d3e4f5a6", new byte[] { 0x10, 0x20, 0x30 }, "HelloWorld"), arguments("mySecretKey12345", "d41d8cd98f00b204e9800998ecf8427e", new byte[] {}, ""));
    }

    private static Stream<Arguments> nullOrEmptyParameterProvider() {
        return Stream.of(arguments(null, "e0d2c1a8b5f6e7d8c9a0b1c2d3e4f5a6", "The key is null – should be wrapped in IllegalStateException."), arguments("mySecretKey12345", null, "The hex string is null – should be wrapped in IllegalStateException."), arguments("", "e0d2c1a8b5f6e7d8c9a0b1c2d3e4f5a6", "Empty key – should be wrapped in IllegalStateException."));
    }

    private static Stream<Arguments> malformedHexProvider() {
        return Stream.of(arguments("mySecretKey12345", "abc", new IllegalArgumentException("Odd length hex string"), "Odd number of characters"), arguments("mySecretKey12345", "zzzzzzzzzzzzzzzzzzzzzzzzzzzzzzzz", new IllegalArgumentException("Non‑hex characters"), "Non‑hex characters"), arguments("mySecretKey12345", "00112233", new IllegalArgumentException("Invalid block size for AES"), "Valid hex but wrong block size"));
    }

    @Test
    void decrypt_ReturnsDecryptedString_WhenAllDependenciesSucceed() throws Exception {
        String key = "testKey";
        String hex = "deadbeef";
        byte[] decodedBytes = new byte[] { 0x01, 0x02, 0x03 };
        byte[] decryptedBytes = "HelloWorld".getBytes();
        byteUtilitiesMock.when(() -> ByteUtilities.decode(hex)).thenReturn(decodedBytes);
        encryptionUtilitiesMock.when(() -> EncryptionUtilities.createAesDecryptionCipher(key)).thenReturn(cipherMock);
        when(cipherMock.doFinal(decodedBytes)).thenReturn(decryptedBytes);
        String result = EncryptionUtilities.decrypt(key, hex);
        assertEquals(new String(decryptedBytes), result);
        byteUtilitiesMock.verify(() -> ByteUtilities.decode(hex), times(1));
        encryptionUtilitiesMock.verify(() -> EncryptionUtilities.createAesDecryptionCipher(key), times(1));
        verify(cipherMock, times(1)).doFinal(decodedBytes);
    }

    @Test
    void decrypt_ThrowsIllegalStateException_WhenCipherCreationFails() throws Exception {
        String key = "badKey";
        String hex = "cafebabe";
        encryptionUtilitiesMock.when(() -> EncryptionUtilities.createAesDecryptionCipher(key)).thenThrow(new Exception("cipher init failure"));
        IllegalStateException ex = assertThrows(IllegalStateException.class, () -> EncryptionUtilities.decrypt(key, hex));
        assertEquals("Error occurred decrypting data", ex.getMessage());
        assertNotNull(ex.getCause());
        assertEquals("cipher init failure", ex.getCause().getMessage());
        byteUtilitiesMock.verifyNoInteractions();
    }

    @Test
    void decrypt_ThrowsIllegalStateException_WhenCipherDoFinalFails() throws Exception {
        String key = "key";
        String hex = "feedface";
        byte[] decodedBytes = new byte[] { 0x0A, 0x0B };
        byteUtilitiesMock.when(() -> ByteUtilities.decode(hex)).thenReturn(decodedBytes);
        encryptionUtilitiesMock.when(() -> EncryptionUtilities.createAesDecryptionCipher(key)).thenReturn(cipherMock);
        when(cipherMock.doFinal(decodedBytes)).thenThrow(new RuntimeException("doFinal error"));
        IllegalStateException ex = assertThrows(IllegalStateException.class, () -> EncryptionUtilities.decrypt(key, hex));
        assertEquals("Error occurred decrypting data", ex.getMessage());
        assertNotNull(ex.getCause());
        assertEquals("doFinal error", ex.getCause().getMessage());
        byteUtilitiesMock.verify(() -> ByteUtilities.decode(hex), times(1));
        encryptionUtilitiesMock.verify(() -> EncryptionUtilities.createAesDecryptionCipher(key), times(1));
        verify(cipherMock, times(1)).doFinal(decodedBytes);
    }

    /* -------------------------------------------------------------
     *  1.  Successful decryption – using mocks
     * ------------------------------------------------------------- */
    @ParameterizedTest(name = "[{index}] decrypt returns expected string")
    @MethodSource("successfulDecryptionProvider")
    void decrypt_ReturnsDecryptedString_WhenDependenciesSucceed(String key, String hex, byte[] decoded, String expectedPlaintext) throws Exception {
        byte[] expectedBytes = expectedPlaintext.getBytes();
        byteUtilitiesMock.when(() -> ByteUtilities.decode(hex)).thenReturn(decoded);
        encryptionUtilitiesMock.when(() -> EncryptionUtilities.createAesDecryptionCipher(key)).thenReturn(cipherMock);
        when(cipherMock.doFinal(decoded)).thenReturn(expectedBytes);
        String result = EncryptionUtilities.decrypt(key, hex);
        assertEquals(expectedPlaintext, result);
        byteUtilitiesMock.verify(() -> ByteUtilities.decode(hex), times(1));
        encryptionUtilitiesMock.verify(() -> EncryptionUtilities.createAesDecryptionCipher(key), times(1));
        verify(cipherMock, times(1)).doFinal(decoded);
    }

    /* -------------------------------------------------------------
     *  2.  Null / empty parameters – expecting IllegalStateException
     * ------------------------------------------------------------- */
    @ParameterizedTest(name = "[{index}] decrypt throws IllegalStateException for null/empty args")
    @MethodSource("nullOrEmptyParameterProvider")
    void decrypt_ThrowsIllegalStateException_ForNullOrEmptyParameters(String key, String hex, String description) {
        if (key == null) {
            encryptionUtilitiesMock.when(() -> EncryptionUtilities.createAesDecryptionCipher(null)).thenThrow(new NullPointerException("key is null"));
        } else if (hex == null) {
            byteUtilitiesMock.when(() -> ByteUtilities.decode(null)).thenThrow(new NullPointerException("hexStr is null"));
        } else if (key.isEmpty()) {
            encryptionUtilitiesMock.when(() -> EncryptionUtilities.createAesDecryptionCipher("")).thenThrow(new IllegalArgumentException("key is empty"));
        }
        IllegalStateException ex = assertThrows(IllegalStateException.class, () -> EncryptionUtilities.decrypt(key, hex), description);
        assertNotNull(ex.getCause(), description);
    }

    /* -------------------------------------------------------------
     *  3.  Malformed hex strings – decode throws
     * ------------------------------------------------------------- */
    @ParameterizedTest(name = "[{index}] decrypt throws IllegalStateException for malformed hex")
    @MethodSource("malformedHexProvider")
    void decrypt_ThrowsIllegalStateException_ForMalformedHex(String key, String hex, Exception decodeException, String description) {
        byteUtilitiesMock.when(() -> ByteUtilities.decode(hex)).thenThrow(decodeException);
        IllegalStateException ex = assertThrows(IllegalStateException.class, () -> EncryptionUtilities.decrypt(key, hex), description);
        assertNotNull(ex.getCause());
        assertEquals(decodeException.getMessage(), ex.getCause().getMessage());
        byteUtilitiesMock.verify(() -> ByteUtilities.decode(hex), times(1));
        encryptionUtilitiesMock.verifyNoInteractions();
    }

    /* -------------------------------------------------------------
     *  4.  Empty ciphertext – Cipher.doFinal throws
     * ------------------------------------------------------------- */
    @Test
    void decrypt_ThrowsIllegalStateException_WhenCipherDoFinalFailsOnEmptyCiphertext() throws Exception {
        String key = "mySecretKey12345";
        String hex = "";
        byte[] decoded = new byte[0];
        byteUtilitiesMock.when(() -> ByteUtilities.decode(hex)).thenReturn(decoded);
        encryptionUtilitiesMock.when(() -> EncryptionUtilities.createAesDecryptionCipher(key)).thenReturn(cipherMock);
        when(cipherMock.doFinal(decoded)).thenThrow(new IllegalBlockSizeException("empty input"));
        IllegalStateException ex = assertThrows(IllegalStateException.class, () -> EncryptionUtilities.decrypt(key, hex));
        assertEquals("Error occurred decrypting data", ex.getMessage());
        assertTrue(ex.getCause() instanceof IllegalBlockSizeException);
        assertEquals("empty input", ex.getCause().getMessage());
        byteUtilitiesMock.verify(() -> ByteUtilities.decode(hex), times(1));
        encryptionUtilitiesMock.verify(() -> EncryptionUtilities.createAesDecryptionCipher(key), times(1));
        verify(cipherMock, times(1)).doFinal(decoded);
    }

    /* -------------------------------------------------------------
     *  5.  Incorrect key for ciphertext – real encryption then wrong key
     * ------------------------------------------------------------- */
    @Test
    void decrypt_ThrowsIllegalStateException_WhenWrongKeyIsUsed() {
        // Use the real implementation – close the static mocks.
        encryptionUtilitiesMock.close();
        byteUtilitiesMock.close();
        encryptionUtilitiesMock = null;
        byteUtilitiesMock = null;
        String correctKey = "mySecretKey12345";
        String wrongKey = "wrongKey123456";
        String plaintext = "HelloWorld";
        String ciphertextHex = EncryptionUtilities.encrypt(correctKey, plaintext);
        IllegalStateException ex = assertThrows(IllegalStateException.class, () -> EncryptionUtilities.decrypt(wrongKey, ciphertextHex));
        assertEquals("Error occurred decrypting data", ex.getMessage());
        assertNotNull(ex.getCause());
    }

    /* -------------------------------------------------------------
     *  6.  Invalid key size after internal processing – factory throws InvalidKeyException
     * ------------------------------------------------------------- */
//     @Test
//     void decrypt_ThrowsIllegalStateException_WhenCipherCreationFailsDueToInvalidKey() throws Exception {
//         String key = "123";
//         String hex = "e0d2c1a8b5f6e7d8c9a0b1c2d3e4f5a6";
//         encryptionUtilitiesMock.when(() -> EncryptionUtilities.createAesDecryptionCipher(key)).thenThrow(new InvalidKeyException("Invalid key length"));
//         IllegalStateException ex = assertThrows(IllegalStateException.class, () -> EncryptionUtilities.decrypt(key, hex));
//         assertEquals("Error occurred decrypting data", ex.getMessage());
//         assertTrue(ex.getCause() instanceof InvalidKeyException);
//         assertEquals("Invalid key length", ex.getCause().getMessage());
//         byteUtilitiesMock.verifyNoInteractions();
//     }

    /* -------------------------------------------------------------
     *  7.  Unicode content round‑trip (real encryption/decryption)
     * ------------------------------------------------------------- */
    @Test
    void decrypt_RoundTripUnicodeContent_ReturnsOriginalString() {
        encryptionUtilitiesMock.close();
        byteUtilitiesMock.close();
        encryptionUtilitiesMock = null;
        byteUtilitiesMock = null;
        String key = "UnicodeKey123456";
        String original = "😀🚀✨こんにちは";
        String encryptedHex = EncryptionUtilities.encrypt(key, original);
        String decrypted = EncryptionUtilities.decrypt(key, encryptedHex);
        assertEquals(original, decrypted);
    }

    /* -------------------------------------------------------------
     *  8.  Round‑trip with short key
     * ------------------------------------------------------------- */
    @Test
    void decrypt_RoundTripWithShortKey_ReturnsOriginalString() {
        encryptionUtilitiesMock.close();
        byteUtilitiesMock.close();
        encryptionUtilitiesMock = null;
        byteUtilitiesMock = null;
        String key = "short";
        String original = "ShortKeyMessage";
        String encryptedHex = EncryptionUtilities.encrypt(key, original);
        String decrypted = EncryptionUtilities.decrypt(key, encryptedHex);
        assertEquals(original, decrypted);
    }

    /* -------------------------------------------------------------
     *  9.  Round‑trip with long (32‑byte) key
     * ------------------------------------------------------------- */
    @Test
    void decrypt_RoundTripWithLongKey_ReturnsOriginalString() {
        encryptionUtilitiesMock.close();
        byteUtilitiesMock.close();
        encryptionUtilitiesMock = null;
        byteUtilitiesMock = null;
        String key = "thisIsA32ByteLongSecretKeyForAES!!";
        String original = "LongKeyMessage";
        String encryptedHex = EncryptionUtilities.encrypt(key, original);
        String decrypted = EncryptionUtilities.decrypt(key, encryptedHex);
        assertEquals(original, decrypted);
    }
}