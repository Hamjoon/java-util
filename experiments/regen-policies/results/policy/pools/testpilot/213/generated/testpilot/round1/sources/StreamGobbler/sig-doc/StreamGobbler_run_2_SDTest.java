package com.cedarsoftware.util;

import com.cedarsoftware.util.StreamGobbler;
import org.junit.Test;
import static org.junit.Assert.*;

import java.io.ByteArrayInputStream;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;

/**
 * Tests the {@link StreamGobbler#run()} method.
 */
public class StreamGobbler_run_2_SDTest {

    @Test
    public void testRun() throws Exception {
        // Arrange: create a known input stream
        String expected = "The quick brown fox jumps over the lazy dog.";
        InputStream source = new ByteArrayInputStream(expected.getBytes(StandardCharsets.UTF_8));

        // Act: instantiate the gobbler and invoke run directly
        StreamGobbler gobbler = new StreamGobbler(source);
        gobbler.run();

        // Assert: the gobbler must have captured the exact data
        assertEquals("StreamGobbler should capture the full input stream content",
                     expected, gobbler.getResult());
    }
}
