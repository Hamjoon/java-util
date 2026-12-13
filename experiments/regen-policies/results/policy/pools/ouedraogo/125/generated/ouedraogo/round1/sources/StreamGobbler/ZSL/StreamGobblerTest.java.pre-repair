package com.cedarsoftware.util;

import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.io.InputStream;

/**
 * Unit tests for {@link StreamGobbler}.
 *
 * The tests cover:
 * <ul>
 *   <li>Normal operation with multiple lines.</li>
 *   <li>Empty input stream.</li>
 *   <li>Behaviour when an {@link IOException} is thrown while reading.</li>
 *   <li>Verification that the underlying streams are closed even when an exception occurs.</li>
 *   <li>Initial state of the {@code result} field before {@code run()} is invoked.</li>
 * </ul>
 */
public class StreamGobblerTest {

    /**
     * Helper InputStream that records whether {@code close()} has been called.
     */
    private static class TrackingInputStream extends ByteArrayInputStream {
        private boolean closed = false;

        TrackingInputStream(byte[] buf) {
            super(buf);
        }

        @Override
        public void close() throws IOException {
            closed = true;
            super.close();
        }

        public boolean isClosed() {
            return closed;
        }
    }

    /**
     * Helper InputStream that throws an {@link IOException} on any read attempt.
     * It also records whether {@code close()} has been called.
     */
    private static class ThrowingInputStream extends InputStream {
        private final String message;
        private boolean closed = false;

        ThrowingInputStream(String message) {
            this.message = message;
        }

        @Override
        public int read() throws IOException {
            throw new IOException(message);
        }

        @Override
        public int read(byte[] b, int off, int len) throws IOException {
            throw new IOException(message);
        }

        @Override
        public void close() throws IOException {
            closed = true;
        }

        public boolean isClosed() {
            return closed;
        }
    }

    @Test
    public void testInitialResultIsNull() {
        StreamGobbler gobbler = new StreamGobbler(new ByteArrayInputStream(new byte[0]));
        assertNull("Result should be null before run() is called", gobbler.getResult());
    }

    @Test
    public void testEmptyStreamProducesEmptyResult() {
        StreamGobbler gobbler = new StreamGobbler(new ByteArrayInputStream(new byte[0]));
        gobbler.run();
        assertEquals("Result for empty stream should be empty string", "", gobbler.getResult());
    }

    @Test
    public void testMultipleLinesAreCapturedWithSystemLineSeparator() {
        String line1 = "first line";
        String line2 = "second line";
        String line3 = "third line";

        // Use the platform line separator in the input so BufferedReader sees line breaks.
        String input = line1 + "\n" + line2 + "\n" + line3;
        byte[] bytes = input.getBytes();

        TrackingInputStream tracking = new TrackingInputStream(bytes);
        StreamGobbler gobbler = new StreamGobbler(tracking);
        gobbler.run();

        String ls = System.getProperty("line.separator");
        String expected = line1 + ls + line2 + ls + line3 + ls;
        assertEquals("Result should contain each line followed by the system line separator",
                expected, gobbler.getResult());

        assertTrue("Underlying InputStream should be closed after run()", tracking.isClosed());
    }

    @Test
    public void testIOExceptionDuringReadResultsInExceptionMessage() {
        String errorMessage = "forced read error";
        ThrowingInputStream throwing = new ThrowingInputStream(errorMessage);
        StreamGobbler gobbler = new StreamGobbler(throwing);
        gobbler.run();

        assertEquals("Result should be the IOException message when an error occurs",
                errorMessage, gobbler.getResult());

        assertTrue("Underlying InputStream should be closed even after an exception",
                throwing.isClosed());
    }

    @Test
    public void testResultIsNotModifiedAfterSubsequentRuns() {
        // First run with a normal stream
        String data = "single line";
        StreamGobbler gobbler = new StreamGobbler(new ByteArrayInputStream(data.getBytes()));
        gobbler.run();
        String firstResult = gobbler.getResult();

        // Second run with an empty stream – the result should be replaced, not appended.
        gobbler = new StreamGobbler(new ByteArrayInputStream(new byte[0]));
        gobbler.run();
        String secondResult = gobbler.getResult();

        assertThat(firstResult, not(equalTo(secondResult)));
        assertEquals("Result after second run with empty stream should be empty string",
                "", secondResult);
    }
}
