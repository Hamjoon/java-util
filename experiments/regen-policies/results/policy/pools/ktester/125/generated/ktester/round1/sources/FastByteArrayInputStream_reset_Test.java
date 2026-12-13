package com.cedarsoftware.util;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class FastByteArrayInputStream_reset_Test {

    private FastByteArrayInputStream stream;

    private byte[] data;

    @BeforeEach
    void setupBeforeEach() {
        // Initialise a fresh stream before each test.
        // The concrete byte array will be set inside each test method.
        data = null;
        stream = null;
    }

    @AfterEach
    void teardownAfterEach() {
        // Clean up references – helps GC and isolates tests.
        stream = null;
        data = null;
    }

    @Test
    @DisplayName("reset() without an explicit mark should return to the start of the stream")
    void resetWithoutMarkReturnsToStart() {
        data = new byte[] { 10, 20, 30, 40 };
        stream = new FastByteArrayInputStream(data);
        // read two bytes to move the internal position forward
        assertEquals(10, stream.read());
        assertEquals(20, stream.read());
        // read the next byte to verify position before reset
        assertEquals(30, stream.read());
        // reset should bring the position back to the implicit mark (0)
        stream.reset();
        // after reset the first byte should be returned again
        assertEquals(10, stream.read());
    }

    @Test
    @DisplayName("reset() after calling mark() should return to the marked position")
    void resetAfterMarkReturnsToMarkedPosition() {
        data = new byte[] { 10, 20, 30, 40 };
        stream = new FastByteArrayInputStream(data);
        // mark at the beginning of the stream (default mark is 0)
        assertTrue(stream.markSupported());
        stream.mark(0);
        // advance the stream by reading two bytes
        assertEquals(10, stream.read());
        assertEquals(20, stream.read());
        // read another byte to confirm we are ahead of the mark
        assertEquals(30, stream.read());
        // reset should bring us back to the position saved by mark()
        stream.reset();
        // the next read should yield the first byte again
        assertEquals(10, stream.read());
    }

    @Test
    @DisplayName("multiple resets should consistently return to the last marked position")
    void multipleResetsBehaveConsistently() {
        data = new byte[] { 10, 20, 30, 40 };
        stream = new FastByteArrayInputStream(data);
        // mark at the start
        stream.mark(0);
        // first advance
        assertEquals(10, stream.read());
        assertEquals(20, stream.read());
        // first reset
        stream.reset();
        assertEquals(10, stream.read());
        // advance again
        assertEquals(20, stream.read());
        assertEquals(30, stream.read());
        // second reset (still returns to the original mark)
        stream.reset();
        assertEquals(10, stream.read());
    }

    @Test
    @DisplayName("Reset without prior explicit mark returns to start (default mark = 0)")
    void resetWithoutExplicitMarkReturnsToStart() {
        // Data from JSON case 1
        data = new byte[] { 0, 1, 2, 3, 4, 5 };
        stream = new FastByteArrayInputStream(data);
        // Read two bytes to move the cursor forward.
        assertEquals(0, stream.read());
        assertEquals(1, stream.read());
        // Reset should bring the cursor back to the beginning.
        stream.reset();
        // The next read must return the first byte again.
        assertEquals(0, stream.read(), "After reset, the stream should start from the first byte");
    }

    @Test
    @DisplayName("Reset after marking at position 3 returns to that position")
    void resetAfterMarkAtPositionThree() {
        // Data from JSON case 2
        data = new byte[] { 10, 20, 30, 40, 50 };
        stream = new FastByteArrayInputStream(data);
        // Read three bytes so that the current position is 3 (value 40 is at index 3).
        assertEquals(10, stream.read());
        assertEquals(20, stream.read());
        assertEquals(30, stream.read());
        // Mark the current position (index 3).
        stream.mark(0);
        // Read two more bytes (40, 50).
        assertEquals(40, stream.read());
        assertEquals(50, stream.read());
        // Reset should restore the cursor to the marked index (3).
        stream.reset();
        // The next read must yield the byte at index 3 again (value 40).
        assertEquals(40, stream.read(), "After reset, the stream should return the byte at the marked position");
    }

    @Test
    @DisplayName("Reset should jump to the most recent mark when multiple marks are set")
    void resetToMostRecentMark() {
        // Data from JSON case 3
        data = new byte[] { 5, 6, 7, 8, 9, 10, 11, 12 };
        stream = new FastByteArrayInputStream(data);
        // First mark after reading two bytes (position = 2).
        assertEquals(5, stream.read());
        assertEquals(6, stream.read());
        // mark at index 2 (value 7)
        stream.mark(0);
        // Read three more bytes to move to index 5.
        assertEquals(7, stream.read());
        assertEquals(8, stream.read());
        assertEquals(9, stream.read());
        // Second (most recent) mark at index 5 (value 10).
        stream.mark(0);
        // Read two additional bytes.
        assertEquals(10, stream.read());
        assertEquals(11, stream.read());
        // Reset should restore to the most recent mark (index 5).
        stream.reset();
        // The next read must return the byte at index 5 (value 10).
        assertEquals(10, stream.read(), "Reset should restore to the latest mark, not the first one");
    }

    @Test
    @DisplayName("Reset after stream exhaustion restores full availability")
    void resetAfterExhaustionRestoresAvailability() throws java.io.IOException {
        // Data from JSON case 4
        data = new byte[] { 100, 101, 102 };
        stream = new FastByteArrayInputStream(data);
        // Exhaust the stream.
        assertEquals(100, stream.read());
        assertEquals(101, stream.read());
        assertEquals(102, stream.read());
        assertEquals(-1, stream.read(), "Stream should be exhausted and return -1");
        // Reset should bring the cursor back to the start.
        stream.reset();
        // After reset the whole array should be available again.
        assertEquals(3, stream.available(), "After reset, all bytes should be available");
        // The next read must return the first byte.
        assertEquals(100, stream.read(), "After reset, reading should start from the first byte again");
    }

    @Test
    @DisplayName("Calling reset() twice consecutively leaves cursor at the same marked position")
    void consecutiveResetsYieldSamePosition() {
        // Data from JSON case 5
        data = new byte[] { 1, 2, 3, 4 };
        stream = new FastByteArrayInputStream(data);
        // Read one byte so that the cursor is at position 1.
        assertEquals(1, stream.read());
        // Mark at the current position (index 1, value 2).
        stream.mark(0);
        // Read the next byte to move past the mark.
        assertEquals(2, stream.read());
        // First reset – should go back to the marked position (index 1).
        stream.reset();
        assertEquals(2, stream.read(), "First reset should return the byte at the marked index");
        // Second reset without a new mark – cursor should stay at the same marked position.
        stream.reset();
        assertEquals(2, stream.read(), "Second consecutive reset should not change the position");
    }
}
