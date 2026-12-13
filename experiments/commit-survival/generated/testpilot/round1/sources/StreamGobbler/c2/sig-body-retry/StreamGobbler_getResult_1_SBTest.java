package com.cedarsoftware.util;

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

        // Create the StreamGobbler – the constructor only requires the InputStream.
        StreamGobbler gobbler = new StreamGobbler(input);

        // Run the gobbler in its own thread (the class itself implements Runnable).
        Thread t = new Thread(gobbler);
        t.start();
        t.join();

        // Verify that getResult() returns exactly what was read.
        String actual = gobbler.getResult();
        assertEquals("The gobbler should return the exact stream contents", expected, actual);
    }
}
