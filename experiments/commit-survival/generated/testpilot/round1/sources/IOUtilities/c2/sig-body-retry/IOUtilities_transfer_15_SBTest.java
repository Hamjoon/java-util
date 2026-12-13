package com.cedarsoftware.util;

import com.cedarsoftware.util.IOUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;
import org.mockito.Mockito;
import static org.mockito.Mockito.*;

import java.io.ByteArrayOutputStream;
import java.io.OutputStream;
import java.io.IOException;
import java.net.URLConnection;
import java.nio.charset.StandardCharsets;

public class IOUtilities_transfer_15_SBTest {

    @Test
    public void testTransfer() throws IOException {
        // Arrange: payload and a mocked URLConnection
        byte[] payload = "test payload".getBytes(StandardCharsets.UTF_8);
        URLConnection mockConn = mock(URLConnection.class);

        // Use a spy around a real ByteArrayOutputStream so we can verify interactions
        ByteArrayOutputStream realOut = new ByteArrayOutputStream();
        OutputStream spyOut = spy(realOut);
        when(mockConn.getOutputStream()).thenReturn(spyOut);

        // Act: invoke the method under test
        IOUtilities.transfer(mockConn, payload);

        // Assert: the bytes were written correctly to the underlying stream
        assertArrayEquals("The output stream should contain the exact payload",
                payload, realOut.toByteArray());

        // Verify that a write method was invoked (either write(byte[]) or write(byte[],int,int))
        // and that the stream was closed.
        // The exact overload used by IOUtilities may vary, so we accept either.
        verify(spyOut, atLeastOnce()).write(any(byte[].class), anyInt(), anyInt());
        // If the implementation uses the single‑argument overload, the above verification will also match
        // because write(byte[]) is implemented as write(byte[],0,length) in ByteArrayOutputStream.

        verify(spyOut, times(1)).close();
    }
}
