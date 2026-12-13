package com.cedarsoftware.util.convert;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import java.nio.CharBuffer;
import java.nio.charset.StandardCharsets;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.Mock;
import java.io.IOException;
import java.lang.reflect.Method;
import java.nio.ByteBuffer;
import java.util.stream.Stream;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class CharBufferConversions_toByteArray_Test {

    /**
     * Shared Converter used by all tests.
     */
    private static Converter converter;

    @BeforeAll
    static void setupBeforeAll() {
        // The Converter class requires a ConverterOptions instance.
        // Using the default constructor of ConverterOptions provides the standard configuration.
//         converter = new Converter(new ConverterOptions());
    }

    @AfterAll
    static void teardownAfterAll() {
        // Release the static reference – not strictly required but keeps the pattern tidy.
        converter = null;
    }

    // ---------- Helper to convert a string like "[1,2,3]" to a byte[] ----------
    private static byte[] parseByteArray(String representation) {
        if (representation == null || representation.trim().isEmpty() || representation.equals("[]")) {
            return new byte[0];
        }
        String[] parts = representation.replaceAll("[\\[\\]\\s]", "").split(",");
        byte[] arr = new byte[parts.length];
        for (int i = 0; i < parts.length; i++) {
            arr[i] = Byte.parseByte(parts[i]);
        }
        return arr;
    }

    // ---------- 1. Valid conversions – direct ByteBuffer input ----------
    private static Stream<Arguments> directByteBufferProvider() {
        return Stream.of(Arguments.of(ByteBuffer.wrap(new byte[] { 1, 2, 3 }), null, new byte[] { 1, 2, 3 }, "When the source object is already a ByteBuffer, toByteArray should forward it unchanged."), Arguments.of("test", null, "test".getBytes(StandardCharsets.UTF_8), "A plain String should be converted to UTF‑8 bytes."), Arguments.of(new char[] { 'a', 'b', 'c' }, null, "abc".getBytes(StandardCharsets.UTF_8), "char[] → UTF‑8 bytes."), Arguments.of(CharBuffer.wrap("xyz"), null, "xyz".getBytes(StandardCharsets.UTF_8), "CharBuffer content → UTF‑8 bytes."));
    }

    // ---------- 5. Empty inputs ----------
    private static Stream<Arguments> emptyInputProvider() {
        return Stream.of(Arguments.of("", new byte[0]), Arguments.of(new char[] {}, new byte[0]), Arguments.of(CharBuffer.wrap(""), new byte[0]), Arguments.of(ByteBuffer.allocate(0), new byte[0]));
    }

    // ---------- 6. Unicode characters – multi‑byte UTF‑8 handling ----------
    private static Stream<Arguments> unicodeProvider() {
        return Stream.of(Arguments.of("é", new byte[] { (byte) 0xC3, (byte) 0xA9 }), Arguments.of("𝄞", new byte[] { (byte) 0xF0, (byte) 0x9D, (byte) 0x84, (byte) 0x9E }), Arguments.of("😀", new byte[] { (byte) 0xF0, (byte) 0x9F, (byte) 0x98, (byte) 0x80 }));
    }

    // ---------- 13. Unsupported source type exceptions ----------
    private static Stream<Arguments> unsupportedSourceProvider() {
        return Stream.of(Arguments.of(42, IllegalArgumentException.class), Arguments.of(new int[] { 1, 2, 3 }, IllegalArgumentException.class), Arguments.of(Boolean.TRUE, IllegalArgumentException.class));
    }

    @Test
    void toByteArray_fromCharBuffer_returnsCorrectBytes() {
        // GIVEN
        CharBuffer source = CharBuffer.wrap("hello world");
        byte[] expected = "hello world".getBytes(StandardCharsets.UTF_8);
        // WHEN
        byte[] actual = CharBufferConversions.toByteArray(source, converter);
        // THEN
        assertArrayEquals(expected, actual, "Byte array should represent the UTF‑8 encoding of the CharBuffer content");
    }

    @Test
    void toByteArray_fromString_returnsCorrectBytes() {
        // GIVEN
        String source = "JUnit‑5";
        byte[] expected = "JUnit‑5".getBytes(StandardCharsets.UTF_8);
        // WHEN
        byte[] actual = CharBufferConversions.toByteArray(source, converter);
        // THEN
        assertArrayEquals(expected, actual, "Converter should handle String → CharBuffer → ByteBuffer conversion");
    }

    @Test
    void toByteArray_nullInput_returnsNull() {
        // GIVEN
        Object source = null;
        // WHEN
        byte[] actual = CharBufferConversions.toByteArray(source, converter);
        // THEN
        assertNull(actual, "Null source should result in a null byte array");
    }

    @Test
    void toByteArray_unsupportedType_returnsNullOrThrows() {
        // GIVEN
        Integer unsupported = 42;
        // WHEN / THEN
        try {
            byte[] result = CharBufferConversions.toByteArray(unsupported, converter);
            assertNull(result, "Unsupported source type should yield null (or a conversion exception)");
        } catch (Exception e) {
            assertTrue(e instanceof RuntimeException, "Unexpected exception type: " + e);
        }
    }

    @ParameterizedTest(name = "{3}")
    @MethodSource("directByteBufferProvider")
    void toByteArray_validConversions(Object from, Converter customConverter, byte[] expected, String description) {
        byte[] actual = CharBufferConversions.toByteArray(from, customConverter != null ? customConverter : converter);
        assertArrayEquals(expected, actual, description);
    }

    // ---------- 2. Valid conversions – using custom Converter ----------
    @Test
    void toByteArray_customConverterReturnsFixedByteBuffer() {
        // Mock Converter that returns a predefined ByteBuffer for any input.
        Converter mockConverter = mock(Converter.class);
        ByteBuffer mockBuf = ByteBuffer.wrap(new byte[] { 9, 9, 9 });
        // Assuming Converter has a method: <T> T convert(Object source, Class<T> target)
        when(mockConverter.convert(any(), eq(ByteBuffer.class))).thenReturn(mockBuf);
        byte[] actual = CharBufferConversions.toByteArray("custom", mockConverter);
        assertArrayEquals(new byte[] { 9, 9, 9 }, actual, "Custom converter should supply its ByteBuffer unchanged to ByteBufferConversions");
    }

    // ---------- 3. Null handling ----------
    @Test
    void toByteArray_nullSourceThrowsNPE() {
        assertThrows(NullPointerException.class, () -> CharBufferConversions.toByteArray(null, null), "If the source object is null, a NullPointerException is expected");
    }

    @Test
    void toByteArray_nullConverterWorksWithDefaultPath() {
        String source = "not null";
        byte[] expected = source.getBytes(StandardCharsets.UTF_8);
        byte[] actual = CharBufferConversions.toByteArray(source, null);
        assertArrayEquals(expected, actual, "Method should still work when the converter argument is null");
    }

    // ---------- 4. Exception propagation from ByteBufferConversions ----------
    @Test
    void toByteArray_malformedByteBufferPropagatesException() {
        // Mock a Converter that returns a malformed (null) ByteBuffer.
        Converter mockConverter = mock(Converter.class);
        when(mockConverter.convert(any(), eq(ByteBuffer.class))).thenReturn(null);
        // The underlying ByteBufferConversions.toByteArray will throw NPE.
        assertThrows(NullPointerException.class, () -> CharBufferConversions.toByteArray("bad", mockConverter), "A null ByteBuffer from the converter should cause a NullPointerException");
    }

    @ParameterizedTest
    @MethodSource("emptyInputProvider")
    void toByteArray_emptyInputs(Object from, byte[] expected) {
        byte[] actual = CharBufferConversions.toByteArray(from, converter);
        assertArrayEquals(expected, actual, "Empty input should produce an empty byte array");
    }

    @ParameterizedTest(name = "Unicode ''{0}''")
    @MethodSource("unicodeProvider")
    void toByteArray_unicodeCharacters(String source, byte[] expected) {
        byte[] actual = CharBufferConversions.toByteArray(source, converter);
        assertArrayEquals(expected, actual, "Unicode character should be encoded as the correct UTF‑8 byte sequence");
    }

    // ---------- 7. Non‑String CharSequence implementations ----------
    @Test
    void toByteArray_stringBuilder() {
        StringBuilder sb = new StringBuilder("builder");
        byte[] expected = "builder".getBytes(StandardCharsets.UTF_8);
        byte[] actual = CharBufferConversions.toByteArray(sb, converter);
        assertArrayEquals(expected, actual, "StringBuilder should be treated like a CharSequence");
    }

    @Test
    void toByteArray_stringBuffer() {
        StringBuffer sbuf = new StringBuffer("buffer");
        byte[] expected = "buffer".getBytes(StandardCharsets.UTF_8);
        byte[] actual = CharBufferConversions.toByteArray(sbuf, converter);
        assertArrayEquals(expected, actual, "StringBuffer should be treated like a CharSequence");
    }

    // ---------- 8. Direct byte[] input ----------
    @Test
    void toByteArray_rawByteArray() {
        byte[] source = new byte[] { 10, 20, 30 };
        byte[] actual = CharBufferConversions.toByteArray(source, converter);
        assertArrayEquals(source, actual, "Raw byte[] should be wrapped and returned unchanged");
    }

    // ---------- 9. Custom Converter returning a sliced ByteBuffer ----------
    @Test
    void toByteArray_converterReturnsSlicedByteBuffer() {
        Converter mockConverter = mock(Converter.class);
        ByteBuffer buf = ByteBuffer.wrap(new byte[] { 1, 2, 3, 4 });
        // slice will contain {3,4}
        buf.position(2);
        when(mockConverter.convert(any(), eq(ByteBuffer.class))).thenReturn(buf);
        byte[] actual = CharBufferConversions.toByteArray("ignored", mockConverter);
        assertArrayEquals(new byte[] { 3, 4 }, actual, "Returned slice should respect position/limit");
    }

    // ---------- 10. Converter throws a runtime exception ----------
    @Test
    void toByteArray_converterThrowsRuntimeException() {
        Converter mockConverter = mock(Converter.class);
        when(mockConverter.convert(any(), eq(ByteBuffer.class))).thenThrow(new IllegalStateException("converter failure"));
        IllegalStateException ex = assertThrows(IllegalStateException.class, () -> CharBufferConversions.toByteArray("any", mockConverter), "Exception from Converter must propagate unchanged");
        assertEquals("converter failure", ex.getMessage());
    }

    // ---------- 11. Converter returns null ByteBuffer (null propagation) ----------
    @Test
    void toByteArray_converterReturnsNullByteBuffer() {
        Converter mockConverter = mock(Converter.class);
        when(mockConverter.convert(any(), eq(ByteBuffer.class))).thenReturn(null);
        assertThrows(NullPointerException.class, () -> CharBufferConversions.toByteArray("test", mockConverter), "Null ByteBuffer should cause a NullPointerException");
    }

    // ---------- 12. Large data conversion ----------
    @Test
    void toByteArray_largeData() {
        char[] chars = new char[1000];
        for (int i = 0; i < chars.length; i++) chars[i] = 'a';
        String large = new String(chars);
        byte[] actual = CharBufferConversions.toByteArray(large, converter);
        assertEquals(1000, actual.length, "Length must match input size");
        for (byte b : actual) {
            assertEquals((byte) 'a', b);
        }
    }

    @ParameterizedTest
    @MethodSource("unsupportedSourceProvider")
    void toByteArray_unsupportedSourceTypes(Object source, Class<? extends Exception> expectedException) {
        assertThrows(expectedException, () -> CharBufferConversions.toByteArray(source, converter), "Unsupported source type should trigger " + expectedException.getSimpleName());
    }

    // ---------- 14. Invalid ByteBuffer state returned by Converter ----------
    @Test
    void toByteArray_invalidByteBufferPositionGreaterThanLimit() {
        Converter mockConverter = mock(Converter.class);
        ByteBuffer buf = ByteBuffer.wrap(new byte[] { 1, 2, 3, 4 });
        buf.position(3);
        // illegal state
        buf.limit(2);
        when(mockConverter.convert(any(), eq(ByteBuffer.class))).thenReturn(buf);
        assertThrows(IllegalArgumentException.class, () -> CharBufferConversions.toByteArray("ignored", mockConverter), "Illegal ByteBuffer state should result in IllegalArgumentException");
    }

    @Test
    void toByteArray_invalidByteBufferNegativePosition() {
        Converter mockConverter = mock(Converter.class);
        ByteBuffer buf = ByteBuffer.wrap(new byte[] { 1, 2, 3, 4 });
        // Setting a negative position via reflection (since ByteBuffer API prevents it)
        try {
            Method positionMethod = ByteBuffer.class.getDeclaredMethod("position", int.class);
            positionMethod.setAccessible(true);
            positionMethod.invoke(buf, -1);
        } catch (Exception ignored) {
        }
        when(mockConverter.convert(any(), eq(ByteBuffer.class))).thenReturn(buf);
        assertThrows(IllegalArgumentException.class, () -> CharBufferConversions.toByteArray("ignored", mockConverter), "Negative position should cause IllegalArgumentException");
    }

    @Test
    void toByteArray_invalidByteBufferNegativeLimit() {
        Converter mockConverter = mock(Converter.class);
        ByteBuffer buf = ByteBuffer.wrap(new byte[] { 5, 6, 7 });
        // Force a negative limit via reflection
        try {
            Method limitMethod = ByteBuffer.class.getDeclaredMethod("limit", int.class);
            limitMethod.setAccessible(true);
            limitMethod.invoke(buf, -2);
        } catch (Exception ignored) {
        }
        when(mockConverter.convert(any(), eq(ByteBuffer.class))).thenReturn(buf);
        assertThrows(IllegalArgumentException.class, () -> CharBufferConversions.toByteArray("ignored", mockConverter), "Negative limit should cause IllegalArgumentException");
    }

    // ---------- 15. Converter throws a checked exception wrapped as RuntimeException ----------
    @Test
    void toByteArray_converterThrowsCheckedExceptionWrapped() {
        Converter mockConverter = mock(Converter.class);
        when(mockConverter.convert(any(), eq(ByteBuffer.class))).thenThrow(new IOException("IO failure"));
        RuntimeException ex = assertThrows(RuntimeException.class, () -> CharBufferConversions.toByteArray("any", mockConverter), "Checked exception should be wrapped in a RuntimeException");
        assertTrue(ex.getCause() instanceof IOException);
        assertEquals("IO failure", ex.getCause().getMessage());
    }
}