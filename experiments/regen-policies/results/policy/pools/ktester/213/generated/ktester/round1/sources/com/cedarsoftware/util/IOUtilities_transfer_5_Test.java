package com.cedarsoftware.util;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import java.net.URLConnection;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import java.io.*;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class IOUtilities_transfer_5_Test {

    private static final byte[] SAMPLE_BYTES = "Sample payload for IOUtilities.transfer".getBytes();

    @Mock
    private URLConnection mockConnection;

    @Mock
    private OutputStream mockOut;

    private static class SuccessfulTransferCase {

        final byte[] payload;

        final boolean expectEmpty;

        SuccessfulTransferCase(byte[] payload, boolean expectEmpty) {
            this.payload = payload;
            this.expectEmpty = expectEmpty;
        }
    }

    @BeforeEach
    void setupBeforeEach() throws IOException {
        // Configure the mocked URLConnection to return the mocked OutputStream
        when(mockConnection.getOutputStream()).thenReturn(mockOut);
    }

    @AfterEach
    void teardownAfterEach() {
        // Reset mocks after each test to avoid cross‑test interference
        reset(mockConnection, mockOut);
    }

    // ---------- Successful transfer (parameterized) ----------
    private static Stream<SuccessfulTransferCase> successfulTransferProvider() {
        return Stream.of(// non‑empty payload
        new SuccessfulTransferCase(new byte[] { 10, 20, 30 }, false), // empty payload
        new SuccessfulTransferCase(new byte[0], true));
    }

    @Test
    void transferWritesAllBytesAndClosesStream() throws IOException {
        // Act
        IOUtilities.transfer(mockConnection, SAMPLE_BYTES);
        // Assert – verify that the bytes were written exactly once
        verify(mockOut, times(1)).write(SAMPLE_BYTES);
        // Assert – verify that the stream was closed by the try‑with‑resources block
        verify(mockOut, times(1)).close();
    }

    @Test
    void transferThrowsWhenConnectionIsNull() {
        // Act & Assert
        NullPointerException ex = assertThrows(NullPointerException.class, () -> IOUtilities.transfer((URLConnection) null, SAMPLE_BYTES));
        assertTrue(ex.getMessage().contains("URLConnection cannot be null"));
    }

    @Test
    void transferThrowsWhenByteArrayIsNull() {
        // Act & Assert
        NullPointerException ex = assertThrows(NullPointerException.class, () -> IOUtilities.transfer(mockConnection, null));
        assertTrue(ex.getMessage().contains("byte array cannot be null"));
    }

    // ---------- Null checks order ----------
    @Test
    void transferBothArgumentsNullFailsOnConnectionFirst() {
        NullPointerException ex = assertThrows(NullPointerException.class, () -> IOUtilities.transfer((URLConnection) null, (byte[]) null));
        assertTrue(ex.getMessage().contains("URLConnection cannot be null"));
        // No need to check the second argument – it should never be evaluated.
    }

    @ParameterizedTest
    @MethodSource("successfulTransferProvider")
    void transferWritesBytesToBufferedOutputStream(SuccessfulTransferCase tc) throws IOException {
        // Arrange – capture bytes written to a real ByteArrayOutputStream
        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        OutputStream buffered = new BufferedOutputStream(baos);
        when(mockConnection.getOutputStream()).thenReturn(buffered);
        // Act
        IOUtilities.transfer(mockConnection, tc.payload);
        // Flush the BufferedOutputStream to ensure all data is written to the underlying BAOS
        buffered.flush();
        // Assert
        byte[] written = baos.toByteArray();
        if (tc.expectEmpty) {
            assertEquals(0, written.length, "Expected no bytes to be written for empty payload");
        } else {
            assertArrayEquals(tc.payload, written, "The bytes written must match the input payload");
        }
    }

    // ---------- Input array immutability ----------
    @Test
    void transferDoesNotModifySourceArray() throws IOException {
        byte[] source = new byte[] { 42, 43, 44 };
        byte[] copyBefore = source.clone();
        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        when(mockConnection.getOutputStream()).thenReturn(new BufferedOutputStream(baos));
        IOUtilities.transfer(mockConnection, source);
        assertArrayEquals(copyBefore, source, "Source byte array must remain unchanged after transfer");
    }

    // ---------- Large payload ----------
    @Test
    void transferHandlesLargePayload() throws IOException {
        // Build a 65,536‑byte array with incremental values (0‑255 repeated)
        byte[] large = new byte[65536];
        for (int i = 0; i < large.length; i++) {
            large[i] = (byte) (i & 0xFF);
        }
        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        when(mockConnection.getOutputStream()).thenReturn(new BufferedOutputStream(baos));
        IOUtilities.transfer(mockConnection, large);
        // Ensure all data has been flushed from the BufferedOutputStream
        baos.flush();
        assertArrayEquals(large, baos.toByteArray(), "The large payload must be transferred without loss or corruption");
    }

    // ---------- IOException propagation from write ----------
    @Test
    void transferPropagatesIOExceptionFromWrite() throws IOException {
        OutputStream throwingOut = new OutputStream() {

            @Override
            public void write(int b) throws IOException {
                throw new IOException("write error");
            }

            @Override
            public void write(byte[] b) throws IOException {
                throw new IOException("write error");
            }
        };
        when(mockConnection.getOutputStream()).thenReturn(throwingOut);
        IOException ex = assertThrows(IOException.class, () -> IOUtilities.transfer(mockConnection, new byte[] { 1 }));
        assertEquals("write error", ex.getMessage());
    }

    // ---------- IOException propagation from getOutputStream ----------
    @Test
    void transferPropagatesIOExceptionFromGetOutputStream() throws IOException {
        when(mockConnection.getOutputStream()).thenThrow(new IOException("cannot open stream"));
        IOException ex = assertThrows(IOException.class, () -> IOUtilities.transfer(mockConnection, new byte[] { 1, 2, 3 }));
        assertEquals("cannot open stream", ex.getMessage());
    }

    // ---------- Runtime exception from getOutputStream ----------
    @Test
    void transferPropagatesRuntimeExceptionFromGetOutputStream() throws IOException {
        when(mockConnection.getOutputStream()).thenThrow(new IllegalStateException("connection not open"));
        IllegalStateException ex = assertThrows(IllegalStateException.class, () -> IOUtilities.transfer(mockConnection, new byte[] { 9, 9, 9 }));
        assertEquals("connection not open", ex.getMessage());
    }

    // ---------- Runtime exception from write ----------
    @Test
    void transferPropagatesRuntimeExceptionFromWrite() throws IOException {
        OutputStream runtimeOut = new OutputStream() {

            @Override
            public void write(int b) {
                throw new NullPointerException("null buffer");
            }

            @Override
            public void write(byte[] b) {
                throw new NullPointerException("null buffer");
            }
        };
        when(mockConnection.getOutputStream()).thenReturn(runtimeOut);
        NullPointerException ex = assertThrows(NullPointerException.class, () -> IOUtilities.transfer(mockConnection, new byte[] { 5, 6, 7 }));
        assertEquals("null buffer", ex.getMessage());
    }

    // ---------- OutputStream null handling ----------
    @Test
    void transferPropagatesNPEWhenOutputStreamIsNull()throws Exception {
        when(mockConnection.getOutputStream()).thenReturn(null);
        NullPointerException ex = assertThrows(NullPointerException.class, () -> IOUtilities.transfer(mockConnection, new byte[] { 5, 6, 7 }));
        // The NPE originates from BufferedOutputStream's constructor
        assertNotNull(ex.getMessage());
    }

    // ---------- Close exception propagation ----------
    @Test
    void transferPropagatesIOExceptionFromClose() throws IOException {
        OutputStream closeThrowingOut = new OutputStream() {

            @Override
            public void write(int b) {
                // successful write – do nothing
            }

            @Override
            public void write(byte[] b) {
                // successful write – do nothing
            }

            @Override
            public void close() throws IOException {
                throw new IOException("close error");
            }
        };
        when(mockConnection.getOutputStream()).thenReturn(closeThrowingOut);
        IOException ex = assertThrows(IOException.class, () -> IOUtilities.transfer(mockConnection, new byte[] { 9, 9, 9 }));
        assertEquals("close error", ex.getMessage());
    }

    // ---------- Suppressed exception handling ----------
    @Test
    void transferWriteAndCloseBothThrowSuppressedException() throws IOException {
        OutputStream bothThrowingOut = new OutputStream() {

            @Override
            public void write(int b) throws IOException {
                throw new IOException("write error");
            }

            @Override
            public void write(byte[] b) throws IOException {
                throw new IOException("write error");
            }

            @Override
            public void close() throws IOException {
                throw new IOException("close error");
            }
        };
        when(mockConnection.getOutputStream()).thenReturn(bothThrowingOut);
        IOException ex = assertThrows(IOException.class, () -> IOUtilities.transfer(mockConnection, new byte[] { 1, 2, 3 }));
        assertEquals("write error", ex.getMessage());
        // The close exception must be attached as a suppressed exception
        Throwable[] suppressed = ex.getSuppressed();
        assertEquals(1, suppressed.length, "Exactly one suppressed exception expected");
        assertEquals("close error", suppressed[0].getMessage());
    }
}