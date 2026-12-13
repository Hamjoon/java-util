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
        // Arrange: prepare data and a mocked URLConnection
        byte[] payload = "test payload".getBytes(StandardCharsets.UTF_8);
        URLConnection mockConn = mock(URLConnection.class);

        // Use a real ByteArrayOutputStream wrapped in a Mockito spy to verify interactions
        ByteArrayOutputStream realOut = new ByteArrayOutputStream();
        OutputStream spyOut = spy(realOut);
        when(mockConn.getOutputStream()).thenReturn(spyOut);

        // Act: invoke the method under test
        IOUtilities.transfer(mockConn, payload);

        // Assert: the bytes were written correctly
        assertArrayEquals("The output stream should contain the exact payload", payload, realOut.toByteArray());

        // Verify that write(byte[]) and close() were called on the stream
        verify(spyOut, times(1)).write(payload);
        verify(spyOut, times(1)).close();
    }
}
