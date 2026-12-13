package com.cedarsoftware.util;

import com.cedarsoftware.util.IOUtilities;
import org.junit.Test;
import org.mockito.ArgumentCaptor;

import java.io.OutputStream;
import java.net.URLConnection;
import java.nio.charset.StandardCharsets;

import static org.junit.Assert.*;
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
        // Capture the byte[] that was written to the underlying stream
        ArgumentCaptor<byte[]> bufferCaptor = ArgumentCaptor.forClass(byte[].class);
        ArgumentCaptor<Integer> offCaptor = ArgumentCaptor.forClass(Integer.class);
        ArgumentCaptor<Integer> lenCaptor = ArgumentCaptor.forClass(Integer.class);

        // Verify that write(byte[],int,int) was called at least once
        verify(mockOut, atLeastOnce()).write(bufferCaptor.capture(),
                                            offCaptor.capture(),
                                            lenCaptor.capture());

        // Verify that the stream was closed exactly once
        verify(mockOut, times(1)).close();

        // The captured buffer should contain the payload at the beginning
        byte[] capturedBuffer = bufferCaptor.getValue();
        int offset = offCaptor.getValue();
        int length = lenCaptor.getValue();

        // Ensure the offset is zero (the implementation writes from the start of the buffer)
        assertEquals(0, offset);

        // The length written should be at least the payload length
        assertTrue("Written length should be >= payload length", length >= payload.length);

        // Verify that the first payload.length bytes of the captured buffer match the payload
        for (int i = 0; i < payload.length; i++) {
            assertEquals("Byte at position " + i + " differs", payload[i], capturedBuffer[i]);
        }
    }
}
