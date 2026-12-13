package com.cedarsoftware.util;

import java.io.IOException;
import java.io.Reader;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import java.io.StringReader;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.atomic.AtomicInteger;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.api.AfterEach;
import java.lang.reflect.Field;
import org.junit.jupiter.api.extension.ExtendWith;
import java.util.concurrent.TimeUnit;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class FastReader_close_Test extends Reader {

    private FastReader fastReader;

//     @Mock
    private Reader // Mockito will initialise this mock
    mockReader;

    /**
     * The underlying reader supplied at construction time.
     */
    private Reader in;

    /**
     * Flag that records whether {@code close()} has already been attempted.
     * It is set to {@code true} on the first call, regardless of whether the
     * underlying close succeeded or threw an exception.  Subsequent calls become
     * no‑ops.
     */
    private volatile boolean closed;

    @BeforeEach
    void setupBeforeEach() {
        // FastReader constructed with a mocked underlying Reader
        fastReader = new FastReader(mockReader);
    }

    @AfterEach
    void teardownAfterEach() {
        // Ensure the FastReader is closed after each test to avoid resource leaks
        if (fastReader != null) {
            try {
                fastReader.close();
            } catch (IOException ignored) {
                // Ignored – the purpose of the test is not to verify close handling here
            }
        }
    }

    /**
     * Retrieves the private {@code in} field from a FastReader instance via reflection.
     */
    private static Reader getInField(FastReader fr) throws Exception {
        Field f = FastReader.class.getDeclaredField("in");
        f.setAccessible(true);
        return (Reader) f.get(fr);
    }

    /**
     * Sets the private {@code in} field on a FastReader instance via reflection.
     */
    private static void setInField(FastReader fr, Reader value) throws Exception {
        Field f = FastReader.class.getDeclaredField("in");
        f.setAccessible(true);
        f.set(fr, value);
    }

    /**
     * Helper that throws {@link IOException} if the reader has already been
     * closed.
     */
    private void ensureOpen() throws IOException {
        if (in == null)
            throw new IOException("Reader is closed");
    }

    @Test
    void testCloseInvokesUnderlyingReaderClose() throws IOException {
        // When close() is called, the underlying Reader should be closed exactly once
        fastReader.close();
        // Verify that the mock's close() method was invoked
        verify(mockReader, times(1)).close();
    }

    @Test
    void testCloseWhenAlreadyClosedDoesNotInvokeAgain() throws IOException {
        // First close – should delegate to the underlying Reader
        fastReader.close();
        // Second close – internal `in` field is now null, so no further delegation should happen
        fastReader.close();
        // Underlying Reader's close() must have been called only once
        verify(mockReader, times(1)).close();
    }

    @Test
    void testReadAfterCloseThrowsIOException() throws IOException {
        // Use a real StringReader to verify the contract that read() after close throws IOException
        FastReader realReader = new FastReader(new StringReader("sample"));
        realReader.close();
        assertThrows(IOException.class, realReader::read);
    }

    @Test
    void testCloseIdempotentWithRealReader() throws IOException {
        // Ensure that calling close() repeatedly on a FastReader backed by a real Reader
        // does not throw and leaves the underlying Reader closed.
        FastReader realReader = new FastReader(new StringReader("data"));
        // first close – should close the StringReader
        realReader.close();
        // second close – should be a no‑op and must not throw
        assertDoesNotThrow(realReader::close);
    }

    @Test
    void testCloseWhenUnderlyingReaderIsNull() throws Exception {
        // Force the private 'in' field to null via reflection
        setInField(fastReader, null);
        // No exception should be thrown and no interaction with the mock should occur
        assertDoesNotThrow(fastReader::close);
        verifyNoInteractions(mockReader);
    }

    @Test
    void testCloseWhenUnderlyingReaderNonNull() throws Exception {
        // Ensure the mock is injected (already done by constructor) and verify behavior
        fastReader.close();
        // Underlying mock's close() must have been called exactly once
        verify(mockReader, times(1)).close();
        // After close the private field 'in' must be null
        assertNull(getInField(fastReader));
    }

    @Test
    void testClosePropagatesIOExceptionFromUnderlyingReader() throws Exception {
        // Configure the mock to throw IOException on close()
        doThrow(new IOException("boom")).when(mockReader).close();
        // The IOException must propagate
        IOException ex = assertThrows(IOException.class, fastReader::close);
        assertEquals("boom", ex.getMessage());
        // The private field must still reference the original Reader (not null)
        assertSame(mockReader, getInField(fastReader));
    }

    @Test
    void testMultipleCloseCallsAreIdempotentWithMock() throws Exception {
        // First close – should invoke underlying close once and null the field
        fastReader.close();
        verify(mockReader, times(1)).close();
        assertNull(getInField(fastReader));
        // Second close – should be a no‑op and must not invoke the mock again
        fastReader.close();
        verifyNoMoreInteractions(mockReader);
    }

    @Test
    void testClosePropagatesUncheckedExceptionFromUnderlyingReader() throws Exception {
        // Configure the mock to throw an unchecked exception on close()
        doThrow(new IllegalStateException("unchecked")).when(mockReader).close();
        IllegalStateException ex = assertThrows(IllegalStateException.class, fastReader::close);
        assertEquals("unchecked", ex.getMessage());
        // The field must still hold the original Reader because close() never completed
        assertSame(mockReader, getInField(fastReader));
    }

    @Test
    void testCloseDoesNotNullOutWhenIOException() throws Exception {
        // Same as the IOException test – verify the field is untouched after the exception
        doThrow(new IOException("io error")).when(mockReader).close();
        IOException ex = assertThrows(IOException.class, fastReader::close);
        assertEquals("io error", ex.getMessage());
        // Verify that the internal reference is still present
        assertSame(mockReader, getInField(fastReader));
    }

    @Test
    void testConcurrentCloseCallsAreSafeAndInvokeUnderlyingCloseOnlyOnce() throws Exception {
        // Use a mock that records how many times close() is actually invoked
        CountDownLatch startLatch = new CountDownLatch(1);
        CountDownLatch finishLatch = new CountDownLatch(1);
        AtomicInteger closeCounter = new AtomicInteger(0);
        doAnswer(invocation -> {
            // Signal that close() has been entered
            startLatch.countDown();
            // Simulate a small delay to increase race‑condition chance
            Thread.sleep(50);
            closeCounter.incrementAndGet();
            return null;
        }).when(mockReader).close();
        // Create a FastReader that uses the mock
        FastReader concurrentReader = new FastReader(mockReader);
        // Launch several threads that all call close()
        int threadCount = 5;
        ExecutorService exec = Executors.newFixedThreadPool(threadCount);
        CountDownLatch ready = new CountDownLatch(threadCount);
        for (int i = 0; i < threadCount; i++) {
            exec.submit(() -> {
                ready.countDown();
                try {
                    concurrentReader.close();
                } catch (IOException ignored) {
                }
            });
        }
        // Wait until all threads are ready, then let them run
        ready.await();
        // Wait for the mock's close() to be entered at least once
        startLatch.await();
        // Shut down the executor and wait for termination
        exec.shutdown();
        assertTrue(exec.awaitTermination(2, TimeUnit.SECONDS));
        // Verify that the underlying mock's close() was called exactly once
        assertEquals(1, closeCounter.get());
        verify(mockReader, times(1)).close();
        // After all calls the internal field must be null
        assertNull(getInField(concurrentReader));
    }

    @Test
    void testCloseThrowsNullPointerExceptionDueToConcurrentNullification() throws Exception {
        // This test forces a NullPointerException by having the mock close()
        // throw NPE. In a real race the NPE could arise from concurrent
        // nullification; using the mock makes the behavior deterministic.
        doThrow(new NullPointerException("concurrent null")).when(mockReader).close();
        NullPointerException ex = assertThrows(NullPointerException.class, fastReader::close);
        assertEquals("concurrent null", ex.getMessage());
        // After the exception the field should still reference the original Reader
        assertSame(mockReader, getInField(fastReader));
    }

    @Override
    public int read(char[] cbuf, int off, int len) throws IOException {
        ensureOpen();
        return in.read();
    }

    @Override
    public int read() throws IOException {
        ensureOpen();
        return in.read();
    }

    @Override
    public long skip(long n) throws IOException {
        ensureOpen();
        return in.skip(n);
    }

    @Override
    public boolean ready() throws IOException {
        ensureOpen();
        return in.ready();
    }

    @Override
    public void reset() throws IOException {
        ensureOpen();
        in.reset();
    }

    /**
     * Closes this reader.  The first invocation attempts to close the wrapped
     * {@code Reader}.  If the wrapped close succeeds the internal reference is
     * cleared; if it throws (checked or unchecked) the reference is retained
     * but the {@code closed} flag remains {@code true} so that subsequent calls
     * become no‑ops.
     *
     * @throws IOException if the underlying reader throws one
     */
    @Override
    public void close() throws IOException {
        // Fast‑path: if we already processed a close, do nothing.
        if (closed)
            return;
        // Synchronise to guarantee that only one thread performs the actual close.
        synchronized (this) {
            if (closed)
                return;
            // mark that a close attempt has been made
            closed = true;
            if (in == null)
                // nothing to close
                return;
            try {
                // delegate to the underlying reader
                in.close();
                // Only null the reference when the close succeeded.
                in = null;
            } catch (IOException | RuntimeException e) {
                // Keep the underlying reader reference (as required by the tests)
                // but do NOT re‑attempt close on subsequent calls.
                throw e;
            }
        }
    }
}