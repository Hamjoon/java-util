package com.cedarsoftware.util;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import java.io.*;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class IOUtilities_transfer_3_Test {

    private static final class ArgumentsHolder {

        final InputStream in;

        final OutputStream out;

        final Class<? extends Throwable> expectedException;

        final String description;

        ArgumentsHolder(InputStream in, OutputStream out, Class<? extends Throwable> expectedException, String description) {
            this.in = in;
            this.out = out;
            this.expectedException = expectedException;
            this.description = description;
        }

        @Override
        public String toString() {
            return description;
        }
    }

    private static Stream<ArgumentsHolder> nullArgumentProvider() {
        return Stream.of(new ArgumentsHolder(null, new ByteArrayOutputStream(), NullPointerException.class, "null InputStream"), new ArgumentsHolder(new ByteArrayInputStream(new byte[] { 1, 2, 3 }), null, NullPointerException.class, "null OutputStream"));
    }

    @Test
    void testTransferCopiesAllBytes() throws IOException {
        // GIVEN a non‑empty payload
        byte[] payload = "The quick brown fox jumps over the lazy dog".getBytes();
        InputStream in = new ByteArrayInputStream(payload);
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        // WHEN the transfer method is invoked
        IOUtilities.transfer(in, out);
        // THEN the output must contain exactly the same bytes as the input
        assertArrayEquals(payload, out.toByteArray(), "The output stream should contain exactly the same bytes as the input stream");
    }

    @Test
    void testTransferWithEmptyInput() throws IOException {
        // GIVEN an empty input stream
        InputStream emptyIn = new ByteArrayInputStream(new byte[0]);
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        // WHEN the transfer method is invoked
        IOUtilities.transfer(emptyIn, out);
        // THEN the output must also be empty
        assertEquals(0, out.size(), "Transferring an empty input should result in an empty output");
    }

    @Test
    void testTransferPropagatesIOExceptionFromOutput() throws IOException {
        // GIVEN a normal input and a mocked OutputStream that throws on write
        byte[] data = "some data".getBytes();
        InputStream in = new ByteArrayInputStream(data);
        OutputStream failingOut = mock(OutputStream.class);
        // Simulate a failure on the first write(byte[],int,int) call
        doThrow(new IOException("simulated write failure")).when(failingOut).write(any(byte[].class), anyInt(), anyInt());
        // WHEN / THEN the IOException must be propagated
        IOException ex = assertThrows(IOException.class, () -> IOUtilities.transfer(in, failingOut), "IOUtilities.transfer should propagate IOException thrown by the OutputStream");
        assertEquals("simulated write failure", ex.getMessage());
    }

    @Test
    void testTransferDoesNotCloseStreams() throws IOException {
        // GIVEN
        byte[] data = "keep-alive".getBytes();
        InputStream in = new ByteArrayInputStream(data);
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        // WHEN
        IOUtilities.transfer(in, out);
        // THEN
        // The streams should still be usable after the call.
        // Attempt to read the remaining bytes from the input (there should be none)
        assertEquals(-1, in.read(), "InputStream should remain open; reading after transfer should return EOF");
        // Attempt to write additional data to the output
        out.write("extra".getBytes());
        assertTrue(out.toString().contains("extra"), "OutputStream should remain open; additional writes must succeed");
    }

    @ParameterizedTest(name = "transfer throws {2} when {3}")
    @MethodSource("nullArgumentProvider")
    void testTransfer_NullArguments(ArgumentsHolder holder) {
        // GIVEN the arguments from the provider
        InputStream in = holder.in;
        OutputStream out = holder.out;
        // WHEN / THEN the expected exception is thrown
        assertThrows(holder.expectedException, () -> IOUtilities.transfer(in, out));
    }

    @Test
    void testTransfer_InputStreamReadIOException() {
        // GIVEN an InputStream that always throws IOException on read(byte[])
        InputStream badIn = new InputStream() {

            @Override
            public int read() throws IOException {
                throw new IOException("read error");
            }

            @Override
            public int read(byte[] b) throws IOException {
                throw new IOException("read error");
            }
        };
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        // WHEN / THEN the IOException must be propagated
        IOException ex = assertThrows(IOException.class, () -> IOUtilities.transfer(badIn, out), "If the InputStream throws IOException during read, transfer should propagate it.");
        assertEquals("read error", ex.getMessage());
    }

    @Test
    void testTransfer_OutputStreamWriteIOException() {
        // GIVEN a normal InputStream and an OutputStream that throws on write(byte[],int,int)
        InputStream in = new ByteArrayInputStream(new byte[] { 10, 20, 30, 40 });
        OutputStream badOut = new OutputStream() {

            @Override
            public void write(int b) throws IOException {
                // Not used by IOUtilities.transfer, but implement to satisfy contract
                throw new IOException("write int error");
            }

            @Override
            public void write(byte[] b, int off, int len) throws IOException {
                throw new IOException("write error");
            }
        };
        // WHEN / THEN the IOException must be propagated
        IOException ex = assertThrows(IOException.class, () -> IOUtilities.transfer(in, badOut), "If the OutputStream throws IOException during write, transfer should propagate it.");
        assertEquals("write error", ex.getMessage());
    }
}
