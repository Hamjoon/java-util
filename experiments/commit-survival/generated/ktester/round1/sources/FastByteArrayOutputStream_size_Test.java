package com.cedarsoftware.util;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class FastByteArrayOutputStream_size_Test {

    /**
     * Initial size – always 0 for a fresh instance.
     */
    static Stream<Arguments> initialSizeProvider() {
        return Stream.of(Arguments.of(0));
    }

    @Test
    void sizeIsZeroImmediatelyAfterConstruction() {
        FastByteArrayOutputStream stream = new FastByteArrayOutputStream();
        assertEquals(0, stream.size(), "A newly created stream must report size 0");
    }

    @Test
    void sizeReflectsNumberOfWrittenBytes_singleByteWrites() {
        FastByteArrayOutputStream stream = new FastByteArrayOutputStream();
        // 'A'
        stream.write(0x41);
        assertEquals(1, stream.size());
        // 'B'
        stream.write(0x42);
        assertEquals(2, stream.size());
        // 'C'
        stream.write(0x43);
        assertEquals(3, stream.size());
    }

    @Test
    void sizeReflectsNumberOfWrittenBytes_byteArrayWrites() {
        FastByteArrayOutputStream stream = new FastByteArrayOutputStream();
        byte[] data = "Hello".getBytes();
        // write whole array
        stream.write(data, 0, data.length);
        assertEquals(data.length, stream.size());
        // write a subset (offset + length)
        // "ell"
        stream.write(data, 1, 3);
        assertEquals(data.length + 3, stream.size());
    }

    @Test
    void sizeIsResetToZeroAfterCallingReset()throws Exception {
        FastByteArrayOutputStream stream = new FastByteArrayOutputStream();
        stream.write("some data".getBytes());
        assertTrue(stream.size() > 0, "pre‑condition: size should be > 0 before reset");
        stream.reset();
        assertEquals(0, stream.size(), "size must be 0 after reset()");
    }

    @Test
    void sizeDoesNotChangeAfterClose()throws Exception {
        FastByteArrayOutputStream stream = new FastByteArrayOutputStream();
        stream.write("payload".getBytes());
        int sizeBeforeClose = stream.size();
        assertDoesNotThrow(stream::close, "close() should not throw");
        assertEquals(sizeBeforeClose, stream.size(), "size must remain unchanged after close()");
    }

    @Test
    void sizeMatchesByteArrayLengthReturnedByToByteArray()throws Exception {
        FastByteArrayOutputStream stream = new FastByteArrayOutputStream();
        byte[] payload = "binary data".getBytes();
        stream.write(payload);
        byte[] result = stream.toByteArray();
        assertEquals(payload.length, result.length, "toByteArray() length must equal payload length");
        assertEquals(payload.length, stream.size(), "size() must equal payload length");
    }

    @Test
    void sizeWorksWhenStreamIsUsedAsTargetInCompressionUtility() throws Exception {
        // Simulate the usage pattern shown in the documentation:
        // compress original bytes into a new FastByteArrayOutputStream.
        FastByteArrayOutputStream original = new FastByteArrayOutputStream();
        original.write("compress me".getBytes());
        FastByteArrayOutputStream compressed = new FastByteArrayOutputStream();
        // The utility method from the documentation (re‑implemented inline)
        java.util.zip.DeflaterOutputStream gzipStream = new java.util.zip.DeflaterOutputStream(compressed);
        gzipStream.write(original.toByteArray(), 0, original.size());
        gzipStream.close();
        // The compressed stream must have a size > 0 (compressed data)
        assertTrue(compressed.size() > 0, "Compressed stream should contain some bytes");
    }

    @ParameterizedTest(name = "Initial size should be {0}")
    @MethodSource("initialSizeProvider")
    void testInitialSize(int expected) {
        FastByteArrayOutputStream stream = new FastByteArrayOutputStream();
        assertEquals(expected, stream.size(), "A newly created FastByteArrayOutputStream should report size 0 before any write operations.");
    }

    /**
     * Single‑byte write should increase size to 1.
     */
    @Test
    void testSizeAfterSingleByteWrite() {
        FastByteArrayOutputStream stream = new FastByteArrayOutputStream();
        stream.write(0x55);
        assertEquals(1, stream.size(), "Write a single byte using write(int b) and verify size() returns 1.");
    }

    /**
     * Whole‑array write of length 5.
     */
    @Test
    void testSizeAfterMultipleByteArrayWrite()throws Exception {
        FastByteArrayOutputStream stream = new FastByteArrayOutputStream();
        byte[] data = new byte[] { 1, 2, 3, 4, 5 };
        stream.write(data);
        assertEquals(5, stream.size(), "Write a byte array of length 5 using write(byte[] b) and verify size() returns 5.");
    }

    /**
     * Write with offset 1 and length 3 – should count only the three bytes.
     */
    @Test
    void testSizeAfterWriteWithOffsetAndLength() {
        FastByteArrayOutputStream stream = new FastByteArrayOutputStream();
        byte[] data = new byte[] { 10, 20, 30, 40, 50 };
        // writes 20,30,40
        stream.write(data, 1, 3);
        assertEquals(3, stream.size(), "Write a 5‑byte array with offset 1 and length 3 using write(byte[] b, int off, int len); size() should be 3.");
    }

    /**
     * Zero‑length write must leave size unchanged (still 0).
     */
    @Test
    void testSizeAfterZeroLengthWrite() {
        FastByteArrayOutputStream stream = new FastByteArrayOutputStream();
        stream.write(new byte[0], 0, 0);
        assertEquals(0, stream.size(), "Call write(new byte[0]) (or write(byte[] b, 0, 0)) on a fresh stream; size() must remain 0.");
    }

    /**
     * After writing some data and calling reset(), size returns to 0.
     */
    @Test
    void testSizeAfterReset()throws Exception {
        FastByteArrayOutputStream stream = new FastByteArrayOutputStream();
        stream.write("abc".getBytes());
        stream.reset();
        assertEquals(0, stream.size(), "Write some bytes, call reset(), then size() should be 0.");
    }

    /**
     * writeBytes(byte[]) should increase size accordingly.
     */
    @Test
    void testSizeAfterWriteBytesMethod() {
        FastByteArrayOutputStream stream = new FastByteArrayOutputStream();
        byte[] data = new byte[] { 9, 8, 7, 6 };
        stream.writeBytes(data);
        assertEquals(4, stream.size(), "Use writeBytes(byte[] b) to write a 4‑byte array; size() must report 4.");
    }

    /**
     * close() must not affect the reported size.
     */
    @Test
    void testSizeAfterCloseNoEffect() {
        FastByteArrayOutputStream stream = new FastByteArrayOutputStream();
        stream.write(0x01);
        stream.write(0x02);
        assertEquals(2, stream.size(), "Pre‑condition: size should be 2 after two writes.");
        assertDoesNotThrow(stream::close);
        assertEquals(2, stream.size(), "Write two bytes, close() the stream, then size() should still return 2.");
    }

    /**
     * Consecutive writes (3 bytes then 4 bytes) should sum to 7.
     */
    @Test
    void testSizeAfterConsecutiveWrites()throws Exception {
        FastByteArrayOutputStream stream = new FastByteArrayOutputStream();
        stream.write(new byte[] { 1, 2, 3 });
        stream.write(new byte[] { 4, 5, 6, 7 });
        assertEquals(7, stream.size(), "Write 3 bytes, then write a 4‑byte array; size() should be 7.");
    }
}