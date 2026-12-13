package com.cedarsoftware.util;

import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.nio.charset.StandardCharsets;

/**
 * Tests the {@link StreamGobbler#run()} method.
 *
 * The original test attempted to use a constructor that does not exist
 * (InputStream, OutputStream, StringBuilder).  The {@code StreamGobbler}
 * class only provides constructors that accept an {@code InputStream}
 * together with either an {@code OutputStream} or a {@code StringBuilder}.
 * This test now uses the two‑argument constructor that is available and
 * validates both the raw byte output and the textual representation.
 */
public class StreamGobbler_run_2_STest {

    @Test
    public void testRun() {
        // Prepare known input data
        byte[] input = "Test data for StreamGobbler".getBytes(StandardCharsets.UTF_8);
        ByteArrayInputStream is = new ByteArrayInputStream(input);
        ByteArrayOutputStream os = new ByteArrayOutputStream();

        // Create the gobbler with an InputStream and an OutputStream
        StreamGobbler gobbler = new StreamGobbler(is, os);

        // Execute the run method directly (no separate thread needed for the test)
        gobbler.run();

        // Verify that the OutputStream received exactly the same bytes
        assertArrayEquals("OutputStream should contain the same bytes as the input",
                input, os.toByteArray());

        // Verify that the textual content matches the input string
        String result = new String(os.toByteArray(), StandardCharsets.UTF_8);
        assertThat("OutputStream content should match the original string",
                result,
                Matchers.equalTo(new String(input, StandardCharsets.UTF_8)));
    }
}
