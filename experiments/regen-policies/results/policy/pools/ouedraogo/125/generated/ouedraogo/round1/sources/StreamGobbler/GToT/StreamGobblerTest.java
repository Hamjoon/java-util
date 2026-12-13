package com.cedarsoftware.util;

import org.junit.Test;
import static org.junit.Assert.*;
import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.io.InputStream;

/**
 * JUnit 4 test suite for {@link StreamGobbler}.
 *
 * The public API of {@code StreamGobbler} consists of:
 * <ul>
 *   <li>{@code public String getResult()}</li>
 *   <li>{@code public void run()}</li>
 * </ul>
 *
 * The tests cover:
 * <ul>
 *   <li>Normal operation with empty, single‑line and multi‑line input.</li>
 *   <li>Preservation of the system line separator.</li>
 *   <li>Correct handling of an {@link IOException} thrown while reading.</li>
 *   <li>Verification that {@code getResult()} returns the value set by {@code run()}.</li>
 * </ul>
 */
public class StreamGobblerTest
{
    /**
     * Helper method to create a {@code StreamGobbler} from a string.
     */
    private StreamGobbler gobblerFromString(String data)
    {
        InputStream is = new ByteArrayInputStream(data.getBytes());
        return new StreamGobbler(is);
    }

    /**
     * Test that an empty input stream yields an empty result string.
     */
    @Test
    public void testRunWithEmptyStream()
    {
        StreamGobbler gobbler = gobblerFromString("");
        gobbler.run();
        assertEquals("Result should be empty for an empty stream", "", gobbler.getResult());
    }

    /**
     * Test that a single line without a trailing newline is returned with the
     * system line separator appended.
     */
    @Test
    public void testRunWithSingleLine()
    {
        String line = "single line";
        StreamGobbler gobbler = gobblerFromString(line);
        gobbler.run();

        String expected = line + System.getProperty("line.separator");
        assertEquals("Result should contain the line followed by the system line separator",
                expected, gobbler.getResult());
    }

    /**
     * Test that multiple lines are concatenated correctly, each followed by the
     * system line separator.
     */
    @Test
    public void testRunWithMultipleLines()
    {
        // Using '\n' in the source string; BufferedReader.readLine() will split on it.
        String data = "first line\nsecond line\nthird line";
        StreamGobbler gobbler = gobblerFromString(data);
        gobbler.run();

        String sep = System.getProperty("line.separator");
        String expected = "first line" + sep + "second line" + sep + "third line" + sep;
        assertEquals("All lines should be present and each terminated by the system line separator",
                expected, gobbler.getResult());
    }

    /**
     * Custom {@code InputStream} that throws an {@link IOException} when
     * {@code read()} is called. This allows us to verify the exception handling
     * path without using a mocking framework.
     */
    private static class FailingInputStream extends InputStream
    {
        private final IOException exceptionToThrow;

        FailingInputStream(IOException e)
        {
            this.exceptionToThrow = e;
        }

        @Override
        public int read() throws IOException
        {
            throw exceptionToThrow;
        }
    }

    /**
     * Test that when an {@link IOException} occurs while reading, the
     * {@code getResult()} contains the exception's message.
     */
    @Test
    public void testRunWithIOException()
    {
        String message = "simulated read failure";
        IOException ioException = new IOException(message);
        InputStream failing = new FailingInputStream(ioException);
        StreamGobbler gobbler = new StreamGobbler(failing);

        gobbler.run();

        assertEquals("Result should be the exception message when an IOException occurs",
                message, gobbler.getResult());
    }

    /**
     * Verify that {@code getResult()} returns {@code null} before {@code run()}
     * has been invoked.
     */
    @Test
    public void testGetResultBeforeRun()
    {
        StreamGobbler gobbler = gobblerFromString("irrelevant");
        assertNull("Result should be null before run() is called", gobbler.getResult());
    }

    /**
     * Ensure that calling {@code run()} multiple times overwrites the previous
     * result rather than appending to it.
     */
    @Test
    public void testRunIdempotence()
    {
        StreamGobbler gobbler = gobblerFromString("first");
        gobbler.run();
        String firstResult = gobbler.getResult();

        // Change the underlying stream to a different content
        gobbler = new StreamGobbler(new ByteArrayInputStream("second".getBytes()));
        gobbler.run();
        String secondResult = gobbler.getResult();

        assertNotEquals("Results of two separate runs should differ", firstResult, secondResult);
        assertEquals("Second run should reflect the new input", 
                "second" + System.getProperty("line.separator"), secondResult);
    }
}
