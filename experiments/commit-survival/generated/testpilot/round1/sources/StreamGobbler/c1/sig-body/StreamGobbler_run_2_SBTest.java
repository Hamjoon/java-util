package com.cedarsoftware.util;

import com.cedarsoftware.util.StreamGobbler;
import org.junit.Test;
import static org.junit.Assert.*;

import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;

/**
 * Tests the {@link StreamGobbler#run()} method.
 */
public class StreamGobbler_run_2_SBTest {

    @Test
    public void testRun() {
        // ----- Normal operation: read two lines and verify the result contains the system line separator -----
        String source = "first line\nsecond line";
        ByteArrayInputStream normalIn = new ByteArrayInputStream(source.getBytes(StandardCharsets.UTF_8));
        StreamGobbler normalGobbler = new StreamGobbler(normalIn);
        normalGobbler.run();

        String sep = System.getProperty("line.separator");
        String expected = "first line" + sep + "second line" + sep;
        assertEquals("The gobbler should concatenate lines with the system line separator",
                     expected, normalGobbler.getResult());

        // ----- Error path: InputStream that throws IOException on read -----
        InputStream throwingIn = new InputStream() {
            @Override
            public int read() throws IOException {
                throw new IOException("boom");
            }
        };
        StreamGobbler errorGobbler = new StreamGobbler(throwingIn);
        errorGobbler.run();

        assertEquals("When an IOException occurs the result should be the exception message",
                     "boom", errorGobbler.getResult());
    }
}
