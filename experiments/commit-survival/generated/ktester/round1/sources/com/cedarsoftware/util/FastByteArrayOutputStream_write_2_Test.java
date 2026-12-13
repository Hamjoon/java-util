package com.cedarsoftware.util;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import java.util.Arrays;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.*;
import java.util.stream.Stream;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.api.extension.ExtendWith;

@ExtendWith(MockitoExtension.class)
class FastByteArrayOutputStream_write_2_Test {

    private FastByteArrayOutputStream stream;

    @BeforeEach
    void setupBeforeEach() {
        // Each test gets a fresh instance with the default initial capacity (32 bytes).
        stream = new FastByteArrayOutputStream();
    }

    @AfterEach
    void teardownAfterEach() {
        // Explicitly release reference – not strictly required but keeps the pattern clear.
        stream = null;
    }

    // ---------- Helper utilities ----------
    private static byte[] parseByteArray(String repr) {
        // Removes surrounding brackets and whitespace, then parses comma‑separated ints.
        String trimmed = repr.replaceAll("[\\[\\]\\s]", "");
        if (trimmed.isEmpty()) {
            return new byte[0];
        }
        String[] parts = trimmed.split(",");
        byte[] result = new byte[parts.length];
        for (int i = 0; i < parts.length; i++) {
            result[i] = (byte) Integer.parseInt(parts[i]);
        }
        return result;
    }

    // ---------- Normal operation ----------
    private static Stream<Arguments> normalOperationProvider() {
        return Stream.of(// Write whole array
        Arguments.of(parseByteArray("[10, 20, 30, 40, 50]"), 0, 5, 5, parseByteArray("[10, 20, 30, 40, 50]")), // Write sub‑range
        Arguments.of(parseByteArray("[1, 2, 3, 4, 5]"), 1, 3, 3, parseByteArray("[2, 3, 4]")), // Zero‑length write
        Arguments.of(parseByteArray("[99]"), 0, 0, 0, new byte[0]));
    }

    // ---------- Exception handling ----------
    private static Stream<Arguments> exceptionHandlingProvider() {
        return Stream.of(// Null source array
        Arguments.of(null, 0, 1), // Negative offset
        Arguments.of(parseByteArray("[10, 20, 30]"), -1, 1), // Negative length
        Arguments.of(parseByteArray("[10, 20, 30]"), 0, -5), // Offset larger than array length
        Arguments.of(parseByteArray("[1, 2, 3]"), 4, 0), // off + len exceeds array length
        Arguments.of(parseByteArray("[1, 2, 3, 4]"), 2, 3), // overflow case
        Arguments.of(parseByteArray("[0]"), Integer.MAX_VALUE, 1));
    }

    // ---------- Capacity expansion ----------
    private static Stream<Arguments> capacityExpansionProvider() {
        byte[] data = new byte[100];
        for (int i = 0; i < data.length; i++) {
            data[i] = (byte) i;
        }
        return Stream.of(Arguments.of(data, 0, 100, 100, data));
    }

    @Test
    void writeWholeArray() {
        // 10 bytes
        byte[] data = "ABCDEFGHIJ".getBytes();
        stream.write(data, 0, data.length);
        assertEquals(data.length, stream.size(), "Size should match the number of bytes written");
        assertArrayEquals(data, stream.toByteArray(), "The internal buffer should contain exactly the written bytes");
    }

    @Test
    void writeWithOffsetAndLength() {
        // 10 bytes
        byte[] source = "HelloWorld".getBytes();
        // Write the substring "lloWo" (offset 2, length 5)
        stream.write(source, 2, 5);
        byte[] expected = "lloWo".getBytes();
        assertEquals(expected.length, stream.size());
        assertArrayEquals(expected, stream.toByteArray());
    }

    @Test
    void writeZeroLengthIsNoOp() {
        byte[] data = "Sample".getBytes();
        // length 0
        stream.write(data, 0, 0);
        assertEquals(0, stream.size(), "Writing zero bytes must not change the size");
        assertArrayEquals(new byte[0], stream.toByteArray(), "The internal buffer should remain empty");
    }

    @Test
    void writeCausesBufferExpansion() {
        // Default capacity is 32. Write 40 bytes to force an expansion.
        byte[] large = new byte[40];
        for (int i = 0; i < large.length; i++) {
            large[i] = (byte) i;
        }
        stream.write(large, 0, large.length);
        assertEquals(large.length, stream.size(), "Size must reflect all bytes written after expansion");
        assertArrayEquals(large, stream.toByteArray(), "All bytes must be correctly stored after the internal buffer grows");
    }

    @Test
    void writeNullArrayThrows() {
        assertThrows(IndexOutOfBoundsException.class, () -> stream.write(null, 0, 1), "Passing a null array must result in IndexOutOfBoundsException");
    }

    @Test
    void writeNegativeOffsetThrows() {
        byte[] data = "abc".getBytes();
        assertThrows(IndexOutOfBoundsException.class, () -> stream.write(data, -1, 1), "Negative offset must trigger IndexOutOfBoundsException");
    }

    @Test
    void writeNegativeLengthThrows() {
        byte[] data = "abc".getBytes();
        assertThrows(IndexOutOfBoundsException.class, () -> stream.write(data, 0, -1), "Negative length must trigger IndexOutOfBoundsException");
    }

    @Test
    void writeOffsetGreaterThanArrayLengthThrows() {
        byte[] data = "abc".getBytes();
        assertThrows(IndexOutOfBoundsException.class, () -> stream.write(data, data.length + 1, 0), "Offset beyond array length must trigger IndexOutOfBoundsException");
    }

    @Test
    void writeOffsetPlusLengthBeyondArrayLengthThrows() {
        byte[] data = "abc".getBytes();
        // offset 2, length 2 => 4 > 3
        assertThrows(IndexOutOfBoundsException.class, () -> stream.write(data, 2, 2), "offset+len exceeding array length must trigger IndexOutOfBoundsException");
    }

    @Test
    void writeOffsetPlusLengthOverflowThrows() {
        byte[] data = new byte[10];
        // Use Integer.MAX_VALUE to cause overflow in (off + len)
        assertThrows(IndexOutOfBoundsException.class, () -> stream.write(data, Integer.MAX_VALUE - 5, 10), "Integer overflow in offset+len must trigger IndexOutOfBoundsException");
    }

    @ParameterizedTest(name = "Normal operation – write({2}) bytes from offset {1}")
    @MethodSource("normalOperationProvider")
    void testNormalOperation(byte[] source, int off, int len, int expectedSize, byte[] expectedBuffer) {
        stream.write(source, off, len);
        assertEquals(expectedSize, stream.size(), "Unexpected size after write");
        assertArrayEquals(expectedBuffer, stream.toByteArray(), "Buffer content does not match expected");
    }

    @ParameterizedTest(name = "Exception handling – write(off={1}, len={2})")
    @MethodSource("exceptionHandlingProvider")
    void testExceptionHandling(byte[] source, int off, int len) {
        assertThrows(IndexOutOfBoundsException.class, () -> stream.write(source, off, len), "Expected IndexOutOfBoundsException for illegal arguments");
    }

    @ParameterizedTest(name = "Capacity expansion – write {2} bytes")
    @MethodSource("capacityExpansionProvider")
    void testCapacityExpansion(byte[] source, int off, int len, int expectedSize, byte[] expectedBuffer) {
        stream.write(source, off, len);
        assertEquals(expectedSize, stream.size(), "Size after large write should reflect all bytes");
        assertArrayEquals(expectedBuffer, stream.toByteArray(), "All bytes must be present after buffer growth");
    }

    // ---------- Multiple sequential writes ----------
    @Test
    @DisplayName("Multiple sequential writes should concatenate data")
    void testMultipleSequentialWrites() {
        byte[] first = parseByteArray("[1,2,3]");
        byte[] second = parseByteArray("[4,5,6]");
        stream.write(first, 0, first.length);
        stream.write(second, 0, second.length);
        assertEquals(6, stream.size(), "Final size should be sum of both writes");
        assertArrayEquals(parseByteArray("[1,2,3,4,5,6]"), stream.toByteArray(), "Buffer must contain bytes in the order they were written");
    }

    // ---------- Write after reset ----------
    @Test
    @DisplayName("Write after reset should start from an empty state")
    void testWriteAfterReset() {
        byte[] initial = parseByteArray("[7,8,9]");
        byte[] afterReset = parseByteArray("[10,11]");
        stream.write(initial, 0, initial.length);
        // clear the stream
        stream.reset();
        stream.write(afterReset, 0, afterReset.length);
        assertEquals(2, stream.size(), "Size after reset + write should reflect only the second write");
        assertArrayEquals(afterReset, stream.toByteArray(), "Buffer must contain only the bytes written after reset");
    }

    // ---------- Zero‑length with non‑zero offset ----------
    @Test
    @DisplayName("Zero‑length write with a valid non‑zero offset leaves stream unchanged")
    void testZeroLengthNonZeroOffset() {
        byte[] source = parseByteArray("[1,2,3]");
        // len = 0
        stream.write(source, 2, 0);
        assertEquals(0, stream.size(), "Size must remain zero after a zero‑length write");
        assertArrayEquals(new byte[0], stream.toByteArray(), "Buffer must stay empty after zero‑length write");
    }

    // ---------- Write at array end ----------
    @Test
    @DisplayName("Writing a single byte from the last position of the source array")
    void testWriteAtArrayEnd() {
        byte[] source = parseByteArray("[5,6,7]");
        // should write only the byte 7
        stream.write(source, 2, 1);
        assertEquals(1, stream.size(), "Size should be 1 after writing the last byte");
        assertArrayEquals(parseByteArray("[7]"), stream.toByteArray(), "Buffer must contain exactly the last byte of the source array");
    }
}