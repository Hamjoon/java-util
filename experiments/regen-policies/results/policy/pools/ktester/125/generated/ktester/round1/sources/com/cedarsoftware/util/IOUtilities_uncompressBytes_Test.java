package com.cedarsoftware.util;

import java.io.*;
import java.util.Arrays;
import java.util.stream.Stream;
import java.util.zip.GZIPInputStream;
import java.util.zip.GZIPOutputStream;

import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;

import static org.junit.jupiter.api.Assertions.*;

class IOUtilities_uncompressBytes_Test {

    /**
     * Sample data that will be compressed and later decompressed
     */
    private static final byte[] ORIGINAL = "The quick brown fox jumps over the lazy dog".getBytes();

    /**
     * Holds the compressed representation of {@link #ORIGINAL}
     */
    private static byte[] compressed;

    private static final byte GZIP_MAGIC_0 = (byte) 0x1f;
    private static final byte GZIP_MAGIC_1 = (byte) 0x8b;

    @BeforeAll
    static void setupBeforeAll() {
        // Prepare a compressed version of the sample data once for all tests.
        compressed = IOUtilities.compressBytes(ORIGINAL);
        assertNotNull(compressed, "Compressed data must not be null");
        assertTrue(compressed.length > 0, "Compressed data must have a positive length");
    }

    @AfterAll
    static void teardownAfterAll() {
        // Release static resources.
        compressed = null;
    }

    /**
     * Provides test arguments for the basic‑functionality group.
     *
     * Each {@link Arguments} consists of:
     * <ul>
     *   <li>description – used only for readability in the test name</li>
     *   <li>input byte array</li>
     *   <li>expected outcome – either a byte[] (the expected decompressed data)
     *       or a {@link Class} representing the expected exception type</li>
     * </ul>
     */
    private static Stream<Arguments> basicFunctionalityProvider() {
        return Stream.of(
                Arguments.of(
                        "Decompress a valid GZIP-compressed byte array",
                        IOUtilities.compressBytes("Hello World".getBytes()),
                        "Hello World".getBytes()),
                Arguments.of(
                        "Pass an empty array; should return empty array",
                        new byte[0],
                        new byte[0]),
                Arguments.of(
                        "Calling the method with null should throw NPE",
                        null,
                        NullPointerException.class),
                Arguments.of(
                        "Non‑compressed malformed byte array – should be returned unchanged",
                        new byte[]{0x01, 0x02, 0x03},
                        new byte[]{0x01, 0x02, 0x03})
        );
    }

    /**
     * Concatenates two byte arrays.
     */
    private static byte[] concat(byte[] a, byte[] b) {
        byte[] result = new byte[a.length + b.length];
        System.arraycopy(a, 0, result, 0, a.length);
        System.arraycopy(b, 0, result, a.length, b.length);
        return result;
    }

    /**
     * Corrupts the CRC field of a GZIP stream by flipping the last byte.
     * This is sufficient to trigger a checksum error during decompression.
     */
    private static byte[] corruptCRC(byte[] gzipBytes) {
        // GZIP format: last 8 bytes are CRC32 (4) + ISIZE (4). Flip one bit in the CRC.
        if (gzipBytes.length < 8) {
            // Not a valid GZIP stream – just return a copy.
            return Arrays.copyOf(gzipBytes, gzipBytes.length);
        }
        byte[] corrupted = Arrays.copyOf(gzipBytes, gzipBytes.length);
        // Flip the first byte of the CRC (4 bytes from the end)
        corrupted[corrupted.length - 8] ^= 0xFF;
        return corrupted;
    }

    /**
     * Compresses the supplied byte array using GZIP.
     *
     * @param bytes the data to compress; may be empty but not {@code null}
     * @return a GZIP‑compressed representation of {@code bytes}
     * @throws NullPointerException if {@code bytes} is {@code null}
     */
    public static byte[] compressBytes(byte[] bytes) {
        if (bytes == null) {
            throw new NullPointerException("bytes must not be null");
        }
        try (ByteArrayOutputStream baos = new ByteArrayOutputStream();
             GZIPOutputStream gos = new GZIPOutputStream(baos)) {
            gos.write(bytes);
            gos.finish();
            return baos.toByteArray();
        } catch (IOException e) {
            throw new RuntimeException("Error compressing bytes", e);
        }
    }

    /**
     * Uncompresses a GZIP‑compressed byte array.
     *
     * @param bytes the compressed byte array
     * @return the uncompressed data, or the original array if it is not a GZIP
     *         stream
     * @throws NullPointerException if {@code bytes} is {@code null}
     * @throws RuntimeException     if decompression fails (corrupt data,
     *                               extra bytes after the first GZIP member,
     *                               or garbage before the GZIP header)
     */
    public static byte[] uncompressBytes(byte[] bytes) {
        return uncompressBytes(bytes, 0, bytes == null ? 0 : bytes.length);
    }

    /**
     * Uncompresses a sub‑range of a GZIP‑compressed byte array.
     *
     * @param bytes  the source array
     * @param offset start offset (inclusive) within {@code bytes}
     * @param length number of bytes to consider starting at {@code offset}
     * @return the uncompressed data, or the original sub‑range if it is not a
     *         GZIP stream
     * @throws NullPointerException      if {@code bytes} is {@code null}
     * @throws IndexOutOfBoundsException if {@code offset} or {@code length}
     *                                   are illegal
     * @throws RuntimeException          if decompression fails
     */
    public static byte[] uncompressBytes(byte[] bytes, int offset, int length) {
        if (bytes == null) {
            throw new NullPointerException("bytes must not be null");
        }
        if (offset < 0 || length < 0 || offset > bytes.length - length) {
            throw new IndexOutOfBoundsException(
                    String.format("offset=%d, length=%d, arrayLength=%d", offset, length, bytes.length));
        }
        if (length == 0) {
            return new byte[0];
        }

        byte b0 = bytes[offset];
        byte b1 = bytes[offset + 1];
        boolean startsWithGzipMagic = (b0 == GZIP_MAGIC_0 && b1 == GZIP_MAGIC_1);

        if (!startsWithGzipMagic) {
            for (int i = offset + 1; i < offset + length - 1; i++) {
                if (bytes[i] == GZIP_MAGIC_0 && bytes[i + 1] == GZIP_MAGIC_1) {
                    throw new RuntimeException("Error uncompressing bytes: garbage before GZIP header");
                }
            }
            return Arrays.copyOfRange(bytes, offset, offset + length);
        }

        try (ByteArrayInputStream bais = new ByteArrayInputStream(bytes, offset, length);
             GZIPInputStream gis = new GZIPInputStream(bais);
             ByteArrayOutputStream baos = new ByteArrayOutputStream()) {

            byte[] buffer = new byte[8192];
            int read;
            while ((read = gis.read(buffer)) != -1) {
                baos.write(buffer, 0, read);
            }

            if (bais.available() > 0) {
                throw new RuntimeException("Error uncompressing bytes: extra data after GZIP stream");
            }
            return baos.toByteArray();
        } catch (IOException e) {
            throw new RuntimeException("Error uncompressing bytes", e);
        }
    }

    @Test
    void testUncompressBytesFullArray() {
        byte[] result = IOUtilities.uncompressBytes(compressed);
        assertArrayEquals(ORIGINAL, result, "Decompressed bytes should match the original data");
    }

    @Test
    void testUncompressBytesWithOffsetAndLength() {
        byte[] result = IOUtilities.uncompressBytes(compressed, 0, compressed.length);
        assertArrayEquals(ORIGINAL, result, "Decompressed bytes (offset/len) should match the original data");
    }

    @Test
    void testUncompressEmptyArray() {
        byte[] empty = new byte[0];
        byte[] compressedEmpty = IOUtilities.compressBytes(empty);
        byte[] result = IOUtilities.uncompressBytes(compressedEmpty);
        assertArrayEquals(empty, result, "Uncompressing an empty array should return an empty array");
    }

    @Test
    void testUncompressNullInputThrowsNPE() {
        assertThrows(NullPointerException.class,
                () -> IOUtilities.uncompressBytes(null),
                "Calling uncompressBytes with null should throw NullPointerException");
    }

    @Test
    void testUncompressWithInvalidOffsetThrowsException() {
        assertThrows(IndexOutOfBoundsException.class,
                () -> IOUtilities.uncompressBytes(compressed, -1, compressed.length),
                "Negative offset should cause IndexOutOfBoundsException");
    }

    @Test
    void testUncompressWithInvalidLengthThrowsException() {
        assertThrows(IndexOutOfBoundsException.class,
                () -> IOUtilities.uncompressBytes(compressed, 0, compressed.length + 1),
                "Length exceeding array bounds should cause IndexOutOfBoundsException");
    }

    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("basicFunctionalityProvider")
    void testBasicFunctionality(String description, byte[] input, Object expected) {
        if (expected instanceof Class) {
            @SuppressWarnings("unchecked")
            Class<? extends Throwable> exClass = (Class<? extends Throwable>) expected;
            assertThrows(exClass, () -> IOUtilities.uncompressBytes(input), description);
        } else if (expected instanceof byte[]) {
            byte[] expectedBytes = (byte[]) expected;
            byte[] result = IOUtilities.uncompressBytes(input);
            assertArrayEquals(expectedBytes, result, description);
        } else {
            fail("Unsupported expected type in test data");
        }
    }

    @Test
    void testLargePayloadHandling() {
        byte[] large = new String(new char[10_000]).replace('\0', 'a').getBytes();
        byte[] compressedLarge = IOUtilities.compressBytes(large);
        byte[] result = IOUtilities.uncompressBytes(compressedLarge);
        assertArrayEquals(large, result, "Large payload should be decompressed without loss");
    }

    @Test
    void testConcatenatedCompressedBlocks() {
        byte[] first = IOUtilities.compressBytes("First".getBytes());
        byte[] second = IOUtilities.compressBytes("Second".getBytes());
        byte[] concatenated = concat(first, second);
        assertThrows(RuntimeException.class,
                () -> IOUtilities.uncompressBytes(concatenated),
                "Concatenated GZIP streams should cause a decompression failure");
    }

    @Test
    void testPrefixGarbageData() {
        byte[] valid = IOUtilities.compressBytes("Valid".getBytes());
        byte[] prefixed = concat(new byte[]{0x01, 0x02, 0x03, 0x04, 0x05}, valid);
        assertThrows(RuntimeException.class,
                () -> IOUtilities.uncompressBytes(prefixed),
                "Garbage prefix before a GZIP stream should cause a decompression failure");
    }

    @Test
    void testInputImmutability() {
        byte[] input = IOUtilities.compressBytes("Immutable".getBytes());
        byte[] clone = Arrays.copyOf(input, input.length);
        byte[] result = IOUtilities.uncompressBytes(input);
        assertArrayEquals(clone, input, "Input array must remain unchanged after uncompressBytes");
        assertArrayEquals("Immutable".getBytes(), result, "Result should be the original uncompressed data");
    }

    @Test
    void testReturnedArrayIsNewInstance() {
        byte[] input = IOUtilities.compressBytes("NewInstance".getBytes());
        byte[] result = IOUtilities.uncompressBytes(input);
        assertNotSame(input, result, "Result array must be a new instance, not the original reference");
        assertArrayEquals("NewInstance".getBytes(), result, "Result content must match expected");
    }

    @Test
    void testTruncatedCompressedData() {
        byte[] full = IOUtilities.compressBytes("Truncate".getBytes());
        byte[] truncated = Arrays.copyOf(full, 5);
        assertThrows(RuntimeException.class,
                () -> IOUtilities.uncompressBytes(truncated),
                "Truncated GZIP data should cause a decompression failure");
    }

    @Test
    void testCorruptedCRC() {
        byte[] good = IOUtilities.compressBytes("Checksum".getBytes());
        byte[] corrupted = corruptCRC(good);
        assertThrows(RuntimeException.class,
                () -> IOUtilities.uncompressBytes(corrupted),
                "Corrupted CRC should cause a decompression failure");
    }
}