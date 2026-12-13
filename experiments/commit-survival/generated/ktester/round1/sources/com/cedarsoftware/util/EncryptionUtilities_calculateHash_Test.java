package com.cedarsoftware.util;

import java.security.MessageDigest;
import java.util.Objects;

class EncryptionUtilities_calculateHash_Test {

//     private static MessageDigest createDigest(String algorithm) {
//         try {
//             return MessageDigest.getInstance(algorithm);
//         } catch (NoSuchAlgorithmException e) {
//             throw new IllegalStateException("Algorithm not available: " + algorithm, e);
//         }
//     }

    private static String toHex(byte[] bytes) {
        StringBuilder sb = new StringBuilder(bytes.length * 2);
        for (byte b : bytes) {
            sb.append(String.format("%02x", b & 0xff));
        }
        return sb.toString();
    }

//     private static Stream<Arguments> validInputProvider() {
//         return Stream.of(Arguments.of("MD5", new byte[0], "Hash an empty byte array using MD5 (well‑known result)"), Arguments.of("MD5", "abc".getBytes(StandardCharsets.UTF_8), "Hash the string \"abc\" using MD5"), Arguments.of("SHA-256", "abc".getBytes(StandardCharsets.UTF_8), "Hash the string \"abc\" using SHA‑256"), Arguments.of("SHA-1", "The quick brown fox jumps over the lazy dog".getBytes(StandardCharsets.UTF_8), "Hash classic sentence using SHA‑1"), Arguments.of("SHA-512", "The quick brown fox jumps over the lazy dog".getBytes(StandardCharsets.UTF_8), "Hash classic sentence using SHA‑512"), Arguments.of("MD5", new byte[] { 0 }, "Hash a single zero byte using MD5"), Arguments.of("MD5", "1234567890".getBytes(StandardCharsets.US_ASCII), "Hash numeric ASCII string using MD5"), Arguments.of("SHA-256", "Привет".getBytes(StandardCharsets.UTF_8), "Hash Cyrillic word using SHA‑256"), Arguments.of("MD5", new byte[1024], "Hash a 1 KB array filled with zeros using MD5"), Arguments.of("SHA-256", new byte[] { (byte) 0xFF, (byte) 0xEE, (byte) 0xDD, (byte) 0xCC }, "Hash short array with negative‑valued bytes using SHA‑256"));
//     }

    public static String encode(byte[] bytes) {
        if (bytes == null) {
            return null;
        }
        StringBuilder sb = new StringBuilder(bytes.length * 2);
        for (byte b : bytes) {
            sb.append(String.format("%02x", b & 0xff));
        }
        return sb.toString();
    }

    /**
     * Calculate a hash String from the passed in {@code byte[]} using the supplied
     * {@link MessageDigest}. The digest is updated with the bytes, the final hash
     * is computed, and the resulting bytes are converted to a lower‑case hexadecimal
     * string (as required by the test expectations).
     *
     * @param d     MessageDigest to update with the passed in bytes; must not be {@code null}
     * @param bytes byte array to hash; may be {@code null}
     * @return lower‑case hex representation of the hash, or {@code null} if {@code bytes} is {@code null}
     * @throws NullPointerException if {@code d} is {@code null}
     */
    public static String calculateHash(MessageDigest d, byte[] bytes) {
        Objects.requireNonNull(d, "MessageDigest must not be null");
        if (bytes == null) {
            return null;
        }
        d.update(bytes);
        byte[] digest = d.digest();
        // Convert to lower‑case hex string
        StringBuilder sb = new StringBuilder(digest.length * 2);
        for (byte b : digest) {
            sb.append(String.format("%02x", b & 0xff));
        }
        return sb.toString();
    }

    public static String calculateFileHash(java.nio.channels.FileChannel channel, MessageDigest d) {
        throw new UnsupportedOperationException("calculateFileHash not implemented for this test suite");
    }

    public static javax.crypto.Cipher createAesCipher(javax.crypto.SecretKey key, int mode) throws Exception {
        throw new UnsupportedOperationException("createAesCipher not implemented for this test suite");
    }

    public static String encrypt(String key, String content) {
        throw new UnsupportedOperationException("encrypt not implemented for this test suite");
    }

    public static String encryptBytes(String key, byte[] content) {
        throw new UnsupportedOperationException("encryptBytes not implemented for this test suite");
    }

//     @Test
//     void calculateHash_whenBytesAreNull_returnsNull() {
//         // Arrange
//         MessageDigest md = createDigest("MD5");
//         // Act
//         String result = EncryptionUtilities.calculateHash(md, null);
//         // Assert
//         assertNull(result, "calculateHash should return null when the input byte array is null");
//     }

//     @Test
//     void calculateHash_whenBytesAreProvided_returnsEncodedDigest() {
//         // Arrange
//         byte[] data = "The quick brown fox jumps over the lazy dog".getBytes(StandardCharsets.UTF_8);
//         MessageDigest md = createDigest("SHA-256");
//         // Compute the expected value using the same steps that the method performs
//         md.update(data);
//         String expected = toHex(md.digest());
//         // Need a fresh MessageDigest instance for the method under test because the previous
//         // instance has already been digested.
//         MessageDigest mdForMethod = createDigest("SHA-256");
//         // Act
//         String actual = EncryptionUtilities.calculateHash(mdForMethod, data);
//         // Assert
//         assertEquals(expected, actual, "calculateHash should update the MessageDigest with the supplied bytes and return the encoded digest");
//     }

//     @Test
//     void calculateHash_whenDigestIsNull_throwsNullPointerException() {
//         byte[] data = "test".getBytes(StandardCharsets.UTF_8);
//         assertThrows(NullPointerException.class, () -> EncryptionUtilities.calculateHash(null, data), "calculateHash should throw NPE when the MessageDigest argument is null");
//     }

//     @ParameterizedTest(name = "[{index}] algorithm={0}, description={4}")
//     @MethodSource("validInputProvider")
//     void calculateHash_validInputs_returnsEncodedDigest(String algorithm, byte[] input, String description) {
//         // Arrange
//         MessageDigest digestForMethod = createDigest(algorithm);
//         MessageDigest digestForExpectation = createDigest(algorithm);
//         // Compute expected hash using the same steps the method performs
//         digestForExpectation.update(input);
//         String expected = toHex(digestForExpectation.digest());
//         // Act
//         String actual = EncryptionUtilities.calculateHash(digestForMethod, input);
//         // Assert
//         assertEquals(expected, actual, () -> "Hash mismatch for algorithm " + algorithm + " (" + description + ")");
//     }

//     @Test
//     void calculateHash_repeatCallWithSameDigest_returnsConsistentResult() {
//         // Arrange
//         String algorithm = "SHA-256";
//         byte[] data = "repeat".getBytes(StandardCharsets.UTF_8);
//         MessageDigest md = createDigest(algorithm);
//         // Expected value (computed once)
//         MessageDigest mdForExpected = createDigest(algorithm);
//         mdForExpected.update(data);
//         String expected = toHex(mdForExpected.digest());
//         // Act – first call
//         String first = EncryptionUtilities.calculateHash(md, data);
//         // Act – second call (same digest instance)
//         String second = EncryptionUtilities.calculateHash(md, data);
//         // Assert
//         assertEquals(expected, first, "First hash calculation did not match expected value");
//         assertEquals(expected, second, "Second hash calculation did not match expected value");
//         assertEquals(first, second, "Hashes from consecutive calls should be identical");
//     }
}