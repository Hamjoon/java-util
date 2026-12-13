package com.cedarsoftware.util;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import java.util.stream.Stream;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.api.extension.ExtendWith;

@ExtendWith(MockitoExtension.class)
class FastByteArrayInputStream_mark_Test {

    private FastByteArrayInputStream stream;

    private static final byte[] DATA = { 10, 20, 30, 40 };

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh instance for each test
        stream = new FastByteArrayInputStream(DATA.clone());
    }

    @AfterEach
    void teardownAfterEach() {
        // Explicitly close the stream; the class permits reading after close,
        // but we clean up to follow good practice.
        try {
            stream.close();
        } catch (Exception ignored) {
        }
        stream = null;
    }

    @Test
    void markShouldRecordCurrentPositionRegardlessOfReadLimit() {
        // Position starts at 0
        assertTrue(stream.markSupported(), "markSupported should be true");
        // Mark at the beginning
        stream.mark(5);
        // Read two bytes, moving the position forward
        assertEquals(10, stream.read());
        assertEquals(20, stream.read());
        // Reset should bring us back to the marked position (0)
        stream.reset();
        assertEquals(10, stream.read(), "After reset, the first byte should be read again");
    }

    @Test
    void subsequentMarkShouldUpdateMarkPosition() {
        // Initial read advances position to 1
        assertEquals(10, stream.read());
        // Mark after having read one byte
        stream.mark(0);
        // Read next two bytes
        assertEquals(20, stream.read());
        assertEquals(30, stream.read());
        // Reset should return to the position after the first byte (i.e., index 1)
        stream.reset();
        assertEquals(20, stream.read(), "Reset should return to the most recent mark");
    }

    @Test
    void resetWithoutPriorMarkShouldReturnToStart() {
        // Read a byte to move the position forward
        assertEquals(10, stream.read());
        // Do not call mark(); directly reset
        stream.reset();
        // According to the implementation, the default mark is 0,
        // so reset should bring us back to the beginning.
        assertEquals(10, stream.read(), "Reset without explicit mark should revert to start");
    }

    @Test
    void markDoesNotAffectAvailableCount() {
        // Initial available should be the full length
        assertEquals(DATA.length, stream.available());
        // Mark at position 0
        stream.mark(0);
        // Read three bytes
        assertEquals(10, stream.read());
        assertEquals(20, stream.read());
        assertEquals(30, stream.read());
        // Available should now reflect the remaining bytes
        assertEquals(1, stream.available());
        // Reset to the mark (position 0) and check available again
        stream.reset();
        assertEquals(DATA.length, stream.available(), "Available should be restored after reset");
    }

    @Test
    void markIsIndependentOfReadLimitParameter() {
        // Mark with a large read limit
        stream.mark(1000);
        assertEquals(10, stream.read());
        stream.reset();
        assertEquals(10, stream.read());
        // Mark with zero read limit
        stream.mark(0);
        assertEquals(20, stream.read());
        stream.reset();
        assertEquals(20, stream.read());
        // Both marks behaved identically, confirming readLimit is ignored
    }

    @Test
    void markAtStartWithReadLimitZeroResetsToBeginning() {
        // Mark at the very start with readLimit = 0
        stream.mark(0);
        // Read first byte, then reset
        assertEquals(10, stream.read(), "First read before reset");
        stream.reset();
        // After reset, the first byte must be the same
        assertEquals(10, stream.read(), "First byte after reset should match the one read before reset");
    }

    @Test
    void markAfterThreeReadsWithPositiveReadLimitResetsCorrectly() {
        // Read three bytes to move the cursor to position 3
        assertEquals(10, stream.read());
        assertEquals(20, stream.read());
        assertEquals(30, stream.read());
        // Mark with a positive readLimit (10) – value is ignored
        stream.mark(10);
        // Read two more bytes
        assertEquals(40, stream.read());
        assertEquals(-1, stream.read(), "EOF after reading all bytes");
        // Reset should bring us back to position 3 (byte value 40)
        stream.reset();
        assertEquals(40, stream.read(), "Byte after reset must be the one at the marked position");
    }

    @Test
    void markWithNegativeReadLimitBehavesLikeNormalMark() {
        // Read one byte (position = 1)
        assertEquals(10, stream.read());
        // Mark with a negative readLimit
        stream.mark(-5);
        // Read next byte
        assertEquals(20, stream.read());
        // Reset should bring us back to the position where mark was called (index 1)
        stream.reset();
        assertEquals(20, stream.read(), "After reset, we should read the byte that was read after the mark");
    }

    @Test
    void markWithIntegerMaxValueIsIgnoredAndWorksAsUsual() {
        // Read two bytes (position = 2)
        assertEquals(10, stream.read());
        assertEquals(20, stream.read());
        // Mark with Integer.MAX_VALUE
        stream.mark(Integer.MAX_VALUE);
        // Read remaining bytes
        assertEquals(30, stream.read());
        assertEquals(40, stream.read());
        // Reset should bring us back to position 2 (byte value 30)
        stream.reset();
        assertEquals(30, stream.read(), "Reset should return to the previously marked location");
    }

    @Test
    void markAtEofThenResetYieldsEofOnSubsequentRead() {
        // Exhaust the stream
        while (stream.read() != -1) {
            // consume all bytes
        }
        // At this point pos == available() == 0 (EOF)
        assertEquals(-1, stream.read(), "Stream should already be at EOF");
        // Mark at EOF with readLimit = 1
        stream.mark(1);
        // Reset should keep us at EOF
        stream.reset();
        assertEquals(-1, stream.read(), "After reset at EOF, read must still return -1");
    }

    @Test
    void markAfterTwoReadsAndResetReturnsThirdByte() {
        // Read two bytes (position = 2)
        assertEquals(10, stream.read());
        assertEquals(20, stream.read());
        // Mark with readLimit = 0 (value ignored)
        stream.mark(0);
        // Reset should bring us back to position 2
        stream.reset();
        assertEquals(30, stream.read(), "After reset, the next byte should be the third byte of the original data");
    }

    @Test
    void successiveMarksOverwritePreviousMark() {
        // Read one byte (position = 1)
        assertEquals(10, stream.read());
        // First mark at position 1
        stream.mark(5);
        // Read another byte (position = 2)
        assertEquals(20, stream.read());
        // Second mark at position 2 (overwrites previous)
        stream.mark(5);
        // Read next byte (position = 3)
        assertEquals(30, stream.read());
        // Reset should go back to position 2 (byte value 30)
        stream.reset();
        assertEquals(30, stream.read(), "Reset must return to the most recent mark (position 2)");
    }

    @Test
    void resetWithoutPriorMarkReturnsFirstByte() {
        // No explicit mark; default mark is 0
        // Reset immediately
        stream.reset();
        assertEquals(10, stream.read(), "Reset without a prior explicit mark should revert to start (first byte)");
    }

    @Test
    void markWithIntegerMinValueBehavesNormally() {
        // Read three bytes (position = 3)
        assertEquals(10, stream.read());
        assertEquals(20, stream.read());
        assertEquals(30, stream.read());
        // Mark with Integer.MIN_VALUE (ignored)
        stream.mark(Integer.MIN_VALUE);
        // Read two more bytes
        assertEquals(40, stream.read());
        assertEquals(-1, stream.read(), "EOF after reading all bytes");
        // Reset should bring us back to position 3 (byte value 40)
        stream.reset();
        assertEquals(40, stream.read(), "Reset must reposition to the location where mark was called");
    }

    @Test
    void markAtEofWithZeroReadLimitBehavesLikeOtherEofMarks() {
        // Exhaust the stream
        while (stream.read() != -1) {
            // consume all bytes
        }
        // Confirm EOF
        assertEquals(-1, stream.read());
        // Mark at EOF with readLimit = 0
        stream.mark(0);
        stream.reset();
        assertEquals(-1, stream.read(), "After resetting at EOF, subsequent reads must still return -1");
    }

    @Test
    void markJustBeforeLastByteAllowsRepeatedReadingOfLastByte() {
        // Read up to the penultimate byte (position = 3)
        assertEquals(10, stream.read());
        assertEquals(20, stream.read());
        assertEquals(30, stream.read());
        // Mark before the last byte (position 3)
        stream.mark(50);
        // Read the final byte
        assertEquals(40, stream.read());
        // Reset should bring us back to position 3
        stream.reset();
        assertEquals(40, stream.read(), "After reset, the last byte should be readable again");
    }

    @Test
    void markDoesNotChangeAvailableCount() {
        // Read two bytes, leaving three bytes available
        assertEquals(10, stream.read());
        assertEquals(20, stream.read());
        assertEquals(3, stream.available(), "Available should be 3 after two reads");
        // Mark with readLimit = 1 (value ignored)
        stream.mark(1);
        // Available must stay unchanged
        assertEquals(3, stream.available(), "Available must remain unchanged after mark");
        // Read another byte and check available again
        assertEquals(30, stream.read());
        assertEquals(2, stream.available(), "Available should now be 2 after an additional read");
    }
}