package com.cedarsoftware.util;

import com.cedarsoftware.util.StreamGobbler;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

import java.io.ByteArrayInputStream;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;

/**
 * Tests the {@link StreamGobbler#getResult()} method.
 */
public class StreamGobbler_getResult_1_STest {

    @Test
    public void testGetResult() throws Exception {
        // ----- Scenario 1: InputStream contains data -----
        String expected = "Line1\nLine2\r\nEnd";
        InputStream dataStream = new ByteArrayInputStream(expected.getBytes(StandardCharsets.UTF_8));

        // StreamGobbler reads the stream; we invoke run() directly to avoid thread timing issues.
        StreamGobbler gobbler = new StreamGobbler(dataStream);
        gobbler.run();

        // Verify that the captured result matches the original data.
        assertThat("Result should contain the exact data read from the stream",
                gobbler.getResult(), Matchers.equalTo(expected));

        // ----- Scenario 2: InputStream is empty -----
        InputStream emptyStream = new ByteArrayInputStream(new byte[0]);
        StreamGobbler emptyGobbler = new StreamGobbler(emptyStream);
        emptyGobbler.run();

        // An empty stream should yield an empty string.
        assertThat("Result should be empty for an empty input stream",
                emptyGobbler.getResult(), Matchers.equalTo(""));
    }
}
