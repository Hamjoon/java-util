package com.cedarsoftware.util;

import com.cedarsoftware.util.IOUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;
import java.io.OutputStream;
import java.io.IOException;
import java.net.URLConnection;

public class IOUtilities_transfer_15_SBTest {

    @Test
    public void testTransfer() throws IOException {
        // Arrange
        URLConnection mockConnection = Mockito.mock(URLConnection.class);
        OutputStream mockOut = Mockito.mock(OutputStream.class);
        byte[] data = new byte[] {10, 20, 30, 40};

        Mockito.when(mockConnection.getOutputStream()).thenReturn(mockOut);

        // Act
        IOUtilities.transfer(mockConnection, data);

        // Assert
        // Verify that the underlying OutputStream received the exact byte array
        Mockito.verify(mockOut, Mockito.times(1)).write(data);
        // Verify that the stream was closed (BufferedOutputStream close delegates to the underlying stream)
        Mockito.verify(mockOut, Mockito.times(1)).close();
    }
}
