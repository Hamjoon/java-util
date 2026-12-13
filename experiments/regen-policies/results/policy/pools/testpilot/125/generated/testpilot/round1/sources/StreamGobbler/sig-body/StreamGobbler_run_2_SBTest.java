package com.cedarsoftware.util;

import com.cedarsoftware.util.StreamGobbler;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.lang.reflect.Field;
import java.nio.charset.StandardCharsets;

/**
 * Tests the {@link StreamGobbler#run()} method.
 */
public class StreamGobbler_run_2_SBTest {

    @Test
    public void testRun() throws Exception {
        // ---------- Normal operation ----------
        String source = "first line\nsecond line";
        InputStream normal = new ByteArrayInputStream(source.getBytes(StandardCharsets.UTF_8));
        StreamGobbler gobbler = new StreamGobbler(normal);
        gobbler.run();

        // Build the expected string (each line followed by the platform line separator)
        String expected = "first line" + System.lineSeparator()
                        + "second line" + System.lineSeparator();

        // Access the private _result field via reflection
        Field resultField = StreamGobbler.class.getDeclaredField("_result");
        resultField.setAccessible(true);
        String actual = (String) resultField.get(gobbler);

        assertEquals("The gobbler should capture all lines with line separators", expected, actual);

        // ---------- IOException handling ----------
        // Mock an InputStream that throws IOException on any read operation
        InputStream broken = Mockito.mock(InputStream.class);
        Mockito.when(broken.read(Mockito.any(byte[].class), Mockito.anyInt(), Mockito.anyInt()))
               .thenThrow(new IOException("forced error"));

        StreamGobbler errorGobbler = new StreamGobbler(broken);
        errorGobbler.run();

        String errorResult = (String) resultField.get(errorGobbler);
        assertEquals("When an IOException occurs, the result should be the exception message",
                     "forced error", errorResult);
    }
}
