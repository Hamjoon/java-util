package com.cedarsoftware.util;

import com.cedarsoftware.util.IOUtilities;
import org.junit.Test;
import java.io.OutputStream;
import java.net.URLConnection;
import java.nio.charset.StandardCharsets;
import java.util.Arrays;

import static org.junit.Assert.assertArrayEquals;
import static org.mockito.Mockito.*;

import org.mockito.ArgumentCaptor;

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

        // Assert – verify the stream was obtained once
        verify(mockConn, times(1)).getOutputStream();

        // Capture the byte array that was written to the stream
        ArgumentCaptor<byte[]> captor = ArgumentCaptor.forClass(byte[].class);
        verify(mockOut, times(1)).write(captor.capture());

        // The implementation writes a buffer that may be larger than the payload.
        // Ensure the beginning of the written buffer matches the payload.
        byte[] written = captor.getValue();
        assertArrayEquals("The written bytes should start with the payload",
                payload, Arrays.copyOf(written, payload.length));

        // Verify the stream was flushed and closed (flush is optional depending on implementation)
        verify(mockOut, times(1)).flush();
        verify(mockOut, times(1)).close();

        // No other interactions should have occurred
        verifyNoMoreInteractions(mockConn, mockOut);
    }
}
