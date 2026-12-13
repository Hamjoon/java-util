package com.cedarsoftware.util;

class StringUtilities_encode_Test {

    /**
     *  Supplies all test cases defined in the JSON under the two groups:
     * import org.junit.jupiter.api.extension.ExtendWith;
     * import org.junit.jupiter.params.ParameterizedTest;
     * import org.junit.jupiter.params.provider.MethodSource
     * import org.mockito.junit.jupiter.MockitoExtension;
     * import org.junit.jupiter.api.*;
     * import org.junit.jupiter.params.provider.MethodSource;
     * import java.util.stream.Stream;
     * import org.junit.jupiter.api.Test;
     * import org.junit.jupiter.params.provider.Arguments;
     *  “Hexadecimal encoding tests” and “Additional edge cases”.
     *
     *  @return a stream of arguments for {@link #encodeHexadecimalTests}
     */
//     private static Stream<Arguments> encodeHexCases() {
//         return // Additional edge cases
//         Stream.// Additional edge cases
//         of(arguments(new byte[] {}, "", "Encode an empty byte array – the result should be an empty string."), arguments(new byte[] { 0x00 }, "00", "Single byte with both nibbles zero; verifies that leading zeros are preserved."), arguments(new byte[] { 0x0F }, "0f", "Byte whose low nibble is 0xF (>=10) to test conversion of values A‑F to letters."), arguments(new byte[] { (byte) 0xA5 }, "a5", "Byte with high nibble >=10 (0xA) and low nibble 0x5; checks both hex digit branches."), arguments(new byte[] { (byte) 0xFF, (byte) 0x10, (byte) 0x01 }, "ff1001", "Multiple bytes, mixing max value (0xFF) and values with leading zero nibble (0x10, 0x01)."), arguments(new byte[] { (byte) 0x80, (byte) 0x7F }, "807f", "Bytes that are negative when interpreted as signed (0x80 = -128) to ensure bit‑wise operations ignore sign extension."), arguments(new byte[] { 0x00, 0x0A, 0x0B, 0x0C, 0x0D, 0x0E, 0x0F }, "000a0b0c0d0e0f", "Sequence covering all low‑nibble values from 0 to 0xF to verify correct mapping for each branch."), arguments(null, "NullPointerException", "Passing a null byte array should result in a NullPointerException because the method dereferences the array without a null‑check."), arguments(new byte[] { 0x05 }, "05", "High nibble is 0, low nibble is 5 – verifies that a leading zero is added for the high nibble."), arguments(new byte[] { (byte) 0xA1 }, "a1", "High nibble >= 10 (0xA) and low nibble < 10 (0x1) – tests mixed digit/letter conversion."), arguments(new byte[] { (byte) 0xAB }, "ab", "Both nibbles are >= 10 (0xA and 0xB) – ensures both are converted to lower‑case letters."), arguments(new byte[] { (byte) -2 }, "fe", "Negative byte -2 corresponds to 0xFE – checks that sign extension does not affect the bit‑wise masking."), arguments(new byte[] { 0x12, 0x34, 0x56, 0x78, (byte) 0x9A, (byte) 0xBC, (byte) 0xDE, (byte) 0xF0 }, "123456789abcdef0", "A mixture of values covering all four possible nibble ranges (0‑9 and A‑F) in a single array."), arguments(new byte[] { 0x00, 0x01, 0x02, 0x03, 0x04, 0x05, 0x06, 0x07, 0x08, 0x09, 0x0A, 0x0B, 0x0C, 0x0D, 0x0E, 0x0F }, "000102030405060708090a0b0c0d0e0f", "All low‑nibble values from 0x0 to 0xF in a single array – confirms correct mapping for every possible low nibble."), arguments(new byte[] { (byte) 0x01, (byte) -128, (byte) -1, (byte) 0x7F }, "0180ff7f", "Combination of positive and negative signed bytes to verify that bit‑wise operations treat the underlying unsigned value correctly."), arguments(generateFullRangeArray(), generateFullRangeExpected(), "Encode the full range of byte values (0x00‑0xFF). The expected string is the concatenation of each byte's two‑digit lower‑case hexadecimal representation, resulting in a 512‑character string."));
//     }

    /**
     * Generates a {@code byte[]} containing every value from 0x00 to 0xFF inclusive.
     *
     * @return the full‑range byte array
     */
    private static byte[] generateFullRangeArray() {
        byte[] bytes = new byte[256];
        for (int i = 0; i < 256; i++) {
            bytes[i] = (byte) i;
        }
        return bytes;
    }

    /**
     * Generates the expected hexadecimal string for the full‑range array.
     *
     * @return a 512‑character lower‑case hex string
     */
    private static String generateFullRangeExpected() {
        StringBuilder sb = new StringBuilder(512);
        for (int i = 0; i < 256; i++) {
            sb.append(String.format("%02x", i));
        }
        return sb.toString();
    }

    /**
     * Convert a byte array into a printable format containing a
     * String of hex digit characters (two per byte).  The hex digits
     * are lower‑case.
     *
     * @param bytes array representation; must not be {@code null}
     * @return a lower‑case hexadecimal string representing the bytes
     * @throws NullPointerException if {@code bytes} is {@code null}
     */
    public static String encode(byte[] bytes) {
        if (bytes == null) {
            // Explicit NPE to match the test expectations
            throw new NullPointerException("bytes is null");
        }
        if (bytes.length == 0) {
            return "";
        }
        StringBuilder sb = new StringBuilder(bytes.length * 2);
        for (byte b : bytes) {
            // treat byte as unsigned
            int unsigned = b & 0xFF;
            char high = Character.forDigit((unsigned >>> 4) & 0xF, 16);
            char low = Character.forDigit(unsigned & 0xF, 16);
            sb.append(high).append(low);
        }
        return sb.toString();
    }

//     @Test
//     @DisplayName("encode should return empty string for empty byte array")
//     void encodeEmptyArray() {
//         byte[] input = new byte[0];
//         String result = StringUtilities.encode(input);
//         assertEquals("", result, "Encoding an empty array must produce an empty string");
//     }

//     @Test
//     @DisplayName("encode should correctly convert a single byte to two hex characters")
//     void encodeSingleByte() {
//         byte[] input = new byte[] { (byte) 0xAB };
//         String expected = "ab";
//         String result = StringUtilities.encode(input);
//         assertEquals(expected, result);
//     }

//     @Test
//     @DisplayName("encode should correctly convert multiple bytes")
//     void encodeMultipleBytes() {
//         byte[] input = new byte[] { 0x00, 0x0F, 0x10, (byte) 0xFF };
//         String expected = "000f10ff";
//         String result = StringUtilities.encode(input);
//         assertEquals(expected, result);
//     }

//     @Test
//     @DisplayName("encode should handle negative byte values correctly (two's complement)")
//     void encodeNegativeBytes() {
//         byte[] input = new byte[] { -1, -128 };
//         String expected = "ff80";
//         String result = StringUtilities.encode(input);
//         assertEquals(expected, result);
//     }

//     @Test
//     @DisplayName("encode should throw NullPointerException when passed null")
//     void encodeNullArray() {
//         assertThrows(NullPointerException.class, () -> StringUtilities.encode(null));
//     }

    /**
     * Executes the set of hexadecimal encoding test cases.
     *
     * @param input       the byte array to encode
     * @param expected    the expected hex string (may be {@code null}
     *                    for cases that expect an exception)
     * @param description textual description of the test case
     */
//     @ParameterizedTest(name = "{index}: {2}")
//     @MethodSource("encodeHexCases")
//     void encodeHexadecimalTests(byte[] input, String expected, String description) {
//         if ("NullPointerException".equals(expected)) {
//             assertThrows(NullPointerException.class, () -> StringUtilities.encode(input), description);
//             return;
//         }
//         String result = StringUtilities.encode(input);
//         assertEquals(expected, result, description);
//     }
}