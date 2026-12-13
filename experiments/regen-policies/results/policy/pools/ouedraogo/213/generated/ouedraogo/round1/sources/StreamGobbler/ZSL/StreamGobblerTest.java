package com.cedarsoftware.util;

import org.junit.Test;
import java.io.*;
import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

public class StreamGobblerTest {

    /**
     * Helper InputStream that reads from a supplied byte array and records whether
     * {@link #close()} has been invoked.
     */
    private static class TrackingInputStream extends InputStream {
        private final ByteArrayInputStream delegate;
        boolean closed = false;

        TrackingInputStream(byte[] data) {
            this.delegate = new ByteArrayInputStream(data);
        }

        @Override
        public int read() throws IOException {
            return delegate.read();
        }

        @Override
        public void close() throws IOException {
            closed = true;
            delegate.close();
        }
    }

    /**
     * Helper InputStream that throws an {@link IOException} on the first read
     * attempt. It also records whether {@link #close()} was called.
     */
    private static class FailingInputStream extends InputStream {
        private final IOException exceptionToThrow;
        boolean closed = false;
        boolean readCalled = false;

        FailingInputStream(IOException e) {
            this.exceptionToThrow = e;
        }

        @Override
        public int read() throws IOException {
            if (!readCalled) {
                readCalled = true;
                throw exceptionToThrow;
            }
            return -1; // end of stream after the failure
        }

        @Override
        public void close() throws IOException {
            closed = true;
        }
    }

    @Test
    public void testGetResultBeforeRunReturnsNull() {
        StreamGobbler gobbler = new StreamGobbler(new ByteArrayInputStream(new byte[0]));
        assertNull("Result should be null before run() is invoked", gobbler.getResult());
    }

    @Test
    public void testRunWithMultipleLines() throws Exception {
        String line1 = "first line";
        String line2 = "second line";
        String line3 = "third line";
        String input = line1 + "\n" + line2 + "\r\n" + line3; // mixed line endings
        byte[] bytes = input.getBytes("UTF-8");
        TrackingInputStream tis = new TrackingInputStream(bytes);

        StreamGobbler gobbler = new StreamGobbler(tis);
        gobbler.run();

        // Build expected result: each line read by BufferedReader.readLine() strips the line terminator,
        // then the implementation appends the system line separator.
        String sysSep = System.getProperty("line.separator");
        String expected = line1 + sysSep + line2 + sysSep + line3 + sysSep;
        assertEquals("Collected output should match expected lines with system line separator",
                expected, gobbler.getResult());

        assertTrue("Underlying InputStream should have been closed", tis.closed);
    }

    @Test
    public void testRunWithEmptyStream() {
        TrackingInputStream tis = new TrackingInputStream(new byte[0]);
        StreamGobbler gobbler = new StreamGobbler(tis);
        gobbler.run();

        // No lines, so result should be empty string (not null)
        assertEquals("Result should be empty string for empty input", "", gobbler.getResult());
        assertTrue("Underlying InputStream should have been closed", tis.closed);
    }

    @Test
    public void testRunHandlesIOExceptionAndReturnsMessage() {
        String message = "simulated read failure";
        IOException simulated = new IOException(message);
        FailingInputStream fis = new FailingInputStream(simulated);

        StreamGobbler gobbler = new StreamGobbler(fis);
        gobbler.run();

        // When an IOException occurs, the result should be the exception message
        assertEquals("Result should contain the IOException message", message, gobbler.getResult());
        assertTrue("InputStream should have been closed even after exception", fis.closed);
    }

    @Test
    public void testRunDoesNotSwallowNullInputStream() {
        // The constructor is package‑private, so we cannot pass null from a different package.
        // However, we can simulate a null underlying stream by creating a subclass that
        // overrides the run method to set the field to null before delegating to super.run().
        StreamGobbler gobbler = new StreamGobbler(new ByteArrayInputStream(new byte[0])) {
            {
                // Use reflection to set the private field to null
                try {
                    java.lang.reflect.Field f = StreamGobbler.class.getDeclaredField("_inputStream");
                    f.setAccessible(true);
                    f.set(this, null);
                } catch (Exception e) {
                    fail("Failed to inject null input stream: " + e);
                }
            }
        };

        gobbler.run();

        // When the InputStream is null, InputStreamReader constructor throws a NullPointerException.
        // The catch block stores the exception message, which for NPE is typically null,
        // but we assert that getResult() is not null to confirm the exception was caught.
        assertNotNull("Result should not be null when a NullPointerException occurs", gobbler.getResult());
    }
}
