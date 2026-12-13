package com.cedarsoftware.util;

import com.cedarsoftware.util.IOUtilities;
import org.junit.Test;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.net.URLConnection;

import static org.junit.Assert.*;
import static org.mockito.Mockito.*;

public class IOUtilities_transfer_15_SUTest {

    @Test
    public void testTransfer() throws IOException {
        // Arrange: the data that should be transferred
        byte[] expected = "The quick brown fox jumps over the lazy dog".getBytes("UTF-8");
        // a temporary buffer used by the transfer method
        byte[] buffer = new byte[expected.length];

        // Mock a URLConnection that provides both an InputStream (source) and an OutputStream (sink)
        URLConnection mockConn = mock(URLConnection.class);
        when(mockConn.getInputStream()).thenReturn(new ByteArrayInputStream(expected));

        ByteArrayOutputStream capturedOut = new ByteArrayOutputStream();
        when(mockConn.getOutputStream()).thenReturn(capturedOut);

        // Act: invoke the method under test
        IOUtilities.transfer(mockConn, buffer);

        // Assert: the data written to the connection's OutputStream matches the source data
        assertArrayEquals("The transferred bytes should match the source data",
                expected, capturedOut.toByteArray());

        // Verify that the connection's streams were accessed exactly once each
        verify(mockConn, times(1)).getInputStream();
        verify(mockConn, times(1)).getOutputStream();
    }
}
