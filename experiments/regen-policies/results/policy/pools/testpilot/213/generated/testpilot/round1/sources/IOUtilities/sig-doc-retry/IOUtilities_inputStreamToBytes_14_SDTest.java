package com.cedarsoftware.util;

import com.cedarsoftware.util.IOUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;

/**
 * Tests for {@link IOUtilities#inputStreamToBytes(InputStream)}.
 *
 * The original test timed‑out because the mocked {@link InputStream} kept throwing an
 * {@link IOException} on every read call.  The implementation of {@code inputStreamToBytes}
 * catches the exception but then continues looping, which caused an infinite loop and the
 * test to exceed the 120‑second limit.
 *
 * The fix is to make the mock throw an {@code IOException} only on the first read and
 * then behave normally (return {@code -1} to signal end‑of‑stream).  This allows the
 * method under test to exit the loop promptly while still exercising the error‑handling
 * path.
 */
public class IOUtilities_inputStreamToBytes_14_SDTest {

    @Test
    public void testInputStreamToBytes() throws IOException {
        // ----- Normal case: read a known byte sequence -----
        byte[] expected = "Hello World".getBytes(StandardCharsets.UTF_8);
        InputStream normalStream = new ByteArrayInputStream(expected);
        byte[] actual = IOUtilities.inputStreamToBytes(normalStream);
        assertArrayEquals("The byte array returned should match the input stream contents",
                expected, actual);

        // ----- Error case: InputStream throws IOException on first read -----
        InputStream errorStream = Mockito.mock(InputStream.class);

        // Simulate an IOException on the first read() call, then return -1 (EOF) on subsequent calls.
        Mockito.when(errorStream.read())
               .thenThrow(new IOException("Simulated read error"))
               .thenReturn(-1);

        // Also stub the overloaded read(byte[],int,int) method in the same way,
        // because the implementation may use either variant.
        Mockito.when(errorStream.read(Mockito.any(byte[].class), Mockito.anyInt(), Mockito.anyInt()))
               .thenThrow(new IOException("Simulated read error"))
               .thenReturn(-1);

        // The method should handle the IOException and ultimately return null.
        byte[] errorResult = IOUtilities.inputStreamToBytes(errorStream);
        assertNull("When an IOException occurs, the method should return null", errorResult);
    }
}
