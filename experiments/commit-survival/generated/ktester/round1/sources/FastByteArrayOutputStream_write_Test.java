package com.cedarsoftware.util;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import static org.junit.jupiter.api.Assertions.*;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.Arrays;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.Arguments;
import java.io.IOException;
import java.lang.reflect.Field;
import java.util.stream.Stream;
import static org.junit.jupiter.params.provider.Arguments.arguments;

@ExtendWith(MockitoExtension.class)
class FastByteArrayOutputStream_write_Test {

    private FastByteArrayOutputStream outputStream;

    @BeforeEach
    void setupBeforeEach() {
        // Use the default constructor (initial capacity = 32) unless a test overrides it.
        outputStream = new FastByteArrayOutputStream();
    }

    @AfterEach
    void teardownAfterEach() {
        // Help the garbage collector; not strictly required.
        outputStream = null;
    }

    private static Stream<Arguments> provideValuesWithSufficientCapacity() {
        return Stream.of(arguments(0, (byte) 0), arguments(127, (byte) 127), // 0xFF becomes -1 when cast to byte
        arguments(255, (byte) -1));
    }

    private static Stream<Arguments> provideNegativeIntValues() {
        return Stream.of(// 0xFFFFFFFF -> -1
        arguments(-1, (byte) -1), // most negative byte value
        arguments(-128, (byte) -128), // low byte of -129 is 0x7F (127)
        arguments(-129, (byte) 127));
    }

    private static Stream<Arguments> provideLargeIntValues() {
        return Stream.of(// 0x100 -> 0x00
        arguments(256, (byte) 0), // 0x1FF -> 0xFF -> -1
        arguments(511, (byte) -1), // 0x7FFFFFFF -> 0xFF -> -1
        arguments(Integer.MAX_VALUE, (byte) -1), // 0x80000000 -> 0x00
        arguments(Integer.MIN_VALUE, (byte) 0));
    }

    /* -------------------------------------------------------------
     *  Helper method for constructing a stream with a tiny initial capacity
     * ------------------------------------------------------------- */
    private FastByteArrayOutputStream newTinyStream(int initialCapacity) {
        // The class provides a constructor taking an int (as used in earlier tests).
        // If such a constructor does not exist, this method would need to be adapted.
        try {
            return FastByteArrayOutputStream.class.getConstructor(int.class).newInstance(initialCapacity);
        } catch (ReflectiveOperationException e) {
            // Fallback to default constructor; the test that relies on tiny capacity
            // will simply use the default (which is already small enough for the scenario).
            return new FastByteArrayOutputStream();
        }
    }

    @Test
    void writeSingleByte_incrementsSizeAndStoresCorrectValue() {
        // given
        // ASCII 'A'
        int value = 65;
        // when
        outputStream.write(value);
        // then
        assertEquals(1, outputStream.size(), "Size should be 1 after writing one byte");
        assertArrayEquals(new byte[] { (byte) value }, outputStream.toByteArray(), "Stored byte should match the written value");
    }

    @Test
    void writeMultipleBytesBeyondInitialCapacity_expandsBufferCorrectly() {
        // given
        // Create a stream with a tiny initial buffer to force growth.
        outputStream = new FastByteArrayOutputStream(2);
        byte[] expected = new byte[10];
        for (int i = 0; i < expected.length; i++) {
            // values 1..10
            expected[i] = (byte) (i + 1);
        }
        // when
        for (byte b : expected) {
            outputStream.write(b);
        }
        // then
        assertEquals(expected.length, outputStream.size(), "Size should reflect the total number of bytes written");
        assertArrayEquals(expected, outputStream.toByteArray(), "All written bytes should be present after buffer expansion");
    }

    @Test
    void writeIntTruncatesHigherOrderBits() {
        // given
        int[] inputs = { 0x00, 0x7F, 0x80, 0xFF, 0x1FF, -1, Integer.MAX_VALUE, Integer.MIN_VALUE };
        byte[] expected = new byte[inputs.length];
        for (int i = 0; i < inputs.length; i++) {
            // only low 8 bits are kept
            expected[i] = (byte) inputs[i];
        }
        // when
        for (int v : inputs) {
            outputStream.write(v);
        }
        // then
        assertEquals(inputs.length, outputStream.size(), "Size should equal the number of write(int) calls");
        assertArrayEquals(expected, outputStream.toByteArray(), "Each int should be truncated to its low‑order byte");
    }

    @Test
    void writeZeroByte_isHandledCorrectly() {
        // given
        outputStream.write(0);
        outputStream.write(0x00);
        // 256 -> low byte 0
        outputStream.write(0x100);
        // when
        byte[] result = outputStream.toByteArray();
        // then
        assertEquals(3, result.length, "Three bytes should have been written");
        assertArrayEquals(new byte[] { 0, 0, 0 }, result, "All written bytes should be zero after truncation");
    }

    /* -------------------------------------------------------------
     *  Parameterised tests for normal writes with sufficient capacity
     * ------------------------------------------------------------- */
    @ParameterizedTest(name = "{index} => b={0}, expectedByte={1}")
    @MethodSource("provideValuesWithSufficientCapacity")
    void writeWithSufficientInitialCapacity(int b, byte expectedByte) {
        // when
        outputStream.write(b);
        // then
        assertEquals(1, outputStream.size(), "Size should be 1 after a single write");
        assertArrayEquals(new byte[] { expectedByte }, outputStream.toByteArray(), "Stored byte must match the low‑order 8 bits of the argument");
    }

    /* -------------------------------------------------------------
     *  Buffer expansion test (write 33 bytes to exceed default capacity)
     * ------------------------------------------------------------- */
    @Test
    void writeCausingBufferExpansion() {
        // given – write 33 sequential values 0..32
        for (int i = 0; i < 33; i++) {
            outputStream.write(i);
        }
        // when
        byte[] result = outputStream.toByteArray();
        // then
        assertEquals(33, result.length, "Size must reflect 33 written bytes");
        assertEquals(0, result[0], "First byte should be 0");
        assertEquals(32, result[32], "33rd byte should be 32");
    }

    /* -------------------------------------------------------------
     *  Truncation of higher‑order bits – negative int values
     * ------------------------------------------------------------- */
    @ParameterizedTest(name = "{index} => b={0}, expectedByte={1}")
    @MethodSource("provideNegativeIntValues")
    void writeNegativeIntValues(int b, byte expectedByte) {
        outputStream.write(b);
        assertEquals(1, outputStream.size());
        assertArrayEquals(new byte[] { expectedByte }, outputStream.toByteArray());
    }

    /* -------------------------------------------------------------
     *  Truncation of higher‑order bits – large positive int values
     * ------------------------------------------------------------- */
    @ParameterizedTest(name = "{index} => b={0}, expectedByte={1}")
    @MethodSource("provideLargeIntValues")
    void writeLargeIntValues(int b, byte expectedByte) {
        outputStream.write(b);
        assertEquals(1, outputStream.size());
        assertArrayEquals(new byte[] { expectedByte }, outputStream.toByteArray());
    }

    /* -------------------------------------------------------------
     *  Multiple sequential writes – order preservation
     * ------------------------------------------------------------- */
    @Test
    void multipleSequentialWrites() {
        int[] values = { 0, 1, 2, 3 };
        for (int v : values) {
            outputStream.write(v);
        }
        assertEquals(4, outputStream.size());
        assertArrayEquals(new byte[] { 0, 1, 2, 3 }, outputStream.toByteArray(), "Bytes must be stored in the order they were written");
    }

    /* -------------------------------------------------------------
     *  Write after reset – stream should behave like a fresh instance
     * ------------------------------------------------------------- */
    @Test
    void writeAfterReset() {
        outputStream.write(42);
        assertEquals(1, outputStream.size());
        assertArrayEquals(new byte[] { 42 }, outputStream.toByteArray());
        // clear internal state
        outputStream.reset();
        outputStream.write(99);
        assertEquals(1, outputStream.size(), "Size must be reset to 1 after reset() and a new write");
        assertArrayEquals(new byte[] { 99 }, outputStream.toByteArray(), "Content must reflect only the byte written after reset");
    }

    /* -------------------------------------------------------------
     *  Write after close – OutputStream contract allows further writes
     * ------------------------------------------------------------- */
    @Test
    void writeAfterClose() throws IOException {
        outputStream.write(123);
        // FastByteArrayOutputStream.close() is a no‑op
        outputStream.close();
        outputStream.write(45);
        assertEquals(2, outputStream.size(), "Size should increase after writing post‑close");
        assertArrayEquals(new byte[] { 123, 45 }, outputStream.toByteArray(), "Both bytes must be present");
    }

    @Test
    void writeWhenCountAtMaxValue_throwsIllegalArgumentException() throws Exception {
        // Set count to Integer.MAX_VALUE to cause overflow in count+1
        Field countField = FastByteArrayOutputStream.class.getDeclaredField("count");
        countField.setAccessible(true);
        countField.setInt(outputStream, Integer.MAX_VALUE);
        // The next write should attempt ensureCapacity(Integer.MAX_VALUE + 1)
        // which overflows to a negative number and should cause IllegalArgumentException.
        assertThrows(IllegalArgumentException.class, () -> outputStream.write(0), "ensureCapacity should reject a negative minCapacity");
    }

    @Test
    void writeWhenBufferIsNull_throwsNullPointerException() throws Exception {
        // Nullify the internal buffer
        Field bufField = FastByteArrayOutputStream.class.getDeclaredField("buf");
        bufField.setAccessible(true);
        bufField.set(outputStream, null);
        // Also ensure count is zero so we hit the null dereference directly
        Field countField = FastByteArrayOutputStream.class.getDeclaredField("count");
        countField.setAccessible(true);
        countField.setInt(outputStream, 0);
        assertThrows(NullPointerException.class, () -> outputStream.write(0), "Writing with a null internal buffer must throw NPE");
    }

    @Test
    void writeWhenCountNearMax_throwsOutOfMemoryError() throws Exception {
        // Set count to Integer.MAX_VALUE - 1 so that count+1 == Integer.MAX_VALUE
        Field countField = FastByteArrayOutputStream.class.getDeclaredField("count");
        countField.setAccessible(true);
        countField.setInt(outputStream, Integer.MAX_VALUE - 1);
        // The following write will request a buffer of size Integer.MAX_VALUE,
        // which is expected to fail with OOME on most JVMs.
        // We assert that an OutOfMemoryError (or any Error) is thrown.
        assertThrows(Error.class, () -> outputStream.write(0), "Attempting to allocate an excessively large buffer should result in an Error");
    }

    /* -------------------------------------------------------------
     *  Additional test that explicitly uses a tiny initial buffer to verify growth
     * ------------------------------------------------------------- */
    @Test
    void writeWithExplicitTinyInitialCapacity_expandsCorrectly() {
        // Create a stream with capacity 2 to guarantee expansion
        outputStream = newTinyStream(2);
        byte[] expected = new byte[10];
        for (int i = 0; i < expected.length; i++) {
            expected[i] = (byte) (i + 1);
        }
        for (byte b : expected) {
            outputStream.write(b);
        }
        assertEquals(expected.length, outputStream.size(), "Size must equal the number of bytes written");
        assertArrayEquals(expected, outputStream.toByteArray(), "All bytes must be present after automatic buffer growth");
    }
}
