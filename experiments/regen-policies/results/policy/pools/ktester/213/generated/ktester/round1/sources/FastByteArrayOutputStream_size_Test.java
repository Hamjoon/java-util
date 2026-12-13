package com.cedarsoftware.util;

import org.junit.jupiter.api.*;
import java.io.IOException;
import java.io.OutputStream;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import java.io.ByteArrayOutputStream;
import java.util.stream.Stream;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.api.extension.ExtendWith;

@ExtendWith(MockitoExtension.class)
class FastByteArrayOutputStream_size_Test {

    private FastByteArrayOutputStream stream;

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh instance before each test.
        stream = new FastByteArrayOutputStream();
    }

    @AfterEach
    void teardownAfterEach() {
        // Help GC – not strictly required but keeps the pattern consistent.
        stream = null;
    }

    private static Stream<org.junit.jupiter.params.provider.Arguments> illegalOffsetLengthProvider() {
        byte[] sample = { 1, 2, 3, 4, 5 };
        return Stream.of(// negative offset
        org.junit.jupiter.params.provider.Arguments.of(sample, -1, 3), // negative length
        org.junit.jupiter.params.provider.Arguments.of(sample, 2, -1), // off+len > length
        org.junit.jupiter.params.provider.Arguments.of(sample, 4, 2));
    }

    @Test
    void size_isZeroImmediatelyAfterConstruction() {
        assertEquals(0, stream.size(), "A newly created FastByteArrayOutputStream must report size 0");
    }

    @Test
    void size_isZeroAfterConstructionWithPositiveInitialCapacity() {
        FastByteArrayOutputStream withCapacity = new FastByteArrayOutputStream(128);
        assertEquals(0, withCapacity.size(), "Even when constructed with a positive initial capacity, size should be 0");
    }

    @Test
    void size_throwsWhenConstructedWithNegativeInitialCapacity() {
        assertThrows(IllegalArgumentException.class, () -> new FastByteArrayOutputStream(-10), "Negative initial capacity must cause IllegalArgumentException");
    }

    @Test
    void size_incrementsAfterWritingSingleByte() throws IOException {
        // 'A'
        stream.write(0x41);
        assertEquals(1, stream.size(), "Size should be 1 after writing a single byte");
    }

    @Test
    void size_reflectsLengthAfterWritingByteArray() throws IOException {
        byte[] payload = "HelloWorld".getBytes();
        stream.write(payload);
        assertEquals(payload.length, stream.size(), "Size must equal the number of bytes written via write(byte[])");
    }

    @Test
    void size_reflectsLengthAfterWritingByteArrayWithOffsetAndLength() throws IOException {
        // 10 bytes
        byte[] payload = "ABCDEFGHIJ".getBytes();
        // write "CDEFG"
        stream.write(payload, 2, 5);
        assertEquals(5, stream.size(), "Size must equal the length argument when using write(byte[], off, len)");
        assertArrayEquals("CDEFG".getBytes(), stream.toByteArray(), "Content must match the slice that was written");
    }

    @Test
    void size_isZeroAfterReset() throws IOException {
        stream.write("some data".getBytes());
        assertTrue(stream.size() > 0, "Pre‑condition: size should be > 0 after a write");
        stream.reset();
        assertEquals(0, stream.size(), "Size must return to 0 after reset()");
    }

    @Test
    void size_updatesWhenUsingWriteBytesHelper() throws IOException {
        // writeBytes is a convenience that forwards to write(byte[])
        byte[] data = { 10, 20, 30, 40 };
        stream.writeBytes(data);
        assertEquals(data.length, stream.size(), "Size must reflect the number of bytes written via writeBytes()");
        assertArrayEquals(data, stream.toByteArray(), "Content must match what was supplied to writeBytes()");
    }

    @Test
    void size_isUnchangedAfterWriteToAnotherStream() throws IOException {
        stream.write("abc".getBytes());
        int sizeBefore = stream.size();
        // any OutputStream
        OutputStream sink = new ByteArrayOutputStream();
        stream.writeTo(sink);
        assertEquals(sizeBefore, stream.size(), "Calling writeTo must not modify the internal size");
    }

    @Test
    void size_growsCorrectlyWhenBufferExpands() throws IOException {
        // The internal buffer starts at 32 bytes (default). Write more than that.
        byte[] many = new byte[70];
        for (int i = 0; i < many.length; i++) {
            many[i] = (byte) i;
        }
        stream.write(many);
        assertEquals(many.length, stream.size(), "Size must reflect all bytes after multiple writes causing buffer growth");
    }

    @Test
    void size_isConsistentWhenUsedInCompressionUtility() throws IOException {
        // Simulate the usage pattern shown in the documentation.
        FastByteArrayOutputStream original = new FastByteArrayOutputStream();
        original.write("payload".getBytes());
        FastByteArrayOutputStream compressed = new FastByteArrayOutputStream();
        // The compressBytes method internally uses original.size()
        // Here we just verify that size() returns the expected value.
        assertEquals("payload".getBytes().length, original.size(), "Original stream size must equal the length of the data written");
    }

    @Test
    void size_isZeroAfterWritingZeroLengthArray() throws IOException {
        stream.writeBytes(new byte[0]);
        assertEquals(0, stream.size(), "Writing an empty array must not change the size");
    }

    @Test
    void size_isZeroAfterWritingZeroLengthWithOffset() throws IOException {
        byte[] data = "abc".getBytes();
        // off=1, len=0
        stream.write(data, 1, 0);
        assertEquals(0, stream.size(), "Zero‑length write with a valid offset must leave size unchanged");
    }

    @Test
    void size_throwsNullPointerExceptionWhenWriteBytesNullArray() {
        assertThrows(NullPointerException.class, () -> stream.writeBytes(null), "writeBytes(null) must throw NullPointerException");
    }

    @Test
    void size_throwsNullPointerExceptionWhenWriteNullArrayWithOffset() {
        assertThrows(NullPointerException.class, () -> stream.write(null, 0, 1), "write(null, off, len) must throw NullPointerException");
    }

    @ParameterizedTest
    @MethodSource("illegalOffsetLengthProvider")
    void size_throwsIndexOutOfBoundsForIllegalOffsetLength(byte[] data, int off, int len) {
        assertThrows(IndexOutOfBoundsException.class, () -> stream.write(data, off, len), "write with illegal offset/length must throw IndexOutOfBoundsException");
    }

    @Test
    void size_afterWriteAfterReset() throws IOException {
        // Write 2 bytes, reset, then write 4 single bytes.
        stream.writeBytes(new byte[] { 1, 2 });
        stream.reset();
        stream.write(10);
        stream.write(20);
        stream.write(30);
        stream.write(40);
        assertEquals(4, stream.size(), "After reset, size should reflect only the subsequent writes");
    }

    @Test
    void size_multipleResetsYieldZero() throws IOException {
        stream.writeBytes(new byte[] { 1, 2, 3, 4, 5 });
        stream.reset();
        stream.writeBytes(new byte[] { 9, 8 });
        stream.reset();
        assertEquals(0, stream.size(), "After the second reset the size must be 0");
    }

    @Test
    void size_isUnchangedAfterClose() throws IOException {
        stream.writeBytes(new byte[] { 1, 2, 3 });
        // close should not affect the count
        stream.close();
        assertEquals(3, stream.size(), "Close must not modify the size");
    }

    @Test
    void writeAfterClose_throwsIOExceptionAndSizeUnchanged() throws IOException {
        stream.writeBytes(new byte[] { 1, 2, 3 });
        stream.close();
        int sizeBefore = stream.size();
        assertThrows(IOException.class, () -> stream.write(0x55), "Writing after close should throw IOException");
        assertEquals(sizeBefore, stream.size(), "Size must remain unchanged after a failed write post‑close");
    }

    @Test
    void size_largeWriteTriggersBufferExpansion() throws IOException {
        // 1,000,000 bytes is well beyond the default internal buffer.
        byte[] huge = new byte[1_000_000];
        stream.writeBytes(huge);
        assertEquals(1_000_000, stream.size(), "Size must report the total number of bytes after a massive write");
    }

    @Test
    void size_isConsistentAfterToByteArray() throws IOException {
        stream.writeBytes(new byte[] { 9, 8, 7, 6, 5, 4, 3 });
        // should be a defensive copy
        byte[] copy = stream.toByteArray();
        assertArrayEquals(new byte[] { 9, 8, 7, 6, 5, 4, 3 }, copy, "toByteArray must return the exact data written");
        assertEquals(7, stream.size(), "Calling toByteArray must not modify the size");
    }

    @Test
    void size_isConsistentAfterToString() throws IOException {
        // 4 bytes
        stream.write("test".getBytes());
        String asString = stream.toString();
        assertEquals("test", asString, "toString should produce the correct textual representation");
        assertEquals(4, stream.size(), "Calling toString must not affect the size");
    }

    @Test
    void size_isConsistentAfterWriteTo() throws IOException {
        stream.writeBytes(new byte[] { 1, 2, 3, 4, 5, 6 });
        OutputStream sink = new ByteArrayOutputStream();
        stream.writeTo(sink);
        assertEquals(6, stream.size(), "After writeTo the original stream's size must stay unchanged");
    }

    @Test
    void size_countsLowOrderByteOnlyWhenWritingIntBeyondByteRange() throws IOException {
        // low byte 0x34
        stream.write(0x1234);
        // low byte 0xEE
        stream.write(0xFFEE);
        // low byte 0xFF
        stream.write(-1);
        assertEquals(3, stream.size(), "Each write(int) should contribute exactly one byte to the size");
        // Verify the actual bytes for extra confidence
        assertArrayEquals(new byte[] { 0x34, (byte) 0xEE, (byte) 0xFF }, stream.toByteArray(), "The stored bytes must be the low‑order bytes of the int arguments");
    }
}