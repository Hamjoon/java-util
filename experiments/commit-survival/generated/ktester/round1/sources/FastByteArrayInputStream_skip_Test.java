package com.cedarsoftware.util;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.junit.jupiter.MockitoExtension;
import java.lang.reflect.Field;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class FastByteArrayInputStream_skip_Test {

    private FastByteArrayInputStream stream;

    private byte[] data;

    @BeforeEach
    void setupBeforeEach() {
        // Initialise a fresh stream before each test (used by the simple tests)
        data = new byte[] { 10, 20, 30, 40, 50 };
        stream = new FastByteArrayInputStream(data);
    }

    @AfterEach
    void teardownAfterEach() {
        // Help GC and ensure no accidental reuse
        stream = null;
        data = null;
    }

    /**
     * Sets the private {@code count} and {@code pos} fields via reflection.
     */
    private static void setInternalState(FastByteArrayInputStream s, int count, int pos) throws Exception {
        Field countField = FastByteArrayInputStream.class.getDeclaredField("count");
        countField.setAccessible(true);
        countField.setInt(s, count);
        Field posField = FastByteArrayInputStream.class.getDeclaredField("pos");
        posField.setAccessible(true);
        posField.setInt(s, pos);
    }

    /**
     * Retrieves the current value of the private {@code pos} field.
     */
    private static int getPos(FastByteArrayInputStream s) throws Exception {
        Field posField = FastByteArrayInputStream.class.getDeclaredField("pos");
        posField.setAccessible(true);
        return posField.getInt(s);
    }

    private static Stream<Arguments> providePositiveLessThanRemaining() {
        // count = 10, pos = 2, remaining = 8, n = 5 (< remaining)
        return Stream.of(Arguments.of(10, 2, 5L, 5L, 7));
    }

    private static Stream<Arguments> provideNegativeLessThanRemaining() {
        // count = 10, pos = 4, remaining = 6, n = -3 (negative)
        return Stream.of(Arguments.of(10, 4, -3L, 0L, 4));
    }

    private static Stream<Arguments> provideGreaterThanRemaining() {
        // count = 12, pos = 5, remaining = 7, n = 15 (> remaining)
        return Stream.of(Arguments.of(12, 5, 15L, 7L, 12));
    }

    private static Stream<Arguments> provideEqualsRemaining() {
        // count = 9, pos = 5, remaining = 4, n = 4
        return Stream.of(Arguments.of(9, 5, 4L, 4L, 9));
    }

    private static Stream<Arguments> provideNoRemaining() {
        // count = 8, pos = 8, remaining = 0, n = 10
        return Stream.of(Arguments.of(8, 8, 10L, 0L, 8));
    }

    private static Stream<Arguments> provideZeroSkip() {
        // count = 5, pos = 2, remaining = 3, n = 0
        return Stream.of(Arguments.of(5, 2, 0L, 0L, 2));
    }

    private static Stream<Arguments> provideLongMaxPositive() {
        // count = 100, pos = 20, remaining = 80
        return Stream.of(Arguments.of(100, 20, 80L, 100));
    }

    private static Stream<Arguments> provideLongMaxNoRemaining() {
        // count = 0, pos = 0, remaining = 0
        return Stream.of(Arguments.of(0, 0, 0L, 0));
    }

    private static Stream<Arguments> provideLongMinNegative() {
        // count = 50, pos = 10, remaining = 40, n = Long.MIN_VALUE (negative)
        return Stream.of(Arguments.of(50, 10, 0L, 10));
    }

    private static Stream<Arguments> provideNegativeOne() {
        // count = 10, pos = 3, remaining = 7, n = -1
        return Stream.of(Arguments.of(10, 3, 0L, 3));
    }

    private static Stream<Arguments> provideOneNoRemaining() {
        // count = 5, pos = 5, remaining = 0
        return Stream.of(Arguments.of(5, 5, 0L, 5));
    }

    private static Stream<Arguments> provideIntMaxEqualsRemaining() {
        // remaining = Integer.MAX_VALUE, n = Integer.MAX_VALUE
        return Stream.of(Arguments.of((long) Integer.MAX_VALUE, Integer.MAX_VALUE));
    }

    private static Stream<Arguments> provideIntMaxGreaterThanRemaining() {
        // n = 2147483648L (> Integer.MAX_VALUE), remaining = Integer.MAX_VALUE
        return Stream.of(Arguments.of(2147483648L, (long) Integer.MAX_VALUE, Integer.MAX_VALUE));
    }

    @Test
    void skipWithinBounds() {
        long skipped = stream.skip(2);
        assertEquals(2L, skipped, "Skipping 2 bytes should return 2");
        assertEquals(30, stream.read(), "After skipping 2 bytes, next byte should be the third element");
    }

    @Test
    void skipZero() {
        long skipped = stream.skip(0);
        assertEquals(0L, skipped, "Skipping 0 bytes should return 0");
        assertEquals(10, stream.read(), "Reading after a zero‑skip should return the first element");
    }

    @Test
    void skipNegative() {
        long skipped = stream.skip(-5);
        assertEquals(0L, skipped, "Skipping a negative number should behave as 0");
        assertEquals(10, stream.read(), "Reading after a negative skip should return the first element");
    }

    @Test
    void skipPastEndOfStream() {
        // more than remaining bytes (5)
        long skipped = stream.skip(10);
        assertEquals(5L, skipped, "Skipping past the end should return the remaining byte count");
        assertEquals(-1, stream.read(), "Reading after skipping past the end should return -1");
    }

    @Test
    void skipOnEmptyStream() {
        FastByteArrayInputStream emptyStream = new FastByteArrayInputStream(new byte[0]);
        long skipped = emptyStream.skip(3);
        assertEquals(0L, skipped, "Skipping any amount on an empty stream should return 0");
        assertEquals(-1, emptyStream.read(), "Reading from an empty stream should return -1");
    }

    // --------------------------------------------------------------------- //
    @ParameterizedTest(name = "[{index}] count={0}, pos={1}, n={2} => return={3}, pos={4}")
    @MethodSource("providePositiveLessThanRemaining")
    void skipPositiveLessThanRemaining(int count, int pos, long n, long expectedReturn, int expectedPos) throws Exception {
        FastByteArrayInputStream s = new FastByteArrayInputStream(new byte[Math.min(count, 1)]);
        setInternalState(s, count, pos);
        long actual = s.skip(n);
        assertEquals(expectedReturn, actual, "Returned skip amount mismatch");
        assertEquals(expectedPos, getPos(s), "Post‑skip position mismatch");
    }

    // --------------------------------------------------------------------- //
    @ParameterizedTest(name = "[{index}] count={0}, pos={1}, n={2} => return={3}, pos={4}")
    @MethodSource("provideNegativeLessThanRemaining")
    void skipNegativeLessThanRemaining(int count, int pos, long n, long expectedReturn, int expectedPos) throws Exception {
        FastByteArrayInputStream s = new FastByteArrayInputStream(new byte[Math.min(count, 1)]);
        setInternalState(s, count, pos);
        long actual = s.skip(n);
        assertEquals(expectedReturn, actual);
        assertEquals(expectedPos, getPos(s));
    }

    // --------------------------------------------------------------------- //
    @ParameterizedTest(name = "[{index}] count={0}, pos={1}, n={2} => return={3}, pos={4}")
    @MethodSource("provideGreaterThanRemaining")
    void skipGreaterThanRemaining(int count, int pos, long n, long expectedReturn, int expectedPos) throws Exception {
        FastByteArrayInputStream s = new FastByteArrayInputStream(new byte[Math.min(count, 1)]);
        setInternalState(s, count, pos);
        long actual = s.skip(n);
        assertEquals(expectedReturn, actual);
        assertEquals(expectedPos, getPos(s));
    }

    // --------------------------------------------------------------------- //
    @ParameterizedTest(name = "[{index}] count={0}, pos={1}, n={2} => return={3}, pos={4}")
    @MethodSource("provideEqualsRemaining")
    void skipEqualsRemaining(int count, int pos, long n, long expectedReturn, int expectedPos) throws Exception {
        FastByteArrayInputStream s = new FastByteArrayInputStream(new byte[Math.min(count, 1)]);
        setInternalState(s, count, pos);
        long actual = s.skip(n);
        assertEquals(expectedReturn, actual);
        assertEquals(expectedPos, getPos(s));
    }

    // --------------------------------------------------------------------- //
    @ParameterizedTest(name = "[{index}] count={0}, pos={1}, n={2} => return={3}, pos={4}")
    @MethodSource("provideNoRemaining")
    void skipNoRemaining(int count, int pos, long n, long expectedReturn, int expectedPos) throws Exception {
        FastByteArrayInputStream s = new FastByteArrayInputStream(new byte[Math.min(count, 1)]);
        setInternalState(s, count, pos);
        long actual = s.skip(n);
        assertEquals(expectedReturn, actual);
        assertEquals(expectedPos, getPos(s));
    }

    // --------------------------------------------------------------------- //
    @ParameterizedTest(name = "[{index}] count={0}, pos={1}, n={2} => return={3}, pos={4}")
    @MethodSource("provideZeroSkip")
    void skipZeroValue(int count, int pos, long n, long expectedReturn, int expectedPos) throws Exception {
        FastByteArrayInputStream s = new FastByteArrayInputStream(new byte[Math.min(count, 1)]);
        setInternalState(s, count, pos);
        long actual = s.skip(n);
        assertEquals(expectedReturn, actual);
        assertEquals(expectedPos, getPos(s));
    }

    // --------------------------------------------------------------------- //
    @ParameterizedTest(name = "[{index}] count={0}, pos={1}, n=Long.MAX_VALUE => return={3}, pos={4}")
    @MethodSource("provideLongMaxPositive")
    void skipLongMaxPositive(int count, int pos, long expectedReturn, int expectedPos) throws Exception {
        FastByteArrayInputStream s = new FastByteArrayInputStream(new byte[Math.min(count, 1)]);
        setInternalState(s, count, pos);
        long actual = s.skip(Long.MAX_VALUE);
        assertEquals(expectedReturn, actual);
        assertEquals(expectedPos, getPos(s));
    }

    // --------------------------------------------------------------------- //
    @ParameterizedTest(name = "[{index}] count={0}, pos={1}, n=Long.MAX_VALUE => return={3}, pos={4}")
    @MethodSource("provideLongMaxNoRemaining")
    void skipLongMaxNoRemaining(int count, int pos, long expectedReturn, int expectedPos) throws Exception {
        FastByteArrayInputStream s = new FastByteArrayInputStream(new byte[Math.min(count, 1)]);
        setInternalState(s, count, pos);
        long actual = s.skip(Long.MAX_VALUE);
        assertEquals(expectedReturn, actual);
        assertEquals(expectedPos, getPos(s));
    }

    // --------------------------------------------------------------------- //
    @ParameterizedTest(name = "[{index}] count={0}, pos={1}, n=Long.MIN_VALUE => return={3}, pos={4}")
    @MethodSource("provideLongMinNegative")
    void skipLongMinNegative(int count, int pos, long expectedReturn, int expectedPos) throws Exception {
        FastByteArrayInputStream s = new FastByteArrayInputStream(new byte[Math.min(count, 1)]);
        setInternalState(s, count, pos);
        long actual = s.skip(Long.MIN_VALUE);
        assertEquals(expectedReturn, actual);
        assertEquals(expectedPos, getPos(s));
    }

    // --------------------------------------------------------------------- //
    @ParameterizedTest(name = "[{index}] count={0}, pos={1}, n=-1 => return={3}, pos={4}")
    @MethodSource("provideNegativeOne")
    void skipNegativeOne(int count, int pos, long expectedReturn, int expectedPos) throws Exception {
        FastByteArrayInputStream s = new FastByteArrayInputStream(new byte[Math.min(count, 1)]);
        setInternalState(s, count, pos);
        long actual = s.skip(-1L);
        assertEquals(expectedReturn, actual);
        assertEquals(expectedPos, getPos(s));
    }

    // --------------------------------------------------------------------- //
    @ParameterizedTest(name = "[{index}] count={0}, pos={1}, n=1 => return={3}, pos={4}")
    @MethodSource("provideOneNoRemaining")
    void skipOneNoRemaining(int count, int pos, long expectedReturn, int expectedPos) throws Exception {
        FastByteArrayInputStream s = new FastByteArrayInputStream(new byte[Math.min(count, 1)]);
        setInternalState(s, count, pos);
        long actual = s.skip(1L);
        assertEquals(expectedReturn, actual);
        assertEquals(expectedPos, getPos(s));
    }

    // --------------------------------------------------------------------- //
    @ParameterizedTest(name = "[{index}] count=Integer.MAX_VALUE, pos=0, n=Integer.MAX_VALUE => return={2}, pos={3}")
    @MethodSource("provideIntMaxEqualsRemaining")
    void skipIntMaxEqualsRemaining(long expectedReturn, int expectedPos) throws Exception {
        // Use a tiny backing array; we only care about count/pos fields.
        FastByteArrayInputStream s = new FastByteArrayInputStream(new byte[1]);
        setInternalState(s, Integer.MAX_VALUE, 0);
        long actual = s.skip(Integer.MAX_VALUE);
        assertEquals(expectedReturn, actual);
        assertEquals(expectedPos, getPos(s));
    }

    // --------------------------------------------------------------------- //
    @ParameterizedTest(name = "[{index}] count=Integer.MAX_VALUE, pos=0, n={0} => return={1}, pos={2}")
    @MethodSource("provideIntMaxGreaterThanRemaining")
    void skipIntMaxGreaterThanRemaining(long n, long expectedReturn, int expectedPos) throws Exception {
        FastByteArrayInputStream s = new FastByteArrayInputStream(new byte[1]);
        setInternalState(s, Integer.MAX_VALUE, 0);
        long actual = s.skip(n);
        assertEquals(expectedReturn, actual);
        assertEquals(expectedPos, getPos(s));
    }
}
