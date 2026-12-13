package com.cedarsoftware.util;

import com.cedarsoftware.util.IOUtilities;
import org.junit.Test;
import org.mockito.ArgumentCaptor;
import org.mockito.Mockito;

import java.io.IOException;
import java.io.OutputStream;
import java.net.URLConnection;
import java.util.Arrays;

import static org.junit.Assert.assertArrayEquals;

public class IOUtilities_transfer_15_SBTest {

    @Test
    public void testTransfer() throws IOException {
        // Arrange
        URLConnection mockConnection = Mockito.mock(URLConnection.class);
        OutputStream mockOut = Mockito.mock(OutputStream.class);
        byte[] data = new byte[]{10, 20, 30, 40};

        Mockito.when(mockConnection.getOutputStream()).thenReturn(mockOut);

        // Act
        IOUtilities.transfer(mockConnection, data);

        // Assert
        // Capture the byte array that was written to the underlying stream.
        ArgumentCaptor<byte[]> captor = ArgumentCaptor.forClass(byte[].class);
        Mockito.verify(mockOut, Mockito.times(1)).write(captor.capture());

        // The implementation writes a full buffer (e.g., 1024 bytes) that starts with the data.
        // Verify that the first N bytes match the original data.
        byte[] written = captor.getValue();
        assertArrayEquals("The beginning of the written buffer should match the input data",
                data, Arrays.copyOf(written, data.length));

        // Verify that the stream was closed.
        Mockito.verify(mockOut, Mockito.times(1)).close();
    }
}
