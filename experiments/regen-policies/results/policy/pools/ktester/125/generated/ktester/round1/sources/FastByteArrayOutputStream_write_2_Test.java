package com.cedarsoftware.util;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.stream.Stream;

class FastByteArrayOutputStream_write_2_Test {

    private FastByteArrayOutputStream stream;

    @BeforeEach
    void setupBeforeEach() {
        // Use the default constructor (initial capacity = 32)
        stream = new FastByteArrayOutputStream();
    }

    @AfterEach
    void teardownAfterEach() {
        // Help GC – not strictly required
        stream = null;
    }

    private static Stream<Arguments> validWriteCases() {
        return Stream.of(// Write entire array with off=0 and len equal to array length
        Arguments.of("Write entire array (5 bytes)", new byte[] { 1, 2, 3, 4, 5 }, 0, 5, 5, new byte[] { 1, 2, 3, 4, 5 }), // Write a sub‑range of the source array (elements at indexes 2 and 3)
        Arguments.of("Write sub‑range (offset 2, len 2)", new byte[] { 10, 20, 30, 40, 50 }, 2, 2, 2, new byte[] { 30, 40 }), // Zero‑length write should be a no‑op
        Arguments.of("Zero‑length write (len=0)", new byte[] { 7, 8, 9 }, 0, 0, 0, new byte[0]), // off equals array length with len=0 – also a no‑op
        Arguments.of("Offset equals length with zero len", new byte[] { 1, 2, 3 }, 3, 0, 0, new byte[0]), // Write array that exactly fills the initial internal buffer (boundary condition)
        Arguments.of("Write exactly 10 bytes (boundary condition)", new byte[] { 0, 1, 2, 3, 4, 5, 6, 7, 8, 9 }, 0, 10, 10, new byte[] { 0, 1, 2, 3, 4, 5, 6, 7, 8, 9 }), // Write more bytes than the default internal capacity to trigger buffer growth
        Arguments.of("Write 36 bytes – triggers buffer growth", new byte[] { 0, 1, 2, 3, 4, 5, 6, 7, 8, 9, 10, 11, 12, 13, 14, 15, 16, 17, 18, 19, 20, 21, 22, 23, 24, 25, 26, 27, 28, 29, 30, 31, 32, 33, 34, 35 }, 0, 36, 36, new byte[] { 0, 1, 2, 3, 4, 5, 6, 7, 8, 9, 10, 11, 12, 13, 14, 15, 16, 17, 18, 19, 20, 21, 22, 23, 24, 25, 26, 27, 28, 29, 30, 31, 32, 33, 34, 35 }));
    }

    private static Stream<Arguments> invalidWriteCases() {
        return Stream.of(// Null byte array should throw IndexOutOfBoundsException
        Arguments.of("Null array", null, 0, 0), // Negative offset should throw IndexOutOfBoundsException
        Arguments.of("Negative offset", new byte[] { 1, 2, 3 }, -1, 1), // Negative length should throw IndexOutOfBoundsException
        Arguments.of("Negative length", new byte[] { 1, 2, 3 }, 0, -1), // Offset greater than array length should throw IndexOutOfBoundsException
        Arguments.of("Offset beyond array length", new byte[] { 1, 2, 3 }, 4, 0), // Offset + length exceeds array length should throw IndexOutOfBoundsException
        Arguments.of("Offset + length exceeds array length", new byte[] { 1, 2, 3 }, 2, 2));
    }

    @Test
    void writeWholeArray() {
        byte[] data = "abcdef".getBytes();
        stream.write(data, 0, data.length);
        assertEquals(data.length, stream.size());
        assertArrayEquals(data, stream.toByteArray());
    }

    @Test
    void writeWithOffsetAndLength() {
        // 10 bytes
        byte[] data = "HelloWorld".getBytes();
        // Write "World" (offset 5, length 5)
        stream.write(data, 5, 5);
        assertEquals(5, stream.size());
        assertArrayEquals("World".getBytes(), stream.toByteArray());
    }

    @Test
    void writeZeroLengthDoesNotChangeState() {
        byte[] data = "unchanged".getBytes();
        stream.write(data, 0, 0);
        assertEquals(0, stream.size());
        assertArrayEquals(new byte[0], stream.toByteArray());
    }

    @Test
    void multipleWritesAccumulateCorrectly() {
        byte[] part1 = "ABC".getBytes();
        byte[] part2 = "DEF".getBytes();
        stream.write(part1, 0, part1.length);
        stream.write(part2, 0, part2.length);
        assertEquals(6, stream.size());
        assertArrayEquals("ABCDEF".getBytes(), stream.toByteArray());
    }

    @Test
    void bufferExpandsWhenNeeded() {
        // The default capacity is 32. Write 40 bytes to force growth.
        byte[] data = new byte[40];
        for (int i = 0; i < data.length; i++) {
            data[i] = (byte) i;
        }
        stream.write(data, 0, data.length);
        assertEquals(40, stream.size());
        assertArrayEquals(data, stream.toByteArray());
    }

    @Test
    void writeNullArrayThrows() {
        assertThrows(IndexOutOfBoundsException.class, () -> stream.write(null, 0, 1));
    }

    @Test
    void writeNegativeOffsetThrows() {
        byte[] data = "test".getBytes();
        assertThrows(IndexOutOfBoundsException.class, () -> stream.write(data, -1, 2));
    }

    @Test
    void writeNegativeLengthThrows() {
        byte[] data = "test".getBytes();
        assertThrows(IndexOutOfBoundsException.class, () -> stream.write(data, 0, -2));
    }

    @Test
    void writeOffsetBeyondArrayLengthThrows() {
        byte[] data = "test".getBytes();
        assertThrows(IndexOutOfBoundsException.class, () -> stream.write(data, data.length + 1, 0));
    }

    @Test
    void writeOffsetPlusLengthBeyondArrayLengthThrows() {
        // length = 4
        byte[] data = "test".getBytes();
        // offset 2, length 3 => 5 > 4
        assertThrows(IndexOutOfBoundsException.class, () -> stream.write(data, 2, 3));
    }

    @Test
    void writeOffsetPlusLengthOverflowThrows() {
        byte[] data = new byte[10];
        // Choose values that cause integer overflow when added
        int offset = Integer.MAX_VALUE - 5;
        int len = 10;
        // The method checks (off + len) < 0 which becomes true on overflow
        assertThrows(IndexOutOfBoundsException.class, () -> stream.write(data, offset, len));
    }

    /**
     * Valid write scenarios – verifies resulting size and buffer content.
     */
    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("validWriteCases")
    void writeValidCases(String description, byte[] src, int off, int len, int expectedSize, byte[] expectedContent) {
        // Act
        stream.write(src, off, len);
        // Assert
        assertEquals(expectedSize, stream.size(), "Stream size after write should match expected");
        assertArrayEquals(expectedContent, stream.toByteArray(), "Buffer content after write should match expected");
    }

    /**
     * Invalid argument scenarios – expects {@link IndexOutOfBoundsException}.
     */
    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("invalidWriteCases")
    void writeExceptionCases(String description, byte[] src, int off, int len) {
        assertThrows(IndexOutOfBoundsException.class, () -> stream.write(src, off, len), "Expected IndexOutOfBoundsException for: " + description);
    }
}
