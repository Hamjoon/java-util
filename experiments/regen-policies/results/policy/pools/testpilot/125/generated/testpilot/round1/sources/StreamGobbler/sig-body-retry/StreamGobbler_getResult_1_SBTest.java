package com.cedarsoftware.util;

import org.junit.Test;
import static org.junit.Assert.*;

import java.io.ByteArrayInputStream;
import java.nio.charset.StandardCharsets;

/**
 * Tests the {@link StreamGobbler#getResult()} method.
 */
public class StreamGobbler_getResult_1_SBTest {

    @Test
    public void testGetResult() throws Exception {
        // Arrange: create a known input stream
        String expected = "Hello World from StreamGobbler!";
        ByteArrayInputStream in = new ByteArrayInputStream(expected.getBytes(StandardCharsets.UTF_8));

        // Act: gobble the stream in a separate thread and wait for completion
        StreamGobbler gobbler = new StreamGobbler(in);
        Thread thread = new Thread(gobbler); // StreamGobbler implements Runnable
        thread.start();                      // start the internal thread that reads the stream
        thread.join();                       // wait for the thread to finish

        // Assert: the result captured by the gobbler matches the original data
        String actual = gobbler.getResult();
        assertEquals("The gobbler should return the exact data read from the stream", expected, actual);
    }
}
