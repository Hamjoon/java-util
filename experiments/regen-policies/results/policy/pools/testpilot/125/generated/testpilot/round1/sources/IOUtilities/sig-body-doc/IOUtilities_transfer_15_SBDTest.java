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
        byte[] payload = "sample payload".getBytes(StandardCharsets.UTF_8);
        URLConnection mockConn = mock(URLConnection.class);
        OutputStream mockOut = mock(OutputStream.class);
        when(mockConn.getOutputStream()).thenReturn(mockOut);

        // Act
        IOUtilities.transfer(mockConn, payload);

        // Assert
        verify(mockConn, times(1)).getOutputStream();
        verify(mockOut, times(1)).write(eq(payload));
        verify(mockOut, times(1)).close();
        verifyNoMoreInteractions(mockConn, mockOut);
    }
}
