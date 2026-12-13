package com.cedarsoftware.util;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.Arrays;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import java.io.IOException;
import java.lang.reflect.Field;
import java.util.stream.Stream;
import org.junit.jupiter.params.provider.Arguments;

@ExtendWith(MockitoExtension.class)
class FastByteArrayOutputStream_toByteArray_Test {

    private FastByteArrayOutputStream stream;

    /**
     * Runs before each test method.
     */
    @BeforeEach
    void setupBeforeEach() {
        // default initial capacity (32)
        stream = new FastByteArrayOutputStream();
    }

    /**
     * Runs after each test method.
     */
    @AfterEach
    void teardownAfterEach() {
        // The stream does not hold external resources, but we close it to be tidy.
        // close() does not throw for this implementation, so we ignore any exception.
        try {
            stream.close();
        } catch (Exception ignored) {
        }
    }

    private static Stream<Arguments> provideWriteBytesFullArray() {
        return Stream.of(Arguments.of(new byte[] { 10, 20, 30, 40, 50 }, new byte[] { 10, 20, 30, 40, 50 }));
    }

    private static Stream<Arguments> provideWriteWithOffsetAndLength() {
        return Stream.of(Arguments.of(new byte[] { 5, 10, 15, 20, 25 }, 1, 3, new byte[] { 10, 15, 20 }));
    }

    @Test
    void toByteArray_OnEmptyStream_ReturnsEmptyArray() {
        byte[] result = stream.toByteArray();
        assertNotNull(result, "Result should never be null");
        assertEquals(0, result.length, "Empty stream must produce an empty array");
        assertEquals(0, stream.size(), "Size of stream should remain zero");
    }

    @Test
    void toByteArray_AfterSingleByteWrite_ReturnsCorrectArray() {
        // 'A'
        stream.write(0x41);
        byte[] result = stream.toByteArray();
        assertArrayEquals(new byte[] { 0x41 }, result, "Array should contain the single written byte");
        assertEquals(1, stream.size(), "Size should reflect one byte written");
    }

    @Test
    void toByteArray_AfterMultipleWrites_ReturnsExactContent() {
        byte[] data = "FastByteArrayOutputStream".getBytes();
        stream.write(data, 0, data.length);
        // '!'
        stream.write(0x21);
        byte[] expected = Arrays.copyOf(data, data.length + 1);
        expected[expected.length - 1] = 0x21;
        byte[] result = stream.toByteArray();
        assertArrayEquals(expected, result, "Returned array must match all written bytes");
        assertEquals(expected.length, stream.size(), "Size must match total bytes written");
    }

    @Test
    void toByteArray_ReturnsCopy_NotReferenceToInternalBuffer()throws Exception {
        byte[] data = "CopyTest".getBytes();
        stream.write(data);
        byte[] firstCall = stream.toByteArray();
        // Mutate the returned array
        firstCall[0] = (byte) '~';
        // Subsequent call must not reflect the mutation
        byte[] secondCall = stream.toByteArray();
        assertArrayEquals(data, secondCall, "Subsequent toByteArray() must return a fresh copy unaffected by previous mutations");
        assertNotSame(firstCall, secondCall, "Each call should return a new array instance");
    }

    @Test
    void toByteArray_AfterBufferGrowth_ReturnsAllData()throws Exception {
        // Force the internal buffer to grow beyond the default 32 bytes.
        byte[] largeData = new byte[100];
        for (int i = 0; i < largeData.length; i++) {
            largeData[i] = (byte) i;
        }
        stream.write(largeData);
        byte[] result = stream.toByteArray();
        assertArrayEquals(largeData, result, "All bytes must be present after internal buffer expansion");
        assertEquals(largeData.length, stream.size(), "Size must reflect the number of bytes written after growth");
    }

    @Test
    void toByteArray_AfterReset_ReturnsEmptyArray()throws Exception {
        stream.write("reset".getBytes());
        assertTrue(stream.size() > 0, "Pre‑condition: stream must contain data before reset");
        // public API that clears the buffer
        stream.reset();
        assertEquals(0, stream.size(), "Size must be zero after reset");
        byte[] result = stream.toByteArray();
        assertNotNull(result);
        assertEquals(0, result.length, "toByteArray() after reset must be empty");
    }

    /**
     * Write three int values that exceed the byte range (511, -1, 128) using
     * {@link FastByteArrayOutputStream#write(int)}. The low‑order 8 bits should be stored.
     */
    @Test
    void toByteArray_OutOfRangeIntValues_StoredAsLowOrderByte() {
        // 0x1FF -> low byte 0xFF
        stream.write(511);
        // 0xFFFFFFFF -> low byte 0xFF
        stream.write(-1);
        // 0x80
        stream.write(128);
        byte[] result = stream.toByteArray();
        assertArrayEquals(new byte[] { (byte) 0xFF, (byte) 0xFF, (byte) 0x80 }, result, "write(int) must keep only the low‑order 8 bits");
    }

    /**
     * Verify that a zero‑length write via {@code writeBytes(byte[])} does not alter the stream.
     */
    @Test
    void toByteArray_ZeroLengthWriteBytes_OnEmptyStream() {
        // nothing added
        stream.writeBytes(new byte[0]);
        byte[] result = stream.toByteArray();
        assertEquals(0, result.length, "Empty stream should stay empty after zero‑length writeBytes");
    }

    @Test
    void toByteArray_ZeroLengthWriteBytes_OnNonEmptyStream() {
        byte[] initial = { 5, 6, 7 };
        stream.writeBytes(initial);
        // no change
        stream.writeBytes(new byte[0]);
        byte[] result = stream.toByteArray();
        assertArrayEquals(initial, result, "Existing data must remain unchanged after zero‑length writeBytes");
    }

    /**
     * Write a full array then invoke {@code write(byte[], off, len)} with length zero.
     * No exception should be thrown and the content must stay the same.
     */
    @Test
    void toByteArray_WriteWithZeroLengthOffsetLength() {
        byte[] data = { 9, 10, 11 };
        // write full array
        stream.write(data, 0, data.length);
        // offset at the end, length zero – should be a no‑op
        stream.write(data, data.length, 0);
        byte[] result = stream.toByteArray();
        assertArrayEquals(data, result, "Zero‑length write must not modify the stream");
    }

    /**
     * Ensure that {@code close()} does not affect the underlying buffer.
     */
    @Test
    void toByteArray_AfterClose_StillContainsData() throws IOException {
        byte[] data = { 1, 2, 3 };
        stream.write(data);
        // close should be a no‑op for buffer content
        stream.close();
        byte[] result = stream.toByteArray();
        assertArrayEquals(data, result, "Data must remain after close()");
    }

    /**
     * Reset the stream, then write new data. The result must contain only the new bytes.
     */
    @Test
    void toByteArray_ResetAndReuse()throws Exception {
        stream.write(new byte[] { 1, 2, 3 });
        stream.reset();
        stream.write(new byte[] { 4, 5 });
        byte[] result = stream.toByteArray();
        assertArrayEquals(new byte[] { 4, 5 }, result, "Only data written after reset should be present");
    }

    /**
     * Multiple calls to {@code toByteArray()} must each return a distinct array instance
     * with identical content.
     */
    @Test
    void toByteArray_MultipleCallsImmutability()throws Exception {
        byte[] data = { 8, 9 };
        stream.write(data);
        byte[] first = stream.toByteArray();
        byte[] second = stream.toByteArray();
        assertArrayEquals(data, first, "First call must contain the written data");
        assertArrayEquals(data, second, "Second call must contain the same data");
        assertNotSame(first, second, "Each call must return a new array instance");
    }

    /**
     * Verify that the stream copies the input buffer on {@code writeBytes(byte[])}.
     * Mutating the original array after the write must not affect the stream.
     */
    @Test
    void toByteArray_DefensiveCopyOfInputBuffer() {
        byte[] source = { 1, 2, 3 };
        stream.writeBytes(source);
        // Mutate source after writing
        Arrays.fill(source, (byte) 9);
        byte[] result = stream.toByteArray();
        assertArrayEquals(new byte[] { 1, 2, 3 }, result, "Stream must have copied the data; later mutations of the source array should not affect it");
    }

    /**
     * Using reflection, set the private {@code buf} field to {@code null}
     * and verify that {@code toByteArray()} throws {@link NullPointerException}.
     */
    @Test
    void toByteArray_NullInternalBuffer_ThrowsNPE() throws Exception {
        // Ensure the stream has been used at least once so that 'buf' is initialised
        stream.write(0);
        // Set the private field 'buf' to null via reflection
        Field bufField = FastByteArrayOutputStream.class.getDeclaredField("buf");
        bufField.setAccessible(true);
        bufField.set(stream, null);
        assertThrows(NullPointerException.class, stream::toByteArray, "Arrays.copyOf on a null source should throw NullPointerException");
    }

    /**
     * Using reflection, set the private {@code count} field to a negative value
     * and verify that {@code toByteArray()} throws {@link NegativeArraySizeException}.
     */
    @Test
    void toByteArray_NegativeCount_ThrowsNegativeArraySizeException() throws Exception {
        // Ensure the internal buffer exists
        stream.write(0);
        // Set count to -1 via reflection
        Field countField = FastByteArrayOutputStream.class.getDeclaredField("count");
        countField.setAccessible(true);
        countField.setInt(stream, -1);
        assertThrows(NegativeArraySizeException.class, stream::toByteArray, "Arrays.copyOf with a negative length should throw NegativeArraySizeException");
    }

    /**
     * Parameterized test for writing a full byte array via {@code writeBytes(byte[])}.
     * The expected result is a copy of the whole data.
     */
    @ParameterizedTest(name = "{index}: writeBytes({0})")
    @MethodSource("provideWriteBytesFullArray")
    void toByteArray_WriteBytesFullArray(byte[] input, byte[] expected) {
        stream.writeBytes(input);
        assertArrayEquals(expected, stream.toByteArray(), "writeBytes should store a copy of the whole input array");
    }

    /**
     * Parameterized test for writing a subset of an array using {@code write(byte[], off, len)}.
     */
    @ParameterizedTest(name = "{index}: write subset {1}-{2}")
    @MethodSource("provideWriteWithOffsetAndLength")
    void toByteArray_WriteWithOffsetAndLength(byte[] source, int off, int len, byte[] expected) {
        stream.write(source, off, len);
        assertArrayEquals(expected, stream.toByteArray(), "write(byte[], off, len) must store exactly the specified slice");
    }

    /**
     * Parameterized test for writing three zero bytes and checking representation.
     */
    @Test
    void toByteArray_WriteThreeZeroBytes()throws Exception {
        stream.write(new byte[] { 0, 0, 0 });
        assertArrayEquals(new byte[] { 0, 0, 0 }, stream.toByteArray(), "Zero bytes must be represented correctly in the output array");
    }
}