package com.cedarsoftware.util;

import com.cedarsoftware.util.IOUtilities;
import org.junit.Test;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.net.URLConnection;
import static org.junit.Assert.*;
import static org.mockito.Mockito.*;

public class IOUtilities_transfer_15_SBUTest {

    @Test
    public void testTransfer() throws IOException {
        // Arrange: sample data to transfer
        byte[] data = "Test payload for IOUtilities.transfer".getBytes("UTF-8");

        // Mock a URLConnection and spy on a real ByteArrayOutputStream
        URLConnection mockConn = mock(URLConnection.class);
        ByteArrayOutputStream realOut = new ByteArrayOutputStream();
        ByteArrayOutputStream spyOut = spy(realOut);
        when(mockConn.getOutputStream()).thenReturn(spyOut);

        // Act: invoke the method under test
        IOUtilities.transfer(mockConn, data);

        // Assert: the bytes were written correctly
        assertArrayEquals("The output stream should contain the exact bytes passed to transfer",
                data, realOut.toByteArray());

        // Verify that write(byte[]) was called once with the same array
        verify(spyOut, times(1)).write(data);
        // Verify that the stream was closed by the try‑with‑resources block
        verify(spyOut, times(1)).close();
    }
}
