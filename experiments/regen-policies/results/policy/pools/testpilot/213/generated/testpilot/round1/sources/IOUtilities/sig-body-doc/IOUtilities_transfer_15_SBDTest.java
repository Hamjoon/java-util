package com.cedarsoftware.util;

import com.cedarsoftware.util.IOUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import java.io.OutputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.net.URLConnection;
import java.nio.charset.StandardCharsets;
import org.mockito.Mockito;

/**
 * Tests for {@link IOUtilities#transfer(URLConnection, byte[])}.
 */
public class IOUtilities_transfer_15_SBDTest {

    /**
     * Verifies that {@code transfer} writes the supplied bytes to the
     * {@link URLConnection}'s output stream and closes the stream afterwards.
     */
    @Test
    public void testTransfer() throws IOException {
        // Arrange
        final byte[] payload = "Hello, world!".getBytes(StandardCharsets.UTF_8);

        // a simple OutputStream that records written data and whether close() was called
        class RecordingOutputStream extends OutputStream {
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

            byte[] getData() {
                return delegate.toByteArray();
            }

            boolean isClosed() {
                return closed;
            }
        }

        RecordingOutputStream recordingStream = new RecordingOutputStream();

        // Mock a URLConnection to return our recording stream
        URLConnection mockConn = Mockito.mock(URLConnection.class);
        Mockito.when(mockConn.getOutputStream()).thenReturn(recordingStream);

        // Act
        IOUtilities.transfer(mockConn, payload);

        // Assert
        // Verify that the data written matches the payload
        assertArrayEquals("The bytes written to the stream must match the input payload",
                payload, recordingStream.getData());

        // Verify that the stream was closed (try‑with‑resources)
        assertTrue("The output stream should be closed after transfer", recordingStream.isClosed());

        // Verify that getOutputStream() was invoked exactly once
        Mockito.verify(mockConn, Mockito.times(1)).getOutputStream();
    }
}
