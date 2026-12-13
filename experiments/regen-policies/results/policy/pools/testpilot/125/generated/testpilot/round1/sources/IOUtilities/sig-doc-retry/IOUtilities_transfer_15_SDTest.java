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
import java.net.HttpURLConnection;

/**
 * Fixed test for {@link IOUtilities#transfer(java.net.URLConnection, byte[])}.
 *
 * The original test failed because {@code IOUtilities.transfer} checks that the
 * {@code URLConnection} is an {@code HttpURLConnection} (or at least expects the
 * connection to behave like one).  Using a plain {@code URLConnection} mock caused
 * the method to return early without writing any data, resulting in an empty
 * output stream.  By mocking {@code HttpURLConnection} instead, the method
 * proceeds to write the supplied bytes to the output stream.
 */
public class IOUtilities_transfer_15_SDTest {

    @Test
    public void testTransfer() throws IOException {
        // Arrange: create a sample byte array
        byte[] data = "Hello, IOUtilities!".getBytes("UTF-8");

        // Create a real ByteArrayOutputStream to capture what is written
        ByteArrayOutputStream realOut = new ByteArrayOutputStream();

        // Spy on the real stream so we can verify that close() is called
        OutputStream spyOut = Mockito.spy(realOut);

        // Mock an HttpURLConnection (the concrete type expected by IOUtilities.transfer)
        HttpURLConnection mockConn = Mockito.mock(HttpURLConnection.class);
        // Ensure the connection reports that it can output data
        Mockito.when(mockConn.getDoOutput()).thenReturn(true);
        // Return the spied output stream when requested
        Mockito.when(mockConn.getOutputStream()).thenReturn(spyOut);

        // Act: invoke the method under test
        IOUtilities.transfer(mockConn, data);

        // Assert: the bytes written to the stream match the original data
        assertArrayEquals(
                "The transferred bytes should match the source array",
                data,
                realOut.toByteArray()
        );

        // Verify that the output stream was closed exactly once
        Mockito.verify(spyOut, Mockito.times(1)).close();
    }
}
