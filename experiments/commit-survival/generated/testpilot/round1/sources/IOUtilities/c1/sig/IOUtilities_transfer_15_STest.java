package com.cedarsoftware.util;

import com.cedarsoftware.util.IOUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.net.URLConnection;

/**
 * Tests for {@link IOUtilities#transfer(URLConnection, byte[])}.
 */
public class IOUtilities_transfer_15_STest {

    @Test
    public void testTransfer() throws IOException {
        // Arrange: create a mock URLConnection that returns a controllable OutputStream
        URLConnection mockConn = Mockito.mock(URLConnection.class);
        ByteArrayOutputStream capturedOut = new ByteArrayOutputStream();
        Mockito.when(mockConn.getOutputStream()).thenReturn(capturedOut);

        // The byte array we expect to be written to the connection
        byte[] payload = "Test payload for IOUtilities.transfer".getBytes("UTF-8");

        // Act: invoke the method under test
        IOUtilities.transfer(mockConn, payload);

        // Assert: the mock's OutputStream received exactly the same bytes
        byte[] written = capturedOut.toByteArray();
        assertArrayEquals("The bytes written to the connection must match the input payload", payload, written);

        // Verify that getOutputStream was called exactly once
        Mockito.verify(mockConn, Mockito.times(1)).getOutputStream();
    }
}
