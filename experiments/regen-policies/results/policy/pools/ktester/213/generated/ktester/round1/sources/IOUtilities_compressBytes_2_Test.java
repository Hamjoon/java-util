package com.cedarsoftware.util;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import java.nio.charset.StandardCharsets;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.Random;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class IOUtilities_compressBytes_2_Test {

    /**
     * Sample data used for the compression / decompression round‑trip test.
     */
    private static final byte[] SAMPLE_DATA = "The quick brown fox jumps over the lazy dog".getBytes(StandardCharsets.UTF_8);

    /**
     * Simple holder class used to pass arguments from {@link #compressBytesArguments()}
     * into the parameterised test.
     */
    private static class ArgumentsHolder {

        final String group;

        final byte[] input;

        // can be null when no special check is required
        final String expectation;

        final String description;

        ArgumentsHolder(String group, byte[] input, String expectation, String description) {
            this.group = group;
            this.input = input;
            this.expectation = expectation;
            this.description = description;
        }

        @Override
        public String toString() {
            return group + " – " + description;
        }
    }

    /**
     * Helper that creates a byte array consisting of {@code count} repetitions of {@code value}.
     */
    private static byte[] repeat(byte value, int count) {
        byte[] arr = new byte[count];
        for (int i = 0; i < count; i++) {
            arr[i] = value;
        }
        return arr;
    }

    /**
     * Helper that creates an array filled with random bytes.
     */
    private static byte[] randomBytes(int size) {
        byte[] arr = new byte[size];
        // deterministic seed for reproducibility
        new Random(0xDEADBEEF).nextBytes(arr);
        return arr;
    }

    /**
     * Supplies arguments for the parameterised tests below.
     */
    private static Stream<ArgumentsHolder> compressBytesArguments() {
        return Stream.of(// empty array – non‑null result, round‑trip yields empty array
        new ArgumentsHolder("emptyArray", new byte[0], null, "Compressing an empty byte array should return a valid non‑null result; after uncompress it must be empty."), // small array "abc"
        new ArgumentsHolder("smallArray", new byte[] { 'a', 'b', 'c' }, null, "A small ASCII array should compress and round‑trip correctly."), // all same byte (20 zeroes)
        new ArgumentsHolder("allSameByte", repeat((byte) 0, 20), "compressedSmallerThanOriginal", "Highly compressible data should yield a smaller compressed representation and round‑trip correctly."), // large compressible (1 MiB of 'A')
        new ArgumentsHolder("largeCompressible", repeat((byte) 'A', 1024 * 1024), "significantlySmaller", "A 1 MiB array of identical bytes should compress to a fraction of the original size and round‑trip correctly."), // large incompressible (256 KiB of random data)
        new ArgumentsHolder("largeIncompressible", randomBytes(256 * 1024), "roundTripOnly", "Random data may not shrink; we only require a successful round‑trip."), // immutability check – any non‑trivial array
        new ArgumentsHolder("immutabilityCheck", new byte[] { 1, 2, 3, 4, 5 }, "differentReference", "The returned byte[] must be a new instance, not the same reference as the input."));
    }

    /**
     * Verify that a normal byte array can be compressed and then restored to its original form.
     */
    @Test
    void compressAndUncompressRoundTrip() {
        // given
        byte[] original = SAMPLE_DATA;
        // when
        byte[] compressed = IOUtilities.compressBytes(original);
        byte[] uncompressed = IOUtilities.uncompressBytes(compressed);
        // then
        assertNotNull(compressed, "Compressed result should not be null");
        assertTrue(compressed.length > 0, "Compressed result should contain data");
        // The compressed representation is usually smaller, but not guaranteed for very small inputs.
        // We only assert that it is not larger than the original for this typical data set.
        assertTrue(compressed.length <= original.length, "Compressed data should not be larger than the original for typical input");
        assertArrayEquals(original, uncompressed, "Decompressed bytes must match the original");
    }

    /**
     * An empty array should round‑trip without error and remain empty.
     */
    @Test
    void compressEmptyArray() {
        // given
        byte[] empty = new byte[0];
        // when
        byte[] compressed = IOUtilities.compressBytes(empty);
        byte[] uncompressed = IOUtilities.uncompressBytes(compressed);
        // then
        assertNotNull(compressed, "Compressed empty array should not be null");
        // Some implementations return an empty array for empty input.
        assertEquals(0, compressed.length, "Compressed empty array should have length 0");
        assertArrayEquals(empty, uncompressed, "Uncompressed empty array must be empty");
    }

    /**
     * Passing {@code null} should result in a {@link NullPointerException}.
     */
    @Test
    void compressNullArrayThrowsNPE() {
        // given
        byte[] nullArray = null;
        // when / then
        assertThrows(NullPointerException.class, () -> IOUtilities.compressBytes(nullArray));
    }

    /**
     * Parameterised test that runs through the various groups defined in the JSON file.
     *
     * <p>The test logic adapts based on the {@code expectation} field of the supplied {@link ArgumentsHolder}.</p>
     */
    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("compressBytesArguments")
    void compressBytes_variousGroups(ArgumentsHolder holder) {
        byte[] input = holder.input;
        // -----------------------------------------------------------------
        // 1. Null input – handled separately because the method throws NPE
        // -----------------------------------------------------------------
        if ("nullInput".equals(holder.group)) {
            assertThrows(NullPointerException.class, () -> IOUtilities.compressBytes(null), "compressBytes(null) must throw NullPointerException");
            return;
        }
        // -------------------------------------------------
        // 2. Perform compression
        // -------------------------------------------------
        byte[] compressed = IOUtilities.compressBytes(input);
        assertNotNull(compressed, "Compressed result must not be null for group: " + holder.group);
        // -------------------------------------------------
        // 3. Verify expectations specific to each group
        // -------------------------------------------------
        String expectation = holder.expectation;
        if (expectation == null) {
            // Default handling (e.g., empty array case)
            byte[] uncompressed = IOUtilities.uncompressBytes(compressed);
            assertArrayEquals(input, uncompressed, "Empty array round‑trip must yield an empty array.");
            return;
        }
        switch(expectation) {
            case "compressedSmallerThanOriginal":
                assertTrue(compressed.length < input.length, "Compressed data should be smaller than original for group: " + holder.group);
            // fall‑through
            case "significantlySmaller":
                // For the large compressible payload we demand at most 10 % of the original size.
                assertTrue(compressed.length < input.length * 0.1, "Compressed data should be significantly smaller (<10%) for group: " + holder.group);
            // fall‑through
            case "roundTripOnly":
                // -------------------------------------------------
                // 4. Round‑trip verification (uncompress and compare)
                // -------------------------------------------------
                byte[] uncompressed = IOUtilities.uncompressBytes(compressed);
                assertArrayEquals(input, uncompressed, "Round‑trip (compress → uncompress) must reproduce original data for group: " + holder.group);
                break;
            case "differentReference":
                // The method must return a new array instance, not the same reference.
                assertNotSame(input, compressed, "Returned array must be a different instance for group: " + holder.group);
                // Still verify round‑trip to guarantee correctness.
                byte[] roundTrip = IOUtilities.uncompressBytes(compressed);
                assertArrayEquals(input, roundTrip, "Round‑trip must still succeed for immutability test.");
                break;
            default:
                // Fallback – treat as simple round‑trip verification.
                byte[] uncompressedDefault = IOUtilities.uncompressBytes(compressed);
                assertArrayEquals(input, uncompressedDefault, "Round‑trip verification failed for group: " + holder.group);
                break;
        }
    }

    /**
     * Dedicated test for the explicit {@code null} input case, matching the JSON group
     * {@code compressBytes_nullInput}.
     */
    @Test
    @DisplayName("compressBytes(null) → NullPointerException")
    void compressBytes_nullInput() {
        assertThrows(NullPointerException.class, () -> IOUtilities.compressBytes(null), "Passing a null reference should cause a NullPointerException because the method accesses bytes.length.");
    }
}
