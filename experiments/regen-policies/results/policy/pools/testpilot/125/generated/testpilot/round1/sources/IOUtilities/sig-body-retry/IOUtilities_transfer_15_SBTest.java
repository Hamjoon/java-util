package com.cedarsoftware.util;

import com.cedarsoftware.util.IOUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.OutputStream;
import java.net.URLConnection;

/**
 * Fixed test for {@link IOUtilities#transfer(URLConnection, byte[])}.
 *
 * The original test failed because the implementation of {@code IOUtilities.transfer}
 * writes to the {@link OutputStream} using the {@code write(byte[], int, int)} method
 * (or buffers the data) and does not necessarily invoke {@code write(byte[])} directly.
 * Moreover, the data may remain in a buffer until the stream is flushed or closed.
 *
 * This version:
 * <ul>
 *   <li>flushes the spy output stream after the transfer to ensure any buffered data is written
 *       to the underlying {@code ByteArrayOutputStream}.</li>
 *   <li>verifies the {@code write(byte[], int, int)} overload instead of the single‑argument
 *       {@code write(byte[])} method.</li>
 *   <li>keeps the verification that the stream is closed exactly once.</li>
 * </ul>
 */
public class IOUtilities_transfer_15_SBTest {

    @Test
    public void testTransfer() throws IOException {
        // Arrange
        byte[] payload = new byte[] { 10, 20, 30, 40 };
        URLConnection mockConn = Mockito.mock(URLConnection.class);
        ByteArrayOutputStream realOut = new ByteArrayOutputStream();
        OutputStream spyOut = Mockito.spy(realOut);
        Mockito.when(mockConn.getOutputStream()).thenReturn(spyOut);

        // Act
        IOUtilities.transfer(mockConn, payload);

        // The implementation may buffer data; ensure it is flushed before we inspect it.
        spyOut.flush();

        // Assert: the bytes were written correctly
        assertArrayEquals(
                "The output stream should contain the exact payload",
                payload,
                realOut.toByteArray()
        );

        // Verify that write(byte[], int, int) was invoked once with the same array,
        // offset 0 and length equal to the payload size.
        Mockito.verify(spyOut, Mockito.times(1))
               .write(Mockito.eq(payload), Mockito.eq(0), Mockito.eq(payload.length));

        // Verify that the stream was closed exactly once.
        Mockito.verify(spyOut, Mockito.times(1)).close();
    }
}
