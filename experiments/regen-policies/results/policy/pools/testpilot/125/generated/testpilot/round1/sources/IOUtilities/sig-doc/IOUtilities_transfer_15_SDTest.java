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

public class IOUtilities_transfer_15_SDTest {

    @Test
    public void testTransfer() throws IOException {
        // Arrange: create a sample byte array
        byte[] data = "Hello, IOUtilities!".getBytes("UTF-8");

        // Create a real ByteArrayOutputStream to capture what is written
        ByteArrayOutputStream realOut = new ByteArrayOutputStream();

        // Spy on the real stream so we can verify that close() is called
        OutputStream spyOut = Mockito.spy(realOut);

        // Mock a URLConnection and make it return the spied output stream
        URLConnection mockConn = Mockito.mock(URLConnection.class);
        Mockito.when(mockConn.getOutputStream()).thenReturn(spyOut);

        // Act: invoke the method under test
        IOUtilities.transfer(mockConn, data);

        // Assert: the bytes written to the stream match the original data
        assertArrayEquals("The transferred bytes should match the source array", data, realOut.toByteArray());

        // Verify that the output stream was closed exactly once
        Mockito.verify(spyOut, Mockito.times(1)).close();
    }
}
