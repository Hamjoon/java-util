package com.cedarsoftware.util;

import com.cedarsoftware.util.IOUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;

/**
 * Tests for {@link IOUtilities#inputStreamToBytes(InputStream)}.
 */
public class IOUtilities_inputStreamToBytes_14_SBDTest {

    @Test
    public void testInputStreamToBytes() throws IOException {
        // ----- Normal case: a well‑behaved InputStream -----
        byte[] expected = "Hello World".getBytes(StandardCharsets.UTF_8);
        InputStream good = new ByteArrayInputStream(expected);
        byte[] actual = IOUtilities.inputStreamToBytes(good);
        assertArrayEquals("The byte array returned should match the input stream contents", expected, actual);

        // ----- Error case: InputStream that throws IOException -----
        InputStream bad = Mockito.mock(InputStream.class);
        // Simulate a failure during the read(byte[],int,int) call used by the utility.
        Mockito.when(bad.read(Mockito.any(byte[].class), Mockito.anyInt(), Mockito.anyInt()))
               .thenThrow(new IOException("forced failure"));
        // Any other read overload can also throw to be safe.
        Mockito.when(bad.read()).thenThrow(new IOException("forced failure"));

        byte[] errorResult = IOUtilities.inputStreamToBytes(bad);
        assertNull("When an exception occurs the method should return null", errorResult);
    }
}
