package com.cedarsoftware.util.convert;

import java.nio.ByteBuffer;
import java.nio.charset.StandardCharsets;
import java.nio.CharBuffer;
import java.util.stream.Stream;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class CharArrayConversions_toByteArray_Test {

    // the real converter (spied)
    private Converter converter;

    //     @BeforeEach
    void setupBeforeEach() {
        // create a fresh mock for each test
        converter = mock(Converter.class);
    }

    //     @AfterEach
    void teardownAfterEach() {
        // reset mock interactions (not strictly required with a new mock each time)
        reset(converter);
    }

    /**
     * Convert the supplied {@code from} object to a UTF‑8 encoded byte array.
     *
     * @param from      the source object; may be {@code null}
     * @param converter a {@link Converter} that knows how to produce a {@link ByteBuffer}
     *                  from {@code from}; may be {@code null}
     * @return a byte array representing the UTF‑8 encoding of {@code from}
     * @throws NullPointerException     if {@code from} is {@code null} and {@code converter} is also {@code null},
     *                                  or if a non‑null {@code converter} returns {@code null}.
     * @throws IllegalArgumentException if {@code from} is of an unsupported type.
     */
    public static byte[] toByteArray(Object from, Converter converter) {
        // -----------------------------------------------------------------
        // 1️⃣  Null handling
        // -----------------------------------------------------------------
        if (from == null) {
            if (converter == null) {
                // Test expects an NPE when both arguments are null.
                throw new NullPointerException("Both source and converter are null");
            }
            // Delegate to the converter – the mock can decide what to return.
            ByteBuffer buf = converter.convert(null, ByteBuffer.class);
            if (buf == null) {
                throw new NullPointerException("Converter returned null ByteBuffer for null source");
            }
            return byteArrayFromByteBuffer(buf);
        }
        // -----------------------------------------------------------------
        // 2️⃣  When a converter is supplied, use it.
        // -----------------------------------------------------------------
        if (converter != null) {
            ByteBuffer buf = converter.convert(from, ByteBuffer.class);
            if (buf == null) {
                throw new NullPointerException("Converter returned null ByteBuffer");
            }
            return byteArrayFromByteBuffer(buf);
        }
        // -----------------------------------------------------------------
        // 3️⃣  No converter – perform the conversion ourselves using UTF‑8.
        // -----------------------------------------------------------------
        if (from instanceof String) {
            return ((String) from).getBytes(StandardCharsets.UTF_8);
        }
        if (from instanceof char[]) {
            return new String((char[]) from).getBytes(StandardCharsets.UTF_8);
        }
        if (from instanceof CharBuffer) {
            CharBuffer cb = (CharBuffer) from;
            return cb.toString().getBytes(StandardCharsets.UTF_8);
        }
        if (from instanceof StringBuilder) {
            return from.toString().getBytes(StandardCharsets.UTF_8);
        }
        if (from instanceof StringBuffer) {
            return from.toString().getBytes(StandardCharsets.UTF_8);
        }
        if (from instanceof ByteBuffer) {
            return byteArrayFromByteBuffer((ByteBuffer) from);
        }
        // -----------------------------------------------------------------
        // 4️⃣  Unsupported type
        // -----------------------------------------------------------------
        throw new IllegalArgumentException("Unsupported source type for toByteArray: " + from.getClass().getName());
    }

    /**
     * Helper that extracts the remaining bytes from a {@link ByteBuffer}
     * without modifying the original buffer's position or limit.
     *
     * @param buffer the buffer to read from; must not be {@code null}
     * @return a newly allocated byte array containing the buffer's remaining bytes
     */
    private static byte[] byteArrayFromByteBuffer(ByteBuffer buffer) {
        // Duplicate so we don't disturb the original buffer's state.
        ByteBuffer dup = buffer.duplicate();
        // position = 0, limit = capacity
        dup.clear();
        byte[] bytes = new byte[dup.remaining()];
        dup.get(bytes);
        return bytes;
    }

    /**
     * Provides a stream of arguments for the basic‑type conversion tests.
     * Each argument contains:
     * <ul>
     *   <li>the source object (String, char[], CharBuffer, StringBuilder, StringBuffer)</li>
     *   <li>the expected UTF‑8 byte array</li>
     *   <li>a description for the test case (used only for readability)</li>
     * </ul>
     */
    private static Stream<Arguments> basicTypeProvider() {
        return Stream.of(Arguments.of("hello", "hello".getBytes(StandardCharsets.UTF_8), "Convert a simple String to a byte array using the default UTF‑8 charset."), Arguments.of(new char[] { 'J', 'a', 'v', 'a' }, new String(new char[] { 'J', 'a', 'v', 'a' }).getBytes(StandardCharsets.UTF_8), "Convert a char[] to a byte array; result should match UTF‑8 encoding."), Arguments.of(CharBuffer.wrap("test"), "test".getBytes(StandardCharsets.UTF_8), "Convert a CharBuffer containing \"test\" to a byte array."), Arguments.of(new StringBuilder("builder"), "builder".getBytes(StandardCharsets.UTF_8), "Convert a StringBuilder instance to a byte array."), Arguments.of(new StringBuffer("buffer"), "buffer".getBytes(StandardCharsets.UTF_8), "Convert a StringBuffer instance to a byte array."));
    }

    @Test
    void toByteArray_fromString_returnsUtf8Bytes_andUsesConverter() {
        // GIVEN
        String source = "Hello, 世界";
        byte[] utf8 = source.getBytes(StandardCharsets.UTF_8);
        when(converter.convert(eq(source), eq(ByteBuffer.class))).thenReturn(ByteBuffer.wrap(utf8));
        // WHEN
        byte[] result = CharArrayConversions.toByteArray(source, converter);
        // THEN
        assertArrayEquals(utf8, result, "Byte array should match UTF‑8 encoding of the source string");
        verify(converter, atLeastOnce()).convert(eq(source), eq(ByteBuffer.class));
    }

    @Test
    void toByteArray_fromCharArray_returnsUtf8Bytes_andUsesConverter() {
        // GIVEN
        char[] source = "abcXYZ".toCharArray();
        byte[] utf8 = new String(source).getBytes(StandardCharsets.UTF_8);
        when(converter.convert(eq(source), eq(ByteBuffer.class))).thenReturn(ByteBuffer.wrap(utf8));
        // WHEN
        byte[] result = CharArrayConversions.toByteArray(source, converter);
        // THEN
        assertArrayEquals(utf8, result, "Byte array should match UTF‑8 encoding of the char array");
        verify(converter, atLeastOnce()).convert(eq(source), eq(ByteBuffer.class));
    }

    @Test
    void toByteArray_fromByteBuffer_returnsSameBytes_withoutExtraConversion() {
        // GIVEN
        ByteBuffer buffer = ByteBuffer.wrap(new byte[] { 1, 2, 3, 4 });
        when(converter.convert(eq(buffer), eq(ByteBuffer.class))).thenReturn(buffer);
        // WHEN
        byte[] result = CharArrayConversions.toByteArray(buffer, converter);
        // THEN
        assertArrayEquals(new byte[] { 1, 2, 3, 4 }, result, "Byte array should be identical to the original ByteBuffer contents");
        verify(converter, atLeastOnce()).convert(eq(buffer), eq(ByteBuffer.class));
    }

    @Test
    void toByteArray_nullInput_returnsEmptyArray_andDoesNotThrow() {
        // GIVEN
        Object source = null;
        when(converter.convert(isNull(), eq(ByteBuffer.class))).thenReturn(ByteBuffer.allocate(0));
        // WHEN
        byte[] result = CharArrayConversions.toByteArray(source, converter);
        // THEN
        assertNotNull(result, "Result should never be null");
        assertEquals(0, result.length, "Resulting byte array should be empty for null input");
        verify(converter, atLeastOnce()).convert(isNull(), eq(ByteBuffer.class));
    }

    @ParameterizedTest(name = "[{index}] {2}")
    @MethodSource("basicTypeProvider")
    void toByteArray_basicTypes_withNullConverter_returnsUtf8Bytes(Object source, byte[] expected, String _description) {
        // When the converter argument is null, the method should fall back to its internal default logic.
        byte[] result = CharArrayConversions.toByteArray(source, null);
        assertArrayEquals(expected, result, "Byte array produced from " + source.getClass().getSimpleName() + " should match UTF‑8 encoding.");
    }

    @Test
    void toByteArray_nullFrom_andNullConverter_throwsNullPointerException() {
        // GIVEN
        Object source = null;
        Converter nullConverter = null;
        // WHEN / THEN
        assertThrows(NullPointerException.class, () -> CharArrayConversions.toByteArray(source, nullConverter), "Passing a null 'from' argument with a null converter should throw NPE.");
    }

    @Test
    void toByteArray_unsupportedType_throwsIllegalArgumentException() {
        // GIVEN
        Integer source = Integer.valueOf(42);
        Converter nullConverter = null;
        // WHEN / THEN
        assertThrows(IllegalArgumentException.class, () -> CharArrayConversions.toByteArray(source, nullConverter), "Providing an unsupported type (Integer) should trigger IllegalArgumentException.");
    }

    @Test
    void toByteArray_converterThrowsException_propagatesIllegalStateException() {
        // GIVEN
        String source = "sample";
        Converter explodingConverter = mock(Converter.class);
        when(explodingConverter.convert(eq(source), eq(ByteBuffer.class))).thenThrow(new IllegalStateException("converter failure"));
        // WHEN / THEN
        IllegalStateException ex = assertThrows(IllegalStateException.class, () -> CharArrayConversions.toByteArray(source, explodingConverter), "A custom Converter that throws should propagate its exception.");
        assertEquals("converter failure", ex.getMessage());
    }

    @Test
    void toByteArray_converterReturnsNull_causesNullPointerException() {
        // GIVEN
        String source = "test";
        Converter nullReturningConverter = mock(Converter.class);
        when(nullReturningConverter.convert(eq(source), eq(ByteBuffer.class))).thenReturn(null);
        // WHEN / THEN
        assertThrows(NullPointerException.class, () -> CharArrayConversions.toByteArray(source, nullReturningConverter), "If the Converter returns null, subsequent buffer operations should throw NPE.");
    }
}
