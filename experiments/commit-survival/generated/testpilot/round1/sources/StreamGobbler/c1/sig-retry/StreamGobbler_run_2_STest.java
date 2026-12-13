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
 *
 * The original test attempted to use a constructor that does not exist in the
 * current version of {@code StreamGobbler}.  The class only provides constructors
 * that accept an {@code InputStream} together with either an {@code OutputStream}
 * or a {@code StringBuilder}.  This test has been rewritten to use those
 * constructors, creating two separate gobblers (one for the {@code OutputStream}
 * and one for the {@code StringBuilder}) that both read from identical input
 * data.
 */
public class StreamGobbler_run_2_STest {

    @Test
    public void testRun() {
        // Prepare known input data
        byte[] input = "Test data for StreamGobbler".getBytes(StandardCharsets.UTF_8);

        // --------------------------------------------------------------------
        // 1) Verify that the gobbler correctly writes to an OutputStream
        // --------------------------------------------------------------------
        ByteArrayInputStream isForOs = new ByteArrayInputStream(input);
        ByteArrayOutputStream os = new ByteArrayOutputStream();

        // Constructor that accepts InputStream and OutputStream
        StreamGobbler gobblerToOs = new StreamGobbler(isForOs, os);
        gobblerToOs.run();

        // Verify that the OutputStream received exactly the same bytes
        assertArrayEquals(
                "OutputStream should contain the same bytes as the input",
                input,
                os.toByteArray()
        );

        // --------------------------------------------------------------------
        // 2) Verify that the gobbler correctly captures text in a StringBuilder
        // --------------------------------------------------------------------
        ByteArrayInputStream isForSb = new ByteArrayInputStream(input);
        StringBuilder sb = new StringBuilder();

        // Constructor that accepts InputStream and StringBuilder
        StreamGobbler gobblerToSb = new StreamGobbler(isForSb, sb);
        gobblerToSb.run();

        // Verify that the StringBuilder captured the same textual content
        assertThat(
                "StringBuilder should contain the same string as the input",
                sb.toString(),
                Matchers.equalTo(new String(input, StandardCharsets.UTF_8))
        );
    }
}
