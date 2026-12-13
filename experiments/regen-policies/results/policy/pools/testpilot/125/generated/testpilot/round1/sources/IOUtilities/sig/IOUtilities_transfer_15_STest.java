package com.cedarsoftware.util;

import com.cedarsoftware.util.IOUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

import java.io.ByteArrayOutputStream;
import java.net.URLConnection;

/**
 * Tests for {@link IOUtilities#transfer(URLConnection, byte[])}.
 */
public class IOUtilities_transfer_15_STest {

    @Test
    public void testTransfer() throws Exception {
        // Arrange: mock a URLConnection and capture what is written to its OutputStream
        URLConnection mockConn = Mockito.mock(URLConnection.class);
        ByteArrayOutputStream capturedOut = new ByteArrayOutputStream();
        Mockito.when(mockConn.getOutputStream()).thenReturn(capturedOut);

        byte[] payload = new byte[] { 10, 20, 30, 40 };

        // Act: invoke the method under test
        IOUtilities.transfer(mockConn, payload);

        // Assert: the bytes written to the connection's OutputStream match the payload
        assertArrayEquals("The transferred bytes should be identical to the source array",
                payload, capturedOut.toByteArray());

        // Verify that the connection's getOutputStream() was called exactly once
        Mockito.verify(mockConn, Mockito.times(1)).getOutputStream();
    }
}
