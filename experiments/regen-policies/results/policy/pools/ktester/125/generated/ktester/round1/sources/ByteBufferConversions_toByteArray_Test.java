package com.cedarsoftware.util.convert;

import org.junit.jupiter.api.*;
import java.util.Arrays;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.MockedStatic;
import java.nio.*;
import java.nio.charset.StandardCharsets;
import java.util.stream.Stream;
import static com.cedarsoftware.util.ArrayUtilities.EMPTY_BYTE_ARRAY;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

class ByteBufferConversions_toByteArray_Test {

    private Converter converter;

    /* --------------------------------------------------------------------- *
     *  Helper holder for the parameterized test
     * --------------------------------------------------------------------- */
    private static final class NonEmptyCase {

        final Object source;

        final byte[] expected;

        final String description;

        NonEmptyCase(Object source, byte[] expected, String description) {
            this.source = source;
            this.expected = expected;
            this.description = description;
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // Converter is required by the real implementation; we can instantiate an
        // anonymous subclass of the (abstract) ConverterOptions just to obtain a
        // concrete Converter instance.
        converter = new Converter(new ConverterOptions() {
        });
    }

    /* --------------------------------------------------------------------- *
     *  3. Non‑empty Buffer – parameterized for several inputs
     * --------------------------------------------------------------------- */
    private static Stream<NonEmptyCase> nonEmptyCases() {
        return Stream.of(// String → UTF‑8 bytes
        new NonEmptyCase("Hello", "Hello".getBytes(StandardCharsets.UTF_8), "String source should be converted to its UTF‑8 byte representation"), // Raw byte array
        new NonEmptyCase(new byte[] { 0, -1, 127 }, new byte[] { 0, -1, 127 }, "Raw byte array must be returned unchanged"), // ByteBuffer already flipped (position at start, limit at end)
        new NonEmptyCase(ByteBuffer.allocate(10).put(new byte[] { 1, 2, 3, 4 }).flip(), new byte[] { 1, 2, 3, 4 }, "A pre‑flipped ByteBuffer should yield its remaining bytes"));
    }

    @Test
    void toByteArray_nullSource_returnsEmptyArray() {
        byte[] result = ByteBufferConversions.toByteArray(null, converter);
        assertArrayEquals(new byte[0], result, "Null source should produce an empty byte array");
    }

    @Test
    void toByteArray_emptyByteBuffer_returnsEmptyArray() {
        ByteBuffer empty = ByteBuffer.allocate(0);
        byte[] result = ByteBufferConversions.toByteArray(empty, converter);
        assertArrayEquals(new byte[0], result, "Empty ByteBuffer should produce an empty byte array");
    }

    @Test
    void toByteArray_byteBufferWithData_returnsExactBytes() {
        byte[] original = new byte[] { 10, 20, 30, 40 };
        ByteBuffer buffer = ByteBuffer.wrap(original);
        byte[] result = ByteBufferConversions.toByteArray(buffer, converter);
        assertArrayEquals(original, result, "ByteBuffer content should be copied unchanged");
    }

    @Test
    void toByteArray_byteBufferWithPositionAdvanced_returnsRemainingBytes() {
        byte[] original = new byte[] { 5, 6, 7, 8, 9 };
        ByteBuffer buffer = ByteBuffer.wrap(original);
        // Advance position so only the last three bytes remain.
        buffer.position(2);
        byte[] expected = Arrays.copyOfRange(original, 2, original.length);
        byte[] result = ByteBufferConversions.toByteArray(buffer, converter);
        assertArrayEquals(expected, result, "Only the remaining bytes after the current position should be returned");
    }

    /* --------------------------------------------------------------------- *
     *  1. Null Buffer – toByteBuffer returns null
     * --------------------------------------------------------------------- */
    @Test
    @DisplayName("Null Buffer → returns EMPTY_BYTE_ARRAY (same instance)")
    void toByteArray_nullBuffer_returnsEmptyArrayIdentity() {
        try (MockedStatic<ByteBufferConversions> mocked = mockStatic(ByteBufferConversions.class)) {
            // Stub static method: when from == null return null
            mocked.when(() -> ByteBufferConversions.toByteBuffer(isNull(), any())).thenReturn(null);
            byte[] result = ByteBufferConversions.toByteArray(null, converter);
            assertSame(EMPTY_BYTE_ARRAY, result, "When toByteBuffer returns null the method must return the constant EMPTY_BYTE_ARRAY (same instance)");
        }
    }

    /* --------------------------------------------------------------------- *
     *  2. Empty Buffer (hasRemaining == false)
     * --------------------------------------------------------------------- */
    @Test
    @DisplayName("Empty Buffer (no remaining) → returns EMPTY_BYTE_ARRAY")
    void toByteArray_emptyBuffer_returnsEmptyArray() {
        // arbitrary non‑null source
        Object source = new Object();
        ByteBuffer empty = ByteBuffer.allocate(5);
        // position == limit → no remaining bytes
        empty.position(5);
        try (MockedStatic<ByteBufferConversions> mocked = mockStatic(ByteBufferConversions.class)) {
            mocked.when(() -> ByteBufferConversions.toByteBuffer(eq(source), any())).thenReturn(empty);
            byte[] result = ByteBufferConversions.toByteArray(source, converter);
            assertArrayEquals(EMPTY_BYTE_ARRAY, result, "A ByteBuffer with no remaining bytes must produce an empty array");
        }
    }

    @ParameterizedTest(name = "{index}: {2}")
    @MethodSource("nonEmptyCases")
    @DisplayName("Non‑empty Buffer → returns exact remaining bytes")
    void toByteArray_nonEmptyBuffer_returnsExactBytes(Object source, byte[] expected, String description) {
        try (MockedStatic<ByteBufferConversions> mocked = mockStatic(ByteBufferConversions.class)) {
            // The static method returns a buffer that wraps the expected bytes.
            ByteBuffer buffer = ByteBuffer.wrap(expected);
            mocked.when(() -> ByteBufferConversions.toByteBuffer(eq(source), any())).thenReturn(buffer);
            byte[] result = ByteBufferConversions.toByteArray(source, converter);
            assertArrayEquals(expected, result, description);
        }
    }

    /* --------------------------------------------------------------------- *
     *  4. Partial Buffer Remaining (position advanced)
     * --------------------------------------------------------------------- */
    @Test
    @DisplayName("Partial Buffer (position advanced) → returns only remaining bytes")
    void toByteArray_partialBuffer_returnsRemainingBytes() {
        byte[] data = { 1, 2, 3, 4 };
        ByteBuffer buffer = ByteBuffer.wrap(data);
        // advance position by one → remaining {2,3,4}
        buffer.get();
        byte[] expected = { 2, 3, 4 };
        try (MockedStatic<ByteBufferConversions> mocked = mockStatic(ByteBufferConversions.class)) {
            mocked.when(() -> ByteBufferConversions.toByteBuffer(eq(buffer), any())).thenReturn(buffer);
            byte[] result = ByteBufferConversions.toByteArray(buffer, converter);
            assertArrayEquals(expected, result, "When the buffer's position is advanced, only the remaining bytes must be returned");
        }
    }

    /* --------------------------------------------------------------------- *
     *  5. Direct ByteBuffer
     * --------------------------------------------------------------------- */
    @Test
    @DisplayName("Direct ByteBuffer → returns its bytes")
    void toByteArray_directByteBuffer_returnsBytes() {
        byte[] data = { 10, 20, 30 };
        ByteBuffer direct = ByteBuffer.allocateDirect(3).put(data).flip();
        try (MockedStatic<ByteBufferConversions> mocked = mockStatic(ByteBufferConversions.class)) {
            mocked.when(() -> ByteBufferConversions.toByteBuffer(eq(direct), any())).thenReturn(direct);
            byte[] result = ByteBufferConversions.toByteArray(direct, converter);
            assertArrayEquals(data, result, "Direct (off‑heap) ByteBuffer must be handled like a regular buffer");
        }
    }

    /* --------------------------------------------------------------------- *
     *  6. Read‑only ByteBuffer
     * --------------------------------------------------------------------- */
    @Test
    @DisplayName("Read‑only ByteBuffer → returns underlying bytes")
    void toByteArray_readOnlyByteBuffer_returnsBytes() {
        byte[] data = { 5, 6, 7, 8 };
        ByteBuffer readOnly = ByteBuffer.wrap(data).asReadOnlyBuffer();
        try (MockedStatic<ByteBufferConversions> mocked = mockStatic(ByteBufferConversions.class)) {
            mocked.when(() -> ByteBufferConversions.toByteBuffer(eq(readOnly), any())).thenReturn(readOnly);
            byte[] result = ByteBufferConversions.toByteArray(readOnly, converter);
            assertArrayEquals(data, result, "Read‑only buffers should still allow extraction of remaining bytes");
        }
    }

    /* --------------------------------------------------------------------- *
     *  7. Slice of ByteBuffer
     * --------------------------------------------------------------------- */
    @Test
    @DisplayName("Slice view of a larger buffer → returns slice bytes")
    void toByteArray_sliceByteBuffer_returnsSliceBytes() {
        byte[] source = { 0, 1, 2, 3, 4, 5, 6, 7, 8, 9 };
        ByteBuffer original = ByteBuffer.wrap(source);
        original.position(3);
        // bytes 3,4,5,6
        original.limit(7);
        // new buffer with position 0, limit 4
        ByteBuffer slice = original.slice();
        byte[] expected = { 3, 4, 5, 6 };
        try (MockedStatic<ByteBufferConversions> mocked = mockStatic(ByteBufferConversions.class)) {
            mocked.when(() -> ByteBufferConversions.toByteBuffer(eq(slice), any())).thenReturn(slice);
            byte[] result = ByteBufferConversions.toByteArray(slice, converter);
            assertArrayEquals(expected, result, "Slice should expose only the selected range of bytes");
        }
    }

    /* --------------------------------------------------------------------- *
     *  8. Buffer with explicit offset and length
     * --------------------------------------------------------------------- */
    @Test
    @DisplayName("ByteBuffer with offset/length → returns only the specified segment")
    void toByteArray_bufferWithOffsetAndLength_returnsSegment() {
        byte[] source = { 9, 8, 7, 6, 5 };
        // bytes 8,7,6
        ByteBuffer offsetBuffer = ByteBuffer.wrap(source, 1, 3);
        byte[] expected = { 8, 7, 6 };
        try (MockedStatic<ByteBufferConversions> mocked = mockStatic(ByteBufferConversions.class)) {
            mocked.when(() -> ByteBufferConversions.toByteBuffer(eq(offsetBuffer), any())).thenReturn(offsetBuffer);
            byte[] result = ByteBufferConversions.toByteArray(offsetBuffer, converter);
            assertArrayEquals(expected, result, "Buffer created with offset and length must yield only that segment");
        }
    }

    /* --------------------------------------------------------------------- *
     *  9. Null Converter → NullPointerException
     * --------------------------------------------------------------------- */
    @Test
    @DisplayName("Null Converter → NullPointerException")
    void toByteArray_nullConverter_throwsNPE() {
        // No mocking – we want the real static method to be invoked, which will
        // attempt to use the null converter and throw NPE.
        assertThrows(NullPointerException.class, () -> ByteBufferConversions.toByteArray("test", null), "Passing a null Converter should result in a NullPointerException");
    }
}
