package com.cedarsoftware.util;

import com.cedarsoftware.util.IOUtilities;
import org.junit.Test;
import java.io.ByteArrayOutputStream;
import java.io.OutputStream;
import java.net.URLConnection;
import static org.junit.Assert.*;
import static org.mockito.Mockito.*;

public class IOUtilities_transfer_15_SBDUTest {

    @Test
    public void testTransfer() throws Exception {
        // Arrange: sample data to transfer
        byte[] payload = "The quick brown fox jumps over the lazy dog".getBytes("UTF-8");

        // Mock a URLConnection that returns a spied ByteArrayOutputStream
        URLConnection mockConn = mock(URLConnection.class);
        OutputStream underlying = spy(new ByteArrayOutputStream());
        when(mockConn.getOutputStream()).thenReturn(underlying);

        // Act: invoke the method under test
        IOUtilities.transfer(mockConn, payload);

        // Assert: the bytes written to the underlying stream match the payload
        // (the spy wraps a ByteArrayOutputStream, so we can retrieve its content)
        ByteArrayOutputStream baos = (ByteArrayOutputStream) underlying;
        assertArrayEquals("The bytes written to the connection must equal the payload",
                payload, baos.toByteArray());

        // Verify that the connection's getOutputStream was called exactly once
        verify(mockConn, times(1)).getOutputStream();

        // Verify that the underlying stream was closed by the BufferedOutputStream wrapper
        verify(underlying, times(1)).close();
    }
}
