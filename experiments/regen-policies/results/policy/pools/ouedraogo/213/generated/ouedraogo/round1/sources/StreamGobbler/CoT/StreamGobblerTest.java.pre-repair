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
 *   • Normal operation (empty stream, single line, multiple lines)
 *   • Behaviour of {@code getResult()} before {@code run()} is invoked
 *   • Handling of an {@link IOException} that occurs while reading
 *   • Edge case where the supplied {@link InputStream} is {@code null}
 *   • Interaction with the system property {@code line.separator}
 */
public class StreamGobblerTest
{
    /**
     * Helper method that creates a {@link StreamGobbler} for the given string.
     */
    private StreamGobbler gobblerForString(String data)
    {
        InputStream is = new ByteArrayInputStream(data.getBytes());
        return new StreamGobbler(is);
    }

    /**
     * Verify that {@code getResult()} returns {@code null} before {@code run()} has been called.
     */
    @Test
    public void testGetResultBeforeRun()
    {
        StreamGobbler gobbler = gobblerForString("anything");
        assertNull("Result should be null before run()", gobbler.getResult());
    }

    /**
     * An empty input stream should yield an empty string (not {@code null}).
     */
    @Test
    public void testRunWithEmptyStream()
    {
        StreamGobbler gobbler = gobblerForString("");
        gobbler.run();
        assertEquals("Empty stream should produce empty result", "", gobbler.getResult());
    }

    /**
     * Verify that a single line without a trailing newline is captured correctly.
     */
    @Test
    public void testRunWithSingleLine()
    {
        String line = "single line";
        StreamGobbler gobbler = gobblerForString(line);
        // Preserve original line separator and restore it after the test
        String originalSep = System.getProperty("line.separator");
        try
        {
            System.setProperty("line.separator", "\n");
            gobbler.run();
            assertEquals("Result should contain the line followed by the separator",
                         line + "\n", gobbler.getResult());
        }
        finally
        {
            System.setProperty("line.separator", originalSep);
        }
    }

    /**
     * Verify that multiple lines are concatenated with the system line separator.
     */
    @Test
    public void testRunWithMultipleLines()
    {
        String input = "first line\nsecond line\nthird line";
        String sep = System.getProperty("line.separator");
        StreamGobbler gobbler = gobblerForString(input);
        gobbler.run();
        String expected = "first line" + sep + "second line" + sep + "third line" + sep;
        assertEquals("All lines should be present and each terminated by the line separator",
                     expected, gobbler.getResult());
    }

    /**
     * Simulate an {@link IOException} while reading the stream.
     *
     * The {@code StreamGobbler} catches the exception and stores the exception's
     * message as the result.
     */
    @Test
    public void testRunWhenIOExceptionOccurs()
    {
        final String errorMessage = "forced I/O error";

        class FaultyInputStream extends InputStream
        {
            @Override
            public int read() throws IOException
            {
                throw new IOException(errorMessage);
            }
        }

        StreamGobbler gobbler = new StreamGobbler(new FaultyInputStream());
        gobbler.run();
        assertEquals("Result should be the exception message when an IOException occurs",
                     errorMessage, gobbler.getResult());
    }

    /**
     * Passing {@code null} as the InputStream should cause a {@link NullPointerException}
     * when {@code run()} attempts to create an {@link InputStreamReader}.
     */
    @Test(expected = NullPointerException.class)
    public void testRunWithNullInputStream()
    {
        StreamGobbler gobbler = new StreamGobbler(null);
        gobbler.run(); // should throw NPE
    }

    /**
     * Verify that changing the {@code line.separator} system property influences the
     * output produced by {@code run()}.
     */
    @Test
    public void testRunRespectsCustomLineSeparator()
    {
        String input = "a\nb";
        String customSep = "\r\n";
        String originalSep = System.getProperty("line.separator");
        try
        {
            System.setProperty("line.separator", customSep);
            StreamGobbler gobbler = gobblerForString(input);
            gobbler.run();
            String expected = "a" + customSep + "b" + customSep;
            assertEquals("Result must use the custom line separator", expected, gobbler.getResult());
        }
        finally
        {
            System.setProperty("line.separator", originalSep);
        }
    }
}
