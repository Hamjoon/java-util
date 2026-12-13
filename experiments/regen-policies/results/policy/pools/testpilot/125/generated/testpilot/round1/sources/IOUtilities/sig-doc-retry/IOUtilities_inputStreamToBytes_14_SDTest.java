package com.cedarsoftware.util;

import com.cedarsoftware.util.IOUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.io.InputStream;

/**
 * Fixed test for {@link IOUtilities#inputStreamToBytes(InputStream)}.
 *
 * The original test timed‑out because the mocked {@link InputStream} only
 * stubbed the {@code read(byte[],int,int)} method.  The implementation of
 * {@code inputStreamToBytes} also invokes the single‑byte {@code read()}
 * method, which, when not stubbed, returns {@code 0} indefinitely, causing
 * an infinite loop and the 120‑second timeout.
 *
 * This version stubs both {@code read()} and {@code read(byte[],int,int)}
 * to throw an {@link IOException}, ensuring the method returns {@code null}
 * promptly.
 */
public class IOUtilities_inputStreamToBytes_14_SDTest {

    @Test
    public void testInputStreamToBytes() throws IOException {
        // ----- Normal case: read a known byte sequence -----
        byte[] expected = new byte[] {10, 20, 30, 40, 50};
        InputStream normal = new ByteArrayInputStream(expected);
        byte[] actual = IOUtilities.inputStreamToBytes(normal);
        assertArrayEquals("The byte array returned should match the input stream contents",
                expected, actual);

        // ----- Error case: InputStream throws IOException -----
        InputStream faulty = Mockito.mock(InputStream.class);

        // Simulate an IOException on any read attempt (both overloads)
        Mockito.when(faulty.read(Mockito.any(byte[].class), Mockito.anyInt(), Mockito.anyInt()))
               .thenThrow(new IOException("forced failure"));
        Mockito.when(faulty.read())
               .thenThrow(new IOException("forced failure"));

        // The utility should catch the exception and return null
        byte[] errorResult = IOUtilities.inputStreamToBytes(faulty);
        assertNull("When an IOException occurs, the method should return null", errorResult);
    }
}
