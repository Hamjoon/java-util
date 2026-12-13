package com.cedarsoftware.util;

import com.cedarsoftware.util.StreamGobbler;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

import java.io.ByteArrayInputStream;
import java.nio.charset.StandardCharsets;

/**
 * Tests the {@link StreamGobbler#getResult()} method.
 */
public class StreamGobbler_getResult_1_SBTest {

    @Test
    public void testGetResult() throws Exception {
        // Prepare a known input stream (two lines, using LF as line separator)
        String input = "line1\nline2";
        ByteArrayInputStream bais = new ByteArrayInputStream(input.getBytes(StandardCharsets.UTF_8));

        // Create the gobbler – the second argument is an arbitrary type label used by the implementation.
        StreamGobbler gobbler = new StreamGobbler(bais, "TEST");

        // Before the gobbler runs, the result should be empty.
        assertThat(gobbler.getResult(), Matchers.emptyString());

        // Run the gobbler in its own thread and wait for it to finish.
        gobbler.start();
        gobbler.join();

        // The implementation appends a platform‑specific line separator after each line it reads.
        String expected = "line1" + System.lineSeparator() + "line2" + System.lineSeparator();

        // Verify that getResult() returns exactly the captured output.
        assertEquals(expected, gobbler.getResult());
    }
}
