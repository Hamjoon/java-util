package com.cedarsoftware.util;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import java.io.IOException;
import java.util.stream.Stream;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.api.extension.ExtendWith;

@ExtendWith(MockitoExtension.class)
class FastByteArrayOutputStream_write_2_Test {

    /**
     * Instance under test – created fresh for each test method.
     */
    private FastByteArrayOutputStream stream;

    @BeforeEach
    void setupBeforeEach() {
        // Use the default constructor (initial capacity = 32) for all tests.
        stream = new FastByteArrayOutputStream();
    }

    @AfterEach
    void teardownAfterEach() {
        // Help GC – not strictly required but keeps the pattern consistent.
        stream = null;
    }

    private static Stream<Arguments> invalidParameterProvider() {
        return Stream.of(// null array
        Arguments.of("null array", null, 0, 1), // negative offset
        Arguments.of("negative offset", new byte[] { 1, 2, 3 }, -1, 1), // negative length
        Arguments.of("negative length", new byte[] { 1, 2, 3 }, 0, -1), // offset greater than array length
        Arguments.of("offset > array length", new byte[] { 1, 2, 3 }, 4, 0), // offset+len exceeds array length
        Arguments.of("offset+len exceeds length", new byte[] { 1, 2, 3 }, 2, 2), // integer overflow (off+len wraps to negative)
        Arguments.of("integer overflow", new byte[] { 0 }, 1, Integer.MAX_VALUE));
    }

    private static Stream<Arguments> validWriteProvider() {
        return Stream.of(// single slice
        Arguments.of("single slice (off=1,len=2) from {10,20,30,40}", new byte[] { 10, 20, 30, 40 }, 1, 2, new byte[] { 20, 30 }, 2), // zero length – should be a no‑op, buffer stays empty
        Arguments.of("zero‑length write (off=1,len=0) – no change", new byte[] { 5, 6, 7 }, 1, 0, new byte[] {}, 0), // full array
        Arguments.of("full array write (off=0,len=3)", new byte[] { 1, 2, 3 }, 0, 3, new byte[] { 1, 2, 3 }, 3), // ensure capacity expansion (100 bytes)
        Arguments.of("ensure capacity expansion with 100‑byte array", generateByteArray(100), 0, 100, generateByteArray(100), 100));
    }

    /**
     * Generates a byte array filled with incremental values 0,1,2,….
     *
     * @param length desired length of the array
     * @return a newly allocated byte array
     */
    private static byte[] generateByteArray(int length) {
        byte[] arr = new byte[length];
        for (int i = 0; i < length; i++) {
            arr[i] = (byte) i;
        }
        return arr;
    }

    @Test
    void writeValidArrayWithOffsetAndLength() {
        // 27 bytes
        byte[] source = "FastByteArrayOutputStream".getBytes();
        // Write a slice ("ByteArray")
        stream.write(source, 4, 9);
        assertEquals(9, stream.size());
        assertArrayEquals("ByteArray".getBytes(), stream.toByteArray());
    }

    @Test
    void writeWholeArrayWhenLengthEqualsArrayLength() {
        byte[] source = { 1, 2, 3, 4, 5 };
        stream.write(source, 0, source.length);
        assertEquals(source.length, stream.size());
        assertArrayEquals(source, stream.toByteArray());
    }

    @Test
    void writeTriggersBufferGrowth() {
        // Default capacity is 32. Write 40 bytes to force a growth.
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
        byte[] data = { 0, 1, 2 };
        assertThrows(IndexOutOfBoundsException.class, () -> stream.write(data, -1, 2));
    }

    @Test
    void writeNegativeLengthThrows() {
        byte[] data = { 0, 1, 2 };
        assertThrows(IndexOutOfBoundsException.class, () -> stream.write(data, 0, -5));
    }

    @Test
    void writeOffsetGreaterThanArrayLengthThrows() {
        byte[] data = { 0, 1, 2 };
        assertThrows(IndexOutOfBoundsException.class, () -> stream.write(data, 4, 1));
    }

    @Test
    void writeOffsetPlusLengthExceedsArrayLengthThrows() {
        byte[] data = { 0, 1, 2, 3, 4 };
        // off = 3, len = 3 => off+len = 6 > data.length (5)
        assertThrows(IndexOutOfBoundsException.class, () -> stream.write(data, 3, 3));
    }

    @Test
    void writeOffsetPlusLengthNegativeDueToOverflowThrows() {
        // This reproduces the overflow scenario from the original test suite.
        byte[] data = new byte[10];
        // valid offset
        int offset = 5;
        // huge length that overflows when added
        int length = Integer.MAX_VALUE;
        assertThrows(IndexOutOfBoundsException.class, () -> stream.write(data, offset, length));
    }

    @Test
    void streamRemainsUsableAfterFailedWrite() {
        byte[] data = { 9, 8, 7 };
        // First, cause a failure.
        assertThrows(IndexOutOfBoundsException.class, () -> stream.write(data, -1, 1));
        // Now perform a valid write and verify normal behaviour.
        stream.write(data, 0, data.length);
        assertEquals(3, stream.size());
        assertArrayEquals(data, stream.toByteArray());
    }

    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("invalidParameterProvider")
    void writeInvalidParameters(String description, byte[] b, int off, int len) {
        assertThrows(IndexOutOfBoundsException.class, () -> stream.write(b, off, len), description);
    }

    @ParameterizedTest(name = "[{index}] {4}")
    @MethodSource("validWriteProvider")
    void writeValidScenarios(String description, byte[] source, int off, int len, byte[] expectedBuffer, int expectedSize) {
        stream.write(source, off, len);
        assertEquals(expectedSize, stream.size(), description);
        assertArrayEquals(expectedBuffer, stream.toByteArray(), description);
    }

    @Test
    void writeMultipleSequentialWrites() {
        // first write
        byte[] first = { 1, 2, 3 };
        stream.write(first, 0, first.length);
        assertEquals(3, stream.size());
        assertArrayEquals(first, stream.toByteArray());
        // second write – appends
        byte[] second = { 4, 5 };
        stream.write(second, 0, second.length);
        byte[] expected = { 1, 2, 3, 4, 5 };
        assertEquals(5, stream.size());
        assertArrayEquals(expected, stream.toByteArray());
    }

    @Test
    void writeAfterReset() {
        // initial write
        byte[] initial = { 9, 9, 9 };
        stream.write(initial, 0, initial.length);
        assertEquals(3, stream.size());
        assertArrayEquals(initial, stream.toByteArray());
        // reset the stream
        stream.reset();
        assertEquals(0, stream.size());
        // write new data after reset
        byte[] after = { 1, 2 };
        stream.write(after, 0, after.length);
        assertEquals(2, stream.size());
        assertArrayEquals(after, stream.toByteArray());
    }
}