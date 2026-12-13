package com.cedarsoftware.util;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.junit.jupiter.api.Assertions.assertEquals;

@ExtendWith(MockitoExtension.class)
class FastByteArrayInputStream_mark_AdditionalTests {

    /**
     * Stream instance created before each test (mirrors the original test class).
     */
    private FastByteArrayInputStream stream;

    /**
     * Sample data used by the tests.
     */
    private static final byte[] SAMPLE_DATA = { 10, 20, 30, 40, 50 };

    @BeforeEach
    void beforeEach() {
        // Fresh stream for every test – identical to the original test class.
        stream = new FastByteArrayInputStream(SAMPLE_DATA.clone());
    }

    @AfterEach
    void afterEach() {
        stream = null;
    }

    /**
     * Verifies that calling {@code mark(readLimit)} at the very beginning of the stream
     * always records position {@code 0}, regardless of the supplied {@code readLimit}
     * (including negative and extreme values). After {@code reset()} the next {@code read()}
     * must return the first byte.
     */
    @ParameterizedTest(name = "mark at start with readLimit={0}")
    @ValueSource(ints = { 0, 10, -5, Integer.MAX_VALUE })
    void markAtStartShouldAlwaysResetToBeginning(int readLimit) {
        // pre‑condition: the stream is at position 0
        // sanity check – read first byte and verify it is 10
        assertEquals(0, stream.read() - 10, "Stream should start at the first byte");
        // move back to start for the test
        stream.reset();
        // mark with the supplied readLimit
        stream.mark(readLimit);
        // consume a few bytes to prove that reset really rewinds
        assertEquals(10, stream.read(), "First byte before reset");
        assertEquals(20, stream.read(), "Second byte before reset");
        // reset should bring us back to the position saved by mark (i.e., 0)
        stream.reset();
        // after reset the first byte must be read again
        assertEquals(10, stream.read(), "After reset, the stream must return to the beginning regardless of readLimit");
    }

    /**
     * After reading three bytes, {@code mark(readLimit)} should capture the current position
     * (which is the index of the fourth byte). The {@code readLimit} argument is ignored,
     * so resetting must return to that exact spot for any supplied value.
     */
    @ParameterizedTest(name = "mark after 3 reads with readLimit={0}")
    @ValueSource(ints = { 10, -5, Integer.MAX_VALUE })
    void markAfterReadingThreeBytesShouldRememberPosition(int readLimit) {
        // read first three bytes: 10, 20, 30
        assertEquals(10, stream.read());
        assertEquals(20, stream.read());
        assertEquals(30, stream.read());
        // now mark at the current position (the fourth byte, value 40)
        stream.mark(readLimit);
        // read the fourth byte to have a reference value
        int fourth = stream.read();
        assertEquals(40, fourth, "Fourth byte before reset");
        // reset should bring us back to the same fourth byte
        stream.reset();
        // the next read must yield the same value as before the reset
        assertEquals(40, stream.read(), "Reset must restore the position saved by mark, independent of readLimit");
    }

    /**
     * Calls {@code mark(0)} without any prior reads. According to the contract,
     * the internal mark is already {@code 0}, so {@code reset()} must leave the
     * stream unchanged.
     */
    @Test
    void markWithoutPriorReadShouldLeavePositionUnchanged() {
        // no reads performed yet; mark at the start
        stream.mark(0);
        // reset should keep us at position 0
        stream.reset();
        // the first byte must still be the original first byte
        assertEquals(10, stream.read(), "Mark without prior reads should not move the cursor; reset must be a no‑op");
    }

    /**
     * Marks the stream when the cursor is already at the end (EOF). After a reset,
     * the cursor must stay at EOF, therefore the next {@code read()} returns {@code -1}.
     */
    @Test
    void markAtEndShouldResultInResetStayingAtEof() {
        // consume the whole stream
        while (stream.read() != -1) {
            // intentionally empty
        }
        // we are now at EOF; mark here with any readLimit (e.g., 5)
        stream.mark(5);
        // reset should keep the cursor at EOF
        stream.reset();
        // reading after reset must still indicate EOF
        assertEquals(-1, stream.read(), "Mark at the end of the stream followed by reset must keep the position at EOF");
    }
}
