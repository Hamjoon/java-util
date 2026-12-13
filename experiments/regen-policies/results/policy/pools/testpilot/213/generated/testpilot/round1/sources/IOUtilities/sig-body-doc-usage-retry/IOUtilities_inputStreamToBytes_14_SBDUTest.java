package com.cedarsoftware.util;

import com.cedarsoftware.util.IOUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import java.io.ByteArrayInputStream;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.io.IOException;

/**
 * Fixed test for {@link IOUtilities#inputStreamToBytes(InputStream)}.
 *
 * The original test timed‑out because the mocked {@link InputStream} only
 * stubbed the {@code read(byte[],int,int)} method.  The implementation of
 * {@code inputStreamToBytes} uses the no‑arg {@code read()} method, which
 * therefore returned {@code 0} (the default Mockito behaviour) and caused an
 * infinite loop.  This version supplies a concrete {@code InputStream}
 * implementation that throws an {@link IOException} on every read operation,
 * ensuring the method under test returns {@code null} promptly.
 */
public class IOUtilities_inputStreamToBytes_14_SBDUTest {

    @Test
    public void testInputStreamToBytes() throws IOException {
        // ----- Normal operation -----
        byte[] expected = "Hello World".getBytes(StandardCharsets.UTF_8);
        InputStream normal = new ByteArrayInputStream(expected);
        byte[] actual = IOUtilities.inputStreamToBytes(normal);
        assertArrayEquals(
                "The byte array returned should match the input stream contents",
                expected,
                actual);

        // ----- Exceptional operation (stream throws) -----
        InputStream faulty = new InputStream() {
            @Override
            public int read() throws IOException {
                throw new IOException("forced IO error");
            }

            @Override
            public int read(byte[] b, int off, int len) throws IOException {
                throw new IOException("forced IO error");
            }
        };

        // The utility method catches the exception and returns null
        byte[] result = IOUtilities.inputStreamToBytes(faulty);
        assertNull(
                "When an exception occurs while reading, the method should return null",
                result);
    }
}
