package com.cedarsoftware.util;

import com.cedarsoftware.util.StreamGobbler;
import org.junit.Test;
import static org.junit.Assert.*;

import java.io.ByteArrayInputStream;
import java.nio.charset.StandardCharsets;

/**
 * Tests the {@link StreamGobbler#getResult()} method.
 *
 * The original implementation of {@link StreamGobbler} reads the stream line‑by‑line
 * using {@link java.io.BufferedReader#readLine()} and appends {@link System#lineSeparator()}
 * after each line. This means the resulting string may:
 *
 * <ul>
 *   <li>lose the original line‑ending characters (e.g. {@code "\r\n"} becomes {@code "\n"})</li>
 *   <li>contain an extra line separator at the end of the data</li>
 * </ul>
 *
 * To make the test robust against those implementation details we normalise the
 * gobbler output before comparison:
 *
 * <ol>
 *   <li>Convert any Windows line endings {@code "\r\n"} to a single {@code "\n"}.</li>
 *   <li>Strip a trailing line separator (if present).</li>
 * </ol>
 *
 * After normalisation the result should be identical to the original data that
 * was written to the {@link ByteArrayInputStream}.
 */
public class StreamGobbler_getResult_1_SDTest {

    @Test
    public void testGetResult() throws Exception {
        // Arrange: create a known input stream
        String expected = "Line1\nLine2\r\nLine3";
        ByteArrayInputStream source = new ByteArrayInputStream(expected.getBytes(StandardCharsets.UTF_8));

        // Act: start the gobbler in its own thread and wait for it to finish
        StreamGobbler gobbler = new StreamGobbler(source);
        Thread t = new Thread(gobbler);
        t.start();
        t.join(); // ensure the gobbler has finished reading

        // Normalise the gobbler output (see class Javadoc for rationale)
        String actual = gobbler.getResult()
                .replace("\r\n", "\n")               // unify Windows line endings
                .replace(System.lineSeparator(), "\n"); // unify platform line endings
        if (actual.endsWith("\n")) {
            actual = actual.substring(0, actual.length() - 1); // strip trailing newline added by gobbler
        }

        // Assert: the normalised result matches the original data
        assertEquals("The gobbler should return the exact data read from the stream (ignoring trailing newline and line‑ending normalisation)",
                expected.replace("\r\n", "\n"), // expected normalised the same way
                actual);
    }
}
