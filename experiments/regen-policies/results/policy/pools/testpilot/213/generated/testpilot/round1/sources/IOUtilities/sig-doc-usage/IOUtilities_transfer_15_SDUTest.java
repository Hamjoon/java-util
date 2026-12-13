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
public class IOUtilities_transfer_15_SDUTest {

    @Test
    public void testTransfer() throws IOException {
        // Arrange: prepare data and a mock URLConnection that returns a ByteArrayOutputStream
        byte[] expected = "The quick brown fox jumps over the lazy dog".getBytes("UTF-8");
        ByteArrayOutputStream baos = new ByteArrayOutputStream();

        URLConnection mockConn = Mockito.mock(URLConnection.class);
        Mockito.when(mockConn.getOutputStream()).thenReturn(baos);

        // Act: invoke the method under test
        IOUtilities.transfer(mockConn, expected);

        // Assert: the bytes written to the connection's output stream match the input
        assertThat("Output stream should contain the exact bytes transferred",
                baos.toByteArray(), Matchers.equalTo(expected));

        // Verify that getOutputStream was called exactly once
        Mockito.verify(mockConn, Mockito.times(1)).getOutputStream();
    }
}
