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

public class IOUtilities_transfer_15_SBTest {

    @Test
    public void testTransfer() throws IOException {
        // Arrange
        byte[] payload = new byte[] { 10, 20, 30, 40 };
        URLConnection mockConn = Mockito.mock(URLConnection.class);
        ByteArrayOutputStream realOut = new ByteArrayOutputStream();
        OutputStream spyOut = Mockito.spy(realOut);
        Mockito.when(mockConn.getOutputStream()).thenReturn(spyOut);

        // Act
        IOUtilities.transfer(mockConn, payload);

        // Assert: the bytes were written correctly
        assertArrayEquals("The output stream should contain the exact payload", payload, realOut.toByteArray());

        // Verify that write(byte[]) was invoked once with the same array
        Mockito.verify(spyOut, Mockito.times(1)).write(Mockito.eq(payload));

        // Verify that the stream was closed (BufferedOutputStream close() closes underlying stream)
        Mockito.verify(spyOut, Mockito.times(1)).close();
    }
}
