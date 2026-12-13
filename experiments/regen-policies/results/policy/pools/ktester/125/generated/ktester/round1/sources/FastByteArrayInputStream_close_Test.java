package com.cedarsoftware.util;

import java.io.IOException;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import static org.junit.jupiter.api.Assertions.*;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.Arrays;
import java.util.concurrent.*;

@ExtendWith(MockitoExtension.class)
class FastByteArrayInputStream_close_Test {

    /**
     * Test fixture – the byte array used to construct the stream.
     */
    private byte[] sourceData;

    /**
     * Test fixture – the stream under test.
     */
    private FastByteArrayInputStream stream;

    /**
     * Executed before each test method.
     */
    @BeforeEach
    void setupBeforeEach() {
        // GIVEN – a fresh stream with known content.
        sourceData = new byte[] { 10, 20, 30 };
        stream = new FastByteArrayInputStream(sourceData);
    }

    /**
     * Executed after each test method.
     */
    @AfterEach
    void teardownAfterEach() {
        // Clean up references to help GC; not strictly required.
        stream = null;
        sourceData = null;
    }

    /**
     * Verify that {@code close()} does not change the number of bytes
     * reported as available and that the stream remains readable.
     */
    @Test
    void closeShouldLeaveStreamUsable() throws IOException {
        // Pre‑condition check
        assertEquals(3, stream.available(), "Initial available bytes should match source length");
        // WHEN – the stream is closed
        stream.close();
        // THEN – the stream state is unchanged
        assertEquals(3, stream.available(), "Available bytes must remain unchanged after close");
        assertEquals(10, stream.read(), "First byte should still be readable after close");
        assertEquals(20, stream.read(), "Second byte should still be readable after close");
        assertEquals(30, stream.read(), "Third byte should still be readable after close");
        assertEquals(-1, stream.read(), "End of stream should be indicated after all bytes are read");
    }

    /**
     * Verify that invoking {@code close()} multiple times is idempotent
     * and does not throw an exception.
     */
    @Test
    void closeIsIdempotent() throws IOException {
        // WHEN – close is called repeatedly
        stream.close();
        // second call should be a no‑op
        stream.close();
        // third call as well
        stream.close();
        // THEN – the stream still behaves like a normal, open stream
        assertEquals(3, stream.available(), "Available bytes must remain unchanged after repeated close calls");
        assertEquals(10, stream.read(), "Stream must still return data after repeated close calls");
    }

    /**
     * Verify that {@code close()} does not affect {@code mark()} / {@code reset()}
     * semantics.
     */
    @Test
    void closeShouldNotAffectMarkAndReset() throws IOException {
        // GIVEN – mark the beginning of the stream
        assertTrue(stream.markSupported(), "Stream should support mark/reset");
        stream.mark(0);
        // advance one byte
        stream.read();
        // WHEN – close the stream
        stream.close();
        // THEN – reset should bring us back to the marked position
        stream.reset();
        assertEquals(10, stream.read(), "After reset, the first byte must be returned again");
    }

    /**
     * Invoke {@code close()} on a freshly created stream – it must complete
     * without throwing any exception.
     */
    @Test
    void closeOnFreshStreamDoesNotThrow() {
        assertDoesNotThrow(() -> stream.close(), "Calling close() on a new stream should not throw");
    }

    /**
     * Invoke {@code close()} twice consecutively – both calls must be no‑ops.
     */
    @Test
    void closeTwiceConsecutiveDoesNotThrow() {
        assertAll(() -> assertDoesNotThrow(() -> stream.close(), "First close() should not throw"), () -> assertDoesNotThrow(() -> stream.close(), "Second close() should not throw"));
    }

    /**
     * Read a few bytes, then call {@code close()}. The close must succeed and
     * must not affect the already‑read data or future reads.
     */
    @Test
    void closeAfterPartialReadDoesNotAffectRemainingData() throws IOException {
        assertEquals(10, stream.read(), "First byte before close");
        assertEquals(20, stream.read(), "Second byte before close");
        assertDoesNotThrow(() -> stream.close(), "close() after partial read should not throw");
        // Remaining data must still be readable
        assertEquals(30, stream.read(), "Third byte after close");
        assertEquals(-1, stream.read(), "EOF after all bytes consumed");
    }

    /**
     * Call {@code close()} after the stream has already reached EOF.
     */
    @Test
    void closeAfterEofDoesNotThrow() throws IOException {
        // Exhaust the stream
        while (stream.read() != -1) {
            /* consume */
        }
        assertEquals(-1, stream.read(), "Stream should be at EOF");
        assertDoesNotThrow(() -> stream.close(), "close() after EOF should be a harmless no‑op");
    }

    /**
     * Invoke {@code close()} after a {@code mark()} / {@code reset()} cycle.
     */
    @Test
    void closeAfterMarkAndResetDoesNotThrow() throws IOException {
        assertTrue(stream.markSupported(), "Stream should support mark/reset");
        stream.mark(0);
        // move forward
        stream.read();
        // back to start
        stream.reset();
        assertDoesNotThrow(() -> stream.close(), "close() after mark/reset should not throw");
        // Verify stream is still functional
        assertEquals(10, stream.read(), "First byte after close should be correct");
    }

    /**
     * Invoke {@code close()} after calling {@code skip(long)}.
     */
    @Test
    void closeAfterSkipDoesNotThrow() throws IOException {
        long skipped = stream.skip(2);
        assertEquals(2, skipped, "Two bytes should be skipped");
        assertDoesNotThrow(() -> stream.close(), "close() after skip should not throw");
        // After skip, only one byte remains
        assertEquals(30, stream.read(), "Remaining byte after close should be correct");
    }

    /**
     * Invoke {@code close()} after calling {@code available()}.
     */
    @Test
    void closeAfterAvailableDoesNotThrow() throws IOException {
        assertEquals(3, stream.available(), "Initial available bytes");
        assertDoesNotThrow(() -> stream.close(), "close() after available() should not throw");
        // Ensure state unchanged
        assertEquals(3, stream.available(), "Available bytes must remain unchanged after close");
    }

    /**
     * Invoke {@code close()} and then perform a single‑byte {@code read()}.
     */
    @Test
    void closeThenReadSingleByte() throws IOException {
        stream.close();
        assertEquals(10, stream.read(), "First byte after close should be readable");
    }

    /**
     * Invoke {@code close()} and then read into a non‑empty buffer.
     */
    @Test
    void closeThenReadIntoBuffer() throws IOException {
        stream.close();
        byte[] buffer = new byte[5];
        // should read 2 bytes into positions 1 & 2
        int bytesRead = stream.read(buffer, 1, 2);
        assertEquals(2, bytesRead, "read(byte[],off,len) should return number of bytes read");
        assertArrayEquals(new byte[] { 0, 10, 20, 0, 0 }, buffer, "Buffer should contain the first two bytes at the expected offsets");
    }

    /**
     * Invoke {@code close()} and then {@code skip(long)} with a positive value.
     */
    @Test
    void closeThenSkipPositive() throws IOException {
        stream.close();
        long skipped = stream.skip(1);
        assertEquals(1, skipped, "skip(1) after close should behave normally");
        // After skipping one byte, the next read should be the second byte
        assertEquals(20, stream.read(), "Byte after skip should be correct");
    }

    /**
     * Invoke {@code close()} from two separate threads simultaneously.
     * Both calls must complete without exception, demonstrating that the
     * implementation is thread‑safe (even though it is a no‑op).
     */
    @Test
    void closeFromMultipleThreadsIsThreadSafe() throws InterruptedException, ExecutionException {
        ExecutorService executor = Executors.newFixedThreadPool(2);
        Callable<Void> closeTask = () -> {
            // should not throw
            stream.close();
            return null;
        };
        Future<Void> f1 = executor.submit(closeTask);
        Future<Void> f2 = executor.submit(closeTask);
        // Both futures must complete without exception
        assertDoesNotThrow(() -> f1.get(), "First thread close() should not throw");
        assertDoesNotThrow(() -> f2.get(), "Second thread close() should not throw");
        executor.shutdownNow();
    }

    /**
     * Invoke {@code close()} after calling {@code read(byte[])} with a zero‑length array.
     */
    @Test
    void closeAfterZeroLengthReadDoesNotThrow() throws IOException {
        byte[] empty = new byte[0];
        int bytesRead = stream.read(empty);
        assertEquals(0, bytesRead, "read(byte[]) with zero length should return 0");
        assertDoesNotThrow(() -> stream.close(), "close() after zero‑length read should not throw");
        // Stream must still be usable
        assertEquals(10, stream.read(), "First byte after close should still be readable");
    }

    /**
     * Verify that calling {@code close()} does not affect the result of
     * {@code read(byte[] b, int off, int len)} when the buffer is partially filled.
     */
    @Test
    void closeThenPartialBufferRead() throws IOException {
        stream.close();
        byte[] buf = new byte[4];
        // Fill first element with a sentinel value
        buf[0] = (byte) 0xFF;
        // should read 2 bytes into positions 1 and 2
        int read = stream.read(buf, 1, 2);
        assertEquals(2, read, "Should read two bytes");
        assertEquals((byte) 0xFF, buf[0], "Sentinel byte must remain unchanged");
        assertEquals(10, buf[1] & 0xFF, "First read byte should be at offset 1");
        assertEquals(20, buf[2] & 0xFF, "Second read byte should be at offset 2");
        assertEquals(0, buf[3], "Remaining buffer byte should stay default");
    }
}
