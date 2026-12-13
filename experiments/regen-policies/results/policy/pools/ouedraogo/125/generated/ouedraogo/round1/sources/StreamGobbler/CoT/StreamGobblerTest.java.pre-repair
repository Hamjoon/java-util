package com.cedarsoftware.util;

import org.junit.Test;
import static org.junit.Assert.*;
import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.io.InputStream;

/**
 * JUnit 4 test suite for {@link StreamGobbler}.
 *
 * The tests cover:
 * <ul>
 *   <li>Normal operation with multiple lines</li>
 *   <li>Empty input stream</li>
 *   <li>Single line without a terminating newline</li>
 *   <li>Handling of an {@link IOException} thrown while reading</li>
 *   <li>Behaviour when the constructor receives {@code null}</li>
 * </ul>
 */
public class StreamGobblerTest
{
    private static final String LINE_SEP = System.getProperty("line.separator");

    /**
     * Helper method to create a {@link StreamGobbler} from a string.
     */
    private StreamGobbler createGobbler(String content)
    {
        InputStream is = new ByteArrayInputStream(content.getBytes());
        return new StreamGobbler(is);
    }

    // ----------------------------------------------------------------------
    // Basic functionality tests
    // ----------------------------------------------------------------------

    @Test
    public void testRun_MultipleLines() throws Exception
    {
        String input = "first line\nsecond line\r\nthird line";
        StreamGobbler gobbler = createGobbler(input);
        gobbler.run();

        String expected = "first line" + LINE_SEP +
                          "second line" + LINE_SEP +
                          "third line" + LINE_SEP;
        assertEquals("Result should contain all lines separated by the system line separator",
                     expected, gobbler.getResult());
    }

    @Test
    public void testRun_EmptyStream() throws Exception
    {
        StreamGobbler gobbler = createGobbler("");
        gobbler.run();

        assertEquals("Result for an empty stream should be an empty string", "", gobbler.getResult());
    }

    @Test
    public void testRun_SingleLineWithoutNewline() throws Exception
    {
        String input = "single line without newline";
        StreamGobbler gobbler = createGobbler(input);
        gobbler.run();

        String expected = input + LINE_SEP;
        assertEquals("Result should contain the single line followed by a line separator",
                     expected, gobbler.getResult());
    }

    // ----------------------------------------------------------------------
    // Edge‑case / exception handling tests
    // ----------------------------------------------------------------------

    /**
     * InputStream that throws an IOException on the first read().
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

    @Test
    public void testRun_IOExceptionIsCapturedInResult()
    {
        IOException forced = new IOException("forced error");
        InputStream failing = new FailingInputStream(forced);
        StreamGobbler gobbler = new StreamGobbler(failing);

        // The run method must not propagate the exception; it should capture the message.
        gobbler.run();

        assertEquals("Result should contain the IOException message",
                     forced.getMessage(), gobbler.getResult());
    }

    @Test(expected = NullPointerException.class)
    public void testConstructor_NullInputStream_ThrowsNullPointerException()
    {
        // The constructor itself accepts null (package‑private), but run() will try to use it,
        // leading to a NullPointerException when InputStreamReader is instantiated.
        StreamGobbler gobbler = new StreamGobbler(null);
        gobbler.run(); // should throw NPE
    }
}
