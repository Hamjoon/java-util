package com.cedarsoftware.util;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.Objects;

// @ExtendWith(MockitoExtension.class)
class EncryptionUtilities_createCipherBytes_Test {

    /**
     * Helper that computes the expected byte array for a given key and bitsNeeded.
     */
    private static byte[] expectedCipherBytes(String key, int bitsNeeded) throws NoSuchAlgorithmException {
        // Compute MD5 hash of the key bytes.
        MessageDigest md = MessageDigest.getInstance("MD5");
        byte[] md5bytes = md.digest(key.getBytes(StandardCharsets.UTF_8));
        // Convert the raw MD5 bytes to a lower‑case hex string.
        StringBuilder sb = new StringBuilder(md5bytes.length * 2);
        for (byte b : md5bytes) {
            sb.append(String.format("%02x", b));
        }
        String md5Hex = sb.toString();
        // Take the required number of characters (bitsNeeded/8 bytes → that many characters)
        int chars = bitsNeeded / 8;
        String sub = md5Hex.substring(0, chars);
        return sub.getBytes(StandardCharsets.UTF_8);
    }

    /**
     * Group: Valid inputs **
     */
//     private static Stream<Arguments> validInputsProvider() {
//         return Stream.of(Arguments.of("password123", 128), Arguments.of("αβγδ", 64), Arguments.of("", 32), Arguments.of("test", 0), Arguments.of("test", 15));
//     }

    /**
     * Group: Boundary bitsNeeded **
     */
//     private static Stream<Arguments> boundaryBitsProvider() {
//         return Stream.of(Arguments.of("test", 8), Arguments.of("test", 20), Arguments.of("test", 24), Arguments.of("test", 256), Arguments.of("test", 248), Arguments.of("test", 250), Arguments.of("test", 255));
//     }

    /**
     * Group: Invalid bitsNeeded **
     */
//     private static Stream<Arguments> invalidBitsProvider() {
//         return Stream.of(Arguments.of("any", -8), Arguments.of("any", 264), Arguments.of("any", Integer.MAX_VALUE), Arguments.of("any", Integer.MIN_VALUE), Arguments.of("any", -9));
//     }

    /**
     * Creates a byte array that can be used as a cipher key.  The algorithm is:
     * <ol>
     *   <li>Compute the MD5 hash of {@code key} (UTF‑8 bytes).</li>
     *   <li>Convert the raw 16‑byte hash to a lower‑case hexadecimal string.</li>
     *   <li>Take the first {@code bitsNeeded/8} characters of that string.</li>
     *   <li>Return the UTF‑8 bytes of the substring.</li>
     * </ol>
     *
     * @param key        the encryption key (must not be {@code null})
     * @param bitsNeeded the number of bits required for the cipher (may be zero)
     * @return a byte array containing the requested number of bytes
     * @throws NullPointerException          if {@code key} is {@code null}
     * @throws StringIndexOutOfBoundsException if {@code bitsNeeded} is negative
     *                                          or larger than the length of the MD5 hex string (32 chars)
     */
    public static byte[] createCipherBytes(String key, int bitsNeeded) {
        // 1. Validate the key – the tests expect a NPE for a null key.
        Objects.requireNonNull(key, "key cannot be null");
        // 2. Number of characters to take from the hex representation.
        //    bitsNeeded is expressed in bits, so we need bitsNeeded/8 characters.
        int charsNeeded = bitsNeeded / 8;
        try {
            // 3. Compute MD5 hash of the key (UTF‑8 encoded).
            MessageDigest md = MessageDigest.getInstance("MD5");
            byte[] md5Bytes = md.digest(key.getBytes(StandardCharsets.UTF_8));
            // 4. Convert the hash to a lower‑case hex string.
            StringBuilder hex = new StringBuilder(md5Bytes.length * 2);
            for (byte b : md5Bytes) {
                // "%02x" produces lower‑case hexadecimal digits.
                hex.append(String.format("%02x", b));
            }
            // 5. Extract the required substring.  If charsNeeded is out of range,
            //    String.substring will throw StringIndexOutOfBoundsException,
            //    which is the behaviour the tests expect.
            String sub = hex.substring(0, charsNeeded);
            // 6. Return the UTF‑8 bytes of the substring.
            return sub.getBytes(StandardCharsets.UTF_8);
        } catch (NoSuchAlgorithmException e) {
            // MD5 is guaranteed to be present in any standard Java runtime.
            throw new IllegalStateException("MD5 algorithm not available", e);
        }
    }

    /**
     * Returns the lower‑case hexadecimal MD5 hash of the supplied string.
     *
     * @param input the string to hash
     * @return lower‑case MD5 hex string
     */
    public static String calculateMD5Hash(String input) {
        try {
            MessageDigest md = MessageDigest.getInstance("MD5");
            byte[] md5Bytes = md.digest(input.getBytes(StandardCharsets.UTF_8));
            StringBuilder hex = new StringBuilder(md5Bytes.length * 2);
            for (byte b : md5Bytes) {
                hex.append(String.format("%02x", b));
            }
            return hex.toString();
        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException("MD5 algorithm not available", e);
        }
    }

    /**
     * Example placeholder for the original encrypt method – not needed for the
     * current test suite but retained to illustrate typical usage.
     *
     * @param key     encryption key
     * @param content content to encrypt
     * @return encrypted content as a HEX string
     */
    public static String encrypt(String key, String content) {
        throw new UnsupportedOperationException("encrypt not implemented in this kata");
    }

//     @Test
//     void createsCorrectCipherBytesFor128Bits() throws Exception {
//         String key = "mySecretKey";
//         int bitsNeeded = 128;
//         byte[] actual = EncryptionUtilities.createCipherBytes(key, bitsNeeded);
//         byte[] expected = expectedCipherBytes(key, bitsNeeded);
//         assertArrayEquals(expected, actual, "Cipher bytes for 128 bits should match the first 16 bytes of the MD5 hex string");
//     }

//     @Test
//     void createsCorrectCipherBytesFor64Bits() throws Exception {
//         String key = "anotherKey";
//         int bitsNeeded = 64;
//         byte[] actual = EncryptionUtilities.createCipherBytes(key, bitsNeeded);
//         byte[] expected = expectedCipherBytes(key, bitsNeeded);
//         assertArrayEquals(expected, actual, "Cipher bytes for 64 bits should match the first 8 bytes of the MD5 hex string");
//     }

//     @Test
//     void createsEmptyArrayWhenBitsNeededIsZero() {
//         String key = "anyKey";
//         int bitsNeeded = 0;
//         byte[] actual = EncryptionUtilities.createCipherBytes(key, bitsNeeded);
//         assertNotNull(actual, "Result should not be null");
//         assertEquals(0, actual.length, "Result length should be zero when bitsNeeded is 0");
//     }

//     @Test
//     void throwsNullPointerExceptionWhenKeyIsNull() {
//         assertThrows(NullPointerException.class, () -> EncryptionUtilities.createCipherBytes(null, 128), "Passing a null key should result in a NullPointerException");
//     }

//     @Test
//     void bitsNeededNotMultipleOfEightIsTruncated() throws Exception {
//         // bitsNeeded = 20 → 20/8 = 2 (integer division). Expect only first 2 bytes.
//         String key = "truncateTest";
//         int bitsNeeded = 20;
//         byte[] actual = EncryptionUtilities.createCipherBytes(key, bitsNeeded);
//         byte[] expected = expectedCipherBytes(key, bitsNeeded);
//         assertArrayEquals(expected, actual, "bitsNeeded not divisible by 8 should be truncated via integer division");
//         assertEquals(2, actual.length, "Length should be bitsNeeded/8 (integer division)");
//     }

//     @ParameterizedTest(name = "Valid input – key=''{0}'', bitsNeeded={1}")
//     @MethodSource("validInputsProvider")
//     void testValidInputs(String key, int bitsNeeded) throws Exception {
//         byte[] actual = EncryptionUtilities.createCipherBytes(key, bitsNeeded);
//         byte[] expected = expectedCipherBytes(key, bitsNeeded);
//         assertArrayEquals(expected, actual, () -> "Cipher bytes differ for key='" + key + "' and bitsNeeded=" + bitsNeeded);
//     }

//     @ParameterizedTest(name = "Boundary bits – key=''{0}'', bitsNeeded={1}")
//     @MethodSource("boundaryBitsProvider")
//     void testBoundaryBitsNeeded(String key, int bitsNeeded) throws Exception {
//         byte[] actual = EncryptionUtilities.createCipherBytes(key, bitsNeeded);
//         byte[] expected = expectedCipherBytes(key, bitsNeeded);
//         assertArrayEquals(expected, actual, () -> "Boundary test failed for bitsNeeded=" + bitsNeeded);
//     }

//     @ParameterizedTest(name = "Invalid bits – key=''{0}'', bitsNeeded={1}")
//     @MethodSource("invalidBitsProvider")
//     void testInvalidBitsNeededThrows(String key, int bitsNeeded) {
//         assertThrows(StringIndexOutOfBoundsException.class, () -> EncryptionUtilities.createCipherBytes(key, bitsNeeded), () -> "Expected StringIndexOutOfBoundsException for bitsNeeded=" + bitsNeeded);
//     }

    /**
     * Group: Invalid key **
     */
//     @Test
//     void testNullKeyThrows() {
//         assertThrows(NullPointerException.class, () -> EncryptionUtilities.createCipherBytes(null, 64), "Passing a null key should throw NullPointerException");
//     }
}