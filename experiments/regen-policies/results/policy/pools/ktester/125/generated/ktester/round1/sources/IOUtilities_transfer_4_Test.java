package com.cedarsoftware.util;

import org.junit.jupiter.api.*;
import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.io.InputStream;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.stream.Stream;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;
import org.junit.jupiter.api.extension.ExtendWith;

@ExtendWith(MockitoExtension.class)
class IOUtilities_transfer_4_Test {

    /**
     * Supplies a stream of byte arrays of different lengths for the parameterized test.
     */
    private static Stream<byte[]> provideBuffers() {
        return Stream.of(// zero length
        new byte[0], // 1 byte
        "a".getBytes(), // 5 bytes
        "Hello".getBytes(), // 128 zero‑filled bytes
        new byte[128], // longer string
        "The quick brown fox jumps over the lazy dog".getBytes());
    }

    /**
     * Verify that {@code IOUtilities.transfer(InputStream, byte[])} correctly reads the full
     * amount of data when the stream contains exactly the required number of bytes.
     */
    @Test
    void testTransferExactBytes() throws IOException {
        byte[] original = "Hello, IOUtilities!".getBytes();
        InputStream in = new ByteArrayInputStream(original);
        byte[] target = new byte[original.length];
        // invoke the method under test
        IOUtilities.transfer(in, target);
        assertArrayEquals(original, target, "The transferred bytes should match the source bytes");
    }

    /**
     * Verify that an {@link IOException} is thrown when the input stream does not provide
     * enough bytes to fill the supplied array.
     */
    @Test
    void testTransferInsufficientBytes() {
        // 5 bytes
        byte[] source = "short".getBytes();
        InputStream in = new ByteArrayInputStream(source);
        // request 10 bytes
        byte[] target = new byte[10];
        IOException ex = assertThrows(IOException.class, () -> IOUtilities.transfer(in, target));
        assertTrue(ex.getMessage().contains("Retry"), "Exception message should indicate a retry/partial transfer condition");
    }

    /**
     * Parameterized test that checks successful transfer for a range of
     * buffer sizes, including the edge case of a zero‑length array.
     */
    @ParameterizedTest
    @MethodSource("provideBuffers")
    void testTransferVariousSizes(byte[] source) throws IOException {
        InputStream in = new ByteArrayInputStream(source);
        byte[] target = new byte[source.length];
        IOUtilities.transfer(in, target);
        assertArrayEquals(source, target, "Transferred bytes must exactly match the source for size " + source.length);
    }

    /**
     * Simulates an {@link InputStream} that returns only a few bytes per
     * {@code read(byte[],int,int)} call (less than the requested length).
     * The method must keep looping until the target array is completely filled.
     */
    @Test
    void testTransferWithPartialReads() throws IOException {
        // Source data of length 10
        byte[] source = "ABCDEFGHIJ".getBytes();
        // Mocked InputStream
        InputStream in = mock(InputStream.class);
        // Simulate reading at most 3 bytes per invocation
        final int maxChunk = 3;
        // Counter to know how many bytes have already been "consumed"
        final int[] offset = { 0 };
        when(in.read(any(byte[].class), anyInt(), anyInt())).thenAnswer(invocation -> {
            byte[] buffer = invocation.getArgument(0);
            int off = invocation.getArgument(1);
            int len = invocation.getArgument(2);
            if (offset[0] >= source.length) {
                // end of stream
                return -1;
            }
            int toCopy = Math.min(maxChunk, Math.min(len, source.length - offset[0]));
            System.arraycopy(source, offset[0], buffer, off, toCopy);
            offset[0] += toCopy;
            return toCopy;
        });
        byte[] target = new byte[source.length];
        IOUtilities.transfer(in, target);
        assertArrayEquals(source, target, "All bytes must be transferred correctly despite partial reads");
        verify(in, atLeast(1)).read(any(byte[].class), anyInt(), anyInt());
    }

    /**
     * The underlying {@link InputStream} throws an {@link IOException}
     * after delivering some bytes. The utility method must propagate the exception.
     */
    @Test
    void testTransferPropagatesIOException() throws IOException {
        byte[] source = "PartialData".getBytes();
        InputStream in = mock(InputStream.class);
        // First read returns 5 bytes, second read throws IOException
        when(in.read(any(byte[].class), anyInt(), anyInt())).thenAnswer(invocation -> {
            byte[] buf = invocation.getArgument(0);
            int off = invocation.getArgument(1);
            System.arraycopy(source, 0, buf, off, 5);
            return 5;
        }).thenThrow(new IOException("Simulated read failure"));
        byte[] target = new byte[10];
        IOException ex = assertThrows(IOException.class, () -> IOUtilities.transfer(in, target));
        assertEquals("Simulated read failure", ex.getMessage(), "The original IOException should be propagated unchanged");
    }

    @Test
    void testTransferNullInputStream() {
        byte[] target = new byte[5];
        // Cast null to InputStream to disambiguate the overloaded method
        assertThrows(NullPointerException.class, () -> IOUtilities.transfer((InputStream) null, target), "Passing a null InputStream should result in NPE");
    }

    @Test
    void testTransferNullByteArray() {
        InputStream in = new ByteArrayInputStream(new byte[5]);
        // Cast null to byte[] to disambiguate the overloaded method
        assertThrows(NullPointerException.class, () -> IOUtilities.transfer(in, (byte[]) null), "Passing a null byte array should result in NPE");
    }

    @Test
    void testTransferEmptyStreamNonZeroTarget() {
        // empty stream
        InputStream in = new ByteArrayInputStream(new byte[0]);
        // expecting 4 bytes
        byte[] target = new byte[4];
        IOException ex = assertThrows(IOException.class, () -> IOUtilities.transfer(in, target));
        assertTrue(ex.getMessage().contains("Retry"), "Exception should indicate that not all bytes could be transferred");
    }
}
