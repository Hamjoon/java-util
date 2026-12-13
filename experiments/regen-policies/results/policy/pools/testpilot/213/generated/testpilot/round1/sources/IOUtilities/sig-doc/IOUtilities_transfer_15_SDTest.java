package com.cedarsoftware.util;

import com.cedarsoftware.util.IOUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.OutputStream;
import java.net.URLConnection;

/**
 * Tests for {@link IOUtilities#transfer(URLConnection, byte[])}.
 */
public class IOUtilities_transfer_15_SDTest {

    @Test
    public void testTransfer() throws IOException {
        // Arrange: create a sample byte array
        byte[] payload = "Hello, IOUtilities!".getBytes("UTF-8");

        // Mock a URLConnection
        URLConnection mockConn = Mockito.mock(URLConnection.class);

        // Use a real ByteArrayOutputStream but spy on it to verify close()
        ByteArrayOutputStream realOut = new ByteArrayOutputStream();
        OutputStream spyOut = Mockito.spy(realOut);

        // When getOutputStream() is called, return the spy
        Mockito.when(mockConn.getOutputStream()).thenReturn(spyOut);

        // Act: invoke the method under test
        IOUtilities.transfer(mockConn, payload);

        // Assert: the bytes written to the stream match the payload
        assertArrayEquals("The transferred bytes should match the source array",
                payload, realOut.toByteArray());

        // Verify that the output stream was closed exactly once
        Mockito.verify(spyOut, Mockito.times(1)).close();

        // Verify that getOutputStream() was called exactly once
        Mockito.verify(mockConn, Mockito.times(1)).getOutputStream();
    }
}
