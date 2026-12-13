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
class FastByteArrayInputStream_read_Test {

    /**
     * A reusable buffer used by several tests.
     */
    private static final byte[] SAMPLE_DATA = new byte[] { 10, 20, 30, 40, 50 };

    /**
     * Instance under test – created fresh for each test method.
     */
    private FastByteArrayInputStream stream;

    private static class ArgumentsHolder {

        final byte[] buffer;

        final int[] expected;

        ArgumentsHolder(byte[] buffer, int[] expected) {
            this.buffer = buffer;
            this.expected = expected;
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // Initialise a fresh stream for every test to guarantee isolation.
        stream = new FastByteArrayInputStream(SAMPLE_DATA.clone());
    }

    @AfterEach
    void teardownAfterEach() {
        // Explicitly release the reference – not strictly required but makes the intent clear.
        stream = null;
    }

    private static Stream<ArgumentsHolder> unsignedByteProvider() {
        return Stream.of(new ArgumentsHolder(new byte[] { 0x01, 0x7F, (byte) 0x80, (byte) 0xFF }, new int[] { 1, 127, 128, 255 }), new ArgumentsHolder(new byte[] { 0x00 }, new int[] { 0 }));
    }

    /**
     * Sets a private field on the given object, bypassing Java access checks.
     *
     * @param target    the object whose field should be modified
     * @param fieldName the name of the private field
     * @param value     the new value to assign
     * @throws Exception if reflection fails
     */
    private static void setPrivateField(Object target, String fieldName, Object value) throws Exception {
        Field f = target.getClass().getDeclaredField(fieldName);
        f.setAccessible(true);
        f.set(target, value);
    }

    @Test
    @DisplayName("read() returns bytes sequentially and -1 at end of stream")
    void readSequentialBytesAndEndOfStream() {
        // given – stream is already initialised in @BeforeEach with SAMPLE_DATA
        // when / then – read each byte and verify the returned int value
        assertEquals(10, stream.read(), "first byte");
        assertEquals(20, stream.read(), "second byte");
        assertEquals(30, stream.read(), "third byte");
        assertEquals(40, stream.read(), "fourth byte");
        assertEquals(50, stream.read(), "fifth byte");
        // after all bytes have been consumed, read() must return -1
        assertEquals(-1, stream.read(), "end of stream");
        // subsequent calls must continue to return -1
        assertEquals(-1, stream.read(), "still end of stream");
    }

    @Test
    @DisplayName("read() on an empty buffer returns -1 immediately")
    void readFromEmptyStream() {
        // given
        FastByteArrayInputStream empty = new FastByteArrayInputStream(new byte[0]);
        // when / then
        assertEquals(-1, empty.read(), "empty stream should signal EOF");
    }

    @Test
    @DisplayName("read() after skip() reflects the new position")
    void readAfterSkip() {
        // given – stream positioned at start of SAMPLE_DATA
        // when – skip two bytes
        long skipped = stream.skip(2);
        assertEquals(2L, skipped, "skip should advance two positions");
        // then – the next read must return the third element (value 30)
        assertEquals(30, stream.read(), "byte after skipping two positions");
    }

    @Test
    @DisplayName("read() after mark() and reset() returns to marked position")
    void readAfterMarkAndReset() {
        // given – mark at the beginning of the stream
        assertTrue(stream.markSupported(), "mark should be supported");
        stream.mark(0);
        // when – read two bytes, then reset
        assertEquals(10, stream.read(), "first byte before reset");
        assertEquals(20, stream.read(), "second byte before reset");
        stream.reset();
        // then – reading again should start from the marked position (value 10)
        assertEquals(10, stream.read(), "first byte after reset");
    }

    @Test
    @DisplayName("read() after close() still works because close() is a no‑op")
    void readAfterClose() {
        // given – a fresh stream
        assertDoesNotThrow(() -> stream.close(), "close should not throw");
        // when – read bytes after close
        assertEquals(10, stream.read(), "first byte after close");
        assertEquals(20, stream.read(), "second byte after close");
    }

    @Test
    @DisplayName("read() respects the internal buffer boundaries")
    void readBeyondBufferBoundary() {
        // given – a stream with a single byte
        FastByteArrayInputStream single = new FastByteArrayInputStream(new byte[] { 99 });
        // when – read the only byte
        assertEquals(99, single.read(), "the only byte");
        // then – further reads must return -1
        assertEquals(-1, single.read(), "EOF after the only byte");
    }

    @ParameterizedTest(name = "{index}: read unsigned bytes")
    @MethodSource("unsignedByteProvider")
    @DisplayName("read() correctly converts signed bytes to unsigned ints")
    void readUnsignedConversion(ArgumentsHolder holder) {
        FastByteArrayInputStream s = new FastByteArrayInputStream(holder.buffer.clone());
        for (int expected : holder.expected) {
            assertEquals(expected, s.read(), () -> "expected unsigned value " + expected);
        }
        // after all bytes are consumed, EOF must be reported
        assertEquals(-1, s.read(), "EOF after all bytes");
    }

    @Test
    @DisplayName("read() throws NullPointerException when internal buffer is null")
    void readWithNullBufferThrowsNPE() throws Exception {
        // given – a normal instance, then force its buffer to null
        FastByteArrayInputStream corrupted = new FastByteArrayInputStream(new byte[] { 1, 2, 3 });
        setPrivateField(corrupted, "buffer", null);
        // when / then
        assertThrows(NullPointerException.class, corrupted::read, "read() should NPE when buffer field is null");
    }

    @Test
    @DisplayName("read() throws ArrayIndexOutOfBoundsException when count exceeds buffer length")
    void readWhenCountExceedsLengthThrowsAIOOBE() throws Exception {
        // given – a three‑byte buffer but artificially inflate count to 5
        FastByteArrayInputStream stream = new FastByteArrayInputStream(new byte[] { 0x01, 0x02, 0x03 });
        setPrivateField(stream, "count", 5);
        // first two reads succeed (pos 0 and 1)
        assertEquals(1, stream.read(), "first byte");
        assertEquals(2, stream.read(), "second byte");
        // third read attempts to access buffer[2] (still ok), fourth read should blow up
        assertEquals(3, stream.read(), "third byte");
        // now pos == 3, count == 5 → next read accesses buffer[3] → out of bounds
        assertThrows(ArrayIndexOutOfBoundsException.class, stream::read, "read() should throw AIOOBE when pos >= buffer.length but < count");
    }

    @Test
    @DisplayName("read() respects a count that is smaller than the actual buffer length")
    void readRespectsCustomCountLessThanBufferLength() throws Exception {
        // given – buffer length 4 but count set to 2
        FastByteArrayInputStream s = new FastByteArrayInputStream(new byte[] { 100, 101, 102, 103 });
        setPrivateField(s, "count", 2);
        // when / then – only first two bytes are visible
        assertEquals(100, s.read(), "first byte within count");
        assertEquals(101, s.read(), "second byte within count");
        assertEquals(-1, s.read(), "EOF after count bytes, even though buffer still has data");
    }

    @Test
    @DisplayName("read() continues to return -1 after EOF (repeated calls)")
    void repeatedEofCallsReturnMinusOne() {
        // given – consume the whole stream
        while (stream.read() != -1) {
            // consume
        }
        // when / then – multiple subsequent reads must stay at -1
        assertEquals(-1, stream.read(), "first EOF repeat");
        assertEquals(-1, stream.read(), "second EOF repeat");
        assertEquals(-1, stream.read(), "third EOF repeat");
    }

    @Test
    @DisplayName("read() after mark/reset when mark is set after first byte")
    void readMarkResetMidStream() {
        // given – stream with three bytes
        FastByteArrayInputStream s = new FastByteArrayInputStream(new byte[] { 1, 2, 3 });
        // read first byte, then mark
        assertEquals(1, s.read(), "first byte before mark");
        s.mark(0);
        // read second byte, reset, then read again – should get the second byte again
        assertEquals(2, s.read(), "second byte before reset");
        s.reset();
        assertEquals(2, s.read(), "second byte after reset");
    }
}
