package com.cedarsoftware.util;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.*;
import java.io.*;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.stream.Stream;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.params.provider.Arguments;

@ExtendWith(MockitoExtension.class)
class IOUtilities_transfer_7_Test {

    /**
     * Sample data used by the tests – 10 KB of deterministic bytes.
     */
    private static final byte[] SAMPLE_DATA = new byte[10 * 1024];

    /**
     * 10 KB deterministic data used by many tests.
     */
    private static final byte[] SAMPLE_10KB = new byte[10 * 1024];

    /**
     * 32 KB (the internal buffer size)
     */
    private static final int BUFFER_SIZE = 32768;

    /**
     * InputStream that throws an IOException on the first read.
     */
    private static class ThrowingInputStream extends InputStream {

        @Override
        public int read() throws IOException {
            throw new IOException("read error");
        }
    }

    /**
     * InputStream that returns a custom count (including illegal values).
     */
    private static class CountReturningInputStream extends InputStream {

        private final int[] counts;

        private int idx = 0;

        CountReturningInputStream(int... counts) {
            this.counts = counts;
        }

        @Override
        public int read(byte[] b, int off, int len) {
            if (idx >= counts.length) {
                return -1;
            }
            int count = counts[idx++];
            // mimic the contract: copy dummy data only if count > 0
            if (count > 0) {
                int copy = Math.min(count, Math.min(b.length - off, len));
                for (int i = 0; i < copy; i++) {
                    b[off + i] = (byte) i;
                }
                return copy;
            }
            // could be 0 or a negative illegal value
            return count;
        }

        @Override
        public int read() {
            // not used in these tests
            return -1;
        }
    }

    /**
     * OutputStream that throws an IOException on the first write.
     */
    private static class ThrowingOutputStream extends OutputStream {

        private boolean first = true;

        @Override
        public void write(byte[] b, int off, int len) throws IOException {
            if (first) {
                first = false;
                throw new IOException("write error");
            }
            // otherwise discard
        }

        @Override
        public void write(int b) {
            // not used
        }
    }

    /**
     * OutputStream that throws a RuntimeException on the first write.
     */
    private static class RuntimeThrowingOutputStream extends OutputStream {

        private boolean first = true;

        @Override
        public void write(byte[] b, int off, int len) {
            if (first) {
                first = false;
                throw new RuntimeException("unexpected write failure");
            }
        }

        @Override
        public void write(int b) {
            // not used
        }
    }

    @BeforeAll
    static void setupBeforeAll() {
        // Initialise deterministic content once for all tests.
        for (int i = 0; i < SAMPLE_DATA.length; i++) {
            SAMPLE_DATA[i] = (byte) (i % 256);
        }
        for (int i = 0; i < SAMPLE_10KB.length; i++) {
            SAMPLE_10KB[i] = (byte) (i & 0xFF);
        }
    }

    private static Stream<Arguments> exactAndMultipleBufferSizes() {
        byte[] exact = new byte[BUFFER_SIZE];
        byte[] multiple = new byte[BUFFER_SIZE * 2];
        for (int i = 0; i < exact.length; i++) exact[i] = (byte) (i & 0xFF);
        for (int i = 0; i < multiple.length; i++) multiple[i] = (byte) ((i + 1) & 0xFF);
        return Stream.of(Arguments.of("exact", exact, 1, BUFFER_SIZE), Arguments.of("multiple", multiple, 2, BUFFER_SIZE));
    }

    /**
     * Verifies that data is copied from the input stream to the output stream
     * when no {@link TransferCallback} is supplied.
     */
    @Test
    void transfer_withoutCallback_copiesAllBytes() throws IOException {
        // GIVEN
        InputStream in = new ByteArrayInputStream(SAMPLE_DATA);
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        // WHEN
        IOUtilities.transfer(in, out, null);
        // THEN
        assertArrayEquals(SAMPLE_DATA, out.toByteArray(), "All bytes must be transferred when the callback is null");
    }

    /**
     * Verifies that the callback receives the exact byte buffer and count for each
     * chunk written and that the transfer completes when the callback never cancels.
     */
    @Test
    void transfer_withCallback_reportsAllChunks() throws IOException {
        // GIVEN
        InputStream in = new ByteArrayInputStream(SAMPLE_DATA);
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        // Use a real buffer size (32 KB) to ensure the whole payload fits in a single read.
        IOUtilities.TransferCallback callback = mock(IOUtilities.TransferCallback.class);
        when(callback.isCancelled()).thenReturn(false);
        // WHEN
        IOUtilities.transfer(in, out, callback);
        // THEN
        assertArrayEquals(SAMPLE_DATA, out.toByteArray(), "All bytes must be transferred to the output stream");
        // Capture the arguments passed to the callback.
        ArgumentCaptor<byte[]> bufferCaptor = ArgumentCaptor.forClass(byte[].class);
        ArgumentCaptor<Integer> countCaptor = ArgumentCaptor.forClass(Integer.class);
        verify(callback, atLeastOnce()).bytesTransferred(bufferCaptor.capture(), countCaptor.capture());
        // Verify that each reported count matches the number of bytes actually written.
        int totalReported = 0;
        for (int i = 0; i < countCaptor.getAllValues().size(); i++) {
            int count = countCaptor.getAllValues().get(i);
            totalReported += count;
            // The buffer passed to the callback must contain at least `count` valid bytes.
            assertTrue(count > 0 && count <= BUFFER_SIZE, "Callback count must be within the transfer buffer limits");
        }
        assertEquals(SAMPLE_DATA.length, totalReported, "Sum of all callback counts must equal the total number of transferred bytes");
    }

    /**
     * Verifies that a callback that returns {@code true} from {@code isCancelled()}
     * aborts the transfer after the current chunk.
     */
    @Test
    void transfer_withCancellingCallback_stopsEarly() throws IOException {
        // GIVEN
        InputStream in = new ByteArrayInputStream(SAMPLE_DATA);
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        // The callback will cancel after the first invocation.
        IOUtilities.TransferCallback callback = mock(IOUtilities.TransferCallback.class);
        // first call → false, second → true
        when(callback.isCancelled()).thenReturn(false, true);
        // WHEN
        IOUtilities.transfer(in, out, callback);
        // THEN
        // At most two reads could have happened: the first full buffer and a second partial one.
        // The output must be smaller than the full source data.
        assertTrue(out.size() < SAMPLE_DATA.length, "Transfer should stop before all bytes are written when cancelled");
        // Verify that the callback was invoked at least once.
        verify(callback, atLeastOnce()).bytesTransferred(any(byte[].class), anyInt());
        // Verify that after cancellation the callback's `isCancelled` was consulted.
        verify(callback, atLeast(2)).isCancelled();
    }

    @Test
    void transfer_callbackNull_andEmptyInput_copiesNothing() throws IOException {
        // GIVEN
        InputStream in = new ByteArrayInputStream(new byte[0]);
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        // WHEN
        IOUtilities.transfer(in, out, null);
        // THEN
        assertEquals(0, out.size(), "Empty input must produce empty output");
    }

    @Test
    void transfer_inputThrowsIOException_propagates() {
        // GIVEN
        InputStream in = new ThrowingInputStream();
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        // WHEN / THEN
        IOException ex = assertThrows(IOException.class, () -> IOUtilities.transfer(in, out, null));
        assertEquals("read error", ex.getMessage());
        assertEquals(0, out.size(), "No data should be written after a read failure");
    }

    @Test
    void transfer_outputThrowsIOException_propagates() throws IOException {
        // GIVEN
        InputStream in = new ByteArrayInputStream(new byte[] { 1, 2, 3, 4 });
        OutputStream out = new ThrowingOutputStream();
        // WHEN / THEN
        IOException ex = assertThrows(IOException.class, () -> IOUtilities.transfer(in, out, null));
        assertEquals("write error", ex.getMessage());
        // The first write fails before any data is actually stored, so the output remains empty.
        assertEquals(0, ((ByteArrayOutputStream) out).size(), "No bytes should be successfully written");
    }

    @Test
    void transfer_outputThrowsRuntimeException_propagates() {
        // GIVEN
        InputStream in = new ByteArrayInputStream(new byte[] { 9, 8, 7, 6 });
        OutputStream out = new RuntimeThrowingOutputStream();
        // WHEN / THEN
        RuntimeException ex = assertThrows(RuntimeException.class, () -> IOUtilities.transfer(in, out, null));
        assertEquals("unexpected write failure", ex.getMessage());
    }

    @Test
    void transfer_callbackThrowsInBytesTransferred_propagates() throws IOException {
        // GIVEN
        InputStream in = new ByteArrayInputStream(new byte[] { 5, 6, 7, 8 });
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        IOUtilities.TransferCallback cb = mock(IOUtilities.TransferCallback.class);
        // first call to bytesTransferred throws
        doThrow(new RuntimeException("callback error")).when(cb).bytesTransferred(any(byte[].class), anyInt());
        when(cb.isCancelled()).thenReturn(false);
        // WHEN / THEN
        RuntimeException ex = assertThrows(RuntimeException.class, () -> IOUtilities.transfer(in, out, cb));
        assertEquals("callback error", ex.getMessage());
        // The 4 bytes are already written before the exception bubbles up.
        assertArrayEquals(new byte[] { 5, 6, 7, 8 }, out.toByteArray(), "Data written before the callback exception must remain");
    }

    @Test
    void transfer_callbackThrowsInIsCancelled_propagates() throws IOException {
        // GIVEN
        InputStream in = new ByteArrayInputStream(new byte[] { 9, 10, 11, 12 });
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        IOUtilities.TransferCallback cb = mock(IOUtilities.TransferCallback.class);
        // bytesTransferred works fine
        when(cb.isCancelled()).thenThrow(new RuntimeException("cancel check error"));
        // we still need to allow bytesTransferred to be called once
        doNothing().when(cb).bytesTransferred(any(byte[].class), anyInt());
        // WHEN / THEN
        RuntimeException ex = assertThrows(RuntimeException.class, () -> IOUtilities.transfer(in, out, cb));
        assertEquals("cancel check error", ex.getMessage());
        // All 4 bytes have been written before the cancellation check fails.
        assertArrayEquals(new byte[] { 9, 10, 11, 12 }, out.toByteArray(), "Data transferred before the cancellation exception must remain");
    }

    @Test
    void transfer_zeroByteReadHandledCorrectly() throws IOException {
        // GIVEN
        InputStream in = new InputStream() {

            private int calls = 0;

            @Override
            public int read(byte[] b, int off, int len) {
                calls++;
                // first call returns 0, second signals EOF
                return (calls == 1) ? 0 : -1;
            }

            @Override
            public int read() {
                return -1;
            }
        };
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        IOUtilities.TransferCallback cb = mock(IOUtilities.TransferCallback.class);
        when(cb.isCancelled()).thenReturn(false);
        // WHEN
        IOUtilities.transfer(in, out, cb);
        // THEN
        assertEquals(0, out.size(), "No data should be written when the only read returns 0");
        verify(cb, times(1)).bytesTransferred(any(byte[].class), eq(0));
        verify(cb, atLeast(1)).isCancelled();
    }

    @Test
    void transfer_negativeCountOtherThanMinusOne_throws() {
        // GIVEN
        InputStream in = new CountReturningInputStream(-2, -1);
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        // WHEN / THEN
        assertThrows(IndexOutOfBoundsException.class, () -> IOUtilities.transfer(in, out, null), "A negative count other than -1 should cause an exception in OutputStream.write");
    }

    @Test
    void transfer_countLargerThanBuffer_throws() {
        // GIVEN
        // 50 000 > 32768
        InputStream in = new CountReturningInputStream(50000, -1);
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        // WHEN / THEN
        assertThrows(IndexOutOfBoundsException.class, () -> IOUtilities.transfer(in, out, null), "Count larger than the supplied buffer must cause an exception");
    }

    @Test
    void transfer_nullInputStream_throwsNPE() {
        // GIVEN
        InputStream in = null;
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        // WHEN / THEN
        assertThrows(NullPointerException.class, () -> IOUtilities.transfer(in, out, null));
    }

    @Test
    void transfer_nullOutputStream_throwsNPE() {
        // GIVEN
        InputStream in = new ByteArrayInputStream(new byte[] { 1, 2, 3 });
        OutputStream out = null;
        // WHEN / THEN
        assertThrows(NullPointerException.class, () -> IOUtilities.transfer(in, out, null));
    }

    @ParameterizedTest(name = "transfer_{0}_bufferSize")
    @MethodSource("exactAndMultipleBufferSizes")
    void transfer_exactOrMultipleBuffer(String name, byte[] data, int expectedCalls, int expectedCountPerCall) throws IOException {
        // GIVEN
        InputStream in = new ByteArrayInputStream(data);
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        IOUtilities.TransferCallback cb = mock(IOUtilities.TransferCallback.class);
        when(cb.isCancelled()).thenReturn(false);
        // WHEN
        IOUtilities.transfer(in, out, cb);
        // THEN
        assertArrayEquals(data, out.toByteArray(), "All bytes must be transferred for " + name + " case");
        verify(cb, times(expectedCalls)).bytesTransferred(any(byte[].class), eq(expectedCountPerCall));
        verify(cb, atLeast(expectedCalls)).isCancelled();
    }

    @Test
    void transfer_justOverBufferSize() throws IOException {
        // GIVEN
        byte[] data = new byte[BUFFER_SIZE + 1];
        for (int i = 0; i < data.length; i++) data[i] = (byte) (i & 0xFF);
        InputStream in = new ByteArrayInputStream(data);
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        IOUtilities.TransferCallback cb = mock(IOUtilities.TransferCallback.class);
        when(cb.isCancelled()).thenReturn(false);
        // WHEN
        IOUtilities.transfer(in, out, cb);
        // THEN
        assertArrayEquals(data, out.toByteArray(), "All bytes must be transferred when size is just over the buffer");
        // first full buffer, then a single‑byte buffer
        verify(cb).bytesTransferred(any(byte[].class), eq(BUFFER_SIZE));
        verify(cb).bytesTransferred(any(byte[].class), eq(1));
        verify(cb, atLeast(2)).isCancelled();
    }

    @Test
    void transfer_cancelsAfterFirstIteration() throws IOException {
        // GIVEN
        // 100 KB > one buffer
        byte[] data = new byte[100 * 1024];
        for (int i = 0; i < data.length; i++) data[i] = (byte) (i & 0xFF);
        InputStream in = new ByteArrayInputStream(data);
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        IOUtilities.TransferCallback cb = mock(IOUtilities.TransferCallback.class);
        // After the first bytesTransferred call, isCancelled() will return true.
        when(cb.isCancelled()).thenReturn(false, true);
        doNothing().when(cb).bytesTransferred(any(byte[].class), anyInt());
        // WHEN
        IOUtilities.transfer(in, out, cb);
        // THEN
        assertEquals(BUFFER_SIZE, out.size(), "Transfer must stop after the first full buffer when cancellation occurs");
        verify(cb, times(1)).bytesTransferred(any(byte[].class), eq(BUFFER_SIZE));
        verify(cb, atLeast(2)).isCancelled();
    }

    @Test
    void transfer_cancelsAfterThirdIteration() throws IOException {
        // GIVEN
        int totalKB = 70;
        byte[] data = new byte[totalKB * 1024];
        for (int i = 0; i < data.length; i++) data[i] = (byte) (i & 0xFF);
        InputStream in = new ByteArrayInputStream(data);
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        IOUtilities.TransferCallback cb = mock(IOUtilities.TransferCallback.class);
        // Return false for first three checks, then true.
        when(cb.isCancelled()).thenReturn(false, false, false, true);
        doNothing().when(cb).bytesTransferred(any(byte[].class), anyInt());
        // WHEN
        IOUtilities.transfer(in, out, cb);
        // THEN
        int expectedBytes = BUFFER_SIZE * 3;
        assertEquals(expectedBytes, out.size(), "Only three buffer chunks should be written before cancellation");
        verify(cb, times(3)).bytesTransferred(any(byte[].class), anyInt());
        verify(cb, atLeast(4)).isCancelled();
    }

    @Test
    void transfer_callbackNeverCancels_largeInput_multipleCalls() throws IOException {
        // GIVEN
        // 100 KB
        int size = 100 * 1024;
        byte[] data = new byte[size];
        for (int i = 0; i < size; i++) data[i] = (byte) (i & 0xFF);
        InputStream in = new ByteArrayInputStream(data);
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        IOUtilities.TransferCallback cb = mock(IOUtilities.TransferCallback.class);
        when(cb.isCancelled()).thenReturn(false);
        doNothing().when(cb).bytesTransferred(any(byte[].class), anyInt());
        // WHEN
        IOUtilities.transfer(in, out, cb);
        // THEN
        assertArrayEquals(data, out.toByteArray(), "All data must be transferred when callback never cancels");
        int expectedCalls = (int) Math.ceil((double) size / BUFFER_SIZE);
        verify(cb, times(expectedCalls)).bytesTransferred(any(byte[].class), anyInt());
        verify(cb, atLeast(expectedCalls)).isCancelled();
    }
}
