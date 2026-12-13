package com.cedarsoftware.util;

import com.cedarsoftware.util.StreamGobbler;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.nio.charset.StandardCharsets;

/**
 * Tests the {@link StreamGobbler#run()} method.
 */
public class StreamGobbler_run_2_STest {

    @Test
    public void testRun() {
        // Prepare known input data
        byte[] input = "Test data for StreamGobbler".getBytes(StandardCharsets.UTF_8);
        ByteArrayInputStream is = new ByteArrayInputStream(input);
        ByteArrayOutputStream os = new ByteArrayOutputStream();
        StringBuilder sb = new StringBuilder();

        // Create the gobbler with both an OutputStream and a StringBuilder
        StreamGobbler gobbler = new StreamGobbler(is, os, sb);

        // Execute the run method directly (no separate thread needed for the test)
        gobbler.run();

        // Verify that the OutputStream received exactly the same bytes
        assertArrayEquals("OutputStream should contain the same bytes as the input",
                input, os.toByteArray());

        // Verify that the StringBuilder captured the same textual content
        assertThat("StringBuilder should contain the same string as the input",
                sb.toString(),
                Matchers.equalTo(new String(input, StandardCharsets.UTF_8)));
    }
}
