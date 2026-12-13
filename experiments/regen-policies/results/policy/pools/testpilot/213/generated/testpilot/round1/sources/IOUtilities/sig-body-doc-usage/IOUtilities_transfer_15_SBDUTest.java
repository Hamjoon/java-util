package com.cedarsoftware.util;

import com.cedarsoftware.util.IOUtilities;
import org.junit.Test;
import java.io.OutputStream;
import java.net.URLConnection;
import java.nio.charset.StandardCharsets;
import static org.mockito.Mockito.*;

public class IOUtilities_transfer_15_SBDUTest {

    @Test
    public void testTransfer() throws Exception {
        // Arrange
        byte[] payload = "test payload".getBytes(StandardCharsets.UTF_8);
        URLConnection mockConn = mock(URLConnection.class);
        OutputStream mockOut = mock(OutputStream.class);
        when(mockConn.getOutputStream()).thenReturn(mockOut);

        // Act
        IOUtilities.transfer(mockConn, payload);

        // Assert
        // Verify that the exact byte array was written
        verify(mockOut).write(payload);
        // Verify that the stream was closed after writing
        verify(mockOut).close();
        // No other interactions should have occurred
        verifyNoMoreInteractions(mockOut);
    }
}
