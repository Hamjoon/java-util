package com.cedarsoftware.util;

import java.util.Arrays;
import java.util.Random;
import java.util.stream.Stream;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.Timeout;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(MockitoExtension.class)
class IOUtilities_compressBytes_2_Test {

    /**
     * Header byte that indicates the payload is packed using the nibble scheme.
     * (Kept for reference – the actual implementation lives in {@link IOUtilities}.)
     */
    private static final byte NIBBLE_MODE = 1;

    private static Stream<Arguments> typicalArrayProvider() {
        return Stream.of(
                Arguments.of("Typical array 1..10", new byte[]{1, 2, 3, 4, 5, 6, 7, 8, 9, 10})
        );
    }

    @Test
    void compressEmptyArrayReturnsEmptyArray() {
        // GIVEN
        byte[] empty = new byte[0];
        // WHEN
        byte[] compressed = IOUtilities.compressBytes(empty);
        // THEN
        assertNotNull(compressed, "Compressed result should not be null");
        assertEquals(0, compressed.length, "Compressed empty array should also be empty");
    }

    @Test
    void compressNonEmptyArrayProducesDifferentContent() {
        // GIVEN
        byte[] original = new byte[1024];
        Arrays.fill(original, (byte) 'A');
        // WHEN
        byte[] compressed = IOUtilities.compressBytes(original);
        // THEN
        assertNotNull(compressed, "Compressed result should not be null");
        assertTrue(compressed.length > 0, "Compressed result should contain data");
        assertNotEquals(original.length, compressed.length,
                "Compressed data length should differ from original length");
        assertFalse(Arrays.equals(original, compressed),
                "Compressed bytes should not be equal to the original bytes");
    }

    @Test
    void compressAndUncompressRoundTripReturnsOriginal() {
        // GIVEN
        byte[] original = ("The quick brown fox jumps over the lazy dog. " +
                "The quick brown fox jumps over the lazy dog. ").repeat(10).getBytes();
        // WHEN
        byte[] compressed = IOUtilities.compressBytes(original);
        byte[] uncompressed = IOUtilities.uncompressBytes(compressed);
        // THEN
        assertArrayEquals(original, uncompressed,
                "Uncompressed data should be identical to the original input");
    }

    @Test
    void compressNullThrowsNullPointerException() {
        // GIVEN
        byte[] nullArray = null;
        // WHEN / THEN
        assertThrows(NullPointerException.class,
                () -> IOUtilities.compressBytes(nullArray),
                "compressBytes(null) should throw NullPointerException");
    }

    @ParameterizedTest(name = "{index}: {0}")
    @MethodSource("typicalArrayProvider")
    void compressTypicalArrayProducesSmallerAndRoundTrip(String description, byte[] input) {
        // WHEN
        byte[] compressed = IOUtilities.compressBytes(input);
        byte[] uncompressed = IOUtilities.uncompressBytes(compressed);
        // THEN
        assertNotNull(compressed, "Compressed result must not be null");
        assertTrue(compressed.length > 0, "Compressed data should contain bytes");
        assertTrue(compressed.length < input.length,
                "Compressed length should be smaller than original length");
        assertArrayEquals(input, uncompressed,
                "Decompressed data must equal the original input");
        assertNotSame(input, compressed,
                "Returned array should be a new instance, not the original reference");
    }

    @Test
    void compressSingleElementArray() {
        // GIVEN
        byte[] original = new byte[]{42};
        // WHEN
        byte[] compressed = IOUtilities.compressBytes(original);
        byte[] uncompressed = IOUtilities.uncompressBytes(compressed);
        // THEN
        assertNotNull(compressed, "Compressed result must not be null");
        assertTrue(compressed.length > 0, "Compressed data should not be empty");
        assertArrayEquals(original, uncompressed,
                "Decompressed single‑byte array must equal the original");
        assertNotSame(original, compressed,
                "Method must return a different instance than the input");
    }

    @Test
    void compressHighlyRepetitiveData() {
        // GIVEN
        byte[] original = new byte[1000];
        Arrays.fill(original, (byte) 7);
        // WHEN
        byte[] compressed = IOUtilities.compressBytes(original);
        byte[] uncompressed = IOUtilities.uncompressBytes(compressed);
        // THEN
        assertNotNull(compressed, "Compressed result must not be null");
        assertTrue(compressed.length < 100,
                "Compressed size should be significantly smaller than 1000 bytes");
        assertArrayEquals(original, uncompressed,
                "Decompressed data must equal the original repetitive array");
    }

    @Test
    void compressRandomLowCompressibleData() {
        // GIVEN
        Random r = new Random(12345L);
        byte[] original = new byte[2048];
        r.nextBytes(original);
        // WHEN
        byte[] compressed = IOUtilities.compressBytes(original);
        byte[] uncompressed = IOUtilities.uncompressBytes(compressed);
        // THEN
        assertNotNull(compressed, "Compressed result must not be null");
        // For random data the compressed size may be equal or slightly larger.
        assertTrue(compressed.length >= original.length - 10,
                "Compressed size should not be dramatically smaller for random data");
        assertArrayEquals(original, uncompressed,
                "Decompressed random data must equal the original");
    }

    @Test
    void compressDoesNotMutateInputArray() {
        // GIVEN
        byte[] original = new byte[]{1, 2, 3, 4, 5};
        byte[] copyBefore = Arrays.copyOf(original, original.length);
        // WHEN
        byte[] compressed = IOUtilities.compressBytes(original);
        // THEN
        assertArrayEquals(copyBefore, original,
                "Original array must remain unchanged after compression");
        assertNotSame(original, compressed,
                "Returned array must be a new instance");
    }

    @Test
    @Timeout(20)
    void compressVeryLargeArrayStressTest() {
        // GIVEN
        int size = 5 * 1024 * 1024; // 5 MiB
        byte[] original = new byte[size];
        Arrays.fill(original, (byte) 0xAB);
        // WHEN
        byte[] compressed = IOUtilities.compressBytes(original);
        byte[] uncompressed = IOUtilities.uncompressBytes(compressed);
        // THEN
        assertNotNull(compressed, "Compressed result must not be null");
        assertTrue(compressed.length < original.length,
                "Compressed size should be smaller than the original 5 MB");
        assertArrayEquals(original, uncompressed,
                "Decompressed large array must equal the original data");
    }
}