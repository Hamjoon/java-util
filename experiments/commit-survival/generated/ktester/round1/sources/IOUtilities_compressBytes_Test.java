package com.cedarsoftware.util;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.*;
import java.util.stream.Stream;
import org.junit.jupiter.params.provider.Arguments;

@ExtendWith(MockitoExtension.class)
class IOUtilities_compressBytes_Test {

    private ByteArrayOutputStream original;

    private ByteArrayOutputStream compressed;

    private static class FailingByteArrayOutputStream extends ByteArrayOutputStream {

        @Override
        public synchronized void write(int b) {
            sneakyThrow(new IOException("forced write failure"));
        }

        @Override
        public synchronized void write(byte[] b, int off, int len) {
            sneakyThrow(new IOException("forced write failure"));
        }
    }

    private static class FlushFailingByteArrayOutputStream extends ByteArrayOutputStream {

        @Override
        public void flush() throws IOException {
            throw new IOException("forced flush failure");
        }
    }

    private static class CloseFailingByteArrayOutputStream extends ByteArrayOutputStream {

        @Override
        public void close() throws IOException {
            throw new IOException("forced close failure");
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        original = new ByteArrayOutputStream();
        compressed = new ByteArrayOutputStream();
    }

    @AfterEach
    void teardownAfterEach() {
        original = null;
        compressed = null;
    }

    /**
     * Creates a byte array filled with a deterministic pseudo‑random sequence.
     */
    private static byte[] pseudoRandomBytes(int length, long seed) {
        Random rnd = new Random(seed);
        byte[] data = new byte[length];
        rnd.nextBytes(data);
        return data;
    }

    /**
     * Returns a stream of arguments for the normal‑operation parameterized test.
     */
    private static Stream<Arguments> normalOperationProvider() {
        return Stream.of(// Small fixed payload
        Arguments.of(new byte[] { 0, 1, 2, 3, 4, 5, 6, 7, 8, 9 }, "Typical small payload"), // Single‑byte payload
        Arguments.of(new byte[] { 0x7F }, "Single‑byte payload"), // 1 MiB pseudo‑random data
        Arguments.of(pseudoRandomBytes(1 * 1024 * 1024, 12345L), "1 MiB pseudo‑random data"), // 10 MiB pseudo‑random data (stress test)
        Arguments.of(pseudoRandomBytes(10 * 1024 * 1024, 54321L), "10 MiB pseudo‑random data"), // Exactly 8192 bytes (typical internal buffer size)
        Arguments.of(generatePatternBytes(8192), "Exact internal buffer size (8192 bytes)"), // Empty payload – already covered elsewhere but kept for completeness
        Arguments.of(new byte[0], "Empty payload"));
    }

    /**
     * Generates a repeating pattern 0x00,0x01,… up to the requested length.
     */
    private static byte[] generatePatternBytes(int length) {
        byte[] data = new byte[length];
        for (int i = 0; i < length; i++) {
            data[i] = (byte) (i & 0xFF);
        }
        return data;
    }

    @Test
    void compressBytes_producesRecoverableData() throws IOException {
        // GIVEN
        byte[] payload = "The quick brown fox jumps over the lazy dog".getBytes();
        original.write(payload);
        // WHEN
        IOUtilities.compressBytes(original, compressed);
        byte[] compressedBytes = compressed.toByteArray();
        // THEN
        assertNotNull(compressedBytes, "Compressed byte array should not be null");
        // The compressed data should be different from the original
        assertFalse(Arrays.equals(payload, compressedBytes), "Compressed data should differ from the original payload");
        // De‑compress using the public API and verify round‑trip integrity
        byte[] uncompressed = IOUtilities.uncompressBytes(compressedBytes);
        assertArrayEquals(payload, uncompressed, "Uncompressed bytes must match the original payload");
    }

    @Test
    void compressBytes_withEmptyInput_returnsEmptyAfterUncompress() throws IOException {
        // GIVEN – original stream is empty (no write)
        // WHEN
        IOUtilities.compressBytes(original, compressed);
        byte[] compressedBytes = compressed.toByteArray();
        // THEN
        // Uncompressing an empty (but still GZIP‑wrapped) stream should yield an empty array
        byte[] uncompressed = IOUtilities.uncompressBytes(compressedBytes);
        assertEquals(0, uncompressed.length, "Uncompressed result of an empty input should be an empty array");
    }

    @Test
    void compressBytes_nullArguments_throwNullPointerException() {
        // GIVEN
        ByteArrayOutputStream valid = new ByteArrayOutputStream();
        // THEN
        assertAll(() -> assertThrows(NullPointerException.class, () -> IOUtilities.compressBytes(null, valid), "Passing a null original stream should throw NPE"), () -> assertThrows(NullPointerException.class, () -> IOUtilities.compressBytes(valid, null), "Passing a null compressed stream should throw NPE"));
    }

    @ParameterizedTest(name = "{index}: {1}")
    @MethodSource("normalOperationProvider")
    void compressBytes_normalOperation_roundTrip(byte[] payload, String description) throws IOException {
        // GIVEN
        original.write(payload);
        // WHEN
        IOUtilities.compressBytes(original, compressed);
        byte[] compressedBytes = compressed.toByteArray();
        // THEN
        assertNotNull(compressedBytes, "Compressed bytes must not be null");
        // The compressed representation must be different unless the payload is empty
        if (payload.length > 0) {
            assertFalse(Arrays.equals(payload, compressedBytes), "Compressed data should differ from the original payload");
        }
        // Verify round‑trip via uncompressBytes
        byte[] roundTrip = IOUtilities.uncompressBytes(compressedBytes);
        assertArrayEquals(payload, roundTrip, "Round‑trip data mismatch for case: " + description);
    }

    @Test
    void compressBytes_sameStream_throwsException()throws Exception {
        // GIVEN
        original.write(new byte[] { 1, 2, 3, 4 });
        // WHEN / THEN
        Exception e = assertThrows(Exception.class, () -> IOUtilities.compressBytes(original, original), "Using the same ByteArrayOutputStream for both parameters should fail");
        assertTrue(e instanceof IOException || e instanceof IllegalArgumentException, "Expected IOException or IllegalArgumentException, but got: " + e);
    }

    @Test
    void compressBytes_compressedPreFilled_preservesPrefix() throws IOException {
        // GIVEN
        byte[] prefix = new byte[] { (byte) 0xAA, (byte) 0xBB };
        // pre‑populate destination
        compressed.write(prefix);
        byte[] payload = new byte[] { 10, 20, 30 };
        original.write(payload);
        // WHEN
        IOUtilities.compressBytes(original, compressed);
        byte[] total = compressed.toByteArray();
        // THEN
        // Verify prefix is untouched
        assertArrayEquals(prefix, Arrays.copyOfRange(total, 0, prefix.length), "Prefix bytes must be preserved");
        // Extract the GZIP payload that follows the prefix and decompress it
        byte[] gzipPart = Arrays.copyOfRange(total, prefix.length, total.length);
        byte[] uncompressed = IOUtilities.uncompressBytes(gzipPart);
        assertArrayEquals(payload, uncompressed, "Decompressed data after the prefix must match the original payload");
    }

    @Test
    void compressBytes_writeFailure_propagatesIOException()throws Exception {
        // GIVEN
        original.write(new byte[] { 0, 1, 2, 3, 4 });
        ByteArrayOutputStream failing = new FailingByteArrayOutputStream();
        // WHEN / THEN
        IOException ex = assertThrows(IOException.class, () -> IOUtilities.compressBytes(original, failing), "IOException from underlying stream should be propagated");
        assertEquals("forced write failure", ex.getMessage());
    }

    @Test
    void compressBytes_flushFailure_propagatesIOException()throws Exception {
        // GIVEN
        original.write(new byte[] { 10, 20, 30 });
        ByteArrayOutputStream flushFail = new FlushFailingByteArrayOutputStream();
        // WHEN / THEN
        IOException ex = assertThrows(IOException.class, () -> IOUtilities.compressBytes(original, flushFail), "IOException from flush() should be propagated");
        assertEquals("forced flush failure", ex.getMessage());
    }

    @Test
    void compressBytes_closeFailure_propagatesIOException()throws Exception {
        // GIVEN
        original.write(new byte[] { 5, 6, 7, 8 });
        ByteArrayOutputStream closeFail = new CloseFailingByteArrayOutputStream();
        // WHEN / THEN
        IOException ex = assertThrows(IOException.class, () -> IOUtilities.compressBytes(original, closeFail), "IOException from close() should be propagated");
        assertEquals("forced close failure", ex.getMessage());
    }

    /**
     * Utility to throw a checked exception without declaring it.
     */
    @SuppressWarnings("unchecked")
    private static <T extends Throwable> void sneakyThrow(Throwable t) throws T {
        // rely on type erasure to bypass compile‑time checking
        throw (T) t;
    }
}