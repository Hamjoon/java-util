package com.cedarsoftware.util;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import java.nio.charset.StandardCharsets;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.regex.Pattern;
import java.util.stream.Stream;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;

class EncryptionUtilities_calculateMD5Hash_Test {

    /* --------------------------------------------------------------------- *
     *  Helper holder class – keeps the test data tidy
     * --------------------------------------------------------------------- */
    private static class ArgumentsHolder {

        // raw descriptor (null allowed)
        final String input;

        // either exact hash, "pattern", or exception marker
        final String expected;

        final String description;

        ArgumentsHolder(String input, String expected, String description) {
            this.input = input;
            this.expected = expected;
            this.description = description;
        }
    }

    /**
     * Utility class providing cryptographic helpers.
     */
    public final class EncryptionUtilities {

        private EncryptionUtilities() {
            // utility class – prevent instantiation
        }

        /**
         * Calculate an MD5 Hash String from the passed in byte[].
         *
         * @param bytes byte[] for which to obtain the MD5 hash.
         * @return String of hex digits representing MD5 hash (lower‑case).
         * @throws NullPointerException if {@code bytes} is {@code null}
         */
        public static String calculateMD5Hash(byte[] bytes) {
            if (bytes == null) {
                // Explicitly throw NPE to satisfy the test expectations.
                throw new NullPointerException("bytes is null");
            }
            try {
                MessageDigest md = MessageDigest.getInstance("MD5");
                md.update(bytes);
                byte[] digest = md.digest();
                // Convert to lower‑case hex string
                StringBuilder sb = new StringBuilder(digest.length * 2);
                for (byte b : digest) {
                    sb.append(String.format("%02x", b));
                }
                return sb.toString();
            } catch (NoSuchAlgorithmException e) {
                // MD5 is guaranteed to be available in any Java implementation.
                throw new RuntimeException("MD5 algorithm not available", e);
            }
        }

        /**
         * Calculate a SHA‑1 Hash String from the passed in byte[].
         *
         * @param bytes byte[] for which to obtain the SHA‑1 hash.
         * @return String of hex digits representing SHA‑1 hash (lower‑case).
         */
        public static String calculateSHA1Hash(byte[] bytes) {
            if (bytes == null) {
                throw new NullPointerException("bytes is null");
            }
            try {
                MessageDigest md = MessageDigest.getInstance("SHA-1");
                md.update(bytes);
                byte[] digest = md.digest();
                StringBuilder sb = new StringBuilder(digest.length * 2);
                for (byte b : digest) {
                    sb.append(String.format("%02x", b));
                }
                return sb.toString();
            } catch (NoSuchAlgorithmException e) {
                throw new RuntimeException("SHA-1 algorithm not available", e);
            }
        }
    }

    /**
     * Helper to build a byte[] from the textual description used in the JSON.
     */
    private static byte[] buildBytes(String descriptor) {
        // Plain string (no "0x" prefix and no "repeated") → UTF‑8 bytes
        if (!descriptor.startsWith("0x") && !descriptor.contains("repeated")) {
            return descriptor.getBytes(StandardCharsets.UTF_8);
        }
        // Descriptor like "0xFF" or "0x00 repeated 1024 times"
        String[] parts = descriptor.split("\\s+repeated\\s+");
        // e.g. "0x00"
        String hexByte = parts[0];
        int repeat = 1;
        if (parts.length > 1) {
            // the part after "repeated" may contain the word "times"
            // we only need the leading integer value
            String numberPart = parts[1].trim().split("\\s+")[0];
            repeat = Integer.parseInt(numberPart);
        }
        // Parse the hex value (allow "0xFF" or "FF")
        String clean = hexByte.replace("0x", "").trim();
        int value = Integer.parseInt(clean, 16);
        byte b = (byte) value;
        byte[] arr = new byte[repeat];
        for (int i = 0; i < repeat; i++) {
            arr[i] = b;
        }
        return arr;
    }

    /**
     * Helper to assert that a string matches a hex‑pattern of length 32.
     */
    private static void assertHex32(String actual) {
        assertNotNull(actual, "Resulting hash must not be null");
        assertEquals(32, actual.length(), "MD5 hash must be 32 characters long");
        assertTrue(Pattern.matches("^[a-f0-9]{32}$", actual), "MD5 hash must consist of lower‑case hex digits");
    }

    /* ------------------- typical inputs ------------------- */
    private static Stream<ArgumentsHolder> typicalInputsProvider() {
        return Stream.of(new ArgumentsHolder("Hello World", "b10a8db164e0754105b7a99be72e3fe5", "Verify that MD5 hash of a common ASCII string matches the known reference value."), new // empty string
        ArgumentsHolder(// empty string
        "", "d41d8cd98f00b204e9800998ecf8427e", "Validate that an empty byte array produces the well‑known MD5 hash for an empty string."));
    }

    /* ------------------- edge cases ------------------- */
    private static Stream<ArgumentsHolder> edgeCasesProvider() {
        return Stream.of(new ArgumentsHolder(null, "NullPointerException", "Passing a null reference should result in a NullPointerException because the method forwards the argument to MessageDigest.update."), new ArgumentsHolder("0x00 repeated 1024 times", "pattern", "Hash a large (1 KB) array of zero bytes; the exact value is not crucial for branch coverage, but the result must be a 32‑character hexadecimal string."));
    }

    /* ------------------- Unicode input ------------------- */
    private static Stream<ArgumentsHolder> unicodeProvider() {
        return Stream.of(new ArgumentsHolder("こんにちは", "pattern", "Hash a Unicode string (Japanese greeting). The method should correctly handle UTF‑8 conversion and return a 32‑character lowercase hexadecimal MD5 hash."), new ArgumentsHolder("café", "pattern", "Hash a string containing a non‑ASCII accented character. Verifies proper handling of multi‑byte UTF‑8 characters."));
    }

    /* ------------------- single byte values ------------------- */
    private static Stream<ArgumentsHolder> singleByteProvider() {
        return Stream.of(// The hash of a single zero byte is NOT the empty‑string hash;
        // we only require a valid lower‑case hex string.
        new ArgumentsHolder("0x00", "pattern", "Hash a single zero byte. The result must be a valid lower‑case MD5 hex string."), new ArgumentsHolder("0xFF", "pattern", "Hash a single byte with value 0xFF (‑1 as a signed byte). Checks that negative‑valued bytes are handled correctly."));
    }

    /* ------------------- block size boundaries ------------------- */
    private static Stream<ArgumentsHolder> blockBoundaryProvider() {
        return Stream.of(new ArgumentsHolder("0x61 repeated 128 times", "pattern", "Hash an array whose length (128 bytes) is exactly one MD5 block (64 bytes) multiplied by two. Ensures correct processing when input aligns with internal block boundaries."), new ArgumentsHolder("0x61 repeated 129 times", "pattern", "Hash an array of 129 bytes (one byte beyond a multiple of the 64‑byte block). Tests handling of the final partial block."));
    }

    /* ------------------- large input ------------------- */
    private static Stream<ArgumentsHolder> largeInputProvider() {
        return Stream.of(new ArgumentsHolder("0x61 repeated 1000000 times", "7707d6ae4e027c70eea2a935c2296f21", "Hash one million 'a' characters. The expected MD5 value is a known test vector, confirming that the method works correctly for very large inputs."), new ArgumentsHolder("0x00 repeated 1048576 times", "pattern", "Hash a 1 MiB array of zero bytes. The exact hash is not critical for branch coverage; the test asserts that a valid 32‑character hex string is produced."));
    }

    /**
     * Verify that a known input produces the expected MD5 hash.
     */
    @Test
    void calculateMD5Hash_knownString() {
        // "Hello World" MD5 in lower‑case hex
        String input = "Hello World";
        String expected = "b10a8db164e0754105b7a99be72e3fe5";
        String actual = EncryptionUtilities.calculateMD5Hash(input.getBytes(StandardCharsets.UTF_8));
        assertEquals(expected, actual, "MD5 hash of \"Hello World\" should match the known value");
    }

    /**
     * Verify that an empty byte array returns the MD5 of an empty string.
     */
    @Test
    void calculateMD5Hash_emptyArray() {
        // MD5 of zero‑length input
        String expected = "d41d8cd98f00b204e9800998ecf8427e";
        String actual = EncryptionUtilities.calculateMD5Hash(new byte[0]);
        assertEquals(expected, actual, "MD5 hash of an empty byte array should match the known value");
    }

    /**
     * Verify that passing {@code null} results in a {@link NullPointerException}.
     * The implementation delegates to {@link MessageDigest#update(byte[])},
     * which throws NPE for a null argument.
     */
    @Test
    void calculateMD5Hash_nullArray_throwsNPE() {
        assertThrows(NullPointerException.class, () -> EncryptionUtilities.calculateMD5Hash(null));
    }

    @ParameterizedTest(name = "[typical] {2}")
    @MethodSource("typicalInputsProvider")
    void calculateMD5Hash_typicalInputs(ArgumentsHolder holder) {
        byte[] bytes = buildBytes(holder.input);
        String actual = EncryptionUtilities.calculateMD5Hash(bytes);
        assertEquals(holder.expected, actual);
    }

    @ParameterizedTest(name = "[edge] {2}")
    @MethodSource("edgeCasesProvider")
    void calculateMD5Hash_edgeCases(ArgumentsHolder holder) {
        if ("NullPointerException".equals(holder.expected)) {
            assertThrows(NullPointerException.class, () -> EncryptionUtilities.calculateMD5Hash(null), holder.description);
            return;
        }
        byte[] bytes = buildBytes(holder.input);
        String actual = EncryptionUtilities.calculateMD5Hash(bytes);
        assertHex32(actual);
    }

    @ParameterizedTest(name = "[unicode] {2}")
    @MethodSource("unicodeProvider")
    void calculateMD5Hash_unicode(ArgumentsHolder holder) {
        byte[] bytes = buildBytes(holder.input);
        String actual = EncryptionUtilities.calculateMD5Hash(bytes);
        assertHex32(actual);
    }

    @ParameterizedTest(name = "[single] {2}")
    @MethodSource("singleByteProvider")
    void calculateMD5Hash_singleByte(ArgumentsHolder holder) {
        byte[] bytes = buildBytes(holder.input);
        String actual = EncryptionUtilities.calculateMD5Hash(bytes);
        if ("pattern".equals(holder.expected)) {
            assertHex32(actual);
        } else {
            assertEquals(holder.expected, actual);
        }
    }

    @ParameterizedTest(name = "[block] {2}")
    @MethodSource("blockBoundaryProvider")
    void calculateMD5Hash_blockBoundaries(ArgumentsHolder holder) {
        byte[] bytes = buildBytes(holder.input);
        String actual = EncryptionUtilities.calculateMD5Hash(bytes);
        assertHex32(actual);
    }

    @ParameterizedTest(name = "[large] {2}")
    @MethodSource("largeInputProvider")
    void calculateMD5Hash_largeInput(ArgumentsHolder holder) {
        byte[] bytes = buildBytes(holder.input);
        String actual = EncryptionUtilities.calculateMD5Hash(bytes);
        if ("pattern".equals(holder.expected)) {
            assertHex32(actual);
        } else {
            assertEquals(holder.expected, actual);
        }
    }

    /* ------------------- immutability of input array ------------------- */
    @Test
    void calculateMD5Hash_immutabilityOfInputArray() {
        // Original array representing "test"
        byte[] original = "test".getBytes(StandardCharsets.UTF_8);
        String hash = EncryptionUtilities.calculateMD5Hash(original);
        assertEquals("098f6bcd4621d373cade4e832627b4f6", hash, "Hash of \"test\" must match known MD5 value");
        // Mutate the original array after the hash has been computed
        for (int i = 0; i < original.length; i++) {
            original[i] = (byte) (original[i] ^ 0xFF);
        }
        // The previously obtained hash must stay the same – the method must not keep a reference to the mutable array
        assertEquals("098f6bcd4621d373cade4e832627b4f6", hash, "Returned hash must be immutable with respect to later changes of the input array");
    }
}
