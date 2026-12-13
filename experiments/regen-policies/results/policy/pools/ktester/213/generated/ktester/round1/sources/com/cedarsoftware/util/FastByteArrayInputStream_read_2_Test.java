package com.cedarsoftware.util;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.stream.Stream;
import static org.junit.jupiter.params.provider.Arguments.arguments;
import org.junit.jupiter.api.extension.ExtendWith;

@ExtendWith(MockitoExtension.class)
class FastByteArrayInputStream_read_2_Test {

    private FastByteArrayInputStream stream;

    private byte[] sourceData;

    private byte[] destBuffer;

    @BeforeEach
    void setupBeforeEach() {
        // Default initialisation – individual tests may override these fields
        sourceData = new byte[] { 0, 1, 2, 3, 4, 5, 6, 7, 8, 9 };
        stream = new FastByteArrayInputStream(sourceData);
        destBuffer = new byte[10];
    }

    @AfterEach
    void teardownAfterEach() {
        // Help GC and ensure no test leaks state
        stream = null;
        sourceData = null;
        destBuffer = null;
    }

    static Stream<Arguments> nullPointerExceptionProvider() {
        return Stream.of(arguments("Calling read with a null destination array must throw NullPointerException.", null, 0, 1));
    }

    static Stream<Arguments> indexOutOfBoundsExceptionProvider() {
        return Stream.of(arguments("Negative offset should trigger IndexOutOfBoundsException.", new byte[5], -1, 2), arguments("Negative length should trigger IndexOutOfBoundsException.", new byte[5], 0, -3), arguments("off + len exceeds destination array length, should trigger IndexOutOfBoundsException.", new byte[5], 3, 3));
    }

    static Stream<Arguments> eofProvider() {
        return Stream.of(arguments("When the stream position is already at the end (pos >= count), read should return -1.", new byte[10], 0, 5));
    }

    static Stream<Arguments> truncateProvider() {
        // after consuming 5 bytes the stream will have exactly 5 bytes left
        return Stream.of(arguments("Stream contains 5 bytes left; requested len (8) exceeds available, method should copy only 5 bytes and return 5.", new byte[10], 0, 8, 5));
    }

    static Stream<Arguments> zeroLengthProvider() {
        return Stream.of(arguments("When len is zero, method should return 0 without modifying the stream position.", new byte[10], 2, 0, 0));
    }

    static Stream<Arguments> normalReadProvider() {
        return Stream.of(arguments("Stream has at least 3 bytes remaining; read should copy 3 bytes starting at offset 0 and return 3.", new byte[5], 0, 3, 3), arguments("Read 4 bytes into destination array starting at index 2; verify that bytes are placed correctly and method returns 4.", new byte[7], 2, 4, 4), // The third case expects the stream to have exactly 3 bytes left.
        // We will advance the stream position in the test method for this case.
        arguments("Exact remaining bytes scenario: stream has exactly 3 bytes left; read should return 3 and advance position to end.", new byte[4], 1, 3, 3));
    }

    @Test
    void readFullBuffer() {
        // given
        int len = sourceData.length;
        // when
        int bytesRead = stream.read(destBuffer, 0, len);
        // then
        assertEquals(len, bytesRead);
        assertArrayEquals(sourceData, destBuffer);
    }

    @Test
    void readWithOffsetAndPartialLength() {
        // given
        // full length, rest stay zero
        byte[] expected = new byte[destBuffer.length];
        expected[2] = sourceData[0];
        expected[3] = sourceData[1];
        // when
        int bytesRead = stream.read(destBuffer, 2, 2);
        // then
        assertEquals(2, bytesRead);
        assertArrayEquals(expected, destBuffer);
    }

    @Test
    void readWhenRequestedLengthExceedsAvailable() {
        // given
        // request length equal to the destination buffer length (10) – larger than sourceData length (10) is fine
        int requestLen = destBuffer.length;
        // when
        int bytesRead = stream.read(destBuffer, 0, requestLen);
        // then
        assertEquals(sourceData.length, bytesRead);
        // only the first sourceData.length bytes should be copied
        byte[] expected = new byte[destBuffer.length];
        System.arraycopy(sourceData, 0, expected, 0, sourceData.length);
        assertArrayEquals(expected, destBuffer);
    }

    @Test
    void readZeroLengthReturnsZero() {
        // given
        int bytesRead = stream.read(destBuffer, 0, 0);
        // then
        assertEquals(0, bytesRead);
        // buffer should remain untouched (all zeros)
        assertArrayEquals(new byte[destBuffer.length], destBuffer);
    }

    @Test
    void readAfterEndOfStreamReturnsMinusOne() {
        // given
        // consume the whole stream first
        stream.read(destBuffer, 0, sourceData.length);
        // when / then
        assertEquals(-1, stream.read(destBuffer, 0, 1));
    }

    @Test
    void readNullBufferThrowsNullPointerException() {
        assertThrows(NullPointerException.class, () -> stream.read(null, 0, 1));
    }

    @Test
    void readWithNegativeOffsetThrowsIndexOutOfBoundsException() {
        assertThrows(IndexOutOfBoundsException.class, () -> stream.read(destBuffer, -1, 2));
    }

    @Test
    void readWithNegativeLengthThrowsIndexOutOfBoundsException() {
        assertThrows(IndexOutOfBoundsException.class, () -> stream.read(destBuffer, 0, -5));
    }

    @Test
    void readWithOffsetBeyondArrayThrowsIndexOutOfBoundsException() {
        assertThrows(IndexOutOfBoundsException.class, () -> stream.read(destBuffer, destBuffer.length + 1, 1));
    }

    @Test
    void readWithLengthBeyondArrayBoundsThrowsIndexOutOfBoundsException() {
        assertThrows(IndexOutOfBoundsException.class, () -> stream.read(destBuffer, 1, destBuffer.length));
    }

    @Test
    void successiveReadsAdvancePositionCorrectly() {
        // given
        byte[] firstChunk = new byte[3];
        byte[] secondChunk = new byte[4];
        // when
        int firstRead = stream.read(firstChunk, 0, firstChunk.length);
        int secondRead = stream.read(secondChunk, 0, secondChunk.length);
        // then
        assertEquals(3, firstRead);
        assertEquals(4, secondRead);
        assertArrayEquals(new byte[] { 0, 1, 2 }, firstChunk);
        assertArrayEquals(new byte[] { 3, 4, 5, 6 }, secondChunk);
        // remaining bytes in the original source should be 3 (7,8,9)
        assertEquals(3, stream.available());
    }

    // ------------------------------------------------------------------
    @ParameterizedTest(name = "{index}: {0}")
    @MethodSource("nullPointerExceptionProvider")
    void nullPointerExceptionCases(String description, byte[] b, int off, int len) {
        assertThrows(NullPointerException.class, () -> stream.read(b, off, len), description);
    }

    // ------------------------------------------------------------------
    @ParameterizedTest(name = "{index}: {0}")
    @MethodSource("indexOutOfBoundsExceptionProvider")
    void indexOutOfBoundsExceptionCases(String description, byte[] b, int off, int len) {
        assertThrows(IndexOutOfBoundsException.class, () -> stream.read(b, off, len), description);
    }

    // ------------------------------------------------------------------
    @ParameterizedTest(name = "{index}: {0}")
    @MethodSource("eofProvider")
    void eofCases(String description, byte[] b, int off, int len) throws Exception {
        // Position the stream at EOF by consuming all bytes first
        stream.read(new byte[sourceData.length], 0, sourceData.length);
        assertEquals(-1, stream.read(b, off, len), description);
    }

    // ------------------------------------------------------------------
    @ParameterizedTest(name = "{index}: {0}")
    @MethodSource("truncateProvider")
    void truncateToAvailableCases(String description, byte[] b, int off, int len, int expectedBytesRead) {
        // consume 5 bytes so only 5 remain
        stream.read(new byte[5], 0, 5);
        int bytesRead = stream.read(b, off, len);
        assertEquals(expectedBytesRead, bytesRead, description);
        // verify that only the available bytes were copied
        for (int i = 0; i < expectedBytesRead; i++) {
            assertEquals(sourceData[5 + i], b[off + i], "Byte at position " + (off + i) + " should match source");
        }
    }

    // ------------------------------------------------------------------
    @ParameterizedTest(name = "{index}: {0}")
    @MethodSource("zeroLengthProvider")
    void zeroLengthReadCases(String description, byte[] b, int off, int len, int expectedBytesRead) {
        // capture a snapshot of the buffer before the call
        byte[] before = b.clone();
        int bytesRead = stream.read(b, off, len);
        assertEquals(expectedBytesRead, bytesRead, description);
        // buffer must remain unchanged
        assertArrayEquals(before, b, "Buffer must stay untouched for zero‑length reads");
    }

    // ------------------------------------------------------------------
    @ParameterizedTest(name = "{index}: {0}")
    @MethodSource("normalReadProvider")
    void normalReadCases(String description, byte[] b, int off, int len, int expectedBytesRead) {
        // For the third scenario we need to leave exactly 3 bytes in the stream.
        if (description.contains("Exact remaining bytes scenario")) {
            // consume 7 bytes so that only 3 remain
            stream.read(new byte[7], 0, 7);
        }
        int bytesRead = stream.read(b, off, len);
        assertEquals(expectedBytesRead, bytesRead, description);
        // verify that the correct bytes were copied
        for (int i = 0; i < expectedBytesRead; i++) {
            int sourceIndex = (description.contains("Exact remaining bytes scenario")) ? 7 + i : i;
            assertEquals(sourceData[sourceIndex], b[off + i], "Byte at destination index " + (off + i) + " should equal source byte " + sourceIndex);
        }
    }
}
