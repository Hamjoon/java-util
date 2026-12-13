package com.cedarsoftware.util;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.Arguments;
import java.io.IOException;
import java.util.stream.Stream;
import static org.junit.jupiter.params.provider.Arguments.arguments;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class FastByteArrayInputStream_available_Test {

    private FastByteArrayInputStream stream;

    private byte[] data;

    @BeforeEach
    void setupBeforeEach() {
        // Initialise a fresh stream before each test.
        data = new byte[] { 10, 20, 30, 40, 50 };
        stream = new FastByteArrayInputStream(data);
    }

    @AfterEach
    void teardownAfterEach() {
        // Help GC and avoid accidental reuse.
        stream = null;
        data = null;
    }

    private static Stream<Arguments> basicFunctionalityProvider() {
        return Stream.of(arguments("5‑byte buffer should report 5 bytes available", new byte[] { 1, 2, 3, 4, 5 }, 5), arguments("Empty buffer should report 0 bytes available", new byte[] {}, 0));
    }

    private static Stream<Arguments> afterSingleReadProvider() {
        return Stream.of(arguments("After reading one byte from a 5‑byte stream", 4));
    }

    private static Stream<Arguments> afterMultipleReadProvider() {
        return Stream.of(arguments("Read three bytes from a 5‑byte stream", 3, 2));
    }

    private static Stream<Arguments> afterFullConsumptionProvider() {
        return Stream.of(arguments("Consume all bytes of a 5‑byte stream", 0));
    }

    private static Stream<Arguments> afterSkipWithinBoundsProvider() {
        return Stream.of(arguments("Skip 2 bytes in a 5‑byte stream", 2L, 3));
    }

    private static Stream<Arguments> afterSkipBeyondBoundsProvider() {
        return Stream.of(arguments("Skip 10 bytes in a 5‑byte stream (beyond bounds)", 10L, 0));
    }

    private static Stream<Arguments> afterNegativeSkipProvider() {
        return Stream.of(arguments("Negative skip on a fresh stream", -1L, 5));
    }

    private static Stream<Arguments> afterCloseProvider() {
        return Stream.of(arguments("Close without any prior reads", 5));
    }

    @Test
    void testInitialAvailable() {
        assertEquals(data.length, stream.available(), "Available should equal the total length before any reads.");
    }

    @Test
    void testAvailableAfterSingleRead() {
        int firstByte = stream.read();
        assertEquals(10, firstByte, "First byte should be 10.");
        assertEquals(data.length - 1, stream.available(), "Available should decrement by one after a single read.");
    }

    @Test
    void testAvailableAfterMultipleReads() {
        // Read three bytes.
        stream.read();
        stream.read();
        stream.read();
        assertEquals(data.length - 3, stream.available(), "Available should reflect the number of unread bytes.");
    }

    @Test
    void testAvailableAfterSkip() {
        long skipped = stream.skip(2);
        assertEquals(2L, skipped, "Skip should return the number of bytes actually skipped.");
        assertEquals(data.length - 2, stream.available(), "Available should decrement by the number of bytes skipped.");
    }

    @Test
    void testAvailableWhenStreamExhausted() {
        // Exhaust the stream.
        while (stream.read() != -1) {
            // consume all bytes
        }
        assertEquals(0, stream.available(), "Available should be zero once the stream is exhausted.");
    }

    @Test
    void testAvailableAfterClose() throws java.io.IOException {
        stream.close();
        // According to the existing test suite, close does not affect availability.
        assertEquals(data.length, stream.available(), "Close should not change the available byte count.");
    }

    @Test
    void testAvailableAfterMarkAndReset() {
        // Read one byte, then mark.
        // pos = 1
        stream.read();
        stream.mark(0);
        // Read two more bytes.
        // pos = 2
        stream.read();
        // pos = 3
        stream.read();
        assertEquals(data.length - 3, stream.available(), "Available before reset should reflect three bytes consumed.");
        // Reset to the marked position (pos should go back to 1).
        stream.reset();
        assertEquals(data.length - 1, stream.available(), "Available after reset should reflect bytes from the marked position.");
    }

    /**
     * Basic functionality – freshly created streams.
     */
    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("basicFunctionalityProvider")
    void testBasicFunctionality(String description, byte[] buffer, int expectedAvailable) {
        // Re‑initialise the stream with the supplied buffer.
        stream = new FastByteArrayInputStream(buffer);
        assertEquals(expectedAvailable, stream.available(), () -> "Expected available bytes: " + expectedAvailable + " – " + description);
    }

    /**
     * After a single {@code read()} call.
     */
    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("afterSingleReadProvider")
    void testAfterSingleRead(String description, int expectedAvailable) throws IOException {
        // Fresh stream is already set up in @BeforeEach (5‑byte buffer).
        // advance by one byte
        int b = stream.read();
        assertNotEquals(-1, b, "Stream should contain at least one byte");
        assertEquals(expectedAvailable, stream.available(), () -> "Expected available after single read: " + expectedAvailable + " – " + description);
    }

    /**
     * After reading multiple bytes via {@code read(byte[],int,int)}.
     */
    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("afterMultipleReadProvider")
    void testAfterMultipleRead(String description, int bytesToRead, int expectedAvailable) throws IOException {
        byte[] buf = new byte[bytesToRead];
        int read = stream.read(buf, 0, bytesToRead);
        assertEquals(bytesToRead, read, "The read call should return the number of bytes requested");
        assertEquals(expectedAvailable, stream.available(), () -> "Expected available after reading " + bytesToRead + " bytes – " + description);
    }

    /**
     * After full consumption of the stream.
     */
    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("afterFullConsumptionProvider")
    void testAfterFullConsumption(String description, int expectedAvailable) throws IOException {
        byte[] buf = new byte[data.length];
        int read = stream.read(buf, 0, buf.length);
        assertEquals(data.length, read, "Should read exactly the number of bytes in the buffer");
        assertEquals(expectedAvailable, stream.available(), () -> "Expected available after full consumption – " + description);
    }

    /**
     * After invoking {@code skip(long)} with a value within the remaining bounds.
     */
    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("afterSkipWithinBoundsProvider")
    void testAfterSkipWithinBounds(String description, long skipAmount, int expectedAvailable) throws IOException {
        long skipped = stream.skip(skipAmount);
        assertEquals(skipAmount, skipped, "Skip should return the exact number of bytes requested when within bounds");
        assertEquals(expectedAvailable, stream.available(), () -> "Expected available after skipping " + skipAmount + " bytes – " + description);
    }

    /**
     * After invoking {@code skip(long)} with a value beyond the remaining bytes.
     */
    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("afterSkipBeyondBoundsProvider")
    void testAfterSkipBeyondBounds(String description, long skipAmount, int expectedAvailable) throws IOException {
        long skipped = stream.skip(skipAmount);
        assertEquals(data.length, skipped, "When skipping beyond the end, the method should skip only the remaining bytes");
        assertEquals(expectedAvailable, stream.available(), () -> "Expected available after over‑skipping – " + description);
    }

    /**
     * After invoking {@code skip(long)} with a negative value.
     */
    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("afterNegativeSkipProvider")
    void testAfterNegativeSkip(String description, long skipAmount, int expectedAvailable) throws IOException {
        long skipped = stream.skip(skipAmount);
        assertEquals(0L, skipped, "Negative skip values must be treated as zero according to InputStream contract");
        assertEquals(expectedAvailable, stream.available(), () -> "Expected available after negative skip – " + description);
    }

    /**
     * After calling {@code close()} on the stream.
     */
    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("afterCloseProvider")
    void testAfterClose(String description, int expectedAvailable) throws IOException {
        stream.close();
        // The implementation does not modify internal counters.
        assertEquals(expectedAvailable, stream.available(), () -> "Expected available after close – " + description);
    }
}