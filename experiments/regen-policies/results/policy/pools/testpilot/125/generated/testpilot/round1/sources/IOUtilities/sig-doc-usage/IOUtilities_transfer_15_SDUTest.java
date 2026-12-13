package com.cedarsoftware.util;

import com.cedarsoftware.util.IOUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.net.URLConnection;

public class IOUtilities_transfer_15_SDUTest {

    @Test
    public void testTransfer() throws IOException {
        // Arrange: prepare data and a mocked URLConnection that returns a spied OutputStream
        byte[] data = "Hello World".getBytes("UTF-8");
        ByteArrayOutputStream realOut = new ByteArrayOutputStream();
        ByteArrayOutputStream spiedOut = Mockito.spy(realOut);

        URLConnection conn = Mockito.mock(URLConnection.class);
        Mockito.when(conn.getOutputStream()).thenReturn(spiedOut);

        // Act: invoke the method under test
        IOUtilities.transfer(conn, data);

        // Assert: the bytes written to the output stream match the source data
        assertArrayEquals("The transferred bytes should match the source array", data, spiedOut.toByteArray());

        // Verify that the output stream was closed by the utility method
        Mockito.verify(spiedOut).close();
    }
}
