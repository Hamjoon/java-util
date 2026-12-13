package com.cedarsoftware.util.convert;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import java.nio.ByteBuffer;
import java.nio.charset.StandardCharsets;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import java.nio.CharBuffer;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class CharArrayConversions_toByteArray_Test {

    // the real converter (spied)
    private Converter converter;

    @BeforeEach
    void setupBeforeEach() {
        // create a fresh mock for each test
        converter = mock(Converter.class);
    }

    @AfterEach
    void teardownAfterEach() {
        // reset mock interactions (not strictly required with a new mock each time)
        reset(converter);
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
