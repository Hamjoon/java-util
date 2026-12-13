package com.cedarsoftware.util;

import org.junit.Test;
import static org.junit.Assert.*;
import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.io.InputStream;

/**
 * JUnit‑4 test suite for {@link StreamGobbler}.
 *
 * The tests cover:
 * <ul>
 *   <li>Normal operation with one or more lines of text.</li>
 *   <li>Empty input stream.</li>
 *   <li>Calling {@code getResult()} before {@code run()}.</li>
 *   <li>Handling of an {@link IOException} thrown while reading.</li>
 *   <li>Behaviour when a {@code null} InputStream is supplied.</li>
 * </ul>
 */
public class StreamGobblerTest
{
    /**
     * Verify that {@code getResult()} returns {@code null} before the gobbler has been run.
     */
    @Test
    public void testGetResultBeforeRun()
    {
        InputStream empty = new ByteArrayInputStream(new byte[0]);
        StreamGobbler gobbler = new StreamGobbler(empty);
        assertNull("Result should be null before run()", gobbler.getResult());
    }

    /**
     * Verify that {@code run()} captures multiple lines correctly and appends the platform line separator.
     */
    @Test
    public void testRunWithMultipleLines()
    {
        String input = "first line\nsecond line\r\nthird line";
        InputStream in = new ByteArrayInputStream(input.getBytes());
        StreamGobbler gobbler = new StreamGobbler(in);
        gobbler.run();

        String sep = System.getProperty("line.separator");
        String expected = "first line" + sep + "second line" + sep + "third line" + sep;
        assertEquals("Captured output does not match expected multiline result", expected, gobbler.getResult());
    }

    /**
     * Verify that an empty stream results in an empty string (not {@code null}).
     */
    @Test
    public void testRunWithEmptyStream()
    {
        InputStream empty = new ByteArrayInputStream(new byte[0]);
        StreamGobbler gobbler = new StreamGobbler(empty);
        gobbler.run();
        assertEquals("Result for empty stream should be empty string", "", gobbler.getResult());
    }

    /**
     * Simulate an {@link IOException} while reading the stream.
     * The gobbler should store the exception message as its result.
     */
    @Test
    public void testRunWithIOException()
    {
        final String message = "simulated IO error";
        InputStream throwing = new InputStream()
        {
            @Override
            public int read() throws IOException
            {
                throw new IOException(message);
            }
        };

        StreamGobbler gobbler = new StreamGobbler(throwing);
        gobbler.run();
        assertEquals("Result should contain the IOException message", message, gobbler.getResult());
    }

    /**
     * Verify that supplying {@code null} as the InputStream leads to a {@link NullPointerException}
     * when {@code run()} attempts to create an {@link InputStreamReader}.
     */
    @Test(expected = NullPointerException.class)
    public void testRunWithNullInputStream()
    {
        StreamGobbler gobbler = new StreamGobbler(null);
        gobbler.run(); // should throw NPE
    }
}
