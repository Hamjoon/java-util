package com.cedarsoftware.util;

import com.cedarsoftware.util.IOUtilities;
import org.junit.Test;
import org.mockito.ArgumentCaptor;

import java.io.OutputStream;
import java.net.URLConnection;
import java.nio.charset.StandardCharsets;
import java.util.Arrays;

import static org.junit.Assert.*;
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
        // Capture the byte array that was written to the stream
        ArgumentCaptor<byte[]> captor = ArgumentCaptor.forClass(byte[].class);
        verify(mockOut).write(captor.capture());

        byte[] written = captor.getValue();
        // The implementation may write a larger buffer (e.g., 1024 bytes) that is zero‑filled
        // after the payload. Verify that the beginning of the written array matches the payload.
        assertTrue("Written data should be at least as long as the payload",
                written.length >= payload.length);
        assertArrayEquals("Payload should be written at the start of the buffer",
                payload, Arrays.copyOf(written, payload.length));

        // Verify that the stream was closed after writing
        verify(mockOut).close();

        // No other interactions should have occurred
        verifyNoMoreInteractions(mockOut);
    }
}
