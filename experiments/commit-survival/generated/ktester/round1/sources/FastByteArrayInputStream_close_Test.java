package com.cedarsoftware.util;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import static org.junit.jupiter.api.Assertions.*;
import java.io.IOException;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.stream.Stream;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class FastByteArrayInputStream_close_Test {

    /**
     * Sample data used by the tests.
     */
    private static final byte[] SAMPLE_DATA = { 10, 20, 30, 40 };

    /**
     * Stream instance created before each test.
     */
    private FastByteArrayInputStream stream;

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh stream for every test to guarantee isolation.
        stream = new FastByteArrayInputStream(SAMPLE_DATA.clone());
    }

    @AfterEach
    void teardownAfterEach() {
        // Explicitly release the reference; helps the GC in long test suites.
        stream = null;
    }

    /**
     * Provides a stream of Runnable actions that each represent a distinct
     * scenario where {@code close()} is expected to complete without throwing.
     */
    private static Stream<Runnable> closeNoExceptionScenarios() {
        return Stream.of(// 1. Close a fresh stream.
        () -> {
            FastByteArrayInputStream s = new FastByteArrayInputStream(SAMPLE_DATA.clone());
            assertDoesNotThrow(s::close);
        }, // 2. Read a few bytes then close.
        () -> {
            FastByteArrayInputStream s = new FastByteArrayInputStream(SAMPLE_DATA.clone());
            s.read();
            s.read();
            assertDoesNotThrow(s::close);
        }, // 3. Read to EOF then close.
        () -> {
            FastByteArrayInputStream s = new FastByteArrayInputStream(SAMPLE_DATA.clone());
            while (s.read() != -1) {
                /* consume */
            }
            assertDoesNotThrow(s::close);
        }, // 4. Mark, read, reset, then close.
        () -> {
            FastByteArrayInputStream s = new FastByteArrayInputStream(SAMPLE_DATA.clone());
            s.mark(0);
            s.read();
            s.reset();
            assertDoesNotThrow(s::close);
        }, // 5. Close twice.
        () -> {
            FastByteArrayInputStream s = new FastByteArrayInputStream(SAMPLE_DATA.clone());
            // first close
            assertDoesNotThrow(s::close);
            // second close
            assertDoesNotThrow(s::close);
        }, // 6. Close after a previous close.
        () -> {
            FastByteArrayInputStream s = new FastByteArrayInputStream(SAMPLE_DATA.clone());
            // first close
            assertDoesNotThrow(s::close);
            // second close
            assertDoesNotThrow(s::close);
            // third close (final check)
            assertDoesNotThrow(s::close);
        });
    }

    @Test
    void closeDoesNotChangeAvailability() throws IOException {
        // Pre‑condition: full data is available.
        assertEquals(SAMPLE_DATA.length, stream.available(), "Initial available bytes should equal the buffer length.");
        // Act: close the stream.
        stream.close();
        // Post‑condition: availability remains unchanged.
        assertEquals(SAMPLE_DATA.length, stream.available(), "Calling close() must not modify the number of available bytes.");
    }

    @Test
    void closeIsIdempotent() throws IOException {
        // First close – should succeed without exception.
        stream.close();
        // Second close – also must succeed and leave the stream usable.
        assertDoesNotThrow(() -> stream.close(), "Calling close() a second time should not throw an exception.");
        // Verify the stream is still readable after the second close.
        assertEquals(10, stream.read(), "Stream should still return the first byte after multiple close() calls.");
    }

    @Test
    void streamRemainsReadableAfterClose() throws IOException {
        // Consume a few bytes before closing.
        assertEquals(10, stream.read());
        assertEquals(20, stream.read());
        // Close the stream.
        stream.close();
        // Continue reading; behaviour must be identical to an open stream.
        assertEquals(30, stream.read());
        assertEquals(40, stream.read());
        assertEquals(-1, stream.read(), "End of stream should be indicated by -1.");
    }

    @Test
    void closeDoesNotAffectMarkAndReset() throws IOException {
        // Mark the beginning of the stream.
        assertTrue(stream.markSupported(), "Mark should be supported.");
        stream.mark(0);
        // Read a byte, then close.
        assertEquals(10, stream.read());
        stream.close();
        // Reset should bring us back to the marked position.
        stream.reset();
        assertEquals(10, stream.read(), "After reset, the stream should return the first byte again.");
    }

    /**
     * Close a newly created stream without any prior operations.
     */
    @Test
    void closeImmediatelyOnNewStream() throws IOException {
        assertDoesNotThrow(() -> stream.close(), "Closing a freshly created stream must not throw.");
        // Verify stream still reports correct availability.
        assertEquals(SAMPLE_DATA.length, stream.available(), "Availability after immediate close must remain unchanged.");
    }

    /**
     * Read a few bytes, then close. Ensure close does not affect already read data.
     */
    @Test
    void closeAfterPartialRead() throws IOException {
        assertEquals(10, stream.read());
        assertEquals(20, stream.read());
        assertDoesNotThrow(() -> stream.close(), "Close after partial read must not throw.");
        // The next byte should be the third one.
        assertEquals(30, stream.read(), "Byte after close should be the next unread byte.");
    }

    /**
     * Read until EOF, then close. Closing at EOF should be a no‑op.
     */
    @Test
    void closeAtEndOfStream() throws IOException {
        // Drain the stream.
        while (stream.read() != -1) {
            /* consume */
        }
        assertEquals(-1, stream.read(), "Stream should already be at EOF.");
        assertDoesNotThrow(() -> stream.close(), "Closing at EOF must not throw.");
        // Subsequent read must still return -1.
        assertEquals(-1, stream.read(), "Read after close at EOF must still return -1.");
    }

    /**
     * Mark, read, reset, then close. Close must ignore mark/reset state.
     */
    @Test
    void closeAfterMarkResetCycle() throws IOException {
        stream.mark(0);
        assertEquals(10, stream.read());
        stream.reset();
        assertDoesNotThrow(() -> stream.close(), "Close after mark/reset cycle must not throw.");
        // After reset and close, reading should start from the beginning again.
        assertEquals(10, stream.read(), "Byte after close should be the first byte again.");
    }

    /**
     * Invoke close() twice in succession. The second call must also complete without throwing.
     */
    @Test
    void closeCalledTwiceSequentially() throws IOException {
        stream.close();
        assertDoesNotThrow(() -> stream.close(), "Second close call must be idempotent and not throw.");
    }

    /**
     * Call close() after the stream has already been closed.
     */
    @Test
    void closeAfterAlreadyClosed() throws IOException {
        stream.close();
        assertDoesNotThrow(() -> stream.close(), "Calling close after a previous close must not throw.");
    }

    /**
     * Read one byte, close, then read the next byte. Close must be a no‑op.
     */
    @Test
    void readAfterCloseContinuesNormally() throws IOException {
        assertEquals(10, stream.read());
        stream.close();
        assertEquals(20, stream.read(), "Reading after close must return the next byte.");
    }

    /**
     * Close immediately, then call available().
     */
    @Test
    void availableAfterImmediateClose() throws IOException {
        stream.close();
        assertEquals(SAMPLE_DATA.length, stream.available(), "available() after immediate close must report full length.");
    }

    /**
     * Close, then use mark/reset sequence.
     */
    @Test
    void markResetWorksAfterClose() throws IOException {
        stream.close();
        assertTrue(stream.markSupported(), "Mark support must remain after close.");
        stream.mark(0);
        assertEquals(10, stream.read());
        stream.reset();
        assertEquals(10, stream.read(), "After reset post‑close, first byte should be returned again.");
    }

    /**
     * Skip some bytes, close, then read. Skip must not be undone by close.
     */
    @Test
    void skipThenCloseThenRead() throws IOException {
        // skip 2 bytes (10 and 20)
        long skipped = stream.skip(2);
        assertEquals(2, skipped, "Should have skipped two bytes.");
        stream.close();
        assertEquals(30, stream.read(), "Byte after skip and close must be the third byte.");
    }

    /**
     * Read until EOF, close, then read again. EOF state must stay unchanged.
     */
    @Test
    void eofStateUnchangedAfterClose() throws IOException {
        // Drain to EOF.
        while (stream.read() != -1) {
            /* consume */
        }
        assertEquals(-1, stream.read(), "Already at EOF.");
        stream.close();
        assertEquals(-1, stream.read(), "Read after close when already at EOF must still return -1.");
    }

    /**
     * Call reset() without a prior mark (legal no‑op), then close.
     */
    @Test
    void resetWithoutMarkThenClose() throws IOException {
        // reset without mark should be harmless.
        stream.reset();
        assertDoesNotThrow(() -> stream.close(), "Close after a no‑op reset must not throw.");
        // Stream should still be readable.
        assertEquals(10, stream.read(), "Stream must remain readable after reset‑then‑close.");
    }

    /**
     * Zero‑length read, then close.
     */
    @Test
    void zeroLengthReadThenClose() throws IOException {
        byte[] buffer = new byte[10];
        int readCount = stream.read(buffer, 0, 0);
        assertEquals(0, readCount, "Zero‑length read must return 0.");
        assertDoesNotThrow(() -> stream.close(), "Close after zero‑length read must not throw.");
    }

    /**
     * Verify that markSupported() still works after close.
     */
    @Test
    void markSupportedAfterClose() throws IOException {
        assertTrue(stream.markSupported(), "markSupported() must be true before close.");
        stream.close();
        assertTrue(stream.markSupported(), "markSupported() must remain true after close.");
    }

    @ParameterizedTest
    @MethodSource("closeNoExceptionScenarios")
    void closeScenariosNeverThrow(Runnable scenario) {
        // Each supplied Runnable encapsulates a distinct usage pattern.
        scenario.run();
    }
}
