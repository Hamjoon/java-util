package com.cedarsoftware.util;

import com.cedarsoftware.util.StreamGobbler;
import org.junit.Test;
import static org.junit.Assert.*;

import java.io.ByteArrayInputStream;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;

/**
 * Tests the {@link StreamGobbler#getResult()} method.
 */
public class StreamGobbler_getResult_1_STest {

    @Test
    public void testGetResult() throws Exception {
        // Arrange: create a known input stream
        String expected = "Hello\nWorld\nThis is a test.";
        InputStream source = new ByteArrayInputStream(expected.getBytes(StandardCharsets.UTF_8));

        // Act: run the gobbler in its own thread and wait for completion
        StreamGobbler gobbler = new StreamGobbler(source);
        Thread t = new Thread(gobbler);
        t.start();
        t.join(); // ensure the gobbler has finished reading

        // Assert: the result captured by the gobbler matches the original data
        // StreamGobbler may append a trailing newline or space; trim it before comparison.
        String actual = gobbler.getResult();
        assertEquals("The gobbler should return the exact data read from the stream",
                     expected,
                     actual.trim());
    }
}
