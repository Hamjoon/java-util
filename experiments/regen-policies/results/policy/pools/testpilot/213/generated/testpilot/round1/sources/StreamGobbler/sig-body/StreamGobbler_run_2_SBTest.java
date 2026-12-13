package com.cedarsoftware.util;

import com.cedarsoftware.util.StreamGobbler;
import org.junit.Test;

import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.nio.charset.StandardCharsets;

import static org.junit.Assert.*;

public class StreamGobbler_run_2_SBTest {

    /**
     * Tests that {@link StreamGobbler#run()} correctly reads all lines from the supplied
     * {@link InputStream} and stores them (including the platform line separator) in the
     * internal result field. It also verifies that an {@link IOException} thrown while reading
     * is captured and its message stored as the result.
     */
    @Test
    public void testRun() throws Exception {
        // ---------- Normal successful read ----------
        String input = "first line\nsecond line";
        ByteArrayInputStream normalStream = new ByteArrayInputStream(
                input.getBytes(StandardCharsets.UTF_8));

        // Construct the gobbler – most implementations expose a constructor that takes the stream.
        StreamGobbler normalGobbler = new StreamGobbler(normalStream);
        normalGobbler.run();

        // Expected result: each line followed by the system line separator.
        String expected = "first line" + System.lineSeparator()
                        + "second line" + System.lineSeparator();

        assertEquals("Result should contain all lines with line separators",
                expected, getResult(normalGobbler));

        // ---------- IOException handling ----------
        InputStream badStream = new InputStream() {
            @Override
            public int read() throws IOException {
                throw new IOException("forced error");
            }
        };

        StreamGobbler errorGobbler = new StreamGobbler(badStream);
        errorGobbler.run();

        assertEquals("When an IOException occurs the message should be stored as the result",
                "forced error", getResult(errorGobbler));
    }

    /**
     * Retrieves the result string from a {@link StreamGobbler} instance.
     * Tries to call a public {@code getResult()} method first; if it does not exist,
     * falls back to accessing the private {@code _result} field via reflection.
     */
    private static String getResult(StreamGobbler gobbler) throws Exception {
        // Prefer a public accessor if it exists.
        try {
            Method accessor = StreamGobbler.class.getMethod("getResult");
            return (String) accessor.invoke(gobbler);
        } catch (NoSuchMethodException ignored) {
            // No public accessor – use reflection on the private field.
        }

        Field resultField = StreamGobbler.class.getDeclaredField("_result");
        resultField.setAccessible(true);
        return (String) resultField.get(gobbler);
    }
}
