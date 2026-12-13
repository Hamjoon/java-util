package com.cedarsoftware.util;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import java.io.*;
import java.lang.reflect.Field;

@ExtendWith(MockitoExtension.class)
class FastByteArrayOutputStream_writeTo_Test {

    /**
     * An OutputStream that always throws a checked IOException.
     */
    private static class FailingOutputStream extends OutputStream {

        @Override
        public void write(int b) throws IOException {
            throw new IOException("forced IOException");
        }

        @Override
        public void write(byte[] b, int off, int len) throws IOException {
            throw new IOException("forced IOException");
        }
    }

    /**
     * An OutputStream that always throws an unchecked IllegalStateException.
     */
    private static class RuntimeFailingOutputStream extends OutputStream {

        @Override
        public void write(int b) {
            throw new IllegalStateException("forced runtime failure");
        }

        @Override
        public void write(byte[] b, int off, int len) {
            throw new IllegalStateException("forced runtime failure");
        }
    }

    /**
     * Utility to set a private field via reflection.
     */
    private static void setPrivateField(Object target, String fieldName, Object value) throws Exception {
        Field f = target.getClass().getDeclaredField(fieldName);
        f.setAccessible(true);
        f.set(target, value);
    }

    @Test
    void testWriteToWritesCorrectBytes() throws IOException {
        // given
        FastByteArrayOutputStream fastOut = new FastByteArrayOutputStream();
        byte[] data = "Hello World".getBytes();
        fastOut.write(data);
        ByteArrayOutputStream target = new ByteArrayOutputStream();
        // when
        fastOut.writeTo(target);
        // then
        assertArrayEquals(data, target.toByteArray(), "The bytes written to the target OutputStream must match the internal buffer");
    }

    @Test
    void testWriteToPropagatesIOException(@Mock OutputStream failingOut) throws IOException {
        // given
        FastByteArrayOutputStream fastOut = new FastByteArrayOutputStream();
        fastOut.write("abc".getBytes());
        // Simulate an IOException when write(byte[], int, int) is called
        doThrow(new IOException("simulated failure")).when(failingOut).write(any(byte[].class), anyInt(), anyInt());
        // when / then
        IOException ex = assertThrows(IOException.class, () -> fastOut.writeTo(failingOut), "writeTo should re‑throw IOException from the underlying OutputStream");
        assertEquals("simulated failure", ex.getMessage());
    }

    @Test
    void testWriteToWithEmptyStreamDoesNotWrite() throws IOException {
        // given
        // no data written
        FastByteArrayOutputStream fastOut = new FastByteArrayOutputStream();
        ByteArrayOutputStream target = new ByteArrayOutputStream();
        // when
        fastOut.writeTo(target);
        // then
        assertEquals(0, target.size(), "When the FastByteArrayOutputStream is empty, writeTo must not write any bytes");
    }

    /**
     * writeToEmptyBuffer – the stream has never received data.
     */
    @Test
    void testWriteToEmptyBuffer() throws IOException {
        // empty
        FastByteArrayOutputStream fastOut = new FastByteArrayOutputStream();
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        fastOut.writeTo(out);
        assertEquals(0, out.size(), "FastByteArrayOutputStream with no data should leave the destination empty");
    }

    /**
     * writeToWithData – write using write(byte[],off,len) and verify exact bytes.
     */
    @Test
    void testWriteToWithData() throws IOException {
        FastByteArrayOutputStream fastOut = new FastByteArrayOutputStream();
        byte[] source = new byte[] { 10, 20, 30, 40, 50 };
        // use the three‑argument write method
        fastOut.write(source, 0, source.length);
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        fastOut.writeTo(out);
        assertArrayEquals(source, out.toByteArray(), "Destination must contain the exact byte sequence written to FastByteArrayOutputStream");
    }

    /**
     * writeToAfterReset – after reset() the stream should behave as empty.
     */
    @Test
    void testWriteToAfterReset() throws IOException {
        FastByteArrayOutputStream fastOut = new FastByteArrayOutputStream();
        fastOut.write(new byte[] { 1, 2, 3, 4 });
        // clear internal count
        fastOut.reset();
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        fastOut.writeTo(out);
        assertEquals(0, out.size(), "After reset() the stream should write zero bytes");
    }

    /**
     * writeToNullOutputStream – passing null should result in NPE.
     */
    @Test
    void testWriteToNullOutputStream()throws Exception {
        FastByteArrayOutputStream fastOut = new FastByteArrayOutputStream();
        fastOut.write(new byte[] { 9, 9, 9 });
        assertThrows(NullPointerException.class, () -> fastOut.writeTo(null), "Calling writeTo(null) must throw NullPointerException");
    }

    /**
     * writeToIOExceptionPropagation – custom OutputStream always throws IOException.
     */
    @Test
    void testWriteToIOExceptionPropagation()throws Exception {
        FastByteArrayOutputStream fastOut = new FastByteArrayOutputStream();
        fastOut.write(new byte[] { 5, 6, 7 });
        OutputStream failing = new FailingOutputStream();
        IOException ex = assertThrows(IOException.class, () -> fastOut.writeTo(failing), "writeTo must propagate IOException thrown by the underlying stream");
        assertEquals("forced IOException", ex.getMessage());
    }

    /**
     * writeToDoesNotAlterState – size() must stay the same after writeTo.
     */
    @Test
    void testWriteToDoesNotAlterState() throws IOException {
        FastByteArrayOutputStream fastOut = new FastByteArrayOutputStream();
        fastOut.write(new byte[] { 11, 22, 33, 44 });
        int sizeBefore = fastOut.size();
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        fastOut.writeTo(out);
        int sizeAfter = fastOut.size();
        assertEquals(sizeBefore, sizeAfter, "writeTo must not modify the internal count/size of FastByteArrayOutputStream");
    }

    /**
     * writeToUncheckedExceptionPropagation – RuntimeException should bubble up unchanged.
     */
    @Test
    void testWriteToUncheckedExceptionPropagation()throws Exception {
        FastByteArrayOutputStream fastOut = new FastByteArrayOutputStream();
        fastOut.write(new byte[] { 1, 2, 3 });
        OutputStream runtimeFail = new RuntimeFailingOutputStream();
        IllegalStateException ex = assertThrows(IllegalStateException.class, () -> fastOut.writeTo(runtimeFail), "Unchecked exceptions must propagate unchanged");
        assertEquals("forced runtime failure", ex.getMessage());
    }

    /**
     * writeToInternalBufferNull – reflectively set buf to null, expect NPE.
     */
    @Test
    void testWriteToInternalBufferNull() throws Exception {
        FastByteArrayOutputStream fastOut = new FastByteArrayOutputStream();
        // Ensure count is zero so that writeTo will attempt to write 0 bytes, but the NPE occurs
        // when out.write(buf, 0, count) tries to dereference buf.
        setPrivateField(fastOut, "buf", null);
        setPrivateField(fastOut, "count", 0);
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        assertThrows(NullPointerException.class, () -> fastOut.writeTo(out), "If internal buffer is null, writeTo should throw NullPointerException");
    }

    /**
     * writeToCountBeyondBuffer – set count > buf.length, expect ArrayIndexOutOfBoundsException.
     */
    @Test
    void testWriteToCountBeyondBuffer() throws Exception {
        FastByteArrayOutputStream fastOut = new FastByteArrayOutputStream();
        // Prepare a small buffer via reflection
        byte[] smallBuf = new byte[5];
        setPrivateField(fastOut, "buf", smallBuf);
        // Force count to a value larger than the buffer length
        setPrivateField(fastOut, "count", 10);
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        // The underlying ByteArrayOutputStream will accept any length, but the
        // failure occurs when FastByteArrayOutputStream tries to access the buffer.
        assertThrows(ArrayIndexOutOfBoundsException.class, () -> fastOut.writeTo(out), "When count exceeds buffer length, writeTo should throw ArrayIndexOutOfBoundsException");
    }
}