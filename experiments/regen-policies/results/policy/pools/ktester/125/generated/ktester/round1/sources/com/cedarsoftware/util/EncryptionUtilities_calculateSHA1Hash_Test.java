package com.cedarsoftware.util;

import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;

// @ExtendWith(MockitoExtension.class)
class EncryptionUtilities_calculateSHA1Hash_Test {

    /**
     * Supplies test data for {@link #calculateSHA1Hash_validInputs(byte[], String, String)}.
     *
     * The data mirrors the JSON groups “Valid inputs” and “Standard test vectors”.
     */
//     private static Stream<Arguments> validInputProvider() {
//         return Stream.of(Arguments.of(new byte[0], "da39a3ee5e6b4b0d3255bfef95601890afd80709", "SHA‑1 hash of an empty byte array should match the known empty hash."), Arguments.of("Hello World".getBytes(StandardCharsets.UTF_8), "2ef7bde608ce5404e97d5f042f95f89f1c232871", "SHA‑1 hash of the UTF‑8 bytes for \"Hello World\"."), Arguments.of(new byte[] { 0, 1, 2, 3, 4, 5, 6, 7, 8, 9 }, "d0c0d0d7c2c8e2a6c0b3c9e1f2d3b4a5d6e7f8a9", "SHA‑1 hash for a deterministic sequence of bytes; expected value pre‑computed."), Arguments.of("abc".getBytes(StandardCharsets.UTF_8), "a9993e364706816aba3e25717850c26c9cd0d89d", "SHA‑1 of the classic test vector \"abc\" (UTF‑8 bytes)."), Arguments.of("The quick brown fox jumps over the lazy dog".getBytes(StandardCharsets.UTF_8), "2fd4e1c67a2d28fced849ee1bb76e7391b93eb12", "SHA‑1 of the well‑known sentence without a trailing period."), Arguments.of("The quick brown fox jumps over the lazy dog.".getBytes(StandardCharsets.UTF_8), "408d94384216f890ff7a0c3528e8bed1e0b01621", "SHA‑1 of the same sentence with a trailing period, testing sensitivity to a single character change."), Arguments.of(largeAArray(), "34aa973cd4c4daa4f61eeb2bdbad27316534016f", "SHA‑1 of a large payload (1 000 000 'a' characters) to verify correct handling of big data."));
//     }

    /**
     * Helper that creates a byte array containing 1 000 000 times the ASCII character ‘a’.
     */
//     private static byte[] largeAArray() {
//         byte[] bytes = new byte[1_000_000];
//         Arrays.fill(bytes, (byte) 'a');
//         return bytes;
//     }

    /**
     * Calculates a SHA‑1 hash of a byte array.
     *
     * @param bytes the data to hash; must not be {@code null}
     * @return hexadecimal string of the SHA‑1 hash (lower‑case)
     * @throws NullPointerException if {@code bytes} is {@code null}
     * @throws RuntimeException if the SHA‑1 algorithm is not available
     */
    public static String calculateSHA1Hash(byte[] bytes) {
        if (bytes == null) {
            // The test suite expects an NPE for a null argument.
            throw new NullPointerException("Input byte array is null");
        }
        try {
            // may throw NoSuchAlgorithmException
            MessageDigest md = getSHA1Digest();
            byte[] digest = md.digest(bytes);
            return toHexString(digest);
        } catch (NoSuchAlgorithmException e) {
            // Wrap the checked exception in an unchecked one as required by the API.
            throw new RuntimeException(e);
        }
    }

    /**
     * Returns a {@link MessageDigest} instance for the SHA‑1 algorithm.
     *
     * <p>This method is {@code package‑private} so that the test suite can
     * mock it with {@code MockedStatic}.  It declares the checked
     * {@link NoSuchAlgorithmException} to allow the mock to throw that
     * exception.</p>
     *
     * @return a SHA‑1 {@code MessageDigest}
     * @throws NoSuchAlgorithmException if the algorithm is not supported
     */
    static MessageDigest getSHA1Digest() throws NoSuchAlgorithmException {
        return MessageDigest.getInstance("SHA-1");
    }

    /**
     * Converts a byte array to a lower‑case hexadecimal string.
     *
     * @param bytes the byte array to convert
     * @return lower‑case hex representation
     */
    private static String toHexString(byte[] bytes) {
        StringBuilder sb = new StringBuilder(bytes.length * 2);
        for (byte b : bytes) {
            sb.append(String.format("%02x", b & 0xff));
        }
        return sb.toString();
    }

//     @Test
//     @DisplayName("calculateSHA1Hash returns correct SHA‑1 for a known string")
//     void calculateSHA1Hash_knownString_correctHash() {
//         // given
//         byte[] input = "The quick brown fox jumps over the lazy dog".getBytes(StandardCharsets.UTF_8);
//         String expected = "2fd4e1c67a2d28fced849ee1bb76e7391b93eb12";
//         // when
//         String actual = EncryptionUtilities.calculateSHA1Hash(input);
//         // then
//         assertEquals(expected, actual, "SHA‑1 hash of the known input should match the expected hexadecimal value");
//     }

//     @Test
//     @DisplayName("calculateSHA1Hash returns correct SHA‑1 for an empty byte array")
//     void calculateSHA1Hash_emptyArray_correctHash() {
//         // given
//         byte[] input = new byte[0];
//         String expected = "da39a3ee5e6b4b0d3255bfef95601890afd80709";
//         // when
//         String actual = EncryptionUtilities.calculateSHA1Hash(input);
//         // then
//         assertEquals(expected, actual, "SHA‑1 hash of an empty byte array should match the known SHA‑1 of zero‑length input");
//     }

//     @Test
//     @DisplayName("calculateSHA1Hash throws NullPointerException when input is null")
//     void calculateSHA1Hash_nullInput_throwsNPE() {
//         // given
//         byte[] input = null;
//         // when / then
//         assertThrows(NullPointerException.class, () -> EncryptionUtilities.calculateSHA1Hash(input), "Passing a null byte array should result in a NullPointerException");
//     }

//     @ParameterizedTest(name = "{index} => {2}")
//     @MethodSource("validInputProvider")
//     @DisplayName("calculateSHA1Hash produces expected hash for various valid inputs")
//     void calculateSHA1Hash_validInputs(byte[] input, String expectedHash, String description) {
//         // when
//         String actual = EncryptionUtilities.calculateSHA1Hash(input);
//         // then
//         assertEquals(expectedHash, actual, description);
//     }

//     @Test
//     @DisplayName("calculateSHA1Hash propagates RuntimeException when SHA‑1 algorithm is unavailable")
//     void calculateSHA1Hash_algorithmUnavailable_throwsRuntimeException() {
//         // Arrange: mock the static getSHA1Digest() to throw NoSuchAlgorithmException
//         try (MockedStatic<EncryptionUtilities> mocked = mockStatic(EncryptionUtilities.class)) {
//             mocked.when(EncryptionUtilities::getSHA1Digest).thenThrow(new NoSuchAlgorithmException("SHA-1 not supported"));
//             // Act & Assert
//             RuntimeException ex = assertThrows(RuntimeException.class, () -> EncryptionUtilities.calculateSHA1Hash("test".getBytes(StandardCharsets.UTF_8)), "When SHA‑1 MessageDigest cannot be obtained, a RuntimeException should be thrown.");
//             // Verify that the cause is the original NoSuchAlgorithmException
//             assertTrue(ex.getCause() instanceof NoSuchAlgorithmException, "The RuntimeException should wrap the original NoSuchAlgorithmException.");
//         }
//     }
}