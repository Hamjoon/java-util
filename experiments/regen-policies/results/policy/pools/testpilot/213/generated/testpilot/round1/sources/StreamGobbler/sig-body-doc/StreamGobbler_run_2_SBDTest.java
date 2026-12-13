package com.cedarsoftware.util;

import com.cedarsoftware.util.StreamGobbler;
import org.junit.Test;
import static org.junit.Assert.*;

import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;

import org.mockito.Mockito;

/**
 * Tests the {@link StreamGobbler#run()} method.
 */
public class StreamGobbler_run_2_SBDTest {

    @Test
    public void testRun() throws Exception {
        // ----- Normal operation: verify that lines are collected with the system line separator -----
        String inputText = "first line\nsecond line";
        InputStream normalIn = new ByteArrayInputStream(inputText.getBytes(StandardCharsets.UTF_8));
        StreamGobbler normalGobbler = new StreamGobbler(normalIn);
        normalGobbler.run();

        String expected = "first line" + System.lineSeparator()
                        + "second line" + System.lineSeparator();
        assertEquals("Result should contain all lines terminated by the system line separator",
                     expected, normalGobbler.getResult());

        // ----- Error path: InputStream that throws IOException -----
        IOException ioException = new IOException("simulated I/O failure");
        InputStream failingIn = Mockito.mock(InputStream.class);
        // InputStreamReader ultimately calls read(byte[], int, int); make that throw.
        Mockito.when(failingIn.read(Mockito.any(byte[].class), Mockito.anyInt(), Mockito.anyInt()))
               .thenThrow(ioException);
        // Also make the single‑byte read method throw, just in case.
        Mockito.when(failingIn.read()).thenThrow(ioException);

        StreamGobbler failingGobbler = new StreamGobbler(failingIn);
        failingGobbler.run();

        assertEquals("When an IOException occurs, the result should be the exception message",
                     ioException.getMessage(), failingGobbler.getResult());
    }
}
