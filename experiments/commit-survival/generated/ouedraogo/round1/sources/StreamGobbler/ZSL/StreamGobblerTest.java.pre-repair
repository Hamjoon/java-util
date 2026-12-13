package com.cedarsoftware.util;

import org.junit.Test;
import static org.junit.Assert.*;

import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;

/**
 * Unit tests for {@link StreamGobbler}.
 *
 * The tests cover:
 * <ul>
 *   <li>Reading normal multi‑line content.</li>
 *   <li>Reading an empty stream.</li>
 *   <li>Reading a single line without a trailing newline.</li>
 *   <li>Proper handling of an {@link IOException} thrown while reading.</li>
 *   <li>Verification that the underlying {@link InputStream} is closed.</li>
 * </ul>
 *
 * The tests deliberately avoid any mocking frameworks and only use concrete
 * classes that are available in the production code or the Java standard
 * library, as required by the task description.
 */
public class StreamGobblerTest
{
    /**
     * Helper {@link InputStream} that records whether {@code close()} has been
     * called.  It delegates to {@link ByteArrayInputStream} for normal read
     * operations.
     */
    private static class TrackCloseInputStream extends ByteArrayInputStream
    {
        private boolean closed = false;

        TrackCloseInputStream(byte[] buf)
        {
            super(buf);
        }

        @Override
        public void close() throws IOException
        {
            closed = true;
            super.close();
        }

        boolean isClosed()
        {
            return closed;
        }
    }

    /**
     * Helper {@link InputStream} that always throws an {@link IOException}
     * when any read method is invoked.  It also records whether {@code close()}
     * has been called.
     */
    private static class FailingInputStream extends InputStream
    {
        private final String message;
        private boolean closed = false;

        FailingInputStream(String message)
        {
            this.message = message;
        }

        @Override
        public int read() throws IOException
        {
            throw new IOException(message);
        }

        @Override
        public int read(byte[] b, int off, int len) throws IOException
        {
            throw new IOException(message);
        }

        @Override
        public void close() throws IOException
        {
            closed = true;
            super.close();
        }

        boolean isClosed()
        {
            return closed;
        }
    }

    @Test
    public void testRunWithMultipleLines()
    {
        String inputText = "first line\nsecond line\nthird line";
        byte[] bytes = inputText.getBytes(StandardCharsets.UTF_8);
        TrackCloseInputStream in = new TrackCloseInputStream(bytes);

        StreamGobbler gobbler = new StreamGobbler(in);
        gobbler.run();

        String lineSep = System.getProperty("line.separator");
        String expected = "first line" + lineSep +
                          "second line" + lineSep +
                          "third line" + lineSep; // note the trailing separator added by the implementation

        assertEquals("Result should contain all lines with system line separators",
                     expected, gobbler.getResult());

        assertTrue("Underlying InputStream must be closed", in.isClosed());
    }

    @Test
    public void testRunWithEmptyStream()
    {
        byte[] empty = new byte[0];
        TrackCloseInputStream in = new TrackCloseInputStream(empty);

        StreamGobbler gobbler = new StreamGobbler(in);
        gobbler.run();

        assertEquals("Result for empty stream should be empty string", "", gobbler.getResult());
        assertTrue("Underlying InputStream must be closed", in.isClosed());
    }

    @Test
    public void testRunWithSingleLineNoTrailingNewline()
    {
        String line = "single line without newline";
        byte[] bytes = line.getBytes(StandardCharsets.UTF_8);
        TrackCloseInputStream in = new TrackCloseInputStream(bytes);

        StreamGobbler gobbler = new StreamGobbler(in);
        gobbler.run();

        String expected = line + System.getProperty("line.separator");
        assertEquals("Result should contain the single line followed by a line separator",
                     expected, gobbler.getResult());

        assertTrue("Underlying InputStream must be closed", in.isClosed());
    }

    @Test
    public void testRunHandlesIOException()
    {
        String errorMessage = "forced failure";
        FailingInputStream failing = new FailingInputStream(errorMessage);

        StreamGobbler gobbler = new StreamGobbler(failing);
        gobbler.run();

        assertEquals("When an IOException occurs, the result should be the exception message",
                     errorMessage, gobbler.getResult());

        assertTrue("FailingInputStream should be closed even after an exception", failing.isClosed());
    }
}
