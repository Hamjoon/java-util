package com.cedarsoftware.util;

import com.cedarsoftware.util.StreamGobbler;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;

/**
 * Tests the {@link StreamGobbler#run()} method.
 */
public class StreamGobbler_run_2_STest {

    @Test
    public void testRun() {
        // Prepare a known input string (including line separators)
        String input = "First line\nSecond line\nThird line\n";

        // Create an InputStream that supplies the data and a ByteArrayOutputStream to capture it
        InputStream in = new ByteArrayInputStream(input.getBytes(StandardCharsets.UTF_8));
        ByteArrayOutputStream out = new ByteArrayOutputStream();

        // Construct the StreamGobbler with the streams
        StreamGobbler gobbler = new StreamGobbler(in, out);

        // Execute the run method (the method under test)
        gobbler.run();

        // Convert the captured output back to a String
        String captured = out.toString(StandardCharsets.UTF_8);

        // Verify that the gobbler faithfully reproduced the input data
        assertThat(captured, Matchers.equalTo(input));
    }
}
