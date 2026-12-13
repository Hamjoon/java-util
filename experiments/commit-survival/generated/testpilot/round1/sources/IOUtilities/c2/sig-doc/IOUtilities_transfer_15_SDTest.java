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
public class IOUtilities_transfer_15_SDTest {

    @Test
    public void testTransfer() throws IOException {
        // Arrange: prepare data and a mock URLConnection that supplies a ByteArrayOutputStream
        byte[] payload = "Hello World".getBytes(StandardCharsets.UTF_8);
        ByteArrayOutputStream out = new ByteArrayOutputStream();

        URLConnection mockConn = Mockito.mock(URLConnection.class);
        Mockito.when(mockConn.getOutputStream()).thenReturn(out);

        // Act: invoke the method under test
        IOUtilities.transfer(mockConn, payload);

        // Assert: the bytes written to the connection's output stream match the payload
        assertArrayEquals("The bytes written to the connection must equal the input payload",
                payload, out.toByteArray());

        // Verify that getOutputStream was called exactly once
        Mockito.verify(mockConn, Mockito.times(1)).getOutputStream();
    }
}
