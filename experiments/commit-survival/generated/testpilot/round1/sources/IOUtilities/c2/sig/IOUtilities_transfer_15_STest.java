package com.cedarsoftware.util;

import com.cedarsoftware.util.IOUtilities;
import org.junit.Test;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.net.URLConnection;
import static org.junit.Assert.*;
import static org.mockito.Mockito.*;

public class IOUtilities_transfer_15_STest {

    @Test
    public void testTransfer() throws IOException {
        // Arrange: create sample data and a mock URLConnection that returns a ByteArrayOutputStream
        byte[] payload = "Test payload for IOUtilities.transfer".getBytes("UTF-8");
        ByteArrayOutputStream baos = new ByteArrayOutputStream();

        URLConnection mockConn = mock(URLConnection.class);
        when(mockConn.getOutputStream()).thenReturn(baos);

        // Act: invoke the method under test
        IOUtilities.transfer(mockConn, payload);

        // Assert: the bytes written to the output stream match the original payload
        assertArrayEquals("The bytes written to the connection's OutputStream should match the input payload",
                payload, baos.toByteArray());

        // Verify that getOutputStream was called exactly once
        verify(mockConn, times(1)).getOutputStream();
    }
}
