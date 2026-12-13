package com.cedarsoftware.util;

import org.junit.Test;
import static org.junit.Assert.*;
import java.io.ByteArrayInputStream;
import java.io.InputStream;
import java.io.IOException;

/**
 * Comprehensive JUnit‑4 test suite for {@link StreamGobbler}.
 *
 * <p>The tests cover:
 * <ul>
 *   <li>Behaviour of {@code getResult()} before the thread is started.</li>
 *   <li>Normal operation with typical multi‑line input.</li>
 *   <li>Edge case of an empty input stream.</li>
 *   <li>Error handling when the underlying {@link InputStream} throws an {@link IOException}.</li>
 * </ul>
 *
 * <p>Only classes, constructors and methods that appear in the source file or in the
 * standard JDK are used – no mocking frameworks or external utilities.</p>
 */
public class StreamGobblerTest
{
    /**
     * Verify that {@code getResult()} returns {@code null} before {@code run()} has been invoked.
     */
    @Test
    public void testResultIsNullBeforeRun()
    {
        InputStream empty = new ByteArrayInputStream(new byte[0]);
        StreamGobbler gobbler = new StreamGobbler(empty);
        assertNull("Result should be null before run() is called", gobbler.getResult());
    }

    /**
     * Verify normal operation with a multi‑line input stream.
     * The expected result must contain each line followed by the platform line separator.
     */
    @Test
    public void testRunWithTypicalMultiLineInput()
    {
        String line1 = "first line";
        String line2 = "second line";
        String line3 = "third line";
        String input = line1 + "\n" + line2 + "\r\n" + line3; // mix of LF and CRLF
        InputStream is = new ByteArrayInputStream(input.getBytes());

        StreamGobbler gobbler = new StreamGobbler(is);
        gobbler.run(); // run synchronously for test simplicity

        String expected = line1 + System.getProperty("line.separator")
                        + line2 + System.getProperty("line.separator")
                        + line3 + System.getProperty("line.separator");
        assertEquals("Result should contain all lines with platform line separator", expected, gobbler.getResult());
    }

    /**
     * Verify that an empty input stream yields an empty result string (no line separator).
     */
    @Test
    public void testRunWithEmptyInput()
    {
        InputStream empty = new ByteArrayInputStream(new byte[0]);
        StreamGobbler gobbler = new StreamGobbler(empty);
        gobbler.run();
        assertEquals("Result should be empty string for empty input", "", gobbler.getResult());
    }

    /**
     * Verify that when the underlying {@link InputStream} throws an {@link IOException},
     * the gobbler captures the exception message as its result.
     *
     * <p>We create a custom {@code InputStream} that throws an {@code IOException}
     * on the first read attempt.</p>
     */
    @Test
    public void testRunWithIOException()
    {
        final String errorMessage = "simulated read error";

        InputStream faulty = new InputStream()
        {
            private boolean firstCall = true;
            @Override
            public int read() throws IOException
            {
                if (firstCall)
                {
                    firstCall = false;
                    throw new IOException(errorMessage);
                }
                return -1; // end of stream after the error (will never be reached)
            }
        };

        StreamGobbler gobbler = new StreamGobbler(faulty);
        gobbler.run();

        assertEquals("Result should be the IOException message", errorMessage, gobbler.getResult());
    }
}
