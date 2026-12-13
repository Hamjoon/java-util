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

    /**
     * Simple {@link OutputStream} implementation that records written bytes and whether it was closed.
     */
    private static final class RecordingOutputStream extends OutputStream {
        private final ByteArrayOutputStream delegate = new ByteArrayOutputStream();
        private boolean closed = false;

        @Override
        public void write(int b) {
            delegate.write(b);
        }

        @Override
        public void write(byte[] b, int off, int len) {
            delegate.write(b, off, len);
        }

        @Override
        public void close() {
            closed = true;
            // ByteArrayOutputStream's close does nothing, but we keep the flag for verification
        }

        byte[] toByteArray() {
            return delegate.toByteArray();
        }

        boolean isClosed() {
            return closed;
        }
    }

    @Test
    public void testTransfer() throws Exception {
        // Arrange
        byte[] payload = new byte[] { 10, 20, 30, 40, 50 };
        URLConnection mockConn = Mockito.mock(URLConnection.class);
        RecordingOutputStream recordingOut = new RecordingOutputStream();

        // Return our custom stream when the utility asks for the connection's output stream
        Mockito.when(mockConn.getOutputStream()).thenReturn(recordingOut);

        // Act
        IOUtilities.transfer(mockConn, payload);

        // Assert: the bytes written to the stream match the payload
        assertThat(recordingOut.toByteArray(), Matchers.equalTo(payload));

        // Verify that the stream was closed (try‑with‑resources should close it)
        assertTrue("OutputStream should be closed", recordingOut.isClosed());
    }
}
