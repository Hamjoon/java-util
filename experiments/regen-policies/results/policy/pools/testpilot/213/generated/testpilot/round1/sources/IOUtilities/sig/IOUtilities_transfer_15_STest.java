package com.cedarsoftware.util;

import com.cedarsoftware.util.IOUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.net.URLConnection;
import java.nio.charset.StandardCharsets;

/**
 * Tests for {@link IOUtilities#transfer(URLConnection, byte[])}.
 */
public class IOUtilities_transfer_15_STest {

    @Test
    public void testTransfer() throws IOException {
        // Arrange: data to be transferred and a mock URLConnection that captures the output.
        byte[] data = "Hello, Cedar!".getBytes(StandardCharsets.UTF_8);
        ByteArrayOutputStream capturedOut = new ByteArrayOutputStream();

        URLConnection mockConn = Mockito.mock(URLConnection.class);
        Mockito.when(mockConn.getOutputStream()).thenReturn(capturedOut);

        // Act: invoke the method under test.
        IOUtilities.transfer(mockConn, data);

        // Assert: the bytes written to the connection's OutputStream match the input data.
        assertArrayEquals("The transferred bytes should match the source array", data, capturedOut.toByteArray());

        // Verify interaction: getOutputStream should be called exactly once.
        Mockito.verify(mockConn, Mockito.times(1)).getOutputStream();
    }
}
