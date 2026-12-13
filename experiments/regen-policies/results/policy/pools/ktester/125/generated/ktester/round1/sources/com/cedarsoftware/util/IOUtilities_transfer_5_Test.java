package com.cedarsoftware.util;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InOrder;
import org.mockito.junit.jupiter.MockitoExtension;
import java.net.URLConnection;
import java.nio.charset.StandardCharsets;
import static org.mockito.Mockito.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import java.io.*;
import java.util.stream.Stream;
import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(MockitoExtension.class)
class IOUtilities_transfer_5_Test {

    /**
     * Helper OutputStream that records written bytes and whether close() was called.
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
        }

        byte[] getBytes() {
            return delegate.toByteArray();
        }

        boolean isClosed() {
            return closed;
        }
    }

    /**
     * Helper OutputStream that throws on close().
     */
    private static final class CloseThrowingOutputStream extends OutputStream {

        private final ByteArrayOutputStream delegate = new ByteArrayOutputStream();

        @Override
        public void write(int b) {
            delegate.write(b);
        }

        @Override
        public void close() throws IOException {
            throw new IOException("close error");
        }
    }

    /**
     * Parameter source for normal‑operation tests (non‑empty and empty payloads).
     */
    private static Stream<byte[]> normalPayloadProvider() {
        return Stream.of(// non‑empty array
        new byte[] { 10, 20, 30 }, // empty array
        new byte[0]);
    }

    @Test
    void testTransferWritesBytesAndClosesStream() throws IOException {
        // GIVEN
        byte[] payload = "Hello, IOUtilities!".getBytes(StandardCharsets.UTF_8);
        OutputStream mockOut = mock(OutputStream.class);
        URLConnection mockConn = mock(URLConnection.class);
        when(mockConn.getOutputStream()).thenReturn(mockOut);
        // WHEN
        IOUtilities.transfer(mockConn, payload);
        // THEN – verify that the underlying OutputStream receives the exact bytes
        // and that it is closed after the operation.
        InOrder inOrder = inOrder(mockOut);
        inOrder.verify(mockOut).write(payload);
        inOrder.verify(mockOut).close();
        verifyNoMoreInteractions(mockOut);
    }

    @Test
    void testTransferPropagatesIOExceptionFromGetOutputStream() throws IOException {
        // GIVEN
        byte[] payload = new byte[0];
        URLConnection mockConn = mock(URLConnection.class);
        when(mockConn.getOutputStream()).thenThrow(new IOException("simulated failure"));
        // WHEN / THEN
        assertThrows(IOException.class, () -> IOUtilities.transfer(mockConn, payload), "Expected IOException to be propagated");
    }

    @Test
    void testTransferPropagatesIOExceptionFromWrite() throws IOException {
        // GIVEN
        byte[] payload = "data".getBytes(StandardCharsets.UTF_8);
        OutputStream mockOut = mock(OutputStream.class);
        doThrow(new IOException("write failure")).when(mockOut).write(payload);
        URLConnection mockConn = mock(URLConnection.class);
        when(mockConn.getOutputStream()).thenReturn(mockOut);
        // WHEN / THEN
        assertThrows(IOException.class, () -> IOUtilities.transfer(mockConn, payload), "Expected IOException from OutputStream.write to be propagated");
        // The stream should still be closed even when write fails.
        verify(mockOut).close();
    }

    @ParameterizedTest
    @MethodSource("normalPayloadProvider")
    void testTransferNormalOperation(byte[] payload) throws IOException {
        // GIVEN a mock connection returning a real RecordingOutputStream
        RecordingOutputStream recOut = new RecordingOutputStream();
        URLConnection mockConn = mock(URLConnection.class);
        when(mockConn.getOutputStream()).thenReturn(recOut);
        // WHEN
        IOUtilities.transfer(mockConn, payload);
        // THEN
        assertArrayEquals(payload, recOut.getBytes(), "The bytes written to the stream must match the input payload");
        assertTrue(recOut.isClosed(), "The output stream must be closed");
        // Verify getOutputStream() was called exactly once
        verify(mockConn, times(1)).getOutputStream();
        verifyNoMoreInteractions(mockConn);
    }

    @Test
    void testTransferNullByteArrayThrowsNPE()throws Exception {
        // GIVEN
        URLConnection mockConn = mock(URLConnection.class);
        when(mockConn.getOutputStream()).thenReturn(mock(OutputStream.class));
        // WHEN / THEN
        assertThrows(NullPointerException.class, () -> IOUtilities.transfer(mockConn, null), "Passing a null byte array should result in NPE");
    }

    @Test
    void testTransferNullURLConnectionThrowsNPE() {
        // GIVEN
        byte[] payload = { 1, 2, 3 };
        // WHEN / THEN
        assertThrows(NullPointerException.class, () -> IOUtilities.transfer((URLConnection) null, payload), "Passing a null URLConnection should result in NPE");
    }

    @Test
    void testTransferCloseThrowsIOExceptionPropagation()throws Exception {
        // GIVEN an OutputStream whose close() throws IOException
        CloseThrowingOutputStream faultyOut = new CloseThrowingOutputStream();
        URLConnection mockConn = mock(URLConnection.class);
        when(mockConn.getOutputStream()).thenReturn(faultyOut);
        byte[] payload = { 11, 22, 33 };
        // WHEN / THEN
        IOException ex = assertThrows(IOException.class, () -> IOUtilities.transfer(mockConn, payload), "IOException from close() must be propagated");
        assertEquals("close error", ex.getMessage());
    }

    @Test
    void testGetOutputStreamInvokedExactlyOnce() throws IOException {
        // GIVEN a spy URLConnection that records invocations
        RecordingOutputStream recOut = new RecordingOutputStream();
        URLConnection realConn = new URLConnection(null) {

            @Override
            public void connect() {
                /* no‑op */
            }
        };
        URLConnection spyConn = spy(realConn);
        // Stub getOutputStream() to return our recording stream
        doReturn(recOut).when(spyConn).getOutputStream();
        byte[] payload = { 1, 2, 3 };
        // WHEN
        IOUtilities.transfer(spyConn, payload);
        // THEN
        verify(spyConn, times(1)).getOutputStream();
        assertArrayEquals(payload, recOut.getBytes());
        assertTrue(recOut.isClosed());
    }

    @Test
    void testOriginalByteArrayRemainsUnchanged() throws IOException {
        // GIVEN
        byte[] original = new byte[] { 4, 5, 6 };
        byte[] copyForComparison = original.clone();
        RecordingOutputStream recOut = new RecordingOutputStream();
        URLConnection mockConn = mock(URLConnection.class);
        when(mockConn.getOutputStream()).thenReturn(recOut);
        // WHEN
        IOUtilities.transfer(mockConn, original);
        // THEN
        assertArrayEquals(copyForComparison, original, "The method must not modify the caller‑supplied byte array");
        assertArrayEquals(copyForComparison, recOut.getBytes(), "The stream must receive the exact original bytes");
        assertTrue(recOut.isClosed());
    }

    @Test
    void testLargePayloadBeyondBufferSize() throws IOException {
        // GIVEN a 10 240‑byte payload with a repeating 0‑255 pattern
        int size = 10_240;
        byte[] largePayload = new byte[size];
        for (int i = 0; i < size; i++) {
            largePayload[i] = (byte) (i % 256);
        }
        RecordingOutputStream recOut = new RecordingOutputStream();
        URLConnection mockConn = mock(URLConnection.class);
        when(mockConn.getOutputStream()).thenReturn(recOut);
        // WHEN
        IOUtilities.transfer(mockConn, largePayload);
        // THEN
        assertEquals(size, recOut.getBytes().length, "The output stream must contain exactly 10 240 bytes");
        assertArrayEquals(largePayload, recOut.getBytes(), "The content written must match the supplied pattern");
        assertTrue(recOut.isClosed());
    }
}