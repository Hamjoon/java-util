package com.cedarsoftware.util;

import com.cedarsoftware.util.IOUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.io.InputStream;

/**
 * Tests for {@link IOUtilities#transfer(InputStream, byte[])}.
 */
public class IOUtilities_transfer_6_SBDTest {

    @Test
    public void testTransfer() throws IOException {
        // ----- Successful transfer -------------------------------------------------
        byte[] expected = new byte[] {10, 20, 30, 40, 50};
        InputStream goodStream = new ByteArrayInputStream(expected.clone());

        byte[] buffer = new byte[expected.length];
        IOUtilities.transfer(goodStream, buffer);
        assertArrayEquals("All bytes should be transferred correctly", expected, buffer);

        // ----- Failure when stream ends early --------------------------------------
        // InputStream that provides only the first three bytes, then signals EOF.
        InputStream shortStream = new InputStream() {
            private final byte[] data = new byte[] {1, 2, 3};
            private int pos = 0;

            @Override
            public int read() throws IOException {
                return (pos < data.length) ? (data[pos++] & 0xFF) : -1;
            }

            @Override
            public int read(byte[] b, int off, int len) throws IOException {
                if (pos >= data.length) {
                    return -1; // EOF
                }
                int toCopy = Math.min(len, data.length - pos);
                System.arraycopy(data, pos, b, off, toCopy);
                pos += toCopy;
                return toCopy;
            }
        };

        byte[] tooBigBuffer = new byte[5]; // request more bytes than the stream can provide
        try {
            IOUtilities.transfer(shortStream, tooBigBuffer);
            fail("Expected IOException because not all bytes could be transferred");
        } catch (IOException e) {
            assertEquals("Retry:  Not all bytes were transferred correctly.", e.getMessage());
        }
    }
}
