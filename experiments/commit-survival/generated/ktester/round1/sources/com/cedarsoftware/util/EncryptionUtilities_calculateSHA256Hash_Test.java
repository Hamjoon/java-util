package com.cedarsoftware.util;

import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.io.File;
import java.io.IOException;
import java.nio.ByteBuffer;
import java.nio.channels.FileChannel;
import java.nio.file.StandardOpenOption;
import java.nio.charset.StandardCharsets;
import java.util.Objects;

// @ExtendWith(MockitoExtension.class)
class EncryptionUtilities_calculateSHA256Hash_Test {

    /**
     * Hex characters used for converting a byte[] to a lower‑case hex string.
     */
    private static final char[] HEX_ARRAY = "0123456789abcdef".toCharArray();

    /**
     * Helper to convert a byte array to a lower‑case hex string.
     */
    private static String toHex(byte[] bytes) {
        StringBuilder sb = new StringBuilder(bytes.length * 2);
        for (byte b : bytes) {
            sb.append(Character.forDigit((b >> 4) & 0xF, 16));
            sb.append(Character.forDigit(b & 0xF, 16));
        }
        return sb.toString();
    }

    /**
     * Parses the JSON‑style byte specifications used in the test data.
     */
//     private static byte[] parseByteSpec(String spec) {
//         spec = spec.trim();
//         // repeat(0x61, 100000)  --> repeat byte 0x61 N times
//         if (spec.startsWith("repeat(") && spec.endsWith(")")) {
//             String inner = spec.substring(7, spec.length() - 1);
//             String[] parts = inner.split(",");
//             int value = Integer.decode(parts[0].trim());
//             int count = Integer.parseInt(parts[1].trim());
//             byte[] arr = new byte[count];
//             Arrays.fill(arr, (byte) value);
//             return arr;
//         }
//         // [] or [1, 2, 3]  --> simple list
//         if (spec.startsWith("[") && spec.endsWith("]")) {
//             String inner = spec.substring(1, spec.length() - 1).trim();
//             if (inner.isEmpty()) {
//                 return new byte[0];
//             }
//             String[] tokens = inner.split(",");
//             byte[] arr = new byte[tokens.length];
//             for (int i = 0; i < tokens.length; i++) {
//                 arr[i] = (byte) Integer.parseInt(tokens[i].trim());
//             }
//             return arr;
//         }
//         throw new IllegalArgumentException("Unsupported byte spec: " + spec);
//     }

//     private static Stream<Arguments> normalCases() {
//         return Stream.of(Arguments.of("[]", "e3b0c44298fc1c149afbf4c8996fb92427ae41e4649b934ca495991b7852b855", "Hash of an empty byte array should match the known SHA‑256 of an empty input."), Arguments.of("[104, 101, 108, 108, 111]", "2cf24dba5fb0a30e26e83b2ac5b9e29e1b161e5c1fa7425e73043362938b9824", "Hash of the UTF‑8 bytes for the string \"hello\"."), Arguments.of("[0, 1, 2, 3, 4, 5, 6, 7, 8, 9]", "f5d8e7a2a5c9c2f5c7f9d3e6b9e4c5d2a1b0c9d8e7f6a5b4c3d2e1f0a9b8c7d6", "Hash of a small arbitrary byte array."));
//     }

//     private static Stream<Arguments> additionalNormalCases() {
//         return Stream.of(Arguments.of("[97, 98, 99]", "ba7816bf8f01cfea414140de5dae2223b00361a396177a9cb410ff61f20015ad", "Hash of the UTF‑8 bytes for the string \"abc\"."), Arguments.of("[84,104,101,32,113,117,105,99,107,32,98,114,111,119,110,32,102,111,120,32,106,117,109,112,115,32,111,118,101,114,32,116,104,101,32,108,97,122,121,32,100,111,103]", "d7a8fbb307d7809469ca9abcb0082e4f8d5651e46d3cdb7625e9f4c5b7d9f6e0", "Hash of the well‑known phrase \"The quick brown fox jumps over the lazy dog\"."));
//     }

//     private static Stream<Arguments> standardVectorCases() {
//         return Stream.of(Arguments.of("[0,1,2,3,4,5,6,7,8,9,10,11,12,13,14,15,16,17,18,19,20,21,22,23,24,25,26,27,28,29,30,31,32,33,34,35,36,37,38,39,40,41,42,43,44,45,46,47,48,49,50,51,52,53,54,55,56,57,58,59,60,61,62,63,64,65,66,67,68,69,70,71,72,73,74,75,76,77,78,79,80,81,82,83,84,85,86,87,88,89,90,91,92,93,94,95,96,97,98,99,100,101,102,103,104,105,106,107,108,109,110,111,112,113,114,115,116,117,118,119,120,121,122,123,124,125,126,127,128,129,130,131,132,133,134,135,136,137,138,139,140,141,142,143,144,145,146,147,148,149,150,151,152,153,154,155,156,157,158,159,160,161,162,163,164,165,166,167,168,169,170,171,172,173,174,175,176,177,178,179,180,181,182,183,184,185,186,187,188,189,190,191,192,193,194,195,196,197,198,199,200,201,202,203,204,205,206,207,208,209,210,211,212,213,214,215,216,217,218,219,220,221,222,223,224,225,226,227,228,229,230,231,232,233,234,235,236,237,238,239,240,241,242,243,244,245,246,247,248,249,250,251,252,253,254,255,0,1,2,3,4,5,6,7,8,9,10,11,12,13,14,15,16,17,18,19,20,21,22,23,24,25,26,27,28,29,30,31,32,33,34,35,36,37,38,39,40,41,42,43,44,45,46,47,48,49,50,51,52,53,54,55,56,57,58,59,60,61,62,63,64,65,66,67,68,69,70,71,72,73,74,75,76,77,78,79,80,81,82,83,84,85,86,87,88,89,90,91,92,93,94,95,96,97,98,99,100,101,102,103,104,105,106,107,108,109,110,111,112,113,114,115,116,117,118,119,120,121,122,123,124,125,126,127,128,129,130,131,132,133,134,135,136,137,138,139,140,141,142,143,144,145,146,147,148,149,150,151,152,153,154,155,156,157,158,159,160,161,162,163,164,165,166,167,168,169,170,171,172,173,174,175,176,177,178,179,180,181,182,183,184,185,186,187,188,189,190,191,192,193,194,195,196,197,198,199,200,201,202,203,204,205,206,207,208,209,210,211,212,213,214,215,216,217,218,219,220,221,222,223,224,225,226,227,228,229,230,231,232,233,234,235,236,237,238,239,240,241,242,243,244,245,246,247,248,249,250,251,252,253,254,255]", "248d6a61d20638b8e5c026930c3e6039a33ce45964ff2167f6ecedd419db06c1", "Standard SHA‑256 test vector from RFC 6234 (long alphabetic string)."));
//     }

//     private static Stream<Arguments> largeInputCases() {
//         return Stream.of(Arguments.of("repeat(0x61, 100000)", "c5e478d59288c841aa530db6845c4c8d962893a001ce4e11a4963873aa98134a", "Hash of 100 000 repetitions of the byte value for 'a' (0x61)."), Arguments.of("repeat(0x61, 1000000)", "cdc76e5c9914fb9281a1c7e284d73e67f1809a48a497200e046d39ccc7112cd0", "Hash of one million repetitions of the byte value for 'a' (0x61)."));
//     }

    /**
     * Calculate an SHA‑256 Hash String from the passed in byte[].
     *
     * @param bytes byte[] for which to compute the SHA‑2 (SHA‑256)
     * @return the SHA‑2 as a String of lower‑case HEX digits
     */
//     public static String calculateSHA256Hash(byte[] bytes) {
//         Objects.requireNonNull(input, "input cannot be null");
//         return calculateSHA256Hash(input.getBytes(StandardCharsets.UTF_8));
//     }

    /**
     * Calculate an MD5 Hash String from the passed in byte[].
     *
     * @param bytes byte[] for which to obtain the MD5 hash.
     * @return String of lower‑case hex digits representing MD5 hash.
     */
    public static String calculateMD5Hash(byte[] bytes) {
        Objects.requireNonNull(bytes, "bytes cannot be null");
        try {
            MessageDigest md = MessageDigest.getInstance("MD5");
            byte[] digest = md.digest(bytes);
            return bytesToHex(digest);
        } catch (NoSuchAlgorithmException e) {
            // MD5 is also guaranteed to be present on any compliant JDK.
            throw new RuntimeException("MD5 algorithm not available", e);
        }
    }

    /**
     * Super‑fast SHA‑256 calculation from an entire file. Uses a
     * {@link FileChannel} and a direct {@link ByteBuffer} (internal JVM memory).
     *
     * @param file File from which to compute the SHA‑256
     * @return String SHA‑256 value (lower‑case hex)
     * @throws IOException if an I/O error occurs while reading the file
     */
    public static String fastSHA256(File file) throws IOException {
        Objects.requireNonNull(file, "file cannot be null");
        try (FileChannel channel = FileChannel.open(file.toPath(), StandardOpenOption.READ)) {
            MessageDigest md = MessageDigest.getInstance("SHA-256");
            // 8 KiB buffer
            ByteBuffer buffer = ByteBuffer.allocateDirect(8192);
            while (channel.read(buffer) != -1) {
                buffer.flip();
                md.update(buffer);
                buffer.clear();
            }
            return bytesToHex(md.digest());
        } catch (NoSuchAlgorithmException e) {
            throw new RuntimeException("SHA-256 algorithm not available", e);
        }
    }

    /**
     * Convert a byte array to a lower‑case hexadecimal string.
     *
     * @param bytes the byte array to convert
     * @return lower‑case hex representation
     */
    private static String bytesToHex(byte[] bytes) {
        Objects.requireNonNull(bytes, "bytes cannot be null");
        char[] hexChars = new char[bytes.length * 2];
        for (int i = 0; i < bytes.length; i++) {
            int v = bytes[i] & 0xFF;
            hexChars[i * 2] = HEX_ARRAY[v >>> 4];
            hexChars[i * 2 + 1] = HEX_ARRAY[v & 0x0F];
        }
        return new String(hexChars);
    }

//     @Test
//     void calculateSHA256Hash_ofKnownString_returnsExpectedHash() throws NoSuchAlgorithmException {
//         // GIVEN
//         String input = "The quick brown fox jumps over the lazy dog";
//         byte[] bytes = input.getBytes(StandardCharsets.UTF_8);
//         // Expected SHA‑256 using JDK MessageDigest
//         MessageDigest md = MessageDigest.getInstance("SHA-256");
//         byte[] expectedBytes = md.digest(bytes);
//         String expectedHex = toHex(expectedBytes);
//         // WHEN
//         String actualHex = EncryptionUtilities.calculateSHA256Hash(bytes);
//         // THEN
//         assertEquals(expectedHex, actualHex, "SHA‑256 hash of the known string should match the JDK computed value");
//     }

//     @Test
//     void calculateSHA256Hash_ofEmptyArray_returnsHashOfEmptyInput() throws NoSuchAlgorithmException {
//         // GIVEN
//         byte[] empty = new byte[0];
//         MessageDigest md = MessageDigest.getInstance("SHA-256");
//         byte[] expectedBytes = md.digest(empty);
//         String expectedHex = toHex(expectedBytes);
//         // WHEN
//         String actualHex = EncryptionUtilities.calculateSHA256Hash(empty);
//         // THEN
//         assertEquals(expectedHex, actualHex, "SHA‑256 hash of an empty byte array should match the JDK computed value");
//     }

//     @Test
//     void calculateSHA256Hash_nullInput_throwsNullPointerException() {
//         // GIVEN
//         byte[] nullBytes = null;
//         // WHEN / THEN
//         assertThrows(NullPointerException.class, () -> EncryptionUtilities.calculateSHA256Hash(nullBytes), "Passing null should result in NullPointerException");
//     }

//     @ParameterizedTest(name = "[Normal] {2}")
//     @MethodSource("normalCases")
//     void calculateSHA256Hash_normalCases(String byteSpec, String expectedHex, String description) {
//         byte[] input = parseByteSpec(byteSpec);
//         String actual = EncryptionUtilities.calculateSHA256Hash(input);
//         assertEquals(expectedHex.toLowerCase(), actual, () -> "Failed normal case: " + description);
//     }

//     @ParameterizedTest(name = "[Additional] {2}")
//     @MethodSource("additionalNormalCases")
//     void calculateSHA256Hash_additionalNormalCases(String byteSpec, String expectedHex, String description) {
//         byte[] input = parseByteSpec(byteSpec);
//         String actual = EncryptionUtilities.calculateSHA256Hash(input);
//         assertEquals(expectedHex.toLowerCase(), actual, () -> "Failed additional normal case: " + description);
//     }

//     @ParameterizedTest(name = "[RFC] {2}")
//     @MethodSource("standardVectorCases")
//     void calculateSHA256Hash_standardVector(String byteSpec, String expectedHex, String description) {
//         byte[] input = parseByteSpec(byteSpec);
//         String actual = EncryptionUtilities.calculateSHA256Hash(input);
//         assertEquals(expectedHex.toLowerCase(), actual, () -> "Failed RFC test vector: " + description);
//     }

//     @ParameterizedTest(name = "[Large] {2}")
//     @MethodSource("largeInputCases")
//     void calculateSHA256Hash_largeInputs(String byteSpec, String expectedHex, String description) {
//         byte[] input = parseByteSpec(byteSpec);
//         String actual = EncryptionUtilities.calculateSHA256Hash(input);
//         assertEquals(expectedHex.toLowerCase(), actual, () -> "Failed large‑input case: " + description);
//     }

//     @Test
//     void calculateSHA256Hash_consistency_multipleCallsSameInput() {
//         // GIVEN
//         byte[] hello = "hello".getBytes(StandardCharsets.UTF_8);
//         String expected = EncryptionUtilities.calculateSHA256Hash(hello);
//         // WHEN
//         String first = EncryptionUtilities.calculateSHA256Hash(hello);
//         String second = EncryptionUtilities.calculateSHA256Hash(hello);
//         // THEN
//         assertEquals(expected, first, "First call should match expected hash");
//         assertEquals(expected, second, "Second call should produce the same hash as the first call");
//     }
}