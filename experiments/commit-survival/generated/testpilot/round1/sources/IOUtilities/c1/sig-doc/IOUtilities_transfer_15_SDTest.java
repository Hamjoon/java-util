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
public class IOUtilities_transfer_15_SDTest {

    @Test
    public void testTransfer() throws Exception {
        // Arrange: prepare data and a mocked URLConnection
        byte[] payload = "Test payload for IOUtilities.transfer".getBytes("UTF-8");
        URLConnection mockConn = Mockito.mock(URLConnection.class);
        ByteArrayOutputStream capturedOut = new ByteArrayOutputStream();

        // Stub getOutputStream() to return our capture stream
        Mockito.when(mockConn.getOutputStream()).thenReturn(capturedOut);

        // Act: invoke the method under test
        IOUtilities.transfer(mockConn, payload);

        // Assert: the bytes written to the stream match the input payload
        assertArrayEquals("The bytes written to the connection's OutputStream must match the supplied payload",
                payload, capturedOut.toByteArray());

        // Verify that the connection was prepared for output
        Mockito.verify(mockConn).setDoOutput(true);
        // Verify that getOutputStream() was actually called
        Mockito.verify(mockConn).getOutputStream();
    }
}
