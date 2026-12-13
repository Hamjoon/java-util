package com.cedarsoftware.util;

import com.cedarsoftware.util.IOUtilities;
import org.junit.Test;
import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.net.URLConnection;
import static org.junit.Assert.*;
import static org.mockito.Mockito.*;

public class IOUtilities_transfer_15_SUTest {

    @Test
    public void testTransfer() throws IOException {
        // Arrange: expected data and a buffer to receive it
        byte[] expected = "The quick brown fox jumps over the lazy dog".getBytes("UTF-8");
        byte[] buffer = new byte[expected.length];

        // Mock a URLConnection that returns an InputStream containing the expected data
        URLConnection mockConn = mock(URLConnection.class);
        when(mockConn.getInputStream()).thenReturn(new ByteArrayInputStream(expected));

        // Act: invoke the method under test
        IOUtilities.transfer(mockConn, buffer);

        // Assert: the buffer now contains exactly the data from the InputStream
        assertArrayEquals("The transferred bytes should match the source data", expected, buffer);

        // Verify that getInputStream was called exactly once
        verify(mockConn, times(1)).getInputStream();
    }
}
