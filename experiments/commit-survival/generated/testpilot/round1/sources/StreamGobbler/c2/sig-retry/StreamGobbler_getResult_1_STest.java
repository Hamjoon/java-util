package com.cedarsoftware.util;

import com.cedarsoftware.util.StreamGobbler;
import org.junit.Test;
import static org.junit.Assert.*;

import java.io.ByteArrayInputStream;
import java.nio.charset.StandardCharsets;

/**
 * Tests the {@link StreamGobbler#getResult()} method.
 */
public class StreamGobbler_getResult_1_STest {

    @Test
    public void testGetResult() throws Exception {
        // ----- Test with non‑empty input -----
        String expected = "Hello\nWorld";
        ByteArrayInputStream source = new ByteArrayInputStream(expected.getBytes(StandardCharsets.UTF_8));

        StreamGobbler gobbler = new StreamGobbler(source);
        Thread t1 = new Thread(gobbler);   // StreamGobbler implements Runnable
        t1.start();                        // start the internal thread that reads the stream
        t1.join();                         // wait for it to finish

        assertEquals("The gobbler should return the exact data read from the stream",
                     expected, gobbler.getResult());

        // ----- Test with empty input -----
        ByteArrayInputStream emptySource = new ByteArrayInputStream(new byte[0]);
        StreamGobbler emptyGobbler = new StreamGobbler(emptySource);
        Thread t2 = new Thread(emptyGobbler);
        t2.start();
        t2.join();

        assertEquals("An empty stream should result in an empty string",
                     "", emptyGobbler.getResult());
    }
}
