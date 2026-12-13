package com.cedarsoftware.util;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import static org.junit.jupiter.api.Assertions.*;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import java.lang.reflect.Field;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class FastByteArrayInputStream_read_2_Test {

    /**
     * Default data used for most tests – can be overridden inside a test method.
     */
    private static final byte[] DEFAULT_DATA = { 10, 20, 30, 40, 50 };

    private FastByteArrayInputStream stream;

    @BeforeEach
    void setupBeforeEach() {
        // Initialise a fresh stream before each test using the default data.
        stream = new FastByteArrayInputStream(DEFAULT_DATA.clone());
    }

    @AfterEach
    void teardownAfterEach() {
        // Explicitly release the reference – helps the GC in long test suites.
        stream = null;
    }

    /**
     * Helper that uses reflection to set the private {@code pos} field.
     */
    private static void setPos(FastByteArrayInputStream s, int newPos) {
        try {
            Field posField = FastByteArrayInputStream.class.getDeclaredField("pos");
            posField.setAccessible(true);
            posField.setInt(s, newPos);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    /**
     * Provides arguments for the {@link #readInvalidParameters_throwsException} test.
     * Each entry mirrors a JSON test case that expects an exception.
     */
    private static Stream<org.junit.jupiter.params.provider.Arguments> invalidParameterProvider() {
        return Stream.of(// null buffer
        org.junit.jupiter.params.provider.Arguments.of(null, 0, 1, NullPointerException.class), // negative offset
        org.junit.jupiter.params.provider.Arguments.of(new byte[5], -1, 2, IndexOutOfBoundsException.class), // negative length
        org.junit.jupiter.params.provider.Arguments.of(new byte[5], 0, -3, IndexOutOfBoundsException.class), // length exceeds array bounds
        org.junit.jupiter.params.provider.Arguments.of(new byte[5], 2, 4, IndexOutOfBoundsException.class), // offset+length beyond buffer
        org.junit.jupiter.params.provider.Arguments.of(new byte[5], 3, 3, IndexOutOfBoundsException.class), // offset beyond array (even with len==0)
        org.junit.jupiter.params.provider.Arguments.of(new byte[3], 4, 0, IndexOutOfBoundsException.class), // len > 0 on empty destination array
        org.junit.jupiter.params.provider.Arguments.of(new byte[0], 0, 1, IndexOutOfBoundsException.class));
    }

    @Test
    void readArrayExactLength() {
        byte[] target = new byte[5];
        int read = stream.read(target, 0, target.length);
        assertEquals(5, read);
        assertArrayEquals(DEFAULT_DATA, target);
    }

    @Test
    void readArrayWithOffsetAndLength() {
        // extra space to verify offset handling
        byte[] target = new byte[7];
        int read = stream.read(target, 2, 3);
        assertEquals(3, read);
        // Expected: first two bytes untouched (default 0), then 10,20,30, rest 0
        byte[] expected = new byte[] { 0, 0, 10, 20, 30, 0, 0 };
        assertArrayEquals(expected, target);
    }

    @Test
    void readArrayPartialWhenRequestedMoreThanAvailable() {
        // Consume two bytes first, leaving three bytes available.
        // 10
        stream.read();
        // 20
        stream.read();
        byte[] target = new byte[10];
        // request more than remaining (3)
        int read = stream.read(target, 0, 8);
        assertEquals(3, read);
        byte[] expected = new byte[] { 30, 40, 50, 0, 0, 0, 0, 0, 0, 0 };
        assertArrayEquals(expected, target);
    }

    @Test
    void readArrayZeroLengthReturnsZero() {
        byte[] target = new byte[4];
        int read = stream.read(target, 1, 0);
        assertEquals(0, read);
        // Buffer must remain unchanged.
        assertArrayEquals(new byte[4], target);
    }

    @Test
    void readArrayAfterEndOfStreamReturnsMinusOne() {
        // Exhaust the stream.
        stream.read(new byte[5], 0, 5);
        int read = stream.read(new byte[1], 0, 1);
        assertEquals(-1, read);
    }

    @Test
    void readArrayNullBufferThrowsNullPointerException() {
        assertThrows(NullPointerException.class, () -> stream.read(null, 0, 1));
    }

    @Test
    void readArrayNegativeOffsetThrowsIndexOutOfBoundsException() {
        assertThrows(IndexOutOfBoundsException.class, () -> stream.read(new byte[2], -1, 1));
    }

    @Test
    void readArrayNegativeLengthThrowsIndexOutOfBoundsException() {
        assertThrows(IndexOutOfBoundsException.class, () -> stream.read(new byte[2], 0, -5));
    }

    @Test
    void readArrayLengthExceedsBufferThrowsIndexOutOfBoundsException() {
        assertThrows(IndexOutOfBoundsException.class, () -> stream.read(new byte[2], 0, 3));
    }

    @Test
    void readArrayOffsetPlusLengthBeyondBufferThrowsIndexOutOfBoundsException() {
        assertThrows(IndexOutOfBoundsException.class, () -> stream.read(new byte[5], 3, 3));
    }

    @Test
    void readArrayReducesAvailableCount() {
        assertEquals(DEFAULT_DATA.length, stream.available());
        byte[] buf = new byte[2];
        int read = stream.read(buf, 0, buf.length);
        assertEquals(2, read);
        assertEquals(DEFAULT_DATA.length - 2, stream.available());
    }

    @Test
    void readArrayAfterSkip() {
        long skipped = stream.skip(3);
        assertEquals(3, skipped);
        byte[] buf = new byte[2];
        int read = stream.read(buf, 0, buf.length);
        assertEquals(2, read);
        assertArrayEquals(new byte[] { 40, 50 }, buf);
    }

    @Test
    void readEndOfStreamReturnsMinusOne() {
        // Stream with three bytes, position set to the end.
        FastByteArrayInputStream s = new FastByteArrayInputStream(new byte[] { 10, 20, 30 });
        // simulate having read all bytes
        setPos(s, 3);
        int result = s.read(new byte[2], 0, 2);
        assertEquals(-1, result, "When pos >= count the method must return -1");
    }

    @Test
    void readZeroLengthWhenPosAtEndReturnsMinusOne() {
        // Empty buffer – count == 0, pos == 0 (already at end)
        FastByteArrayInputStream s = new FastByteArrayInputStream(new byte[0]);
        int result = s.read(new byte[0], 0, 0);
        assertEquals(-1, result, "Even with len == 0, end‑of‑stream should yield -1");
    }

    @Test
    void readLenGreaterThanAvailableIsTruncated() {
        FastByteArrayInputStream s = new FastByteArrayInputStream(new byte[] { 5, 6, 7, 8 });
        byte[] dest = new byte[10];
        // request more than available
        int read = s.read(dest, 0, 10);
        assertEquals(4, read);
        byte[] expected = new byte[] { 5, 6, 7, 8, 0, 0, 0, 0, 0, 0 };
        assertArrayEquals(expected, dest);
    }

    @Test
    void readExactAvailableWithNonZeroOffset() {
        FastByteArrayInputStream s = new FastByteArrayInputStream(new byte[] { 9, 8, 7 });
        byte[] dest = new byte[5];
        int read = s.read(dest, 1, 3);
        assertEquals(3, read);
        byte[] expected = new byte[] { 0, 9, 8, 7, 0 };
        assertArrayEquals(expected, dest);
    }

    @Test
    void readMultipleSequentialCallsConsumeBytesAndThenReturnMinusOne() {
        FastByteArrayInputStream s = new FastByteArrayInputStream(new byte[] { 1, 2, 3, 4 });
        byte[] b1 = new byte[2];
        int r1 = s.read(b1, 0, 2);
        assertEquals(2, r1);
        assertArrayEquals(new byte[] { 1, 2 }, b1);
        byte[] b2 = new byte[2];
        int r2 = s.read(b2, 0, 2);
        assertEquals(2, r2);
        assertArrayEquals(new byte[] { 3, 4 }, b2);
        // third call – stream exhausted
        int r3 = s.read(new byte[1], 0, 1);
        assertEquals(-1, r3);
    }

    @Test
    void readWithDestinationOffsetPlacesBytesCorrectly() {
        FastByteArrayInputStream s = new FastByteArrayInputStream(new byte[] { 100, 101, 102 });
        byte[] dest = new byte[5];
        int read = s.read(dest, 2, 2);
        assertEquals(2, read);
        byte[] expected = new byte[] { 0, 0, 100, 101, 0 };
        assertArrayEquals(expected, dest);
    }

    @Test
    void readOffsetBeyondArrayThrowsIndexOutOfBoundsException() {
        assertThrows(IndexOutOfBoundsException.class, () -> stream.read(new byte[3], 4, 0));
    }

    @Test
    void readLenExceedsEmptyDestinationArrayThrowsIndexOutOfBoundsException() {
        assertThrows(IndexOutOfBoundsException.class, () -> stream.read(new byte[0], 0, 1));
    }

    @ParameterizedTest(name = "[{index}] b={0}, off={1}, len={2} → {3}")
    @MethodSource("invalidParameterProvider")
    void readInvalidParameters_throwsException(byte[] b, int off, int len, Class<? extends Throwable> expected) {
        assertThrows(expected, () -> stream.read(b, off, len));
    }
}
