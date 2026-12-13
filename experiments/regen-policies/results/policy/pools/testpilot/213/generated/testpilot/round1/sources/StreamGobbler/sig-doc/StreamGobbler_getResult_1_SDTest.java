package com.cedarsoftware.util;

import com.cedarsoftware.util.StreamGobbler;
import org.junit.Test;
import static org.junit.Assert.*;

import java.io.ByteArrayInputStream;
import java.nio.charset.StandardCharsets;

/**
 * Tests the {@link StreamGobbler#getResult()} method.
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

        // Assert: the result captured by the gobbler matches the original data
        String actual = gobbler.getResult();
        assertEquals("The gobbler should return the exact data read from the stream", expected, actual);
    }
}
