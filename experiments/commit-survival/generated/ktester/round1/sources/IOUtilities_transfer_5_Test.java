package com.cedarsoftware.util;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import java.net.URLConnection;
import java.nio.charset.StandardCharsets;
import static org.mockito.Mockito.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import java.io.*;
import java.util.stream.Stream;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.provider.Arguments;

@ExtendWith(MockitoExtension.class)
class IOUtilities_transfer_5_Test {

    @Mock
    private URLConnection mockConnection;

    @Mock
    private OutputStream mockOutputStream;

    /**
     * Throws IOException on every write.
     */
    private static class FaultyOutputStream extends OutputStream {

        @Override
        public void write(int b) throws IOException {
            throw new IOException("write error");
        }

        @Override
        public void write(byte[] b, int off, int len) throws IOException {
            throw new IOException("write error");
        }
    }

    /**
     * Throws IOException when close() is called.
     */
    private static class CloseFaultyOutputStream extends OutputStream {

        private final ByteArrayOutputStream delegate = new ByteArrayOutputStream();

        @Override
        public void write(int b) {
            delegate.write(b);
        }

        @Override
        public void close() throws IOException {
            throw new IOException("close error");
        }

        byte[] getBytes() {
            return delegate.toByteArray();
        }
    }

    /**
     * Throws RuntimeException on write.
     */
    private static class RuntimeFaultyOutputStream extends OutputStream {

        @Override
        public void write(int b) {
            throw new RuntimeException("runtime write error");
        }

        @Override
        public void write(byte[] b, int off, int len) {
            throw new RuntimeException("runtime write error");
        }
    }

    /**
     * Throws RuntimeException on close.
     */
    private static class CloseRuntimeFaultyOutputStream extends OutputStream {

        private final ByteArrayOutputStream delegate = new ByteArrayOutputStream();

        @Override
        public void write(int b) {
            delegate.write(b);
        }

        @Override
        public void close() {
            throw new RuntimeException("runtime close error");
        }

        byte[] getBytes() {
            return delegate.toByteArray();
        }
    }

    /**
     * Tracks whether close() was invoked.
     */
    private static class CloseTrackingOutputStream extends OutputStream {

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

        boolean isClosed() {
            return closed;
        }

        byte[] getBytes() {
            return delegate.toByteArray();
        }
    }

    @BeforeEach
    void setupBeforeEach()throws Exception {
        // Configure the mock connection to return the mock output stream.
        when(mockConnection.getOutputStream()).thenReturn(mockOutputStream);
    }

    @AfterEach
    void teardownAfterEach() {
        // Reset mocks after each test to avoid interaction leakage.
        reset(mockConnection, mockOutputStream);
    }

    private static Stream<Arguments> successfulTransferProvider() {
        return Stream.of(Arguments.of("normal payload", new byte[] { 0x01, 0x02, 0x03, 0x04 }), Arguments.of("empty payload", new byte[] {}), Arguments.of("large payload (64KB)", generateLargePayload()));
    }

    private static byte[] generateLargePayload() {
        byte[] data = new byte[65536];
        for (int i = 0; i < data.length; i++) data[i] = (byte) 0xAB;
        return data;
    }

    @Test
    void testTransferWritesBytesAndClosesStream() throws Exception {
        // given
        byte[] payload = "sample data".getBytes(StandardCharsets.UTF_8);
        // when
        IOUtilities.transfer(mockConnection, payload);
        // then
        // Verify that the underlying OutputStream received the exact byte array.
        verify(mockOutputStream, times(1)).write(payload);
        // Verify that the stream was closed by the try‑with‑resources block.
        verify(mockOutputStream, times(1)).close();
        // No other interactions should have occurred.
        verifyNoMoreInteractions(mockOutputStream);
    }

    @ParameterizedTest(name = "Successful transfer – {0}")
    @MethodSource("successfulTransferProvider")
    void testSuccessfulTransfer(String description, byte[] payload) throws Exception {
        // Use a real ByteArrayOutputStream to capture what is written.
        ByteArrayOutputStream realOut = new ByteArrayOutputStream();
        when(mockConnection.getOutputStream()).thenReturn(realOut);
        // When
        IOUtilities.transfer(mockConnection, payload);
        // Then
        assertArrayEquals(payload, realOut.toByteArray(), "The underlying OutputStream should contain exactly the supplied bytes.");
        // Verify getOutputStream was called (the BufferedOutputStream closes the underlying stream).
        verify(mockConnection, times(1)).getOutputStream();
    }

    @Test
    void testTransfer_NullConnection_ThrowsNPE() {
        byte[] data = { 0x01, 0x02 };
        // Cast null to URLConnection to disambiguate the overloaded method.
        assertThrows(NullPointerException.class, () -> IOUtilities.transfer((URLConnection) null, data), "Passing a null URLConnection should throw NullPointerException.");
    }

    @Test
    void testTransfer_NullByteArray_ThrowsNPE() {
        assertThrows(NullPointerException.class, () -> IOUtilities.transfer(mockConnection, null), "Passing a null byte array should throw NullPointerException.");
    }

    @Test
    void testTransfer_ConnectionReturnsNullOutputStream_ThrowsNPE() throws Exception {
        when(mockConnection.getOutputStream()).thenReturn(null);
        byte[] data = { 0x01 };
        assertThrows(NullPointerException.class, () -> IOUtilities.transfer(mockConnection, data), "If getOutputStream() returns null, BufferedOutputStream constructor throws NPE.");
    }

    @Test
    void testTransfer_GetOutputStreamThrowsIOException_Propagates() throws Exception {
        when(mockConnection.getOutputStream()).thenThrow(new IOException("getOutputStream failure"));
        byte[] data = { 0x01 };
        IOException ex = assertThrows(IOException.class, () -> IOUtilities.transfer(mockConnection, data), "IOException from getOutputStream() must be propagated.");
        assertEquals("getOutputStream failure", ex.getMessage());
    }

    @Test
    void testTransfer_WriteThrowsIOException_Propagates() throws Exception {
        OutputStream faulty = new FaultyOutputStream();
        when(mockConnection.getOutputStream()).thenReturn(faulty);
        byte[] data = { 0x10, 0x20 };
        IOException ex = assertThrows(IOException.class, () -> IOUtilities.transfer(mockConnection, data), "IOException from write() must be propagated.");
        assertEquals("write error", ex.getMessage());
    }

    @Test
    void testTransfer_CloseThrowsIOException_Propagates()throws Exception {
        CloseFaultyOutputStream faulty = new CloseFaultyOutputStream();
        when(mockConnection.getOutputStream()).thenReturn(faulty);
        byte[] data = { 0x01, 0x02, 0x03 };
        IOException ex = assertThrows(IOException.class, () -> IOUtilities.transfer(mockConnection, data), "IOException from close() must be propagated.");
        assertEquals("close error", ex.getMessage());
        // The data should still have been written before close failed.
        assertArrayEquals(data, faulty.getBytes(), "Data should be written even if close() fails.");
    }

    @Test
    void testTransfer_WriteThrowsRuntimeException_Propagates()throws Exception {
        OutputStream runtimeFaulty = new RuntimeFaultyOutputStream();
        when(mockConnection.getOutputStream()).thenReturn(runtimeFaulty);
        byte[] data = { 0x0A, 0x0B };
        RuntimeException ex = assertThrows(RuntimeException.class, () -> IOUtilities.transfer(mockConnection, data), "RuntimeException from write() must be propagated.");
        assertEquals("runtime write error", ex.getMessage());
    }

    @Test
    void testTransfer_CloseThrowsRuntimeException_Propagates()throws Exception {
        CloseRuntimeFaultyOutputStream runtimeClose = new CloseRuntimeFaultyOutputStream();
        when(mockConnection.getOutputStream()).thenReturn(runtimeClose);
        byte[] data = { (byte) 0xFF };
        RuntimeException ex = assertThrows(RuntimeException.class, () -> IOUtilities.transfer(mockConnection, data), "RuntimeException from close() must be propagated.");
        assertEquals("runtime close error", ex.getMessage());
        // Verify that the write succeeded before the runtime exception on close.
        assertArrayEquals(data, runtimeClose.getBytes(), "Data should be written before close() throws.");
    }

    @Test
    void testTransfer_CloseCalledExactlyOnce() throws Exception {
        CloseTrackingOutputStream tracking = new CloseTrackingOutputStream();
        when(mockConnection.getOutputStream()).thenReturn(tracking);
        byte[] data = { (byte) 0x55, (byte) 0x66 };
        IOUtilities.transfer(mockConnection, data);
        assertTrue(tracking.isClosed(), "The underlying stream must be closed by the try‑with‑resources block.");
        assertArrayEquals(data, tracking.getBytes(), "All bytes must be written before the stream is closed.");
    }
}