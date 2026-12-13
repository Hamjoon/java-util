package com.cedarsoftware.util;

import com.cedarsoftware.util.StreamGobbler;
import org.junit.Test;
import static org.junit.Assert.*;

import java.io.ByteArrayInputStream;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;

/**
 * Tests for {@link StreamGobbler#getResult()}.
 */
public class StreamGobbler_getResult_1_SBDTest {

    @Test
    public void testGetResult() throws Exception {
        // ----- Scenario 1: non‑empty stream -----
        String expected = "line1\nline2\n";
        // The source data does NOT end with a newline; StreamGobbler adds one after each readLine()
        byte[] data = "line1\nline2".getBytes(StandardCharsets.UTF_8);
        InputStream in = new ByteArrayInputStream(data);
        StreamGobbler gobbler = new StreamGobbler(in);
        gobbler.start();          // start the background thread that reads the stream
        gobbler.join();           // wait for it to finish
        assertEquals("Result should contain all lines with a trailing newline", expected, gobbler.getResult());

        // ----- Scenario 2: empty stream -----
        InputStream empty = new ByteArrayInputStream(new byte[0]);
        StreamGobbler emptyGobbler = new StreamGobbler(empty);
        emptyGobbler.start();
        emptyGobbler.join();
        assertEquals("Result for an empty stream should be an empty string", "", emptyGobbler.getResult());
    }
}
