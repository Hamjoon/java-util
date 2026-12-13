package com.cedarsoftware.util;

import com.cedarsoftware.util.IOUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;
import org.mockito.InOrder;

import java.io.OutputStream;
import java.net.URLConnection;

public class IOUtilities_transfer_15_SBUTest {

    @Test
    public void testTransfer() throws Exception {
        // Arrange
        byte[] data = "hello world".getBytes("UTF-8");
        URLConnection mockConn = Mockito.mock(URLConnection.class);
        OutputStream mockOut = Mockito.mock(OutputStream.class);
        Mockito.when(mockConn.getOutputStream()).thenReturn(mockOut);

        // Act
        IOUtilities.transfer(mockConn, data);

        // Assert
        InOrder inOrder = Mockito.inOrder(mockOut);
        inOrder.verify(mockOut).write(data);
        inOrder.verify(mockOut).close();
        // No more interactions
        Mockito.verifyNoMoreInteractions(mockOut);
    }
}
