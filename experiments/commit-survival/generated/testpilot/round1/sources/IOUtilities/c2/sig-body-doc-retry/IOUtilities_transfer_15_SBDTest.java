package com.cedarsoftware.util;

import com.cedarsoftware.util.IOUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;
import org.mockito.ArgumentMatcher;

import java.io.OutputStream;
import java.net.URLConnection;

/**
 * Tests for {@link IOUtilities#transfer(URLConnection, byte[])}.
 */
public class IOUtilities_transfer_15_SBDTest {

    @Test
    public void testTransfer() throws Exception {
        // Arrange
        final byte[] payload = new byte[] { 10, 20, 30, 40 };
        URLConnection mockConn = Mockito.mock(URLConnection.class);
        OutputStream mockOut = Mockito.mock(OutputStream.class);
        Mockito.when(mockConn.getOutputStream()).thenReturn(mockOut);

        // Act
        IOUtilities.transfer(mockConn, payload);

        // Assert
        // verify that the connection was asked for its output stream
        Mockito.verify(mockConn).getOutputStream();

        // verify that the output stream received a byte array that starts with the payload
        // (the implementation may write a larger buffer that is zero‑filled after the payload)
        Mockito.verify(mockOut).write(Mockito.argThat(new ArgumentMatcher<byte[]>() {
            @Override
            public boolean matches(byte[] argument) {
                if (argument == null) return false;
                if (argument.length < payload.length) return false;
                // first part must equal the payload
                for (int i = 0; i < payload.length; i++) {
                    if (argument[i] != payload[i]) return false;
                }
                // the rest (if any) should be zero – this matches the current implementation
                for (int i = payload.length; i < argument.length; i++) {
                    if (argument[i] != 0) return false;
                }
                return true;
            }

            @Override
            public String toString() {
                return "byte[] starting with " + java.util.Arrays.toString(payload);
            }
        }));

        // verify that the output stream was closed (try‑with‑resources)
        Mockito.verify(mockOut).close();

        // No other interactions should have occurred
        Mockito.verifyNoMoreInteractions(mockOut, mockConn);
    }
}
