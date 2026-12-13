package com.cedarsoftware.util;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.*;
import java.lang.reflect.Field;
import java.util.stream.Stream;
import org.mockito.junit.jupiter.MockitoExtension;

// No mocks are actually needed, but kept for consistency
@ExtendWith(MockitoExtension.class)
class FastByteArrayInputStream_skip_Test {

    /**
     * Test data used by the majority of the test cases.
     */
    private static final byte[] SAMPLE_DATA = { 10, 20, 30, 40, 50 };

    /**
     * Instance under test – created fresh for each test method.
     */
    private FastByteArrayInputStream stream;

    @BeforeEach
    void setupBeforeEach() {
        // GIVEN: a fresh stream positioned at the beginning of SAMPLE_DATA
        stream = new FastByteArrayInputStream(SAMPLE_DATA.clone());
    }

    /**
     * Provides the basic skip scenarios where the stream starts at position 0.
     */
    private static Stream<Arguments> basicSkipProvider() {
        return Stream.of(// Skip a positive number smaller than the remaining bytes
        Arguments.of(5L, 5L, 5, "skip positive within bounds"), // Skip a negative number – should be treated as 0
        Arguments.of(-3L, 0L, 0, "skip negative treated as zero"), // Skip more bytes than are available – should cap at count (5)
        Arguments.of(15L, 5L, 5, "skip beyond end of 5‑byte stream"), // Skip zero bytes – no movement
        Arguments.of(0L, 0L, 0, "skip zero"));
    }

    /**
     * Scenarios where the stream has been partially consumed before the skip.
     */
    private static Stream<Arguments> partialReadProvider() throws Exception {
        // Helper to create a stream and advance it 4 bytes (pos = 4)
        // dummy, will set fields via reflection
        FastByteArrayInputStream preReadStream = new FastByteArrayInputStream(new byte[10]);
        Field posField = FastByteArrayInputStream.class.getDeclaredField("pos");
        Field countField = FastByteArrayInputStream.class.getDeclaredField("count");
        posField.setAccessible(true);
        countField.setAccessible(true);
        // Simulate a 10‑byte stream where 4 bytes have already been read
        posField.set(preReadStream, 4);
        countField.set(preReadStream, 10);
        return Stream.of(// Skip 3 bytes when pos=4, count=10 → should move to pos=7
        Arguments.of(preReadStream, 3L, 3L, 7, "skip 3 bytes after having read 4"), // Skip 5 bytes when pos=4, count=10 → only 6 remaining, so skip 5, pos=9
        Arguments.of(preReadStream, 5L, 5L, 9, "skip 5 bytes after having read 4"));
    }

    /**
     * Edge‑case scenarios involving empty streams and extreme long values.
     */
    private static Stream<Arguments> edgeCaseProvider() {
        return Stream.of(// Very large positive n on a 10‑byte stream
        Arguments.of(new byte[10], Long.MAX_VALUE, 10L, 10, "Long.MAX_VALUE on non‑empty stream"), // Very large negative n on a 10‑byte stream
        Arguments.of(new byte[10], Long.MIN_VALUE, 0L, 0, "Long.MIN_VALUE treated as zero"), // Empty stream – any n should result in 0 skip
        Arguments.of(new byte[0], 5L, 0L, 0, "skip on empty stream"), // Stream at position 9 of 10 bytes, skip 2 → only 1 can be skipped
        Arguments.of(new byte[10], 2L, 1L, 10, "skip 2 when only 1 byte remains"), // Stream at position 3 of 10 bytes, skip exactly remaining 7 → reach end
        Arguments.of(new byte[10], 7L, 7L, 10, "skip exactly remaining bytes"));
    }

    @Test
    void skipWithinBounds() {
        // WHEN: skipping a number of bytes that is smaller than the remaining count
        long skipped = stream.skip(2L);
        // THEN: the method returns the exact number requested and the read position moves forward
        assertEquals(2L, skipped, "skip should return the number of bytes actually skipped");
        assertEquals(30, stream.read(), "next byte after skip should be the third element");
    }

    @Test
    void skipZeroBytes() {
        // WHEN: skipping zero bytes
        long skipped = stream.skip(0L);
        // THEN: nothing moves, and the method returns zero
        assertEquals(0L, skipped);
        assertEquals(10, stream.read(), "reading after a zero‑skip should return the first element");
    }

    @Test
    void skipNegativeBytesIsTreatedAsZero() {
        // WHEN: a negative value is supplied
        long skipped = stream.skip(-5L);
        // THEN: the implementation treats it as zero (does not move backwards)
        assertEquals(0L, skipped);
        assertEquals(10, stream.read(), "stream position must remain unchanged for negative skip");
    }

    @Test
    void skipBeyondEndOfStream() {
        // WHEN: skipping more bytes than are available
        // only 5 bytes exist
        long skipped = stream.skip(10L);
        // THEN: the method skips up to the end and returns the actual number skipped
        assertEquals(5L, skipped, "skip should not exceed the remaining byte count");
        assertEquals(-1, stream.read(), "reading after skipping past the end should yield -1");
    }

    @Test
    void skipWhenAlreadyAtEnd() {
        // GIVEN: stream positioned at the end
        // consume all bytes
        stream.skip(SAMPLE_DATA.length);
        // WHEN: attempting another skip
        long skipped = stream.skip(3L);
        // THEN: nothing is skipped and -1 is still returned on read
        assertEquals(0L, skipped);
        assertEquals(-1, stream.read());
    }

    @Test
    void skipAfterPartialRead() {
        // GIVEN: read the first two bytes manually
        assertEquals(10, stream.read());
        assertEquals(20, stream.read());
        // WHEN: skip the remaining three bytes in one call
        long skipped = stream.skip(5L);
        // THEN: only three bytes can be skipped (the rest of the stream)
        assertEquals(3L, skipped);
        assertEquals(-1, stream.read(), "stream should be exhausted after skipping remaining bytes");
    }

    @ParameterizedTest(name = "[{index}] skip({0}) → returned={1}, finalPos={2}")
    @MethodSource("basicSkipProvider")
    void skipBasicScenarios(long n, long expectedReturned, int expectedPos, String description) throws Exception {
        // WHEN
        long actualReturned = stream.skip(n);
        // THEN
        assertEquals(expectedReturned, actualReturned, description);
        // Verify the internal position via reflection (pos field) to avoid relying on read()
        Field posField = FastByteArrayInputStream.class.getDeclaredField("pos");
        posField.setAccessible(true);
        int actualPos = (int) posField.get(stream);
        assertEquals(expectedPos, actualPos, "internal position after skip");
    }

    @ParameterizedTest(name = "[{index}] partial read skip({1}) → returned={2}, finalPos={3}")
    @MethodSource("partialReadProvider")
    void skipAfterPartialReadScenarios(FastByteArrayInputStream preReadStream, long n, long expectedReturned, int expectedPos) throws Exception {
        // WHEN
        long actualReturned = preReadStream.skip(n);
        // THEN
        assertEquals(expectedReturned, actualReturned);
        Field posField = FastByteArrayInputStream.class.getDeclaredField("pos");
        posField.setAccessible(true);
        int actualPos = (int) posField.get(preReadStream);
        assertEquals(expectedPos, actualPos);
    }

    @ParameterizedTest(name = "[{index}] edge case skip({1}) on array length {0.length} → returned={2}, finalPos={3}")
    @MethodSource("edgeCaseProvider")
    void skipEdgeCases(byte[] data, long n, long expectedReturned, int expectedPos, String description) throws Exception {
        // GIVEN a stream with the supplied data
        FastByteArrayInputStream edgeStream = new FastByteArrayInputStream(data.clone());
        // For the two cases that require a non‑zero starting position, we manipulate the internal state.
        if (description.contains("position 9") || description.contains("position 3")) {
            Field posField = FastByteArrayInputStream.class.getDeclaredField("pos");
            posField.setAccessible(true);
            // Set pos to 9 or 3 respectively based on expected final position and n
            int startPos = (expectedPos == 10 && n == 2L) ? 9 : 3;
            posField.set(edgeStream, startPos);
        }
        // WHEN
        long actualReturned = edgeStream.skip(n);
        // THEN
        assertEquals(expectedReturned, actualReturned, description);
        Field posField = FastByteArrayInputStream.class.getDeclaredField("pos");
        posField.setAccessible(true);
        int actualPos = (int) posField.get(edgeStream);
        assertEquals(expectedPos, actualPos, description);
    }
}