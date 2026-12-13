package com.cedarsoftware.util;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import static org.junit.jupiter.api.Assertions.*;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class FastByteArrayInputStream_mark_Test {

    /**
     * Verifies that {@link FastByteArrayInputStream#mark(int)} stores the current read position
     * and that {@link FastByteArrayInputStream#reset()} returns to that position.
     * The {@code readLimit} argument is ignored by this implementation, so we also
     * exercise the method with a non‑zero value to confirm that behaviour.
     */
    @Test
    void testMarkAndResetBehaviour() {
        // GIVEN: a stream with known content
        byte[] data = { 10, 20, 30, 40, 50 };
        FastByteArrayInputStream stream = new FastByteArrayInputStream(data);
        // WHEN: we read two bytes
        assertEquals(10, stream.read(), "First byte should be 10");
        assertEquals(20, stream.read(), "Second byte should be 20");
        // AND: we mark the current position (readLimit is ignored)
        stream.mark(12345);
        // AND: we read two more bytes
        assertEquals(30, stream.read(), "Third byte should be 30");
        assertEquals(40, stream.read(), "Fourth byte should be 40");
        // WHEN: we reset to the previously marked position
        stream.reset();
        // THEN: the next read should return the byte that was at the mark (30)
        assertEquals(30, stream.read(), "After reset, next byte should be the one at the mark (30)");
    }

    /**
     * Ensures that calling {@code mark} without a subsequent {@code reset}
     * does not affect normal reading.
     */
    @Test
    void testMarkDoesNotAdvanceStream() {
        // GIVEN
        byte[] data = { 1, 2, 3 };
        FastByteArrayInputStream stream = new FastByteArrayInputStream(data);
        // WHEN: we mark at the start of the stream
        stream.mark(0);
        // THEN: reading proceeds normally
        assertEquals(1, stream.read(), "First byte after mark should be 1");
        assertEquals(2, stream.read(), "Second byte after mark should be 2");
        assertEquals(3, stream.read(), "Third byte after mark should be 3");
        assertEquals(-1, stream.read(), "End of stream should return -1");
    }

    /**
     * Confirms that {@code markSupported} reports true, as required by the contract.
     */
    @Test
    void testMarkSupported() {
        FastByteArrayInputStream stream = new FastByteArrayInputStream(new byte[] { 0 });
        assertTrue(stream.markSupported(), "FastByteArrayInputStream should support mark/reset");
    }

    /**
     * Mark is invoked before any bytes are read; verifies that the mark is set to position 0
     * and that {@code reset()} restores the stream to the beginning.
     */
    @Test
    void testMarkAtStartThenReset() {
        byte[] data = { 5, 6, 7 };
        FastByteArrayInputStream stream = new FastByteArrayInputStream(data);
        // mark at position 0
        stream.mark(0);
        // should still be at start
        stream.reset();
        assertEquals(5, stream.read(), "After reset, first byte should be the first element");
    }

    /**
     * After reading two bytes, calling {@code mark(5)} should set the mark to position 2.
     * After reading another byte and then invoking {@code reset()}, the next read()
     * must return the third byte (the byte that was read just before reset).
     */
    @Test
    void testMarkAfterTwoBytesRead() {
        byte[] data = { 11, 22, 33, 44, 55 };
        FastByteArrayInputStream stream = new FastByteArrayInputStream(data);
        assertEquals(11, stream.read());
        assertEquals(22, stream.read());
        // mark at position 2
        stream.mark(5);
        // read one more byte
        assertEquals(33, stream.read());
        // go back to position 2
        stream.reset();
        assertEquals(33, stream.read(), "After reset, should read the byte that was at the mark");
    }

    /**
     * When {@code mark(100)} is called after the stream has been exhausted,
     * {@code reset()} should leave the stream at the end. Subsequent {@code read()}
     * must return -1 and {@code available()} must be 0.
     */
    @Test
    void testMarkAtEofThenReset() {
        byte[] data = { 9, 8 };
        FastByteArrayInputStream stream = new FastByteArrayInputStream(data);
        // exhaust the stream
        assertEquals(9, stream.read());
        assertEquals(8, stream.read());
        assertEquals(-1, stream.read());
        // mark at EOF
        stream.mark(100);
        // reset should keep us at EOF
        stream.reset();
        assertEquals(-1, stream.read(), "Read after reset at EOF should still be -1");
        assertEquals(0, stream.available(), "Available bytes after reset at EOF should be 0");
    }

    /**
     * Calling {@code mark(1)} and then {@code mark(10)} consecutively should result in the
     * second call overwriting the first. After {@code reset()}, the stream should return
     * to the position set by the last mark call.
     */
    @Test
    void testMultipleMarksOverwrite() {
        byte[] data = { 1, 2, 3, 4, 5 };
        FastByteArrayInputStream stream = new FastByteArrayInputStream(data);
        // pos = 1
        stream.read();
        // first mark at pos 1
        stream.mark(1);
        // pos = 2
        stream.read();
        // second mark at pos 2 (overwrites first)
        stream.mark(10);
        // pos = 3
        stream.read();
        // should go back to pos 2
        stream.reset();
        assertEquals(3, stream.read(), "After reset, should read the byte at the second mark");
    }

    /**
     * Verifies that a negative {@code readLimit} is ignored and the current position is stored.
     */
    @Test
    void testMarkWithNegativeReadLimit() {
        byte[] data = { 100, 101, 102, 103 };
        FastByteArrayInputStream stream = new FastByteArrayInputStream(data);
        // pos = 1
        assertEquals(100, stream.read());
        // pos = 2
        assertEquals(101, stream.read());
        // negative limit, should still mark at pos 2
        stream.mark(-5);
        // pos = 3
        assertEquals(102, stream.read());
        // back to pos 2
        stream.reset();
        assertEquals(102, stream.read(), "After reset, should read the byte that was at the mark");
    }

    /**
     * Mark is called after reading three bytes, then {@code reset()} is invoked immediately
     * without any further reads. The stream position should return to the marked position
     * (byte index 3). A subsequent read() returns the fourth byte.
     */
    @Test
    void testMarkImmediateReset() {
        byte[] data = { 10, 20, 30, 40, 50 };
        FastByteArrayInputStream stream = new FastByteArrayInputStream(data);
        assertEquals(10, stream.read());
        assertEquals(20, stream.read());
        assertEquals(30, stream.read());
        // mark at position 3 (zero‑based index)
        stream.mark(10);
        // no reads in between
        stream.reset();
        assertEquals(40, stream.read(), "After immediate reset, should read the fourth byte");
    }

    /**
     * After reading one byte, {@code mark(20)} is called. Then {@code skip(2)} moves the
     * position forward. Calling {@code reset()} should bring the position back to the mark
     * (byte index 1). The next {@code read()} must return the second byte of the array.
     */
    @Test
    void testMarkAfterSkip() {
        byte[] data = { 1, 2, 3, 4, 5 };
        FastByteArrayInputStream stream = new FastByteArrayInputStream(data);
        // pos = 1
        assertEquals(1, stream.read());
        // mark at pos 1
        stream.mark(20);
        // move to pos 3
        long skipped = stream.skip(2);
        assertEquals(2, skipped, "skip(2) should advance two bytes");
        // back to pos 1
        stream.reset();
        assertEquals(2, stream.read(), "After reset, should read the second byte");
    }

    /**
     * For a stream constructed with an empty byte array, {@code mark(0)} sets the mark to
     * position 0. {@code reset()} leaves the position at 0. Any subsequent {@code read()}
     * returns -1 and {@code available()} returns 0.
     */
    @Test
    void testMarkOnEmptyArray() {
        byte[] empty = {};
        FastByteArrayInputStream stream = new FastByteArrayInputStream(empty);
        stream.mark(0);
        stream.reset();
        assertEquals(-1, stream.read(), "Read on empty stream should be -1");
        assertEquals(0, stream.available(), "Available on empty stream should be 0");
    }

    /**
     * Read two bytes, call {@code mark(15)}. Read another byte, call {@code mark(15)} again
     * (same readLimit). {@code reset()} should revert to the second mark position (after three
     * bytes). The next {@code read()} returns the fourth byte.
     */
    @Test
    void testMarkMultipleSameReadLimit() {
        byte[] data = { 5, 6, 7, 8, 9 };
        FastByteArrayInputStream stream = new FastByteArrayInputStream(data);
        // pos =1
        assertEquals(5, stream.read());
        // pos =2
        assertEquals(6, stream.read());
        // first mark at pos 2
        stream.mark(15);
        // pos =3
        assertEquals(7, stream.read());
        // second mark overwrites, now at pos 3
        stream.mark(15);
        // pos =4
        assertEquals(8, stream.read());
        // back to pos 3
        stream.reset();
        assertEquals(8, stream.read(), "After reset, should read the fourth byte (value 8)");
    }

    /**
     * After reading five bytes, {@code mark(Integer.MAX_VALUE)} records position 5.
     * After reading two more bytes, {@code reset()} returns to position 5. Subsequent
     * {@code read()} yields the sixth byte, demonstrating that an extremely large
     * {@code readLimit} does not affect the mark logic.
     */
    @Test
    void testMarkWithMaxIntReadLimit() {
        byte[] data = { 11, 22, 33, 44, 55, 66, 77 };
        FastByteArrayInputStream stream = new FastByteArrayInputStream(data);
        // read first five bytes
        assertEquals(11, stream.read());
        assertEquals(22, stream.read());
        assertEquals(33, stream.read());
        assertEquals(44, stream.read());
        assertEquals(55, stream.read());
        // mark at position 5
        stream.mark(Integer.MAX_VALUE);
        // read sixth byte
        assertEquals(66, stream.read());
        // read seventh byte
        assertEquals(77, stream.read());
        // back to position 5
        stream.reset();
        assertEquals(66, stream.read(), "After reset, should read the sixth byte again");
    }
}