package com.cedarsoftware.util;

import com.cedarsoftware.util.StreamGobbler;
import org.junit.Test;
import static org.junit.Assert.*;
import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.io.InputStream;

/**
 * Unit tests for {@link StreamGobbler}.
 *
 * The tests cover:
 * <ul>
 *   <li>Normal operation with empty input.</li>
 *   <li>Normal operation with one or many lines – verifying that the
 *       platform‑specific line separator is correctly appended.</li>
 *   <li>Behaviour when the underlying {@link InputStream} throws an
 *       {@link IOException} – the exception message must be stored as the
 *       result.</li>
 *   <li>The initial state of the gobbler (result is {@code null} before
 *       {@code run()} is invoked).</li>
 * </ul>
 *
 * No external libraries are used; only the classes that appear in the
 * source file or standard JDK classes are instantiated.
 */
public class StreamGobblerTest {

    /** Verify that before {@code run()} is called the result is {@code null}. */
    @Test
    public void testInitialResultIsNull() {
        StreamGobbler gobbler = new StreamGobbler(new ByteArrayInputStream(new byte[0]));
        assertNull("Result must be null before run()", gobbler.getResult());
    }

    /** An empty stream should produce an empty string (no line separator). */
    @Test
    public void testEmptyStreamProducesEmptyResult() {
        InputStream empty = new ByteArrayInputStream(new byte[0]);
        StreamGobbler gobbler = new StreamGobbler(empty);
        gobbler.run();
        assertEquals("Result for empty stream should be empty string", "", gobbler.getResult());
    }

    /** A single line without a trailing newline should still have a line separator appended. */
    @Test
    public void testSingleLine() {
        String line = "single line";
        InputStream in = new ByteArrayInputStream(line.getBytes());
        StreamGobbler gobbler = new StreamGobbler(in);
        gobbler.run();

        String expected = line + System.getProperty("line.separator");
        assertEquals("Result should contain the line plus the system line separator", expected, gobbler.getResult());
    }

    /** Multiple lines must each be followed by the system line separator. */
    @Test
    public void testMultipleLines() {
        String[] lines = {"first", "second", "third"};
        // Join with '\n' – BufferedReader.readLine() will strip the terminator.
        String joined = String.join("\n", lines);
        InputStream in = new ByteArrayInputStream(joined.getBytes());

        StreamGobbler gobbler = new StreamGobbler(in);
        gobbler.run();

        StringBuilder expected = new StringBuilder();
        String sep = System.getProperty("line.separator");
        for (String l : lines) {
            expected.append(l).append(sep);
        }
        assertEquals("All lines must be concatenated with a separator after each line", expected.toString(), gobbler.getResult());
    }

    /** Verify that carriage‑return / line‑feed combinations are handled like normal lines. */
    @Test
    public void testLinesWithCarriageReturn() {
        String[] lines = {"lineA", "lineB", "lineC"};
        // Use Windows style CRLF line endings.
        String joined = String.join("\r\n", lines);
        InputStream in = new ByteArrayInputStream(joined.getBytes());

        StreamGobbler gobbler = new StreamGobbler(in);
        gobbler.run();

        StringBuilder expected = new StringBuilder();
        String sep = System.getProperty("line.separator");
        for (String l : lines) {
            expected.append(l).append(sep);
        }
        assertEquals("CRLF line endings must be treated the same as LF", expected.toString(), gobbler.getResult());
    }

    /**
     * When the underlying {@link InputStream} throws an {@link IOException},
     * the gobbler must capture the exception message as its result.
     */
    @Test
    public void testIOExceptionIsCaptured() {
        final String errorMessage = "simulated read error";

        InputStream failingStream = new InputStream() {
            @Override
            public int read() throws IOException {
                throw new IOException(errorMessage);
            }
        };

        StreamGobbler gobbler = new StreamGobbler(failingStream);
        gobbler.run();

        assertEquals("Result must be the IOException message", errorMessage, gobbler.getResult());
    }

    /**
     * Ensure that the gobbler correctly closes the streams even when an exception occurs.
     * The test cannot directly verify the close calls (they are delegated to {@code IOUtilities}),
     * but we can assert that no exception propagates out of {@code run()}.
     */
    @Test
    public void testRunDoesNotThrowEvenOnException() {
        InputStream failingStream = new InputStream() {
            @Override
            public int read() throws IOException {
                throw new IOException("any");
            }
        };
        StreamGobbler gobbler = new StreamGobbler(failingStream);
        // The method should swallow the IOException and store the message.
        gobbler.run();
        // No exception means the test passes; additionally verify that result is set.
        assertNotNull("Result should contain the exception message", gobbler.getResult());
    }
}
