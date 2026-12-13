package com.cedarsoftware.util;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.junit.jupiter.api.Assertions.*;
import java.io.IOException;

@ExtendWith(MockitoExtension.class)
class FastByteArrayInputStream_reset_Test {

    /**
     * Test data used for all tests in this class.
     */
    private static final byte[] SAMPLE = { 10, 20, 30, 40, 50 };

    /**
     * Instance under test – created fresh before each test.
     */
    private FastByteArrayInputStream stream;

    @BeforeEach
    void setupBeforeEach() {
        // The default stream (used by a few tests) is created here.
        // Individual tests may replace it with a stream built from a different byte array.
        stream = new FastByteArrayInputStream(new byte[] { 10, 20, 30, 40, 50 });
    }

    @AfterEach
    void teardownAfterEach() {
        // Explicitly clear the reference – helps the garbage collector in long test suites.
        stream = null;
    }

    @Test
    @DisplayName("reset() without prior mark should return to start (position 0)")
    void resetWithoutMarkReturnsToStart() {
        // GIVEN – stream is at the beginning (pos = 0)
        // advance one byte
        assertEquals(10, stream.read());
        // WHEN
        // mark has never been set, default mark = 0
        stream.reset();
        // THEN – reading again yields the first byte
        assertEquals(10, stream.read(), "After reset without an explicit mark, the stream should start from the first byte again");
        assertEquals(20, stream.read(), "Subsequent reads should continue from the reset position");
    }

    @Test
    @DisplayName("reset() after mark() should restore the marked position")
    void resetAfterMarkRestoresMarkedPosition() {
        // GIVEN – read two bytes, then mark the current position (which should be 2)
        assertEquals(10, stream.read());
        assertEquals(20, stream.read());
        // FastByteArrayInputStream ignores the limit argument
        stream.mark(0);
        // Read two more bytes so we are ahead of the mark
        assertEquals(30, stream.read());
        assertEquals(40, stream.read());
        // WHEN – reset to the previously marked position
        stream.reset();
        // THEN – the next read should return the byte that was at the mark (30)
        assertEquals(30, stream.read(), "reset() should reposition the stream to the point where mark() was called");
        assertEquals(40, stream.read(), "Subsequent reads should continue from the restored position");
    }

    @Test
    @DisplayName("reset() after reading to the end of the stream should still restore the mark")
    void resetAfterReadingToEnd() {
        // GIVEN – mark at the beginning, then consume the whole stream
        stream.mark(0);
        while (stream.read() != -1) {
            // consume all bytes
        }
        assertEquals(-1, stream.read(), "Stream should be exhausted");
        // WHEN – reset back to the start (the marked position)
        stream.reset();
        // THEN – we can read from the beginning again
        assertEquals(10, stream.read(), "After resetting from EOF, the stream should be readable from the marked position");
        assertEquals(20, stream.read(), "Subsequent reads should follow the restored cursor");
    }

    @Test
    @DisplayName("reset() does not affect the result of available()")
    void resetDoesNotChangeAvailableCount() {
        // GIVEN – read one byte, then mark
        assertEquals(10, stream.read());
        stream.mark(0);
        int availableAfterMark = stream.available();
        // WHEN – reset
        stream.reset();
        // THEN – available() should be unchanged because reset only moves the cursor
        assertEquals(availableAfterMark, stream.available(), "reset() should not modify the number of bytes reported as available");
    }

    @Test
    @DisplayName("reset() after a single mark should restore the marked position")
    void resetAfterSingleMarkRestoresPosition() {
        // GIVEN – read one byte, then mark
        // 1st byte (value 1 in test data below)
        assertEquals(1, stream.read());
        // replace stream with specific data for this scenario
        stream = new FastByteArrayInputStream(new byte[] { 0x01, 0x02, 0x03, 0x04 });
        // pos = 1
        assertEquals(0x01, stream.read());
        // mark at position 1 (value 0x02)
        stream.mark(0);
        // read two more bytes so we are ahead of the mark
        assertEquals(0x02, stream.read());
        assertEquals(0x03, stream.read());
        // WHEN
        stream.reset();
        // THEN – next read should return the byte that was at the mark
        assertEquals(0x02, stream.read(), "reset() should reposition the stream to the point where mark() was called");
        assertEquals(0x03, stream.read(), "Subsequent reads should continue from the restored position");
    }

    @Test
    @DisplayName("reset() after multiple marks – the last mark wins")
    void resetAfterMultipleMarksLastMarkWins() {
        // GIVEN – a stream with five bytes
        stream = new FastByteArrayInputStream(new byte[] { 0x01, 0x02, 0x03, 0x04, 0x05 });
        // Read one byte, then mark (position 1)
        assertEquals(0x01, stream.read());
        // mark at pos 1 (value 0x02)
        stream.mark(0);
        // Read another byte, then mark again (position 2)
        assertEquals(0x02, stream.read());
        // second mark at pos 2 (value 0x03)
        stream.mark(0);
        // Read one more byte to move past the second mark
        assertEquals(0x03, stream.read());
        // WHEN
        // should jump back to the second (last) mark
        stream.reset();
        // THEN – the next read returns the byte at the last mark (0x03)
        assertEquals(0x03, stream.read(), "After reset, the stream should return to the most recent mark");
        assertEquals(0x04, stream.read(), "Subsequent reads continue from the restored position");
    }

    @Test
    @DisplayName("reset() after reaching end of stream (no explicit mark) should return to start")
    void resetAfterReadingToEndWithoutMark() {
        // GIVEN – a two‑byte stream, read to EOF
        stream = new FastByteArrayInputStream(new byte[] { 0x0A, 0x0B });
        assertEquals(0x0A, stream.read());
        assertEquals(0x0B, stream.read());
        assertEquals(-1, stream.read(), "Stream should be exhausted");
        // WHEN – reset (mark is still the default 0)
        stream.reset();
        // THEN – reading starts again from the beginning
        assertEquals(0x0A, stream.read(), "After resetting from EOF, the stream should be readable from the marked position");
        assertEquals(0x0B, stream.read(), "Subsequent reads should follow the restored cursor");
    }

    @Test
    @DisplayName("reset() after skip operation should restore to the marked position")
    void resetAfterSkipRestoresMark() throws IOException {
        // GIVEN – stream with five bytes
        stream = new FastByteArrayInputStream(new byte[] { 0x01, 0x02, 0x03, 0x04, 0x05 });
        // Skip two bytes (pos = 2, value 0x03)
        assertEquals(2L, stream.skip(2), "skip should move two positions");
        // Mark at current position (value 0x03)
        stream.mark(0);
        // Skip another two bytes (pos = 4, value 0x05)
        assertEquals(2L, stream.skip(2), "skip should move to the end of the array");
        // WHEN – reset to the previously marked position
        stream.reset();
        // THEN – the next read should return the byte at the mark (0x03)
        assertEquals(0x03, stream.read(), "After reset, the stream should jump back to the marked position");
        assertEquals(0x04, stream.read(), "Subsequent reads continue from the restored position");
    }

    @Test
    @DisplayName("reset() after close should still work (close is a no‑op for this class)")
    void resetAfterCloseWorks() throws IOException {
        // GIVEN – a simple two‑byte stream
        stream = new FastByteArrayInputStream(new byte[] { 0x55, 0x66 });
        // Close the stream (no‑op for FastByteArrayInputStream)
        stream.close();
        // WHEN – reset after close
        stream.reset();
        // THEN – we can read from the beginning without an exception
        assertEquals(0x55, stream.read(), "After reset following close, the first byte should be readable");
        assertEquals(0x66, stream.read(), "Second byte should also be readable");
        assertEquals(-1, stream.read(), "Stream should be exhausted after reading all bytes");
    }

    @Test
    @DisplayName("reset() after marking at end of stream should keep the stream at EOF")
    void resetAfterMarkAtEofKeepsEof() {
        // GIVEN – a two‑byte stream, read to EOF
        stream = new FastByteArrayInputStream(new byte[] { 0x10, 0x20 });
        assertEquals(0x10, stream.read());
        assertEquals(0x20, stream.read());
        assertEquals(-1, stream.read(), "Stream should be at EOF");
        // Mark while at EOF
        stream.mark(0);
        // WHEN – reset
        stream.reset();
        // THEN – read should still return -1 (still at EOF)
        assertEquals(-1, stream.read(), "When mark is set at EOF, reset should leave the stream positioned at EOF");
    }
}
