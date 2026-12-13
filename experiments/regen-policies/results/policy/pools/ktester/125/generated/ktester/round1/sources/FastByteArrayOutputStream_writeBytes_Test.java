package com.cedarsoftware.util;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.Arguments;
import java.io.IOException;
import java.util.Arrays;
import java.util.stream.IntStream;
import java.util.stream.Stream;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class FastByteArrayOutputStream_writeBytes_Test {

    private static Stream<Arguments> singleWriteProvider() {
        // Normal non‑empty array
        byte[] normal = new byte[] { 0x01, 0x02, 0x03 };
        // Empty array
        byte[] empty = new byte[0];
        // Single‑byte array
        byte[] single = new byte[] { (byte) 0xAB };
        // Array with negative values (signed bytes)
        byte[] negative = new byte[] { (byte) 0xFF, (byte) 0x80, (byte) 0x00 };
        // Full unsigned range 0‑255
        byte[] fullRange = new byte[256];
        for (int i = 0; i < 256; i++) {
            fullRange[i] = (byte) i;
        }
        // Large 1 MiB array filled with incremental values (0,1,2,…)
        byte[] large = new byte[1024 * 1024];
        for (int i = 0; i < large.length; i++) {
            large[i] = (byte) (i & 0xFF);
        }
        return Stream.of(Arguments.of("Writes a normal non‑empty byte array", normal, normal.length, normal), Arguments.of("Writes an empty byte array", empty, 0, empty), Arguments.of("Writes a single‑byte array", single, 1, single), Arguments.of("Writes an array containing negative byte values", negative, 3, negative), Arguments.of("Writes the full byte range (0‑255)", fullRange, 256, fullRange), Arguments.of("Writes a large 1 MiB array (buffer growth)", large, large.length, large));
    }

    @Test
    void testWriteBytesWritesFullArray() {
        FastByteArrayOutputStream stream = new FastByteArrayOutputStream();
        byte[] data = "HelloWorld".getBytes();
        stream.writeBytes(data);
        assertEquals(data.length, stream.size(), "Size after writeBytes should match the length of the input array");
        assertArrayEquals(data, stream.toByteArray(), "Content of the stream should be identical to the input array");
    }

    @Test
    void testWriteBytesWithEmptyArray() {
        FastByteArrayOutputStream stream = new FastByteArrayOutputStream();
        byte[] empty = new byte[0];
        stream.writeBytes(empty);
        assertEquals(0, stream.size(), "Size should remain zero when writing an empty array");
        assertArrayEquals(empty, stream.toByteArray(), "toByteArray should return an empty array after writing an empty array");
    }

    @Test
    void testWriteBytesNullArrayThrowsNPE() {
        FastByteArrayOutputStream stream = new FastByteArrayOutputStream();
        assertThrows(NullPointerException.class, () -> stream.writeBytes(null), "Calling writeBytes with a null argument should throw NullPointerException");
    }

    @ParameterizedTest(name = "{index}: {0}")
    @MethodSource("singleWriteProvider")
    void testWriteBytesVariousScenarios(String description, byte[] input, int expectedSize, byte[] expectedContent) {
        FastByteArrayOutputStream stream = new FastByteArrayOutputStream();
        stream.writeBytes(input);
        assertEquals(expectedSize, stream.size(), "Size after writeBytes should match expected size");
        assertArrayEquals(expectedContent, stream.toByteArray(), "Content of the stream should match expected bytes");
    }

    @Test
    void testWriteBytesCumulativeWrites() {
        FastByteArrayOutputStream stream = new FastByteArrayOutputStream();
        byte[] first = new byte[] { 0x10, 0x20 };
        byte[] second = new byte[] { 0x30, 0x40, 0x50 };
        stream.writeBytes(first);
        stream.writeBytes(second);
        byte[] expected = new byte[] { 0x10, 0x20, 0x30, 0x40, 0x50 };
        assertEquals(expected.length, stream.size(), "Size after two writeBytes calls should be the sum of both arrays");
        assertArrayEquals(expected, stream.toByteArray(), "Content should be the concatenation of both writes");
    }

    @Test
    void testWriteBytesAfterReset() {
        FastByteArrayOutputStream stream = new FastByteArrayOutputStream();
        byte[] initial = new byte[] { 0x01, 0x02, 0x03 };
        stream.writeBytes(initial);
        assertEquals(3, stream.size());
        // clear the buffer
        stream.reset();
        byte[] afterReset = new byte[] { 0x0A, 0x0B };
        stream.writeBytes(afterReset);
        assertEquals(afterReset.length, stream.size(), "Size after reset and new write should reflect only the new data");
        assertArrayEquals(afterReset, stream.toByteArray(), "Buffer should contain only the data written after reset");
    }

    @Test
    void testWriteBytesAfterClose() throws IOException {
        FastByteArrayOutputStream stream = new FastByteArrayOutputStream();
        byte[] first = new byte[] { 0x55 };
        stream.writeBytes(first);
        // should be a no‑op
        stream.close();
        byte[] more = new byte[] { 0x66, 0x77 };
        stream.writeBytes(more);
        byte[] expected = new byte[] { 0x55, 0x66, 0x77 };
        assertEquals(expected.length, stream.size(), "Size after close and further writes should include all bytes");
        assertArrayEquals(expected, stream.toByteArray(), "Content should include bytes written before and after close");
    }

    @Test
    void testWriteBytesMultipleModerateWritesCausingGrowth() {
        FastByteArrayOutputStream stream = new FastByteArrayOutputStream();
        final int chunkCount = 4;
        // 256 KB
        final int chunkSize = 256 * 1024;
        byte[][] chunks = new byte[chunkCount][chunkSize];
        // Fill each chunk with a distinct pattern (all bytes = chunk index)
        for (int i = 0; i < chunkCount; i++) {
            Arrays.fill(chunks[i], (byte) i);
        }
        // Write each chunk sequentially
        for (byte[] chunk : chunks) {
            stream.writeBytes(chunk);
        }
        int expectedTotalSize = chunkCount * chunkSize;
        assertEquals(expectedTotalSize, stream.size(), "Total size after all chunk writes should equal sum of chunk sizes");
        byte[] allData = stream.toByteArray();
        assertEquals(expectedTotalSize, allData.length, "toByteArray length should match total size");
        // Verify each segment retains its pattern
        for (int i = 0; i < chunkCount; i++) {
            int offset = i * chunkSize;
            byte expectedByte = (byte) i;
            for (int j = 0; j < chunkSize; j++) {
                assertEquals(expectedByte, allData[offset + j], String.format("Byte at overall index %d (chunk %d, offset %d) should be 0x%02X", offset + j, i, j, expectedByte));
            }
        }
    }
}
