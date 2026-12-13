package com.cedarsoftware.util;

import org.junit.Test;
import java.io.ByteArrayInputStream;
import java.io.InputStream;
import java.io.IOException;
import static org.junit.Assert.*;

/**
 * Unit tests for {@link StreamGobbler}.
 *
 * These tests cover:
 * <ul>
 *   <li>Reading from an empty stream.</li>
 *   <li>Reading a single line without a line‑separator.</li>
 *   <li>Reading multiple lines (including Windows‑style CRLF).</li>
 *   <li>Behaviour when the underlying {@link InputStream} throws an {@link IOException}.</li>
 *   <li>Verification that {@link #getResult()} returns the captured output after {@link #run()}.</li>
 * </ul>
 */
public class StreamGobblerTest {

    private static final String LS = System.getProperty("line.separator");

    /** Helper to create a StreamGobbler from a String. */
    private StreamGobbler gobblerFromString(String data) {
        InputStream is = new ByteArrayInputStream(data.getBytes());
        return new StreamGobbler(is);
    }

    @Test
    public void testEmptyStreamProducesEmptyResult() {
        StreamGobbler gobbler = gobblerFromString("");
        gobbler.run();
        assertEquals("Result should be empty string for empty input", "", gobbler.getResult());
    }

    @Test
    public void testSingleLineWithoutNewline() {
        String line = "single line without newline";
        StreamGobbler gobbler = gobblerFromString(line);
        gobbler.run();
        // BufferedReader.readLine() strips the line‑separator, then StreamGobbler appends one.
        String expected = line + LS;
        assertEquals("Result should contain the line followed by a system line separator", expected, gobbler.getResult());
    }

    @Test
    public void testMultipleLinesUnixStyle() {
        String data = "first line\nsecond line\nthird line";
        StreamGobbler gobbler = gobblerFromString(data);
        gobbler.run();

        StringBuilder expected = new StringBuilder();
        expected.append("first line").append(LS);
        expected.append("second line").append(LS);
        expected.append("third line").append(LS);
        assertEquals("All lines should be captured with system line separators", expected.toString(), gobbler.getResult());
    }

    @Test
    public void testMultipleLinesWindowsStyle() {
        // Use CRLF (\r\n) which BufferedReader also treats as a line terminator.
        String data = "line1\r\nline2\r\nline3";
        StreamGobbler gobbler = gobblerFromString(data);
        gobbler.run();

        StringBuilder expected = new StringBuilder();
        expected.append("line1").append(LS);
        expected.append("line2").append(LS);
        expected.append("line3").append(LS);
        assertEquals("CRLF lines should be normalized to the system line separator", expected.toString(), gobbler.getResult());
    }

    @Test
    public void testResultIsConsistentAcrossMultipleCalls() {
        String data = "repeat test";
        StreamGobbler gobbler = gobblerFromString(data);
        gobbler.run();
        String first = gobbler.getResult();
        String second = gobbler.getResult();
        assertSame("Repeated calls to getResult() should return the same String instance", first, second);
    }

    /**
     * InputStream that throws an IOException on any read attempt.
     */
    private static class FailingInputStream extends InputStream {
        private final IOException exception;

        FailingInputStream(IOException exception) {
            this.exception = exception;
        }

        @Override
        public int read() throws IOException {
            throw exception;
        }
    }

    @Test
    public void testIOExceptionIsCapturedInResult() {
        String message = "simulated read failure";
        IOException ioException = new IOException(message);
        InputStream failing = new FailingInputStream(ioException);
        StreamGobbler gobbler = new StreamGobbler(failing);
        gobbler.run();

        assertEquals("When an IOException occurs, its message should be stored as the result",
                     message, gobbler.getResult());
    }

    @Test(expected = NullPointerException.class)
    public void testNullInputStreamThrowsNullPointerException() {
        // The constructor does not guard against null; creating a gobbler with null should cause NPE when run().
        StreamGobbler gobbler = new StreamGobbler(null);
        gobbler.run(); // Expected to throw NullPointerException inside InputStreamReader
    }
}
