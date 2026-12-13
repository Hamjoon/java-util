package com.cedarsoftware.util;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import java.io.IOException;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.junit.jupiter.MockitoExtension;
import java.lang.reflect.Field;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class FastByteArrayInputStream_available_Test {

    /**
     * The stream instance used in most tests.
     */
    private FastByteArrayInputStream stream;

    /**
     * Sample data used to initialise the stream.
     */
    private static final byte[] SAMPLE_DATA = { 10, 20, 30, 40, 50 };

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh stream for each test to guarantee isolation.
        stream = new FastByteArrayInputStream(SAMPLE_DATA.clone());
    }

    @AfterEach
    void teardownAfterEach() {
        // Explicitly close the stream – the implementation permits further reads,
        // but closing releases any potential native resources in the future.
        try {
            stream.close();
        } catch (IOException ignored) {
            // ignore – close is not expected to throw for this implementation.
        }
    }

    /**
     * Supplies a matrix of {@code count}, {@code pos} and the expected result of
     * {@code available()}.  The description is used only for the assertion
     * message to make failures easier to understand.
     */
    private static Stream<Arguments> provideAvailableCases() {
        return Stream.of(Arguments.of(10, 0, 10, "fresh stream: count=10, pos=0"), Arguments.of(5, 5, 0, "pos equals count"), Arguments.of(5, 7, -2, "pos greater than count"), Arguments.of(0, 0, 0, "empty stream"), Arguments.of(0, 3, -3, "zero count, positive pos"), Arguments.of(5, -2, 7, "negative pos"), Arguments.of(-5, 0, -5, "negative count"), Arguments.of(Integer.MAX_VALUE, 0, Integer.MAX_VALUE, "max count, zero pos"), Arguments.of(Integer.MAX_VALUE, Integer.MAX_VALUE - 1, 1, "max count, pos = max-1"), Arguments.of(Integer.MAX_VALUE, Integer.MAX_VALUE, 0, "max count, pos = max"), Arguments.of(Integer.MIN_VALUE, 0, Integer.MIN_VALUE, "min count, zero pos"), Arguments.of(Integer.MIN_VALUE, Integer.MIN_VALUE, 0, "min count equals pos"));
    }

    /**
     * Helper that sets an {@code int} field via reflection.
     *
     * @param target    the object whose field should be modified
     * @param fieldName the name of the field
     * @param value     the value to assign
     */
    private static void setIntField(Object target, String fieldName, int value) throws Exception {
        Field field = target.getClass().getDeclaredField(fieldName);
        field.setAccessible(true);
        field.setInt(target, value);
    }

    @Test
    void givenNewStream_whenAvailable_thenReturnsFullLength() {
        // given – a freshly created stream (handled by @BeforeEach)
        // when
        int available = stream.available();
        // then
        assertEquals(SAMPLE_DATA.length, available, "available() should report the full length of the underlying buffer");
    }

    @Test
    void givenStreamAfterReadingOneByte_whenAvailable_thenDecrementsByOne() throws IOException {
        // given
        // consume one byte
        int firstByte = stream.read();
        assertEquals(SAMPLE_DATA[0] & 0xFF, firstByte, "First read byte must match the first element");
        // when
        int available = stream.available();
        // then
        assertEquals(SAMPLE_DATA.length - 1, available, "available() should be reduced by the number of bytes already read");
    }

    @Test
    void givenStreamAfterSkippingTwoBytes_whenAvailable_thenReflectsSkippedBytes() {
        // given
        long skipped = stream.skip(2);
        assertEquals(2L, skipped, "skip(2) should actually skip two bytes");
        // when
        int available = stream.available();
        // then
        assertEquals(SAMPLE_DATA.length - 2, available, "available() should account for bytes skipped");
    }

    @Test
    void givenStreamAfterClose_whenAvailable_thenRemainsUnchanged() throws IOException {
        // given
        // consume one byte
        stream.read();
        // close the stream
        stream.close();
        // when
        int availableAfterClose = stream.available();
        // then
        // The contract of FastByteArrayInputStream is that close() does not affect readability.
        assertEquals(SAMPLE_DATA.length - 1, availableAfterClose, "available() after close should still reflect the remaining unread bytes");
    }

    @Test
    void givenStreamAtEnd_whenAvailable_thenReturnsZero() throws IOException {
        // given
        // Exhaust the stream
        while (stream.read() != -1) {
            // consume all bytes
        }
        // when
        int available = stream.available();
        // then
        assertEquals(0, available, "available() must be zero when the stream position is at the end");
    }

    @Test
    void givenNegativeSkip_whenAvailable_thenUnchanged() {
        // given
        long skipped = stream.skip(-5);
        assertEquals(0L, skipped, "Skipping a negative number should have no effect");
        // when
        int available = stream.available();
        // then
        assertEquals(SAMPLE_DATA.length, available, "available() should remain unchanged after a negative skip");
    }

    /**
     * Uses reflection to set the internal {@code count} and {@code pos} fields
     * to arbitrary values and verifies that {@link FastByteArrayInputStream#available()}
     * returns {@code count - pos}.
     *
     * @param count       the value to set for the internal {@code count}
     * @param pos         the value to set for the internal {@code pos}
     * @param expected    the expected result of {@code available()}
     * @param description a short description used in the assertion message
     */
    @ParameterizedTest(name = "{index} => {3}")
    @MethodSource("provideAvailableCases")
    void testAvailableWithReflection(int count, int pos, int expected, String description) throws Exception {
        // Create a stream backed by an empty array – the actual buffer content is irrelevant
        FastByteArrayInputStream reflectiveStream = new FastByteArrayInputStream(new byte[0]);
        // Directly manipulate the private fields
        setIntField(reflectiveStream, "count", count);
        setIntField(reflectiveStream, "pos", pos);
        // Invoke the method under test
        int actual = reflectiveStream.available();
        // Verify the arithmetic result
        assertEquals(expected, actual, () -> String.format("available() with count=%d, pos=%d should be %d (%s)", count, pos, expected, description));
    }
}
