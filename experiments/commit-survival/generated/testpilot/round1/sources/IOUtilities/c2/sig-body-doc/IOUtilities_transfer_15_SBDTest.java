package com.cedarsoftware.util;

import com.cedarsoftware.util.IOUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

import java.io.OutputStream;
import java.net.URLConnection;

/**
 * Tests for {@link IOUtilities#transfer(URLConnection, byte[])}.
 */
public class IOUtilities_transfer_15_SBDTest {

    @Test
    public void testTransfer() throws Exception {
        // Arrange
        byte[] payload = new byte[] { 10, 20, 30, 40 };
        URLConnection mockConn = Mockito.mock(URLConnection.class);
        OutputStream mockOut = Mockito.mock(OutputStream.class);
        Mockito.when(mockConn.getOutputStream()).thenReturn(mockOut);

        // Act
        IOUtilities.transfer(mockConn, payload);

        // Assert
        // Verify that the exact byte array was written to the output stream
        Mockito.verify(mockOut).write(payload);
        // Verify that the output stream was closed (try‑with‑resources)
        Mockito.verify(mockOut).close();
        // No other interactions should have occurred
        Mockito.verifyNoMoreInteractions(mockOut, mockConn);
    }
}
