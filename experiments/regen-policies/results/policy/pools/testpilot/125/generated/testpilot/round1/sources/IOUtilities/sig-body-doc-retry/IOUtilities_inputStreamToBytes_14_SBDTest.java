package com.cedarsoftware.util;

import com.cedarsoftware.util.IOUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;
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
    public void testInputStreamToBytes() throws Exception {
        // ----- Happy path: a normal InputStream should be fully read into a byte array -----
        byte[] expected = "Hello World".getBytes(StandardCharsets.UTF_8);
        InputStream goodStream = new ByteArrayInputStream(expected);

        byte[] actual = IOUtilities.inputStreamToBytes(goodStream);
        assertArrayEquals("The byte array returned should match the stream contents", expected, actual);

        // ----- Error path: an InputStream that throws an IOException should cause null to be returned -----
        InputStream badStream = Mockito.mock(InputStream.class);

        // Simulate a failure on any read operation used by the utility method.
        // The utility may call either read(byte[]) or read(byte[],int,int); stub both.
        IOException forced = new IOException("forced failure");
        Mockito.when(badStream.read(Mockito.any(byte[].class), Mockito.anyInt(), Mockito.anyInt()))
               .thenThrow(forced);
        Mockito.when(badStream.read(Mockito.any(byte[].class)))
               .thenThrow(forced);
        // Also stub the single‑byte read, just in case the implementation falls back to it.
        Mockito.when(badStream.read()).thenThrow(forced);

        byte[] errorResult = IOUtilities.inputStreamToBytes(badStream);
        assertNull("When an IOException occurs the method should return null", errorResult);
    }
}
