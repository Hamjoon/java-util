package com.cedarsoftware.util;

import com.cedarsoftware.util.IOUtilities;
import org.junit.Test;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.OutputStream;
import java.net.URLConnection;

import static org.junit.Assert.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

public class IOUtilities_transfer_15_SBUTest {

    @Test
    public void testTransfer() throws IOException {
        // Arrange: sample data to transfer
        byte[] data = "Test payload for IOUtilities.transfer".getBytes("UTF-8");

        // Mock a URLConnection
        URLConnection mockConn = mock(URLConnection.class);

        // A real ByteArrayOutputStream that will actually hold the bytes
        ByteArrayOutputStream realOut = new ByteArrayOutputStream();

        // A mock OutputStream that delegates all write/close calls to the real ByteArrayOutputStream
        OutputStream delegatingOut = mock(OutputStream.class);

        // delegate write(byte[])
        doAnswer(invocation -> {
            byte[] b = invocation.getArgument(0);
            realOut.write(b);
            return null;
        }).when(delegatingOut).write(any(byte[].class));

        // delegate write(byte[], int, int)
        doAnswer(invocation -> {
            byte[] b = invocation.getArgument(0);
            int off = invocation.getArgument(1);
            int len = invocation.getArgument(2);
            realOut.write(b, off, len);
            return null;
        }).when(delegatingOut).write(any(byte[].class), anyInt(), anyInt());

        // delegate close()
        doAnswer(invocation -> {
            realOut.close();
            return null;
        }).when(delegatingOut).close();

        // When the connection asks for its output stream, give it the delegating mock
        when(mockConn.getOutputStream()).thenReturn(delegatingOut);

        // Act: invoke the method under test
        IOUtilities.transfer(mockConn, data);

        // Assert: the bytes were written correctly to the real ByteArrayOutputStream
        assertArrayEquals(
                "The output stream should contain the exact bytes passed to transfer",
                data,
                realOut.toByteArray()
        );

        // Verify that a write operation occurred (either the 1‑arg or the 3‑arg overload)
        verify(delegatingOut, atLeastOnce()).write(any(byte[].class));
        // Verify that the stream was closed by the try‑with‑resources block
        verify(delegatingOut, times(1)).close();
    }
}
