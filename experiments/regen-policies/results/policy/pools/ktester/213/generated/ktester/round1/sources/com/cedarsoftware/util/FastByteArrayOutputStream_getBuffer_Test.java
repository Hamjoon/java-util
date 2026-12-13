package com.cedarsoftware.util;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.api.function.Executable;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.junit.jupiter.MockitoExtension;
import java.io.IOException;
import java.lang.reflect.Field;
import java.util.Arrays;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class FastByteArrayOutputStream_getBuffer_Test {

    private FastByteArrayOutputStream stream;

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh instance before each test to guarantee isolation
        stream = new FastByteArrayOutputStream();
    }

    @AfterEach
    void teardownAfterEach() {
        // Clear reference – not strictly required but keeps the pattern consistent
        stream = null;
    }

    /**
     * Sets a private field via reflection.
     *
     * @param target    the object whose field is to be modified
     * @param fieldName the name of the private field
     * @param value     the new value for the field
     * @throws Exception if reflection fails
     */
    private static void setPrivateField(Object target, String fieldName, Object value) throws Exception {
        Field f = target.getClass().getDeclaredField(fieldName);
        f.setAccessible(true);
        f.set(target, value);
    }

    @Test
    void getBufferReturnsEmptyArrayWhenNoDataWritten() {
        byte[] buffer = stream.getBuffer();
        assertNotNull(buffer, "Returned buffer should never be null");
        assertEquals(0, buffer.length, "Buffer length should be 0 when nothing has been written");
    }

    @Test
    void getBufferReturnsExactWrittenBytes() {
        byte[] data = "HelloWorld".getBytes();
        stream.write(data, 0, data.length);
        byte[] buffer = stream.getBuffer();
        assertArrayEquals(data, buffer, "Buffer should contain exactly the bytes that were written");
        assertEquals(data.length, stream.size(), "Size should match number of written bytes");
    }

    @Test
    void getBufferIsACopyNotReferenceToInternalArray()throws Exception {
        byte[] data = "abc".getBytes();
        stream.write(data);
        byte[] firstCopy = stream.getBuffer();
        // Mutate the returned copy
        firstCopy[0] = (byte) 'z';
        // Obtain a second copy and verify internal state was not altered
        byte[] secondCopy = stream.getBuffer();
        assertArrayEquals(data, secondCopy, "Internal buffer must remain unchanged after caller mutates returned array");
        assertNotSame(firstCopy, secondCopy, "Each call to getBuffer should return a new array instance");
    }

    @Test
    void getBufferAfterMultipleWritesAndResets()throws Exception {
        // First write
        stream.write(new byte[] { 1, 2, 3 });
        // Second write
        stream.write(new byte[] { 4, 5 });
        // Verify buffer content
        assertArrayEquals(new byte[] { 1, 2, 3, 4, 5 }, stream.getBuffer());
        // Reset the stream (using public reset method)
        stream.reset();
        assertEquals(0, stream.size(), "Size should be zero after reset");
        assertArrayEquals(new byte[0], stream.getBuffer(), "Buffer should be empty after reset");
        // Write again after reset
        stream.write(new byte[] { 9, 8, 7, 6 });
        assertArrayEquals(new byte[] { 9, 8, 7, 6 }, stream.getBuffer());
    }

    @Test
    void getBufferDoesNotExposeExtraCapacity()throws Exception {
        // Construct with a larger initial capacity than needed
        FastByteArrayOutputStream largeStream = new FastByteArrayOutputStream(1024);
        largeStream.write(new byte[] { 10, 20, 30 });
        byte[] buffer = largeStream.getBuffer();
        // The returned array length must equal the number of bytes written, not the internal capacity
        assertEquals(3, buffer.length, "Returned buffer length must match the count of written bytes, not the internal capacity");
        assertArrayEquals(new byte[] { 10, 20, 30 }, buffer);
    }

    @Test
    void nonEmptyBufferNoExpansion_usingWriteInt() throws IOException {
        // Write three distinct bytes via write(int)
        stream.write(1);
        stream.write(2);
        stream.write(3);
        byte[] expected = new byte[] { 1, 2, 3 };
        assertArrayEquals(expected, stream.getBuffer(), "Buffer should contain exactly the three written bytes");
        assertEquals(3, stream.size(), "Size must reflect three bytes written");
    }

    @Test
    void nonEmptyBufferNoExpansion_defensiveCopyAfterWriteInt() {
        stream.write(1);
        stream.write(2);
        stream.write(3);
        byte[] firstCopy = stream.getBuffer();
        // mutate external copy
        firstCopy[0] = 99;
        byte[] secondCopy = stream.getBuffer();
        assertArrayEquals(new byte[] { 1, 2, 3 }, secondCopy, "Internal buffer must stay unchanged after external mutation");
    }

    @Test
    void bufferExpansion_writing100Bytes()throws Exception {
        byte[] data = new byte[100];
        for (int i = 0; i < 100; i++) {
            data[i] = (byte) i;
        }
        stream.write(data);
        assertArrayEquals(data, stream.getBuffer(), "After expansion, getBuffer must return all 100 bytes");
    }

    @Test
    void resetBehaviorAfterWrite()throws Exception {
        stream.write(new byte[] { 5, 6, 7, 8 });
        stream.reset();
        assertEquals(0, stream.size(), "Size should be zero after reset");
        assertArrayEquals(new byte[0], stream.getBuffer(), "Buffer must be empty after reset");
    }

    @Test
    void writeWithOffsetAndLength() {
        byte[] src = new byte[] { 0, 1, 2, 3, 4, 5 };
        // writes 3,4,5
        stream.write(src, 3, 3);
        assertArrayEquals(new byte[] { 3, 4, 5 }, stream.getBuffer(), "Only the offset slice should be stored");
    }

    @Test
    void writeWithOffsetAndLength_defensiveCopy() {
        byte[] src = new byte[] { 0, 1, 2, 3, 4, 5 };
        stream.write(src, 3, 3);
        byte[] first = stream.getBuffer();
        first[0] = 99;
        byte[] second = stream.getBuffer();
        assertArrayEquals(new byte[] { 3, 4, 5 }, second, "Internal buffer must remain unchanged after external mutation");
    }

    @Test
    void multipleWritesCausingSuccessiveExpansions()throws Exception {
        // First 50 bytes
        byte[] first = new byte[50];
        for (int i = 0; i < 50; i++) first[i] = (byte) i;
        stream.write(first);
        // Next 100 bytes via writeBytes
        byte[] second = new byte[100];
        for (int i = 0; i < 100; i++) second[i] = (byte) (i + 50);
        stream.writeBytes(second);
        byte[] expected = new byte[150];
        for (int i = 0; i < 150; i++) expected[i] = (byte) i;
        assertArrayEquals(expected, stream.getBuffer(), "Buffer must contain sequential values 0..149 after two expansions");
    }

    @Test
    void multipleWritesCausingSuccessiveExpansions_defensiveCopy()throws Exception {
        // Write 150 bytes as in previous test
        byte[] data = new byte[150];
        for (int i = 0; i < 150; i++) data[i] = (byte) i;
        stream.write(data);
        byte[] firstCopy = stream.getBuffer();
        // mutate external copy
        firstCopy[0] = 99;
        // Write additional bytes
        stream.write(new byte[] { -1, -2 });
        byte[] secondCopy = stream.getBuffer();
        byte[] expected = Arrays.copyOf(data, 152);
        expected[150] = (byte) -1;
        expected[151] = (byte) -2;
        assertArrayEquals(expected, secondCopy, "Second call must reflect new data");
        assertArrayEquals(data, firstCopy, "First copy must stay unchanged");
    }

    @Test
    void writeAfterReset()throws Exception {
        stream.write(new byte[] { 1, 2, 3 });
        stream.reset();
        stream.write(new byte[] { 9, 8, 7 });
        assertArrayEquals(new byte[] { 9, 8, 7 }, stream.getBuffer(), "Only data written after reset should be present");
    }

    @Test
    void getBufferAfterClose() throws IOException {
        stream.write(new byte[] { 5, 6, 7 });
        // close should not affect internal buffer
        stream.close();
        assertArrayEquals(new byte[] { 5, 6, 7 }, stream.getBuffer(), "Close must not modify the buffer");
    }

    @Test
    void negativeByteValues_usingWriteInt() {
        // 0xFF
        stream.write(-1);
        // 0x80
        stream.write(-128);
        // 0x7F
        stream.write(127);
        byte[] expected = new byte[] { (byte) -1, (byte) -128, (byte) 127 };
        assertArrayEquals(expected, stream.getBuffer(), "Signed byte values must be preserved");
    }

    @Test
    void defensiveCopyAfterFurtherWrites()throws Exception {
        // First write and capture copy
        stream.write(new byte[] { 1, 2, 3 });
        byte[] firstCopy = stream.getBuffer();
        // Additional write
        stream.write(new byte[] { 4, 5 });
        byte[] secondCopy = stream.getBuffer();
        assertArrayEquals(new byte[] { 1, 2, 3, 4, 5 }, secondCopy, "Second copy reflects all writes");
        assertArrayEquals(new byte[] { 1, 2, 3 }, firstCopy, "First copy remains unchanged");
    }

    @Test
    void nullInternalBuffer_throwsNullPointerException() throws Exception {
        // Use reflection to set private field buf to null
        setPrivateField(stream, "buf", null);
        // count stays at default 0
        Executable call = stream::getBuffer;
        assertThrows(NullPointerException.class, call, "getBuffer should NPE when internal buf is null");
    }

    @Test
    void negativeCount_throwsNegativeArraySizeException() throws Exception {
        // Ensure buf is non‑null
        setPrivateField(stream, "buf", new byte[10]);
        // Set count to -1
        setPrivateField(stream, "count", -1);
        Executable call = stream::getBuffer;
        assertThrows(NegativeArraySizeException.class, call, "getBuffer should throw NegativeArraySizeException when count is negative");
    }

    @Disabled("Running this test may crash the JVM; kept for completeness")
    @Test
    void excessiveCount_throwsOutOfMemoryError() throws Exception {
        // Small buffer but huge count
        setPrivateField(stream, "buf", new byte[10]);
        setPrivateField(stream, "count", Integer.MAX_VALUE);
        Executable call = stream::getBuffer;
        assertThrows(OutOfMemoryError.class, call, "Attempting to allocate an excessively large array should result in OutOfMemoryError");
    }
}