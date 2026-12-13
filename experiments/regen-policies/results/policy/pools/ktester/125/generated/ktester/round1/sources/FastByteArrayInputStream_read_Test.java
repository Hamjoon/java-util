package com.cedarsoftware.util;

import org.junit.jupiter.api.*;
import java.io.IOException;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.*;
import java.lang.reflect.Field;
import java.util.stream.Stream;
import static org.junit.jupiter.params.provider.Arguments.arguments;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class FastByteArrayInputStream_read_Test {

    /**
     * Shared test data used by several test cases.
     */
    private static final byte[] SAMPLE_DATA = { 10, 20, 30, 40 };

    /**
     * Instance created before each test – a fresh stream for isolation.
     */
    private FastByteArrayInputStream stream;

    @BeforeEach
    void setupBeforeEach() {
        // Initialise a new stream for every test to avoid side‑effects.
        stream = new FastByteArrayInputStream(SAMPLE_DATA.clone());
    }

    @AfterEach
    void teardownAfterEach() {
        // The stream does not hold external resources, but we close it to be tidy.
        try {
            stream.close();
        } catch (IOException ignored) {
            // close() is declared to throw IOException, but FastByteArrayInputStream
            // never actually throws it. Ignoring is safe for test cleanup.
        }
    }

    private static Stream<Arguments> provideNormalProgression() {
        return Stream.of(arguments(new byte[] { 10, 20, 30 }, new int[] { 10, 20, 30 }), arguments(new byte[] { 5 }, new int[] { 5, -1 }), arguments(new byte[] { 1, 2 }, new int[] { 1, 2, -1 }));
    }

    private static Stream<Arguments> provideUnsignedConversion() {
        return Stream.of(arguments(new byte[] { -1 }, 255), arguments(new byte[] { -128 }, 128));
    }

    private static Stream<Arguments> provideZeroByteHandling() {
        return Stream.of(arguments(new byte[] { 0 }, 0), arguments(new byte[] { 0, 1, 2 }, 0));
    }

    private static Stream<Arguments> provideMaximumPositive() {
        return Stream.of(arguments(new byte[] { 127 }, 127), arguments(new byte[] { 127, -1 }, 127));
    }

    private static Stream<Arguments> provideMixedSignedFirst() {
        return Stream.of(arguments(new byte[] { -1, 0, 127 }, 255), arguments(new byte[] { -128, 1, -1 }, 128), arguments(new byte[] { 0, -128, -1 }, 0));
    }

    private static Stream<Arguments> provideLargeBuffers() {
        byte[] hundred = new byte[100];
        for (int i = 0; i < hundred.length; i++) {
            // values 1..100
            hundred[i] = (byte) (i + 1);
        }
        return Stream.of(arguments(hundred, 1), arguments(new byte[] { (byte) 255, 0, 1 }, 255));
    }

    @Test
    void readSequentialBytes_untilEndOfStream() {
        // given
        // (stream already initialised in @BeforeEach with SAMPLE_DATA)
        // when / then
        assertEquals(10, stream.read(), "first byte should be 10");
        assertEquals(20, stream.read(), "second byte should be 20");
        assertEquals(30, stream.read(), "third byte should be 30");
        assertEquals(40, stream.read(), "fourth byte should be 40");
        assertEquals(-1, stream.read(), "reading past the end should return -1");
    }

    @Test
    void readAfterCloseShouldStillReturnData() throws IOException {
        // given
        // FastByteArrayInputStream's close is a no‑op
        stream.close();
        // when / then
        assertEquals(10, stream.read(), "stream remains readable after close");
        assertEquals(20, stream.read());
    }

    @Test
    void readFromEmptyStreamReturnsMinusOne() {
        // given
        FastByteArrayInputStream empty = new FastByteArrayInputStream(new byte[0]);
        // when / then
        assertEquals(-1, empty.read(), "empty stream should immediately return -1");
    }

    @Test
    void readAfterSkip() {
        // given
        long skipped = stream.skip(2);
        assertEquals(2L, skipped, "skip should advance two positions");
        // when / then
        assertEquals(30, stream.read(), "after skipping two bytes, next read should be 30");
        assertEquals(40, stream.read(), "subsequent read should be 40");
        assertEquals(-1, stream.read(), "end of stream reached");
    }

    @Test
    void readMultipleCallsDoNotAlterUnderlyingBuffer() {
        // given
        // read first byte
        assertEquals(10, stream.read());
        // when
        // create a second stream over the same underlying array to verify immutability
        FastByteArrayInputStream second = new FastByteArrayInputStream(SAMPLE_DATA);
        // then
        // second stream must start from the beginning, proving the first read did not modify the array
        assertEquals(10, second.read());
        assertEquals(20, second.read());
    }

    /**
     * Normal progression through a non‑empty buffer.
     */
    @ParameterizedTest(name = "[{index}] buffer={0} → expected={1}")
    @MethodSource("provideNormalProgression")
    void readNormalProgression(byte[] buffer, int[] expectedSequence) {
        FastByteArrayInputStream s = new FastByteArrayInputStream(buffer.clone());
        for (int expected : expectedSequence) {
            assertEquals(expected, s.read(), () -> "expected " + expected + " from buffer " + java.util.Arrays.toString(buffer));
        }
    }

    /**
     * Unsigned conversion – negative signed bytes must be reported as 0‑255.
     */
    @ParameterizedTest(name = "[{index}] buffer={0} → expected={1}")
    @MethodSource("provideUnsignedConversion")
    void readUnsignedConversion(byte[] buffer, int expected) {
        FastByteArrayInputStream s = new FastByteArrayInputStream(buffer.clone());
        assertEquals(expected, s.read(), () -> "unsigned conversion failed for buffer " + java.util.Arrays.toString(buffer));
    }

    /**
     * Zero byte handling – zero must be returned unchanged.
     */
    @ParameterizedTest(name = "[{index}] buffer={0} → expected={1}")
    @MethodSource("provideZeroByteHandling")
    void readZeroByteHandling(byte[] buffer, int expected) {
        FastByteArrayInputStream s = new FastByteArrayInputStream(buffer.clone());
        assertEquals(expected, s.read(), () -> "zero‑byte handling failed for buffer " + java.util.Arrays.toString(buffer));
    }

    /**
     * Maximum positive signed byte (0x7F) must be returned unchanged.
     */
    @ParameterizedTest(name = "[{index}] buffer={0} → expected={1}")
    @MethodSource("provideMaximumPositive")
    void readMaximumPositive(byte[] buffer, int expected) {
        FastByteArrayInputStream s = new FastByteArrayInputStream(buffer.clone());
        assertEquals(expected, s.read(), () -> "maximum positive byte handling failed for buffer " + java.util.Arrays.toString(buffer));
    }

    /**
     * Mixed signed values – only the first element is examined per test case.
     */
    @ParameterizedTest(name = "[{index}] buffer={0} → expected={1}")
    @MethodSource("provideMixedSignedFirst")
    void readMixedSignedFirstElement(byte[] buffer, int expected) {
        FastByteArrayInputStream s = new FastByteArrayInputStream(buffer.clone());
        assertEquals(expected, s.read(), () -> "mixed signed first‑element test failed for buffer " + java.util.Arrays.toString(buffer));
    }

    /**
     * Large buffer – ensure the first read returns the first element.
     */
    @ParameterizedTest(name = "[{index}] first={0} → expected={1}")
    @MethodSource("provideLargeBuffers")
    void readLargeBufferFirstElement(byte[] buffer, int expected) {
        FastByteArrayInputStream s = new FastByteArrayInputStream(buffer.clone());
        assertEquals(expected, s.read(), () -> "first element of large buffer was not returned correctly");
    }

    /**
     * Repeated EOF – after the stream is exhausted every subsequent read must still return -1.
     */
    @Test
    void readRepeatedEofAfterExhaustion() {
        FastByteArrayInputStream s = new FastByteArrayInputStream(new byte[] { 42 });
        assertEquals(42, s.read(), "first read should return the only byte");
        assertEquals(-1, s.read(), "second read should be EOF");
        assertEquals(-1, s.read(), "third read (repeated EOF) should still be -1");
        assertEquals(-1, s.read(), "fourth read (still EOF) should still be -1");
    }

    /**
     * Constructing with a {@code null} buffer should cause a {@link NullPointerException}
     * on the first {@code read()} because the implementation dereferences the array without a check.
     */
    @Test
    void readNullBufferThrowsNpe() {
        FastByteArrayInputStream s = new FastByteArrayInputStream(null);
        assertThrows(NullPointerException.class, s::read, "read() on a stream with a null buffer must throw NullPointerException");
    }

    /**
     * Artificially inflate the internal {@code count} field beyond the actual array length.
     * The third read should attempt to access an out‑of‑bounds index and throw {@link ArrayIndexOutOfBoundsException}.
     */
    @Test
    void readWithCountLargerThanBufferThrowsAIOOBE() throws Exception {
        // Initialise with a 2‑byte buffer.
        FastByteArrayInputStream s = new FastByteArrayInputStream(new byte[] { 1, 2 });
        // Use reflection to set the private 'count' field to 5.
        Field countField = FastByteArrayInputStream.class.getDeclaredField("count");
        countField.setAccessible(true);
        countField.setInt(s, 5);
        // First two reads succeed.
        assertEquals(1, s.read(), "first byte should be 1");
        assertEquals(2, s.read(), "second byte should be 2");
        // Third read must fail with AIOOBE because pos (2) < count (5) but buffer[2] does not exist.
        assertThrows(ArrayIndexOutOfBoundsException.class, s::read, "reading beyond the real array length should throw ArrayIndexOutOfBoundsException");
    }
}