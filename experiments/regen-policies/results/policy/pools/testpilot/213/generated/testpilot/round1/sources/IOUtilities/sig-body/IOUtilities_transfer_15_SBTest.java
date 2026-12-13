package com.cedarsoftware.util;

import com.cedarsoftware.util.IOUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

import java.io.ByteArrayOutputStream;
import java.io.OutputStream;
import java.net.URLConnection;

/**
 * Tests for {@link IOUtilities#transfer(URLConnection, byte[])}.
 */
public class IOUtilities_transfer_15_SBTest {

    @Test
    public void testTransfer() throws Exception {
        // Arrange
        byte[] payload = new byte[] { 10, 20, 30, 40, 50 };
        URLConnection mockConn = Mockito.mock(URLConnection.class);
        ByteArrayOutputStream realOut = new ByteArrayOutputStream();
        OutputStream spyOut = Mockito.spy(realOut);
        Mockito.when(mockConn.getOutputStream()).thenReturn(spyOut);

        // Act
        IOUtilities.transfer(mockConn, payload);

        // Assert: the bytes written to the stream match the payload
        assertThat(realOut.toByteArray(), Matchers.equalTo(payload));

        // Verify that the stream was closed (try‑with‑resources should close it)
        Mockito.verify(spyOut, Mockito.times(1)).close();
    }
}
