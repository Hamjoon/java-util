package com.cedarsoftware.util;

import com.cedarsoftware.util.IOUtilities;
import org.junit.Test;
import java.io.OutputStream;
import java.net.URLConnection;
import java.nio.charset.StandardCharsets;
import static org.mockito.Mockito.*;

public class IOUtilities_transfer_15_SBDTest {

    @Test
    public void testTransfer() throws Exception {
        // Arrange
        byte[] payload = "Test payload".getBytes(StandardCharsets.UTF_8);
        URLConnection mockConn = mock(URLConnection.class);
        OutputStream mockOut = mock(OutputStream.class);
        when(mockConn.getOutputStream()).thenReturn(mockOut);

        // Act
        IOUtilities.transfer(mockConn, payload);

        // Assert
        // BufferedOutputStream writes to the underlying stream using the three‑arg write method
        verify(mockOut, atLeastOnce()).write(payload, 0, payload.length);
        // The try‑with‑resources block must close the stream
        verify(mockOut, times(1)).close();
    }
}
