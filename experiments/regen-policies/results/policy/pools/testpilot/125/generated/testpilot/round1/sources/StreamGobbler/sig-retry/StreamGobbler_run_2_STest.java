package com.cedarsoftware.util;

import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

import java.io.ByteArrayInputStream;
import java.nio.charset.StandardCharsets;

/**
 * Tests the {@link StreamGobbler#run()} method.
 */
public class StreamGobbler_run_2_STest {

    @Test
    public void testRun() {
        // Prepare a known input string (including line separators)
        String input = "First line\nSecond line\nThird line\n";

        // Create an InputStream that supplies the data
        ByteArrayInputStream in = new ByteArrayInputStream(input.getBytes(StandardCharsets.UTF_8));

        // Construct the StreamGobbler with the InputStream only (the only available constructor)
        StreamGobbler gobbler = new StreamGobbler(in);

        // Execute the run method (the method under test)
        gobbler.run();

        // Retrieve the captured output from the gobbler
        String captured = gobbler.getResult();

        // Verify that the gobbler faithfully reproduced the input data
        assertThat(captured, Matchers.equalTo(input));
    }
}
