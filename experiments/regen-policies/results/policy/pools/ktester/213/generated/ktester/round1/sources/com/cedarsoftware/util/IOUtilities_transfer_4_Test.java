package com.cedarsoftware.util;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.*;
import java.io.*;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class IOUtilities_transfer_4_Test {

    /* --------------------------------------------------------------
     *  Successful transfer scenarios – parameterized to cover several
     *  groups with a single test method.
     * -------------------------------------------------------------- */
    private static Stream<Arguments> successfulTransferProvider() {
        return Stream.of(// Exact size
        Arguments.of(new byte[] { 10, 20, 30, 40 }, new byte[] { 0, 0, 0, 0 }, new byte[] { 10, 20, 30, 40 }, "Exact size: array should be fully overwritten"), // Larger stream – only first N bytes are taken
        Arguments.of(new byte[] { 5, 6, 7, 8, 9, 10 }, new byte[] { 0, 0, 0, 0 }, new byte[] { 5, 6, 7, 8 }, "Larger stream: only first array.length bytes are read"), // Zero‑length array (both empty)
        Arguments.of(new byte[] {}, new byte[] {}, new byte[] {}, "Zero‑length array: nothing to read, no exception"), // Pre‑filled array – exact size overwrite
        Arguments.of(new byte[] { 100, 101, 102, 103 }, new byte[] { 1, 2, 3, 4 }, new byte[] { 100, 101, 102, 103 }, "Pre‑filled array should be completely overwritten"));
    }

    /**
     * Verify that {@code IOUtilities.transfer(InputStream, byte[])} reads the exact
     * number of bytes into the supplied array.
     */
    @Test
    void testTransferReadsAllBytes() throws IOException {
        // GIVEN
        byte[] expected = "Hello, world!".getBytes();
        InputStream in = new ByteArrayInputStream(expected);
        byte[] actual = new byte[expected.length];
        // WHEN
        IOUtilities.transfer(in, actual);
        // THEN
        assertArrayEquals(expected, actual, "The byte array returned by transfer should match the source data");
    }

    /**
     * When the supplied {@code InputStream} is {@code null} the method must
     * reject the call via {@code Convention.throwIfNull}. The exact exception type
     * depends on the implementation of {@code Convention}, but it is guaranteed
     * to be a {@link RuntimeException}. We therefore assert that *any* runtime
     * exception is thrown.
     */
    @Test
    void testTransferNullInputStream() {
        InputStream in = null;
        byte[] buffer = new byte[10];
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> IOUtilities.transfer(in, buffer));
        assertEquals("InputStream cannot be null", ex.getMessage(), "Exception message must match the contract");
    }

    /**
     * When the supplied byte array is {@code null} the method must reject the call.
     */
    @Test
    void testTransferNullByteArray() {
        InputStream in = new ByteArrayInputStream(new byte[] { 1, 2, 3 });
        byte[] buffer = null;
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> IOUtilities.transfer(in, buffer));
        assertEquals("byte array cannot be null", ex.getMessage(), "Exception message must match the contract");
    }

    /**
     * If the byte array is larger than the data available in the stream,
     * {@code DataInputStream.readFully} throws {@link EOFException}.
     */
    @Test
    void testTransferArrayLargerThanStream() {
        // GIVEN
        byte[] source = { 0x01, 0x02, 0x03 };
        InputStream in = new ByteArrayInputStream(source);
        // larger than source
        byte[] buffer = new byte[5];
        // WHEN / THEN
        assertThrows(EOFException.class, () -> IOUtilities.transfer(in, buffer), "When the buffer is larger than the stream, an EOFException should be thrown");
    }

    /**
     * If the byte array is smaller than the data available in the stream,
     * only the first {@code buffer.length} bytes are read; the remainder stays
     * in the stream. This behaviour is implicit in {@code DataInputStream.readFully}.
     */
    @Test
    void testTransferArraySmallerThanStream() throws IOException {
        // GIVEN
        byte[] source = { 10, 20, 30, 40, 50 };
        InputStream in = new ByteArrayInputStream(source);
        // smaller than source
        byte[] buffer = new byte[3];
        // WHEN
        IOUtilities.transfer(in, buffer);
        // THEN
        assertArrayEquals(new byte[] { 10, 20, 30 }, buffer, "Only the first three bytes should be read into the buffer");
        // The stream should now be positioned at the fourth byte.
        int next = in.read();
        assertEquals(40, next, "The underlying stream should have advanced past the bytes that were read");
    }

    @ParameterizedTest(name = "{3}")
    @MethodSource("successfulTransferProvider")
    void testSuccessfulTransfers(byte[] streamData, byte[] destination, byte[] expected, String description) throws IOException {
        InputStream in = new ByteArrayInputStream(streamData);
        // clone destination to avoid mutating the argument array used by other tests
        byte[] actual = destination.clone();
        IOUtilities.transfer(in, actual);
        assertArrayEquals(expected, actual, description);
    }

    /* --------------------------------------------------------------
     *  Edge case – empty stream with a non‑zero length array.
     * -------------------------------------------------------------- */
    @Test
    void testEmptyStreamNonZeroArray() {
        InputStream in = new ByteArrayInputStream(new byte[] {});
        byte[] buffer = new byte[] { 5, 5, 5 };
        EOFException ex = assertThrows(EOFException.class, () -> IOUtilities.transfer(in, buffer));
        // The original contents must stay untouched
        assertArrayEquals(new byte[] { 5, 5, 5 }, buffer, "Array should remain unchanged after immediate EOF");
    }

    /* --------------------------------------------------------------
     *  Partial read before EOF – verify that already‑read bytes stay.
     * -------------------------------------------------------------- */
    @Test
    void testPartialReadOnEofArrayState() {
        // only 2 bytes
        InputStream in = new ByteArrayInputStream(new byte[] { 1, 2 });
        byte[] buffer = new byte[] { 9, 9, 9, 9 };
        EOFException ex = assertThrows(EOFException.class, () -> IOUtilities.transfer(in, buffer));
        // First two positions should be overwritten, rest unchanged
        assertArrayEquals(new byte[] { 1, 2, 9, 9 }, buffer, "Array must contain the bytes read before EOF, remaining slots unchanged");
    }

    /* --------------------------------------------------------------
     *  IOException propagation – after first successful byte.
     * -------------------------------------------------------------- */
    @Test
    void testIOExceptionPropagationAfterPartialRead() {
        InputStream flaky = new InputStream() {

            private int count = 0;

            @Override
            public int read() throws IOException {
                if (count == 0) {
                    count++;
                    // 171 decimal
                    return 0xAB;
                }
                throw new IOException("simulated read failure");
            }
        };
        byte[] buffer = new byte[] { 0, 0, 0 };
        IOException ex = assertThrows(IOException.class, () -> IOUtilities.transfer(flaky, buffer));
        assertEquals("simulated read failure", ex.getMessage());
        // The first byte should have been written; the rest stay as default 0
        assertArrayEquals(new byte[] { (byte) 0xAB, 0, 0 }, buffer, "Array should contain the successfully read byte before the exception");
    }

    /* --------------------------------------------------------------
     *  Immediate IOException – no bytes should be written.
     * -------------------------------------------------------------- */
    @Test
    void testImmediateIOExceptionPropagation() {
        InputStream alwaysFail = new InputStream() {

            @Override
            public int read() throws IOException {
                throw new IOException("immediate failure");
            }
        };
        byte[] buffer = new byte[] { 0, 0, 0, 0 };
        IOException ex = assertThrows(IOException.class, () -> IOUtilities.transfer(alwaysFail, buffer));
        assertEquals("immediate failure", ex.getMessage());
        // No modification expected
        assertArrayEquals(new byte[] { 0, 0, 0, 0 }, buffer, "Array must remain unchanged when the stream fails immediately");
    }

    /* --------------------------------------------------------------
     *  RuntimeException propagation – unchecked exception should bubble up.
     * -------------------------------------------------------------- */
    @Test
    void testRuntimeExceptionPropagation() {
        InputStream bad = new InputStream() {

            @Override
            public int read() {
                throw new IllegalStateException("runtime failure");
            }
        };
        byte[] buffer = new byte[] { 9, 9, 9 };
        IllegalStateException ex = assertThrows(IllegalStateException.class, () -> IOUtilities.transfer(bad, buffer));
        assertEquals("runtime failure", ex.getMessage());
        // Array must stay untouched
        assertArrayEquals(new byte[] { 9, 9, 9 }, buffer, "Array must remain unchanged after unchecked exception");
    }

    /* --------------------------------------------------------------
     *  Transfer with a BufferedInputStream wrapper – ensure delegating works.
     * -------------------------------------------------------------- */
    @Test
    void testTransferWithBufferedInputStream() throws IOException {
        InputStream wrapped = new BufferedInputStream(new ByteArrayInputStream(new byte[] { 7, 8, 9, 10 }));
        byte[] buffer = new byte[4];
        IOUtilities.transfer(wrapped, buffer);
        assertArrayEquals(new byte[] { 7, 8, 9, 10 }, buffer, "BufferedInputStream should be read transparently");
    }
}
