package com.cedarsoftware.util;

import com.cedarsoftware.util.IOUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.OutputStream;
import java.net.URLConnection;

/**
 * Tests for {@link IOUtilities#transfer(URLConnection, byte[])}.
 */
public class IOUtilities_transfer_15_SDTest {

    /**
     * Simple {@link OutputStream} implementation that delegates to a {@link ByteArrayOutputStream}
     * and records whether {@link #close()} has been invoked.
     */
    private static final class RecordingOutputStream extends OutputStream {
        private final ByteArrayOutputStream delegate = new ByteArrayOutputStream();
        private boolean closed = false;

        @Override
        public void write(int b) throws IOException {
            delegate.write(b);
        }

        @Override
        public void write(byte[] b, int off, int len) throws IOException {
            delegate.write(b, off, len);
        }

        @Override
        public void close() throws IOException {
            closed = true;
            super.close();
        }

        byte[] toByteArray() {
            return delegate.toByteArray();
        }

        boolean isClosed() {
            return closed;
        }
    }

    @Test
    public void testTransfer() throws IOException {
        // Arrange: create a sample byte array
        byte[] payload = "Hello, IOUtilities!".getBytes("UTF-8");

        // Mock a URLConnection
        URLConnection mockConn = Mockito.mock(URLConnection.class);

        // Use a real RecordingOutputStream to capture written bytes and close state
        RecordingOutputStream recordingOut = new RecordingOutputStream();

        // When getOutputStream() is called, return the recording stream
        Mockito.when(mockConn.getOutputStream()).thenReturn(recordingOut);

        // Act: invoke the method under test
        IOUtilities.transfer(mockConn, payload);

        // Assert: the bytes written to the stream match the payload
        assertArrayEquals(
                "The transferred bytes should match the source array",
                payload,
                recordingOut.toByteArray()
        );

        // Verify that the output stream was closed exactly once
        assertTrue("The output stream should have been closed", recordingOut.isClosed());

        // Verify that getOutputStream() was called exactly once
        Mockito.verify(mockConn, Mockito.times(1)).getOutputStream();
    }
}
