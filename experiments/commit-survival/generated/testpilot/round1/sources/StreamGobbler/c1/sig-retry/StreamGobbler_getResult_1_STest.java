package com.cedarsoftware.util;

import com.cedarsoftware.util.StreamGobbler;
import org.junit.Test;
import static org.junit.Assert.*;

import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.nio.charset.StandardCharsets;

/**
 * Tests the {@link StreamGobbler#getResult()} method.
 */
public class StreamGobbler_getResult_1_STest {

    @Test
    public void testGetResult() throws IOException {
        // Arrange: a known string that will be read by the gobbler
        String expected = "The quick brown fox jumps over the lazy dog.";
        ByteArrayInputStream input = new ByteArrayInputStream(expected.getBytes(StandardCharsets.UTF_8));

        // Act: create the gobbler, run it synchronously and obtain the result
        StreamGobbler gobbler = new StreamGobbler(input);
        gobbler.run();                     // run directly – no separate thread needed for the test
        String actual = gobbler.getResult();

        // Assert: the captured result must match the original input (ignoring any trailing whitespace)
        assertEquals("StreamGobbler should return the exact data read from the InputStream",
                     expected, actual.trim());
    }
}
