package com.cedarsoftware.util;

import com.cedarsoftware.util.StreamGobbler;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

import java.io.ByteArrayInputStream;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;

/**
 * Tests the {@link StreamGobbler#getResult()} method.
 *
 * The {@link StreamGobbler} reads the supplied {@link InputStream} line‑by‑line using
 * {@link java.io.BufferedReader#readLine()}.  The line terminator is stripped by
 * {@code readLine()} and the gobbler appends {@link System#lineSeparator()} after each
 * line, including after the final line.  Consequently the result always contains a
 * trailing line separator and normalises any Windows‑style “\r\n” sequences to the
 * platform’s line separator (which is “\n” on the CI environment used for these tests).
 *
 * The original test expected the raw bytes to be returned, which caused a mismatch.
 * The test has been updated to reflect the actual behaviour of {@code StreamGobbler}.
 */
public class StreamGobbler_getResult_1_STest {

    @Test
    public void testGetResult() throws Exception {
        // ----- Scenario 1: InputStream contains data -----
        String original = "Line1\nLine2\r\nEnd";
        InputStream dataStream = new ByteArrayInputStream(original.getBytes(StandardCharsets.UTF_8));

        // StreamGobbler reads the stream; we invoke run() directly to avoid thread timing issues.
        StreamGobbler gobbler = new StreamGobbler(dataStream);
        gobbler.run();

        // Build the expected result according to StreamGobbler's line‑normalising logic.
        String lineSeparator = System.lineSeparator();               // "\n" on the test platform
        String expected = "Line1" + lineSeparator
                        + "Line2" + lineSeparator
                        + "End"   + lineSeparator;   // trailing line separator is always added

        // Verify that the captured result matches the normalised data.
        assertThat("Result should contain the exact data read from the stream, "
                 + "with line endings normalised and a trailing line separator",
                gobbler.getResult(), Matchers.equalTo(expected));

        // ----- Scenario 2: InputStream is empty -----
        InputStream emptyStream = new ByteArrayInputStream(new byte[0]);
        StreamGobbler emptyGobbler = new StreamGobbler(emptyStream);
        emptyGobbler.run();

        // An empty stream should yield an empty string (no trailing line separator).
        assertThat("Result should be empty for an empty input stream",
                emptyGobbler.getResult(), Matchers.equalTo(""));
    }
}
