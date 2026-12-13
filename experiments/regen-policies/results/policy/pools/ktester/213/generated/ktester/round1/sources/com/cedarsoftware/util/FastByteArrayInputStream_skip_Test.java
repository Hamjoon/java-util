package com.cedarsoftware.util;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.Arguments;
import java.io.IOException;
import java.lang.reflect.Field;
import java.util.stream.Stream;
import static org.junit.jupiter.params.provider.Arguments.arguments;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class FastByteArrayInputStream_skip_Test {

    private FastByteArrayInputStream stream;

    private byte[] defaultData;

    @BeforeEach
    void setupBeforeEach() {
        // Initialise a fresh stream before each test
        defaultData = new byte[] { 1, 2, 3, 4, 5 };
        stream = new FastByteArrayInputStream(defaultData);
    }

    @AfterEach
    void teardownAfterEach() {
        // Nothing to clean up for this class
        stream = null;
        defaultData = null;
    }

    /**
     * Helper that forces the internal {@code pos} field to a desired value.
     */
    private static void setPos(FastByteArrayInputStream s, int newPos) {
        try {
            Field posField = FastByteArrayInputStream.class.getDeclaredField("pos");
            posField.setAccessible(true);
            posField.setInt(s, newPos);
        } catch (ReflectiveOperationException e) {
            throw new RuntimeException(e);
        }
    }

    /**
     * Provides arguments for the "branch coverage" group.
     * Each argument consists of:
     * <ul>
     *   <li>array length</li>
     *   <li>initial position (may be 0 or pre‑set)</li>
     *   <li>skip argument {@code n}</li>
     *   <li>expected number of bytes actually skipped</li>
     *   <li>human‑readable description (used only for test naming)</li>
     * </ul>
     */
    private static Stream<Arguments> branchCoverageProvider() {
        return Stream.of(// Array length = 10, pos = 0
        arguments(10, 0, 4L, 4L, "n < remaining, n >= 0"), arguments(10, 0, 12L, 10L, "n > remaining, pos stays 0"), arguments(10, 0, -3L, 0L, "negative n"), arguments(10, 0, 0L, 0L, "zero n"), // Array length = 10, pos pre‑set to 5
        arguments(10, 5, 5L, 5L, "n == remaining, pos moves to end"), // Array length = 10, pos already at end
        arguments(10, 10, 3L, 0L, "skip after end of stream"));
    }

    /**
     * Provides arguments for the "additional edge cases" group.
     */
    private static Stream<Arguments> additionalEdgeCasesProvider() {
        return Stream.of(// Long.MAX_VALUE on a 10‑byte array
        arguments(10, 0, Long.MAX_VALUE, 10L, "Long.MAX_VALUE > remaining"), // Long.MIN_VALUE (very negative)
        arguments(10, 0, Long.MIN_VALUE, 0L, "Long.MIN_VALUE < 0"), // n = 9 on length 10, pos = 0
        arguments(10, 0, 9L, 9L, "n < remaining"), // n = 9 on length 10, pos pre‑set to 5 (remaining =5)
        arguments(10, 5, 9L, 5L, "n > remaining, pos pre‑set"), // Empty array cases
        arguments(0, 0, -1L, 0L, "empty array, negative n"), arguments(0, 0, 0L, 0L, "empty array, zero n"), arguments(0, 0, 5L, 0L, "empty array, positive n"), // Single‑byte array
        arguments(1, 0, 1L, 1L, "single byte, n == remaining"), arguments(1, 0, 2L, 1L, "single byte, n > remaining"), arguments(1, 0, -5L, 0L, "single byte, negative n"), // Length 5, pos pre‑set to 3, n = 2 (exact remaining)
        arguments(5, 3, 2L, 2L, "pos=3, n == remaining"), // Length 5, pos pre‑set to 3, n = 1 (n < remaining)
        arguments(5, 3, 1L, 1L, "pos=3, n < remaining"));
    }

    @Test
    @DisplayName("skip() within the remaining bytes")
    void testSkipWithinBounds() {
        long skipped = stream.skip(2);
        assertEquals(2L, skipped, "skip should return the number of bytes actually skipped");
        assertEquals(3, stream.read(), "next byte after skipping 2 should be the third element");
    }

    @Test
    @DisplayName("skip() with zero length")
    void testSkipZero() {
        long skipped = stream.skip(0);
        assertEquals(0L, skipped, "skip(0) must return 0");
        assertEquals(1, stream.read(), "position should be unchanged after skip(0)");
    }

    @Test
    @DisplayName("skip() with a negative length")
    void testSkipNegative() {
        long skipped = stream.skip(-3);
        assertEquals(0L, skipped, "skip with a negative argument should behave like skip(0)");
        assertEquals(1, stream.read(), "position must remain at the start after a negative skip");
    }

    @Test
    @DisplayName("skip() past the end of the stream")
    void testSkipPastEnd() {
        // more than available (5)
        long skipped = stream.skip(10);
        assertEquals(5L, skipped, "skip should return the remaining bytes when asked to skip past the end");
        assertEquals(-1, stream.read(), "reading after skipping past end must return -1 (EOF)");
    }

    @Test
    @DisplayName("skip() when already at end of stream")
    void testSkipWhenAtEnd() {
        // Exhaust the stream first
        while (stream.read() != -1) {
            // consume all bytes
        }
        long skipped = stream.skip(3);
        assertEquals(0L, skipped, "skip on an exhausted stream should return 0");
        assertEquals(-1, stream.read(), "subsequent read must still return -1");
    }

    @Test
    @DisplayName("skip() after some reads")
    void testSkipAfterPartialRead() {
        assertEquals(1, stream.read(), "read first byte");
        assertEquals(2, stream.read(), "read second byte");
        long skipped = stream.skip(2);
        assertEquals(2L, skipped, "skip should skip the next two remaining bytes");
        assertEquals(5, stream.read(), "the only remaining byte should be returned");
        assertEquals(-1, stream.read(), "stream should now be at EOF");
    }

    @ParameterizedTest(name = "[{index}] length={0}, pos={1}, n={2} → expectedSkip={3} ({4})")
    @MethodSource("branchCoverageProvider")
    void testSkipBranchCoverage(int arrayLength, int initialPos, long n, long expectedSkip, String description) {
        // Arrange
        // content is irrelevant for skip
        byte[] data = new byte[arrayLength];
        FastByteArrayInputStream s = new FastByteArrayInputStream(data);
        setPos(s, initialPos);
        // Act
        long actualSkipped = s.skip(n);
        // Assert
        assertEquals(expectedSkip, actualSkipped, () -> String.format("skip(%d) on arrayLen=%d, initialPos=%d should return %d (%s)", n, arrayLength, initialPos, expectedSkip, description));
        // Verify that the internal position advanced exactly by the returned amount
        try {
            Field posField = FastByteArrayInputStream.class.getDeclaredField("pos");
            posField.setAccessible(true);
            int finalPos = posField.getInt(s);
            assertEquals(initialPos + expectedSkip, finalPos, "internal pos must equal initialPos + returnedSkip");
        } catch (ReflectiveOperationException e) {
            fail("Reflection failed while checking final position", e);
        }
    }

    @ParameterizedTest(name = "[{index}] length={0}, pos={1}, n={2} → expectedSkip={3} ({4})")
    @MethodSource("additionalEdgeCasesProvider")
    void testSkipAdditionalEdgeCases(int arrayLength, int initialPos, long n, long expectedSkip, String description) {
        // Arrange
        byte[] data = new byte[arrayLength];
        FastByteArrayInputStream s = new FastByteArrayInputStream(data);
        setPos(s, initialPos);
        // Act
        long actualSkipped = s.skip(n);
        // Assert
        assertEquals(expectedSkip, actualSkipped, () -> String.format("skip(%d) on length=%d, pos=%d should return %d (%s)", n, arrayLength, initialPos, expectedSkip, description));
        // Verify final internal position
        try {
            Field posField = FastByteArrayInputStream.class.getDeclaredField("pos");
            posField.setAccessible(true);
            int finalPos = posField.getInt(s);
            assertEquals(initialPos + expectedSkip, finalPos, "internal pos must equal initialPos + returnedSkip");
        } catch (ReflectiveOperationException e) {
            fail("Reflection failed while checking final position", e);
        }
    }
}