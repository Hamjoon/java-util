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
    public void testRun() throws Exception {
        // ----- Normal operation: verify that lines are read and line separators are appended -----
        String original = "first line\nsecond line";
        ByteArrayInputStream normalInput = new ByteArrayInputStream(original.getBytes(StandardCharsets.UTF_8));

        StreamGobbler normalGobbler = new StreamGobbler(normalInput);
        normalGobbler.run();

        // Expected result: each line followed by the system line separator
        String expected = "first line" + System.lineSeparator()
                        + "second line" + System.lineSeparator();

        // StreamGobbler provides a getter for the captured result
        assertEquals("The captured output does not match the expected value.", expected, normalGobbler.getResult());

        // ----- Error handling: simulate an IOException and verify that the exception message is stored -----
        InputStream errorInput = new InputStream() {
            @Override
            public int read() throws IOException {
                throw new IOException("simulated read error");
            }
        };

        StreamGobbler errorGobbler = new StreamGobbler(errorInput);
        errorGobbler.run();

        assertEquals("The result should contain the IOException message.", "simulated read error", errorGobbler.getResult());
    }
}
