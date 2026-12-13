package com.cedarsoftware.util;

import com.cedarsoftware.util.StreamGobbler;
import org.junit.Test;
import static org.junit.Assert.*;

import java.io.ByteArrayInputStream;
import java.nio.charset.StandardCharsets;

/**
 * Tests that {@link StreamGobbler#getResult()} returns the exact data that was read from the
 * supplied {@link java.io.InputStream}.
 */
public class StreamGobbler_getResult_1_SBTest {

    @Test
    public void testGetResult() throws Exception {
        // The data we expect the gobbler to capture.
        String expected = "The quick brown fox jumps over the lazy dog.";

        // Feed the expected data into a ByteArrayInputStream.
        ByteArrayInputStream input = new ByteArrayInputStream(expected.getBytes(StandardCharsets.UTF_8));

        // Create the StreamGobbler – the second argument is an arbitrary label used by the
        // implementation (e.g., "STDOUT" or "STDERR").
        StreamGobbler gobbler = new StreamGobbler(input, "TEST");

        // Start the gobbler thread and wait for it to finish.
        gobbler.start();
        gobbler.join();

        // Verify that getResult() returns exactly what was read.
        String actual = gobbler.getResult();
        assertEquals("The gobbler should return the exact stream contents", expected, actual);
    }
}
