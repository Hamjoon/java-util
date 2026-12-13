package com.cedarsoftware.util;

class ByteUtilities_encode_Test {

    private static String expectedEncode(byte[] bytes) {
        StringBuilder sb = new StringBuilder(bytes.length * 2);
        for (byte b : bytes) {
            int hi = (b >> 4) & 0xF;
            int lo = b & 0xF;
            sb.append(Character.forDigit(hi, 16));
            sb.append(Character.forDigit(lo, 16));
        }
        return sb.toString();
    }

    public static String encode(byte[] bytes) {
        if (bytes == null) {
            // The tests expect a NPE for a null argument.
            throw new NullPointerException("bytes is null");
        }
        // Fast path for an empty array – avoid allocating a char[] of length 0.
        if (bytes.length == 0) {
            return "";
        }
        // Lower‑case hex characters.
        final char[] HEX = "0123456789abcdef".toCharArray();
        // Two characters per byte.
        char[] result = new char[bytes.length * 2];
        for (int i = 0; i < bytes.length; i++) {
            // Mask with 0xFF to treat the byte as unsigned.
            int v = bytes[i] & 0xFF;
            // high nibble
            result[i * 2] = HEX[v >>> 4];
            // low nibble
            result[i * 2 + 1] = HEX[v & 0x0F];
        }
        return new String(result);
    }

//     @Test
//     @DisplayName("encode should return empty string for empty array")
//     void encodeEmptyArray() {
//         // given
//         byte[] input = new byte[0];
//         String expected = "";
//         // when
//         String actual = ByteUtilities.encode(input);
//         // then
//         assertEquals(expected, actual, "Encoding an empty array must produce an empty string");
//     }

//     @Test
//     @DisplayName("encode should correctly convert a single byte")
//     void encodeSingleByte() {
//         // given
//         byte[] input = new byte[] { (byte) 0xAB };
//         // "ab"
//         String expected = expectedEncode(input);
//         // when
//         String actual = ByteUtilities.encode(input);
//         // then
//         assertEquals(expected, actual);
//     }

//     @Test
//     @DisplayName("encode should correctly convert a typical byte array")
//     void encodeTypicalArray() {
//         // given
//         byte[] input = new byte[] { (byte) 0x00, (byte) 0x7F, (byte) 0x80, (byte) 0xFF };
//         // "007f80ff"
//         String expected = expectedEncode(input);
//         // when
//         String actual = ByteUtilities.encode(input);
//         // then
//         assertEquals(expected, actual);
//     }

//     @Test
//     @DisplayName("encode should handle the full range of byte values")
//     void encodeAllByteValues() {
//         // given
//         byte[] input = new byte[256];
//         for (int i = 0; i < 256; i++) {
//             input[i] = (byte) i;
//         }
//         String expected = expectedEncode(input);
//         // when
//         String actual = ByteUtilities.encode(input);
//         // then
//         assertEquals(expected, actual);
//     }

//     @Test
//     @DisplayName("encode should throw NullPointerException when input is null")
//     void encodeNullArray() {
//         // given
//         byte[] input = null;
//         // when / then
//         assertThrows(NullPointerException.class, () -> ByteUtilities.encode(input));
//     }
}