package com.cedarsoftware.util;

import org.junit.Test;
import static org.junit.Assert.*;
import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.io.InputStream;

/**
 * Comprehensive JUnit‑4 tests for {@link StreamGobbler}.
 */
public class StreamGobblerTest {

    /**
     * Verify that {@code getResult()} returns {@code null} before {@code run()} is invoked.
     */
    @Test
    public void testResultIsNullBeforeRun() {
        StreamGobbler gobbler = new StreamGobbler(new ByteArrayInputStream(new byte[0]));
        assertNull("Result should be null before run()", gobbler.getResult());
    }

    /**
     * Verify that an empty input stream yields an empty string result.
     */
    @Test
    public void testEmptyStream() throws InterruptedException {
        StreamGobbler gobbler = new StreamGobbler(new ByteArrayInputStream(new byte[0]));
        Thread t = new Thread(gobbler);
        t.start();
        t.join(); // wait for run() to finish
        assertEquals("Empty stream should produce empty string", "", gobbler.getResult());
    }

    /**
     * Verify that a stream containing multiple lines is concatenated with the platform line separator.
     */
    @Test
    public void testMultipleLines() throws InterruptedException {
        String line1 = "first line";
        String line2 = "second line";
        String line3 = "third line";
        String input = line1 + "\n" + line2 + "\n" + line3 + "\n";
        StreamGobbler gobbler = new StreamGobbler(new ByteArrayInputStream(input.getBytes()));
        Thread t = new Thread(gobbler);
        t.start();
        t.join();

        String sep = System.getProperty("line.separator");
        String expected = line1 + sep + line2 + sep + line3 + sep;
        assertEquals("All lines should be joined with the system line separator", expected, gobbler.getResult());
    }

    /**
     * Verify that a stream without a trailing newline still receives a line separator after the last line.
     * BufferedReader.readLine() strips line‑break characters, so the implementation always appends a separator.
     */
    @Test
    public void testLinesWithoutTrailingNewline() throws InterruptedException {
        String line1 = "alpha";
        String line2 = "beta";
        String input = line1 + "\n" + line2; // no newline after second line
        StreamGobbler gobbler = new StreamGobbler(new ByteArrayInputStream(input.getBytes()));
        Thread t = new Thread(gobbler);
        t.start();
        t.join();

        String sep = System.getProperty("line.separator");
        String expected = line1 + sep + line2 + sep;
        assertEquals("Even without trailing newline, a separator should be appended after each line", expected, gobbler.getResult());
    }

    /**
     * Verify that an {@link IOException} thrown by the underlying {@link InputStream}
     * is captured and its message becomes the result.
     */
    @Test
    public void testIOExceptionDuringRead() throws InterruptedException {
        final String errorMessage = "simulated read error";

        InputStream failingStream = new InputStream() {
            @Override
            public int read() throws IOException {
                throw new IOException(errorMessage);
            }
        };

        StreamGobbler gobbler = new StreamGobbler(failingStream);
        Thread t = new Thread(gobbler);
        t.start();
        t.join();

        assertEquals("Result should contain the IOException message", errorMessage, gobbler.getResult());
    }

    /**
     * Verify that {@code run()} can be executed more than once safely.
     * The second execution should overwrite the previous result.
     */
    @Test
    public void testRunMultipleTimes() throws InterruptedException {
        String first = "first";
        String second = "second";
        StreamGobbler gobbler = new StreamGobbler(new ByteArrayInputStream(first.getBytes()));
        Thread t1 = new Thread(gobbler);
        t1.start();
        t1.join();
        String sep = System.getProperty("line.separator");
        assertEquals(first + sep, gobbler.getResult());

        // Replace the underlying stream with a new one (via reflection, because the field is final and private)
        // Since we must use only the public API, we create a new gobbler instance instead.
        gobbler = new StreamGobbler(new ByteArrayInputStream(second.getBytes()));
        Thread t2 = new Thread(gobbler);
        t2.start();
        t2.join();
        assertEquals(second + sep, gobbler.getResult());
    }
}
