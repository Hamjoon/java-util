package com.cedarsoftware.util;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import static org.junit.jupiter.api.Assertions.*;
import org.mockito.junit.jupiter.MockitoExtension;
import java.io.IOException;
import java.util.Arrays;

@ExtendWith(MockitoExtension.class)
class FastByteArrayInputStream_reset_Test {

    private static final byte[] SAMPLE_DATA = { 10, 20, 30, 40, 50 };

    private FastByteArrayInputStream stream;

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh instance for each test to guarantee isolation.
        stream = new FastByteArrayInputStream(SAMPLE_DATA.clone());
    }

    @AfterEach
    void teardownAfterEach() {
        // Explicitly close the stream – the implementation allows further reads,
        // but closing is good practice and mirrors real‑world usage.
        try {
            stream.close();
        } catch (Exception ignored) {
        }
        stream = null;
    }

    @Test
    void resetShouldReturnToDefaultMarkWhenMarkNotExplicitlySet() {
        // GIVEN – a fresh stream, default mark is 0
        // advance position to 1
        assertEquals(10, stream.read());
        // WHEN
        // should set position back to the default mark (0)
        stream.reset();
        // THEN
        assertEquals(10, stream.read(), "After reset, the first byte should be read again");
    }

    @Test
    void resetShouldReturnToExplicitMarkAfterReadingSomeBytes() {
        // GIVEN – mark at the beginning, then read two bytes
        assertTrue(stream.markSupported(), "Mark should be supported");
        // explicit mark at position 0
        stream.mark(0);
        assertEquals(10, stream.read());
        assertEquals(20, stream.read());
        // WHEN – move the position further and then reset
        // position now 3
        assertEquals(30, stream.read());
        // should jump back to the explicit mark (0)
        stream.reset();
        // THEN – reading again should start from the first byte
        assertEquals(10, stream.read(), "After reset, reading should start from the marked position");
        assertEquals(20, stream.read(), "Subsequent reads should follow the original order");
    }

    @Test
    void resetShouldWorkWhenMarkIsSetAfterSomeReads() {
        // GIVEN – read a few bytes, then set a mark
        // pos = 1
        assertEquals(10, stream.read());
        // pos = 2
        assertEquals(20, stream.read());
        // mark at position 2
        stream.mark(0);
        // WHEN – read further, then reset
        // pos = 3
        assertEquals(30, stream.read());
        // back to position 2
        stream.reset();
        // THEN – next read should return the byte at the marked position (30)
        assertEquals(30, stream.read(), "Reset should restore the position to the most recent mark");
    }

    @Test
    void resetShouldNotAffectAvailableCountBeyondMark() {
        // GIVEN – initial available count
        // should be 5
        int initialAvailable = stream.available();
        stream.mark(0);
        // consume one byte
        stream.read();
        // WHEN
        stream.reset();
        // THEN – available should be back to the original count
        assertEquals(initialAvailable, stream.available(), "Available bytes after reset should match the count at the mark");
    }

    @Test
    void resetAfterSingleMarkRestoresToMarkedPosition() {
        // GIVEN – read two bytes, then mark at position 2
        assertEquals(10, stream.read());
        assertEquals(20, stream.read());
        // mark = 2
        stream.mark(10);
        // READ three more bytes (pos = 5, i.e., end of stream)
        assertEquals(30, stream.read());
        assertEquals(40, stream.read());
        assertEquals(50, stream.read());
        // WHEN – reset to the previously saved mark
        stream.reset();
        // THEN – the next read should return the third byte (index 2)
        assertEquals(30, stream.read(), "After reset, reading should resume from the marked index");
    }

    @Test
    void resetAfterMultipleMarksUsesLatestMark() {
        // GIVEN – first mark at position 1
        // pos = 1
        assertEquals(10, stream.read());
        // mark = 1
        stream.mark(5);
        // READ two more bytes, then set a second mark at position 3
        assertEquals(20, stream.read());
        // pos = 3
        assertEquals(30, stream.read());
        // mark = 3 (latest)
        stream.mark(5);
        // READ another byte (pos = 4)
        assertEquals(40, stream.read());
        // WHEN – reset
        stream.reset();
        // THEN – next read should be the byte at index 3 (value 40)
        assertEquals(40, stream.read(), "Reset should honour the most recent mark, ignoring earlier ones");
    }

    @Test
    void resetIgnoresReadLimitWhenLimitIsSmallerThanBytesRead() {
        // GIVEN – read one byte, mark with limit 1, then exceed the limit
        // pos = 1
        assertEquals(10, stream.read());
        // mark = 1, readLimit = 1
        stream.mark(1);
        // Read three more bytes (exceeds limit)
        assertEquals(20, stream.read());
        assertEquals(30, stream.read());
        assertEquals(40, stream.read());
        // WHEN – reset
        stream.reset();
        // THEN – next byte should be the one at the saved mark (index 1, value 20)
        assertEquals(20, stream.read(), "Reset should restore position to the mark regardless of readLimit");
    }

    @Test
    void resetOnEmptyStreamKeepsPositionAtZeroAndReturnsEndOfStream() {
        // GIVEN – an empty stream
        FastByteArrayInputStream empty = new FastByteArrayInputStream(new byte[0]);
        // WHEN – reset (no prior mark)
        empty.reset();
        // THEN – read should return -1 (EOF) and not throw
        assertEquals(-1, empty.read(), "Reading from an empty stream after reset should return -1");
    }

    @Test
    void resetAfterExhaustingStreamRestoresToMark() {
        // GIVEN – mark at start, then read until EOF
        stream.mark(10);
        while (stream.read() != -1) {
            // consume all bytes
        }
        assertEquals(-1, stream.read(), "Stream should be exhausted");
        // WHEN – reset to the earlier mark
        stream.reset();
        // THEN – reading should start again from the beginning
        assertEquals(10, stream.read(), "After reset, the first byte should be returned again");
    }

    @Test
    void resetAfterSkipRestoresToMarkedPosition() throws IOException {
        // GIVEN – read one byte, mark, then skip three bytes
        // pos = 1
        assertEquals(10, stream.read());
        // mark = 1
        stream.mark(10);
        long skipped = stream.skip(3);
        assertEquals(3, skipped, "Should have skipped three bytes");
        // WHEN – reset
        stream.reset();
        // THEN – next read should be the byte at the marked position (index 1, value 20)
        assertEquals(20, stream.read(), "Reset should ignore the bytes that were skipped and return to the mark");
    }

    @Test
    void consecutiveResetsAreIdempotent() {
        // GIVEN – read two bytes and set a mark
        assertEquals(10, stream.read());
        // pos = 2
        assertEquals(20, stream.read());
        // mark = 2
        stream.mark(5);
        // READ another byte
        // pos = 3
        assertEquals(30, stream.read());
        // WHEN – call reset twice
        stream.reset();
        // second reset should have no further effect
        stream.reset();
        // THEN – next read should be the byte at the marked position (value 30)
        assertEquals(30, stream.read(), "Multiple resets should leave the position at the saved mark");
    }

    @Test
    void resetAfterMarkWithZeroReadLimitWorks() {
        // GIVEN – read one byte, mark with limit 0, read two more bytes
        // pos = 1
        assertEquals(10, stream.read());
        // mark = 1, readLimit = 0
        stream.mark(0);
        assertEquals(20, stream.read());
        assertEquals(30, stream.read());
        // WHEN – reset
        stream.reset();
        // THEN – next read should be the byte at index 1 (value 20)
        assertEquals(20, stream.read(), "A zero readLimit must not prevent reset from restoring the position");
    }

    @Test
    void resetAfterCloseStillFunctions() throws IOException {
        // GIVEN – read one byte, mark, then close the stream
        // pos = 1
        assertEquals(10, stream.read());
        // mark = 1
        stream.mark(10);
        stream.close();
        // WHEN – reset after close
        stream.reset();
        // THEN – reading should still return the byte at the marked position
        assertEquals(20, stream.read(), "Closing the stream should not interfere with the ability to reset");
    }

    @Test
    void resetAfterBufferedReadRewindsCorrectly() throws IOException {
        // GIVEN – mark at start, then bulk read 4 bytes
        stream.mark(10);
        byte[] buffer = new byte[4];
        int readCount = stream.read(buffer, 0, 4);
        assertEquals(4, readCount, "Should have read four bytes");
        assertArrayEquals(new byte[] { 10, 20, 30, 40 }, buffer, "Buffer should contain the first four bytes");
        // WHEN – reset and read again into a new buffer
        stream.reset();
        byte[] buffer2 = new byte[4];
        int readCount2 = stream.read(buffer2, 0, 4);
        assertEquals(4, readCount2, "Second bulk read should also return four bytes");
        // THEN – the second buffer must be identical to the first
        assertArrayEquals(buffer, buffer2, "After reset, a buffered read should produce the same data as before");
    }

    @Test
    void resetAfterRepeatedMarksAtSamePositionUsesLatestMark() {
        // GIVEN – read two bytes, mark at position 2
        assertEquals(10, stream.read());
        // pos = 2
        assertEquals(20, stream.read());
        // mark = 2
        stream.mark(5);
        // READ one more byte, then set another mark without moving position
        // pos = 3
        assertEquals(30, stream.read());
        // latest mark also at position 3
        stream.mark(5);
        // READ another byte (pos = 4)
        assertEquals(40, stream.read());
        // WHEN – reset
        stream.reset();
        // THEN – next read should be the byte at index 3 (value 40)
        assertEquals(40, stream.read(), "Reset should use the most recent mark even if it was set at the same location as a previous mark");
    }
}
