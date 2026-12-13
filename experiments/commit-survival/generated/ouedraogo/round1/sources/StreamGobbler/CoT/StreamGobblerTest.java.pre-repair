package com.cedarsoftware.util;

import org.junit.Test;
import static org.junit.Assert.*;
import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.io.InputStream;

/**
 * Test suite for {@link StreamGobbler}.
 *
 * Public methods extracted from {@code StreamGobbler}:
 * <ul>
 *   <li>String {@code getResult()} – returns the text captured from the wrapped {@link InputStream}
 *       after {@code run()} has been executed.</li>
 *   <li>void {@code run()} – reads the entire {@link InputStream} line‑by‑line, appends the system
 *       line separator after each line, stores the concatenated text in {@code _result},
 *       and handles {@link IOException} by storing the exception message.</li>
 * </ul>
 *
 * The tests below cover:
 * <ol>
 *   <li>Normal operation with multiple lines.</li>
 *   <li>Empty input stream.</li>
 *   <li>Single line without a trailing newline.</li>
 *   <li>Behaviour when the underlying {@link InputStream} throws an {@link IOException}.</li>
 *   <li>Behaviour when a {@code null} {@link InputStream} is supplied (expected NPE).</li>
 * </ol>
 */
public class StreamGobblerTest {

    /**
     * Helper to create a {@link StreamGobbler} with the supplied byte array as its source.
     */
    private StreamGobbler createGobbler(byte[] data) {
        InputStream is = new ByteArrayInputStream(data);
        return new StreamGobbler(is);
    }

    /*** BASIC FUNCTIONAL TESTS ***/

    @Test
    public void testRunMultipleLines() {
        String line1 = "first line";
        String line2 = "second line";
        String line3 = "third line";
        String input = line1 + "\n" + line2 + "\r\n" + line3; // mix of LF and CRLF
        StreamGobbler gobbler = createGobbler(input.getBytes());

        gobbler.run();

        String expected = line1 + System.getProperty("line.separator")
                        + line2 + System.getProperty("line.separator")
                        + line3 + System.getProperty("line.separator");
        assertEquals("Result should contain all lines with system line separator appended", expected, gobbler.getResult());
    }

    @Test
    public void testRunEmptyStream() {
        StreamGobbler gobbler = createGobbler(new byte[0]);

        gobbler.run();

        assertEquals("Empty input should yield empty result string", "", gobbler.getResult());
    }

    @Test
    public void testRunSingleLineNoNewline() {
        String line = "only line";
        StreamGobbler gobbler = createGobbler(line.getBytes());

        gobbler.run();

        String expected = line + System.getProperty("line.separator");
        assertEquals("Single line without trailing newline should still have a line separator appended", expected, gobbler.getResult());
    }

    /*** EDGE CASES & EXCEPTION HANDLING ***/

    /**
     * Simulates an InputStream that throws an IOException on the first read attempt.
     */
    private static class IOExceptionInputStream extends InputStream {
        private final IOException ioException;

        IOExceptionInputStream(IOException e) {
            this.ioException = e;
        }

        @Override
        public int read() throws IOException {
            throw ioException;
        }
    }

    @Test
    public void testRunIOExceptionIsCaptured() {
        String message = "simulated read error";
        IOException simulated = new IOException(message);
        InputStream badStream = new IOExceptionInputStream(simulated);
        StreamGobbler gobbler = new StreamGobbler(badStream);

        gobbler.run();

        assertEquals("When IOException occurs, result should be the exception message", message, gobbler.getResult());
    }

    @Test(expected = NullPointerException.class)
    public void testConstructorWithNullInputStream() {
        // The constructor itself does not validate the argument, but the
        // subsequent call to run() will attempt to create an InputStreamReader
        // with a null stream, which throws NullPointerException.
        StreamGobbler gobbler = new StreamGobbler(null);
        gobbler.run(); // should throw NPE
    }

    @Test
    public void testGetResultBeforeRunReturnsNull() {
        StreamGobbler gobbler = createGobbler("whatever".getBytes());
        assertNull("Result should be null before run() is invoked", gobbler.getResult());
    }
}
