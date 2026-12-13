package com.cedarsoftware.util;

import org.junit.Test;
import org.junit.Before;
import static org.junit.Assert.*;
import java.io.ByteArrayInputStream;
import java.io.InputStream;
import java.io.IOException;

/**
 * JUnit 4 test suite for {@link StreamGobbler}.
 *
 * The suite contains:
 * 1. A typical use‑case where the stream contains several lines.
 * 2. An edge‑case with an empty stream.
 * 3. An error‑scenario where the underlying {@link InputStream} throws an {@link IOException}.
 * 4. Verification that {@code getResult()} returns {@code null} before {@code run()} is invoked.
 * 5. A sanity check that a {@code null} {@code InputStream} leads to a {@code NullPointerException}
 *    when {@code run()} is called (the class does not guard against this).
 *
 * No external mocking frameworks are used; all objects are created directly from the JDK.
 */
public class StreamGobblerTest
{
    private String lineSeparator;

    @Before
    public void setUp()
    {
        lineSeparator = System.getProperty("line.separator");
    }

    /**
     * Typical case – the input stream contains two lines.
     * The gobbler should concatenate the lines and append the platform line separator after each line.
     */
    @Test
    public void testRunCollectsMultipleLines()
    {
        String input = "first line\nsecond line";
        InputStream is = new ByteArrayInputStream(input.getBytes());
        StreamGobbler gobbler = new StreamGobbler(is);

        gobbler.run();

        String expected = "first line" + lineSeparator + "second line" + lineSeparator;
        assertEquals("Result should contain both lines with line separators", expected, gobbler.getResult());
    }

    /**
     * Edge case – the input stream is empty.
     * The gobbler should produce an empty string (no line separator).
     */
    @Test
    public void testRunWithEmptyStream()
    {
        InputStream is = new ByteArrayInputStream(new byte[0]);
        StreamGobbler gobbler = new StreamGobbler(is);

        gobbler.run();

        assertEquals("Result should be empty for an empty stream", "", gobbler.getResult());
    }

    /**
     * Error scenario – the underlying InputStream throws an IOException while reading.
     * The gobbler should catch the exception and store its message as the result.
     */
    @Test
    public void testRunWhenInputStreamThrowsIOException()
    {
        InputStream faulty = new InputStream()
        {
            @Override
            public int read() throws IOException
            {
                throw new IOException("Simulated read failure");
            }
        };

        StreamGobbler gobbler = new StreamGobbler(faulty);
        gobbler.run();

        assertEquals("Result should be the exception message", "Simulated read failure", gobbler.getResult());
    }

    /**
     * Verify that {@code getResult()} returns {@code null} before {@code run()} has been called.
     */
    @Test
    public void testGetResultBeforeRun()
    {
        InputStream is = new ByteArrayInputStream("any".getBytes());
        StreamGobbler gobbler = new StreamGobbler(is);

        assertNull("Result should be null before run()", gobbler.getResult());
    }

    /**
     * The class does not guard against a {@code null} InputStream.
     * Calling {@code run()} in this situation should raise a NullPointerException.
     */
    @Test(expected = NullPointerException.class)
    public void testRunWithNullInputStream()
    {
        StreamGobbler gobbler = new StreamGobbler(null);
        gobbler.run(); // should throw NPE because InputStreamReader(null) is illegal
    }
}
