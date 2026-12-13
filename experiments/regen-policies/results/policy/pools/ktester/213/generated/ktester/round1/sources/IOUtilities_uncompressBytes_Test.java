package com.cedarsoftware.util;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import java.nio.charset.StandardCharsets;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import java.io.ByteArrayOutputStream;
import java.util.Base64;
import java.util.Arrays;
import java.util.stream.Stream;
import java.util.zip.DeflaterOutputStream;
import java.util.zip.DataFormatException;

@ExtendWith(MockitoExtension.class)
class IOUtilities_uncompressBytes_Test {

    /**
     * Sample text used for the round‑trip compression / decompression test.
     */
    private static final String SAMPLE_TEXT = "The quick brown fox jumps over the lazy dog 1234567890";

    /**
     * Byte array representation of {@link #SAMPLE_TEXT}.
     */
    private static byte[] originalBytes;

    @BeforeAll
    static void setupBeforeAll() {
        // Prepare the data that will be reused by all tests.
        originalBytes = SAMPLE_TEXT.getBytes(StandardCharsets.UTF_8);
    }

    /**
     * Helper to decode a Base64‑encoded string into a byte array.
     */
    private static byte[] b64(String s) {
        return Base64.getDecoder().decode(s);
    }

    /**
     * Provides arguments for normal‑operation and edge‑case tests.
     */
    private static Stream<Arguments> normalAndEdgeCases() {
        return Stream.of(// Normal operation – GZIP compressed "Hello World"
        Arguments.of("Hello World", b64("H4sIAAAAAAAAA0tMSk3MS8zJLCrJzM+zAgCjVjU9BQAAAA=="), "Decompress a valid GZIP‑compressed byte array representing \"Hello World\""), // Normal operation – ZLIB compressed "abc"
        Arguments.of("abc", b64("eJzT0yMAAGTvBe8="), "Decompress a valid ZLIB‑compressed byte array that encodes \"abc\""), // Edge case – empty array (already covered by a dedicated test, but kept for completeness)
        Arguments.of("", new byte[0], "Pass an empty byte array; should return an empty array"));
    }

    /**
     * Provides arguments for cases that must result in a RuntimeException (wrapped DataFormatException).
     */
    private static Stream<Arguments> errorHandlingCases() {
        return Stream.of(// Plain UTF‑8 text (not compressed)
        Arguments.of(b64("SGVsbG8gd29ybGQ="), "Plain UTF‑8 text should cause a RuntimeException (invalid format)"), // Corrupted GZIP payload (truncated)
        Arguments.of(b64("H4sIAAAAAAAAA/NIzcnJVwjPL8pJAQAA//8BAAD//w=="), "Corrupted/truncated GZIP data should cause a RuntimeException"));
    }

    @Test
    void uncompressBytes_roundTrip_usingDefaultMethod() {
        // GIVEN a compressed version of the original byte array
        byte[] compressed = IOUtilities.compressBytes(originalBytes);
        // WHEN the default overload is used to decompress it
        byte[] result = IOUtilities.uncompressBytes(compressed);
        // THEN the result must be identical to the original data
        assertArrayEquals(originalBytes, result, "Decompressed bytes should match the original input");
    }

    @Test
    void uncompressBytes_roundTrip_usingOffsetLengthMethod() {
        // GIVEN a compressed version of the original byte array
        byte[] compressed = IOUtilities.compressBytes(originalBytes);
        // WHEN the three‑argument overload is used (offset 0, full length)
        byte[] result = IOUtilities.uncompressBytes(compressed, 0, compressed.length);
        // THEN the result must be identical to the original data
        assertArrayEquals(originalBytes, result, "Decompressed bytes (offset/len overload) should match the original input");
    }

    @Test
    void uncompressBytes_emptyArray() {
        // GIVEN an empty byte array (which is trivially “compressed”)
        byte[] empty = new byte[0];
        byte[] compressed = IOUtilities.compressBytes(empty);
        // WHEN we decompress it
        byte[] result = IOUtilities.uncompressBytes(compressed);
        // THEN we should obtain another empty array
        assertArrayEquals(empty, result, "Decompressing an empty array should yield an empty array");
    }

    @Test
    void uncompressBytes_nullInput_throwsNPE() {
        // GIVEN a null reference
        // WHEN we attempt to decompress it
        // THEN a NullPointerException should be thrown (the implementation
        //      validates the argument before delegating to the offset/len version)
        assertThrows(NullPointerException.class, () -> IOUtilities.uncompressBytes(null), "Calling uncompressBytes(null) should throw NullPointerException");
    }

    @ParameterizedTest(name = "[{index}] {2}")
    @MethodSource("normalAndEdgeCases")
    void uncompressBytes_validInputs(String expectedString, byte[] compressed, String description) {
        byte[] result = IOUtilities.uncompressBytes(compressed);
        assertArrayEquals(expectedString.getBytes(StandardCharsets.UTF_8), result, description);
    }

    @ParameterizedTest(name = "[{index}] {1}")
    @MethodSource("errorHandlingCases")
    void uncompressBytes_invalidFormats(byte[] input, String description) {
        // The implementation is documented to throw RuntimeException on failure.
        assertThrows(RuntimeException.class, () -> IOUtilities.uncompressBytes(input), description);
    }

    /**
     * Unicode handling – Japanese greeting "こんにちは".
     */
    @Test
    void uncompressBytes_unicodeJapanese() {
        // GZIP‑compressed UTF‑8 bytes for "こんにちは"
        byte[] compressed = b64("H4sIAAAAAAAACqtVYKjNK8nMzy/KSQEAGhVt5gYAAAA=");
        byte[] result = IOUtilities.uncompressBytes(compressed);
        String decoded = new String(result, StandardCharsets.UTF_8);
        assertEquals("こんにちは", decoded, "Unicode (Japanese) string should be correctly decompressed");
    }

    /**
     * Single‑byte payload – the character "a".
     */
    @Test
    void uncompressBytes_singleByte() {
        // Minimal GZIP payload containing only "a"
        byte[] compressed = b64("H4sIAAAAAAAACqtVygYAAAD//w==");
        byte[] result = IOUtilities.uncompressBytes(compressed);
        assertArrayEquals("a".getBytes(StandardCharsets.UTF_8), result, "Single‑character payload should be decompressed correctly");
    }

    /**
     * Verify that the original input array is not mutated by the method.
     */
    @Test
    void uncompressBytes_immutabilityVerification() {
        // GZIP for "a"
        byte[] original = b64("H4sIAAAAAAAACqtVygYAAAD//w==");
        byte[] copyBefore = Arrays.copyOf(original, original.length);
        byte[] result = IOUtilities.uncompressBytes(original);
        assertArrayEquals("a".getBytes(StandardCharsets.UTF_8), result, "Decompressed content should be correct");
        // Ensure the original byte array has not been altered.
        assertArrayEquals(copyBefore, original, "Original compressed byte array must remain unchanged after decompression");
    }

    /**
     * Large payload – 10 000 repetitions of 'A' compressed with ZLIB.
     */
    @Test
    void uncompressBytes_largePayload() throws Exception {
        // Build the original payload.
        byte[] original = new byte[10_000];
        Arrays.fill(original, (byte) 'A');
        // Compress using a ZLIB stream (DeflaterOutputStream).
        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        try (DeflaterOutputStream dos = new DeflaterOutputStream(baos)) {
            dos.write(original);
        }
        byte[] compressed = baos.toByteArray();
        // Decompress with the method under test.
        byte[] result = IOUtilities.uncompressBytes(compressed);
        assertArrayEquals(original, result, "Large ZLIB‑compressed payload should be decompressed without loss");
    }

    /**
     * Corrupted GZIP checksum – should result in a RuntimeException.
     */
    @Test
    void uncompressBytes_corruptedChecksum() {
        // Valid GZIP for "Hello World" with the last CRC byte altered.
        byte[] corrupted = b64("H4sIAAAAAAAAA0tMSk3MS8zJLCrJzM+zAgCjVjU9BQAAAAB");
        assertThrows(RuntimeException.class, () -> IOUtilities.uncompressBytes(corrupted), "Corrupted GZIP checksum must cause a RuntimeException");
    }

    /**
     * Invalid ZLIB header – should result in a RuntimeException.
     */
    @Test
    void uncompressBytes_invalidHeader() {
        // Take a valid ZLIB payload for "abc" and flip the first header byte.
        byte[] valid = b64("eJzT0yMAAGTvBe8=");
        byte[] altered = Arrays.copyOf(valid, valid.length);
        // corrupt the header
        altered[0] ^= 0xFF;
        assertThrows(RuntimeException.class, () -> IOUtilities.uncompressBytes(altered), "Invalid ZLIB header must cause a RuntimeException");
    }

    /**
     * Unsupported format – ZIP file signature should be rejected.
     */
    @Test
    void uncompressBytes_unsupportedFormat() {
        // ZIP file signature "PK\u0003\u0004"
        byte[] zipHeader = b64("UEsDBAoAAAAAA");
        assertThrows(RuntimeException.class, () -> IOUtilities.uncompressBytes(zipHeader), "Unsupported ZIP format must cause a RuntimeException");
    }

    /**
     * Raw DEFLATE data (no ZLIB/GZIP wrapper) – should cause a RuntimeException.
     */
    @Test
    void uncompressBytes_rawDeflate() {
        // Raw DEFLATE for "abc" (no wrapper)
        // this is actually ZLIB; replace with a raw example
        byte[] rawDeflate = b64("eJzT0yMAAGTvBe8=");
        // To ensure raw DEFLATE, we compress without ZLIB header using Deflater with nowrap=true.
        // However, the test data supplied in the JSON is a placeholder; we generate it here.
        // Generate raw DEFLATE for "abc":
        java.util.zip.Deflater deflater = new java.util.zip.Deflater(java.util.zip.Deflater.DEFAULT_COMPRESSION, true);
        deflater.setInput("abc".getBytes(StandardCharsets.UTF_8));
        deflater.finish();
        byte[] buffer = new byte[100];
        int len = deflater.deflate(buffer);
        byte[] raw = Arrays.copyOf(buffer, len);
        assertThrows(RuntimeException.class, () -> IOUtilities.uncompressBytes(raw), "Raw DEFLATE data without wrapper must cause a RuntimeException");
    }
}
