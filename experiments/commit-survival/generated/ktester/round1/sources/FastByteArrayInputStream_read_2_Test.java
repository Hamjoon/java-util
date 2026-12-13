package com.cedarsoftware.util;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import static org.junit.jupiter.api.Assertions.*;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.Arguments;
import java.io.IOException;
import java.util.stream.Stream;
import java.util.Arrays;

@ExtendWith(MockitoExtension.class)
class FastByteArrayInputStream_read_2_Test {

    /**
     * A reusable source array for the majority of the tests.
     */
    private static final byte[] SOURCE = new byte[] { 10, 20, 30, 40, 50 };

    /**
     * Instance under test – created fresh for each test method.
     */
    private FastByteArrayInputStream stream;

    @BeforeEach
    void setupBeforeEach() {
        // Each test gets a fresh stream starting at position 0.
        stream = new FastByteArrayInputStream(SOURCE.clone());
    }

    @AfterEach
    void teardownAfterEach() {
        // Explicitly close the stream – the implementation allows further reads,
        // but closing is good practice and mirrors real‑world usage.
        try {
            stream.close();
        } catch (Exception ignored) {
            // Ignored – close() does not throw for this class.
        }
        stream = null;
    }

    static Stream<Arguments> nullPointerExceptionProvider() {
        return Stream.of(// the only case defined in the JSON
        Arguments.of(null, 0, 1));
    }

    static Stream<Arguments> indexOutOfBoundsProvider() {
        return Stream.of(// negative offset
        Arguments.of(new byte[10], -1, 5), // negative length
        Arguments.of(new byte[10], 0, -3), // len exceeds remaining space in destination array
        Arguments.of(new byte[5], 2, 4), // offset beyond array length with zero length (still illegal per spec)
        Arguments.of(new byte[5], 6, 0), // offset equal to array length with positive length
        Arguments.of(new byte[5], 5, 1));
    }

    static Stream<Arguments> zeroLengthReadProvider() {
        return Stream.of(Arguments.of(new byte[10], 0), // non‑zero offset case
        Arguments.of(new byte[10], 5));
    }

    @Test
    void readFullArrayReturnsExactLength() {
        byte[] dest = new byte[SOURCE.length];
        int bytesRead = stream.read(dest, 0, dest.length);
        assertEquals(SOURCE.length, bytesRead, "Should read all available bytes");
        assertArrayEquals(SOURCE, dest, "Destination buffer must contain the original data");
    }

    @Test
    void readPartialWhenRequestedLengthExceedsAvailable() {
        // Request more bytes than are left in the stream.
        byte[] dest = new byte[10];
        int bytesRead = stream.read(dest, 0, dest.length);
        assertEquals(SOURCE.length, bytesRead, "Should only read the amount that exists");
        assertArrayEquals(SOURCE, java.util.Arrays.copyOf(dest, SOURCE.length), "Only the first part of dest should be filled with source data");
    }

    @Test
    void readZeroLengthReturnsZeroAndDoesNotAdvancePosition() {
        byte[] dest = new byte[5];
        int bytesRead = stream.read(dest, 2, 0);
        assertEquals(0, bytesRead, "Reading zero bytes must return 0");
        // Position should still be at the start; a subsequent read of one byte must return the first element.
        assertEquals(SOURCE[0], stream.read(), "Position must not have moved after zero‑length read");
    }

    @Test
    void readAfterEndOfStreamReturnsMinusOne() {
        byte[] dest = new byte[SOURCE.length];
        // Exhaust the stream.
        assertEquals(SOURCE.length, stream.read(dest, 0, dest.length));
        // Subsequent read should signal EOF.
        assertEquals(-1, stream.read(dest, 0, 1), "Reading past the end must return -1");
    }

    @Test
    void readWithOffsetWritesToCorrectPositionInDestination() {
        // extra space before and after
        byte[] dest = new byte[7];
        // should copy 10,20,30 into indices 2‑4
        int bytesRead = stream.read(dest, 2, 3);
        assertEquals(3, bytesRead);
        assertEquals(0, dest[0]);
        assertEquals(0, dest[1]);
        assertEquals(10, dest[2]);
        assertEquals(20, dest[3]);
        assertEquals(30, dest[4]);
        assertEquals(0, dest[5]);
        assertEquals(0, dest[6]);
    }

    @Test
    void readWithNullBufferThrowsNullPointerException() {
        assertThrows(NullPointerException.class, () -> stream.read(null, 0, 1), "Passing a null destination buffer must throw NPE");
    }

    @Test
    void readWithNegativeOffsetThrowsIndexOutOfBoundsException() {
        byte[] dest = new byte[5];
        assertThrows(IndexOutOfBoundsException.class, () -> stream.read(dest, -1, 2), "Negative offset should cause IOBE");
    }

    @Test
    void readWithNegativeLengthThrowsIndexOutOfBoundsException() {
        byte[] dest = new byte[5];
        assertThrows(IndexOutOfBoundsException.class, () -> stream.read(dest, 0, -3), "Negative length should cause IOBE");
    }

    @Test
    void readWithOffsetAndLengthBeyondBufferBoundsThrowsIndexOutOfBoundsException() {
        byte[] dest = new byte[5];
        // off + len = 6 > dest.length (5)
        assertThrows(IndexOutOfBoundsException.class, () -> stream.read(dest, 2, 4), "off+len exceeding buffer length must cause IOBE");
    }

    /**
     * Group: NullPointerException
     */
    @ParameterizedTest(name = "[{index}] read(null, {1}, {2}) → NPE")
    @MethodSource("nullPointerExceptionProvider")
    void readNullBufferThrowsNPE(byte[] dest, int off, int len) {
        assertThrows(NullPointerException.class, () -> stream.read(dest, off, len), "Passing a null destination buffer must throw NullPointerException");
    }

    /**
     * Group: IndexOutOfBoundsException (standard guard checks)
     */
    @ParameterizedTest(name = "[{index}] read(b, {1}, {2}) → IOBE")
    @MethodSource("indexOutOfBoundsProvider")
    void readWithInvalidParametersThrowsIOOBE(byte[] dest, int off, int len) {
        assertThrows(IndexOutOfBoundsException.class, () -> stream.read(dest, off, len), "Invalid offset/length combination must throw IndexOutOfBoundsException");
    }

    /**
     * Group: ZeroLengthRead – len == 0
     */
    @ParameterizedTest(name = "[{index}] read(b, {1}, 0) → 0")
    @MethodSource("zeroLengthReadProvider")
    void readZeroLengthReturnsZero(byte[] dest, int off) {
        int result = stream.read(dest, off, 0);
        assertEquals(0, result, "Reading zero bytes must return 0");
        // Ensure position has not moved – a subsequent single‑byte read must return the first element.
        assertEquals(SOURCE[0] & 0xFF, stream.read(), "Stream position must be unchanged after a zero‑length read");
    }

    /**
     * Group: NormalRead – typical successful read
     */
    @Test
    void normalReadCopiesCorrectSlice() {
        byte[] dest = new byte[5];
        int bytesRead = stream.read(dest, 1, 3);
        assertEquals(3, bytesRead, "Should read exactly the requested length");
        assertArrayEquals(new byte[] { 0, 10, 20, 30, 0 }, dest, "Destination should contain the copied slice at the specified offset");
    }

    /**
     * Group: ReadWithLenGreaterThanAvailable
     */
    @Test
    void readLenGreaterThanAvailableIsTruncated() {
        // Stream contains 5 bytes; we will first consume 3 of them.
        byte[] dummy = new byte[3];
        assertEquals(3, stream.read(dummy, 0, 3));
        // Now only 2 bytes remain.
        byte[] dest = new byte[6];
        // request 5, only 2 available
        int bytesRead = stream.read(dest, 2, 5);
        assertEquals(2, bytesRead, "Method must truncate length to the amount available");
        // first remaining byte (original index 3)
        assertEquals(10, dest[2]);
        // second remaining byte (original index 4)
        assertEquals(20, dest[3]);
    }

    /**
     * Group: FullReadExact – request exactly the remaining bytes
     */
    @Test
    void fullReadExactConsumesAllBytes() {
        byte[] dest = new byte[5];
        int bytesRead = stream.read(dest, 0, 5);
        assertEquals(5, bytesRead);
        assertArrayEquals(SOURCE, dest);
        // Position is now at EOF – a subsequent read must return -1.
        assertEquals(-1, stream.read(dest, 0, 1));
    }

    /**
     * Group: FullReadThenEOF – two successive calls
     */
    @Test
    void fullReadThenEofSecondCallReturnsMinusOne() {
        byte[] dest = new byte[4];
        // First call reads the whole buffer (source length is 5, but we request 4 – still leaves 1 byte)
        assertEquals(4, stream.read(dest, 0, 4));
        // Read the remaining single byte
        assertEquals(1, stream.read(dest, 0, 1));
        // Now EOF
        assertEquals(-1, stream.read(dest, 0, 1));
    }

    /**
     * Group: EmptyBufferEOF – stream constructed with an empty array
     */
    @Test
    void emptyBufferImmediatelyReturnsMinusOne() {
        FastByteArrayInputStream emptyStream = new FastByteArrayInputStream(new byte[0]);
        byte[] dest = new byte[5];
        assertEquals(-1, emptyStream.read(dest, 0, 5), "Reading from an empty FastByteArrayInputStream must return -1");
        // Clean‑up
        try {
            emptyStream.close();
        } catch (IOException ignored) {
        }
    }

    /**
     * Group: OffsetAtArrayBoundary – off == array length, len == 0
     */
    @Test
    void offsetAtArrayBoundaryWithZeroLengthReturnsZero() {
        byte[] dest = new byte[5];
        int result = stream.read(dest, 5, 0);
        assertEquals(0, result, "Zero‑length read with offset at array boundary must return 0");
    }

    /**
     * Group: ReadWithExactFitInArray – b.length - off == len
     */
    @Test
    void readWithExactFitInArrayCopiesWithoutOverflow() {
        byte[] dest = new byte[5];
        // fits exactly into indices 2‑4
        int bytesRead = stream.read(dest, 2, 3);
        assertEquals(3, bytesRead);
        assertArrayEquals(new byte[] { 0, 0, 10, 20, 30 }, dest);
    }

    /**
     * Group: ReadSingleByte – len == 1
     */
    @Test
    void readSingleByteAdvancesPosition() {
        byte[] dest = new byte[3];
        int bytesRead = stream.read(dest, 0, 1);
        assertEquals(1, bytesRead);
        assertEquals(10, dest[0]);
        // Verify that the next byte would be the second element.
        assertEquals(20, stream.read());
    }

    /**
     * Group: SequentialReadPartTwo – two consecutive reads
     */
    @Test
    void sequentialReadPartTwoCompletesRemainingBytes() {
        // First read: 2 bytes
        byte[] first = new byte[4];
        assertEquals(2, stream.read(first, 0, 2));
        // Second read: remaining 2 bytes (stream originally had 4 bytes for this test)
        FastByteArrayInputStream fourByteStream = new FastByteArrayInputStream(new byte[] { 1, 2, 3, 4 });
        byte[] second = new byte[4];
        // reads 1,2
        assertEquals(2, fourByteStream.read(second, 0, 2));
        // reads 3,4
        assertEquals(2, fourByteStream.read(second, 2, 2));
        assertArrayEquals(new byte[] { 1, 2, 3, 4 }, second);
        // EOF now
        assertEquals(-1, fourByteStream.read(second, 0, 1));
        try {
            fourByteStream.close();
        } catch (IOException ignored) {
        }
    }

    /**
     * Group: ReadAfterEndOfStreamReturnsMinusOne (duplicate of EndOfStream)
     */
    @Test
    void readAfterEndOfStreamReturnsMinusOneDuplicate() {
        byte[] dest = new byte[SOURCE.length];
        assertEquals(SOURCE.length, stream.read(dest, 0, dest.length));
        assertEquals(-1, stream.read(dest, 0, 1));
    }
}
