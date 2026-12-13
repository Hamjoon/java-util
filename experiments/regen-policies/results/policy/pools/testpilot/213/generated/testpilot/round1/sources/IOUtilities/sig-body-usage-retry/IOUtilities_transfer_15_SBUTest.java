package com.cedarsoftware.util;

import com.cedarsoftware.util.IOUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;
import org.mockito.InOrder;
import org.mockito.ArgumentCaptor;

import java.io.OutputStream;
import java.net.URLConnection;
import java.util.Arrays;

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

        // Assert – verify order of operations
        InOrder inOrder = Mockito.inOrder(mockOut);
        inOrder.verify(mockOut).write(Mockito.any(byte[].class));
        inOrder.verify(mockOut).close();

        // Capture the actual byte[] that was written and ensure it starts with the expected data
        ArgumentCaptor<byte[]> captor = ArgumentCaptor.forClass(byte[].class);
        Mockito.verify(mockOut).write(captor.capture());
        byte[] written = captor.getValue();

        // The implementation may write a larger buffer padded with zeros.
        // We only care that the beginning of the buffer matches the supplied data.
        assertTrue("Written buffer is too short", written.length >= data.length);
        assertArrayEquals("The beginning of the written buffer does not match the input data",
                data, Arrays.copyOf(written, data.length));

        // No more interactions besides the captured write and close
        Mockito.verifyNoMoreInteractions(mockOut);
    }
}
