package com.cedarsoftware.util;

import org.junit.Test;
import java.io.*;
import static org.junit.Assert.*;

public class StreamGobblerTest {

    private static final String NL = System.getProperty("line.separator");

    /*** 1. getResult() before run() **********************************************/
    @Test
    public void testGetResultBeforeRun_isNull() {
        StreamGobbler gobbler = new StreamGobbler(new ByteArrayInputStream(new byte[0]));
        assertNull("Result should be null before run() is called", gobbler.getResult());
    }

    /*** 2. run() with empty stream **********************************************/
    @Test
    public void testRun_EmptyStream_returnsEmptyString() {
        StreamGobbler gobbler = new StreamGobbler(new ByteArrayInputStream(new byte[0]));
        gobbler.run();
        assertEquals("Empty input should produce empty result", "", gobbler.getResult());
    }

    /*** 3. run() with single line (no trailing newline) **************************/
    @Test
    public void testRun_SingleLineNoNewline_appendsLineSeparator() {
        String input = "singleLine";
        StreamGobbler gobbler = new StreamGobbler(new ByteArrayInputStream(input.getBytes()));
        gobbler.run();
        assertEquals("Result must contain the line plus a line separator",
                input + NL, gobbler.getResult());
    }

    /*** 4. run() with multiple lines **********************************************/
    @Test
    public void testRun_MultipleLines_concatenatesWithSeparator() {
        String input = "first line\nsecond line\nthird line";
        StreamGobbler gobbler = new StreamGobbler(new ByteArrayInputStream(input.getBytes()));
        gobbler.run();

        String expected = "first line" + NL + "second line" + NL + "third line" + NL;
        assertEquals("All lines should be joined with the system line separator", expected, gobbler.getResult());
    }

    /*** 5. run() with empty line in the middle **********************************/
    @Test
    public void testRun_EmptyLineInMiddle_preservesEmptyLine() {
        String input = "line1\n\nline3";
        StreamGobbler gobbler = new StreamGobbler(new ByteArrayInputStream(input.getBytes()));
        gobbler.run();

        String expected = "line1" + NL + "" + NL + "line3" + NL;
        assertEquals("Empty lines must be represented as just a separator", expected, gobbler.getResult());
    }

    /*** 6. run() when InputStream throws IOException ******************************/
    @Test
    public void testRun_IOException_setsResultToExceptionMessage() {
        final String ioMessage = "simulated IO failure";

        InputStream failingStream = new InputStream() {
            @Override public int read() throws IOException {
                throw new IOException(ioMessage);
            }
        };

        StreamGobbler gobbler = new StreamGobbler(failingStream);
        gobbler.run();

        assertEquals("Result should be the IOException message", ioMessage, gobbler.getResult());
    }

    /*** 7. run() invoked twice – result reflects the latest execution *************/
    @Test
    public void testRun_Twice_SecondResultOverridesFirst() {
        // First execution
        StreamGobbler gobbler = new StreamGobbler(new ByteArrayInputStream("first".getBytes()));
        gobbler.run();
        assertEquals("first" + NL, gobbler.getResult());

        // Second execution with a different stream (new instance)
        gobbler = new StreamGobbler(new ByteArrayInputStream("second".getBytes()));
        gobbler.run();
        assertEquals("second" + NL, gobbler.getResult());
    }
}
