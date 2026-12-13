package com.cedarsoftware.util.convert;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import java.nio.CharBuffer;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.*;
import org.junit.jupiter.params.provider.*;
import org.mockito.*;
import org.mockito.junit.jupiter.MockitoExtension;
import java.nio.ByteBuffer;
import java.nio.charset.StandardCharsets;
import java.util.stream.Stream;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class CharArrayConversions_toStringBuilder_Test {

    /**
     * Shared converter used by all test cases.
     */
    private static Converter converter;

    /**
     * Shared real converter – used for the cases that do not need special mocking.
     */
    private static Converter realConverter;

    @BeforeAll
    static void setupBeforeAll() {
        // The Converter class now requires a ConverterOptions instance.
        // ConverterOptions is abstract, so we create an anonymous subclass instance.
        ConverterOptions options = new ConverterOptions() {
        };
        converter = new Converter(options);
        realConverter = new Converter(options);
    }

    @AfterAll
    static void teardownAfterAll() {
        // Release the static references – not strictly necessary but keeps the pattern tidy.
        converter = null;
        realConverter = null;
    }

    private static Stream<Arguments> nullSourceWithConverterReturningNullProvider() {
        // The argument itself is not used – we only need a distinct invocation.
        return Stream.of(Arguments.of((Object) null));
    }

    @Test
    void shouldCreateStringBuilderFromString() {
        // given
        String source = "Hello World";
        // when
        StringBuilder sb = CharArrayConversions.toStringBuilder(source, converter);
        // then
        assertNotNull(sb, "Resulting StringBuilder must not be null");
        assertEquals(source, sb.toString(), "StringBuilder content should match the original String");
    }

    @Test
    void shouldCreateStringBuilderFromCharArray() {
        // given
        char[] source = new char[] { 'J', 'a', 'v', 'a' };
        // when
        StringBuilder sb = CharArrayConversions.toStringBuilder(source, converter);
        // then
        assertNotNull(sb);
        assertEquals("Java", sb.toString());
    }

    @Test
    void shouldCreateStringBuilderFromCharBuffer() {
        // given
        CharBuffer source = CharBuffer.wrap("CharBufferTest");
        // when
        StringBuilder sb = CharArrayConversions.toStringBuilder(source, converter);
        // then
        assertNotNull(sb);
        assertEquals("CharBufferTest", sb.toString());
    }

    @Test
    void shouldReturnEmptyStringBuilderWhenSourceIsNull() {
        // given
        Object source = null;
        // when
        StringBuilder sb = CharArrayConversions.toStringBuilder(source, converter);
        // then
        assertNotNull(sb, "Even for a null source the method must return a non‑null StringBuilder");
        assertEquals(0, sb.length(), "StringBuilder should be empty when the source is null");
    }

    @Test
    void shouldCreateStringBuilderFromStringBuilder() {
        StringBuilder source = new StringBuilder("Builder");
        StringBuilder sb = CharArrayConversions.toStringBuilder(source, realConverter);
        assertNotNull(sb);
        assertEquals("Builder", sb.toString());
    }

    @Test
    void shouldCreateStringBuilderFromEmptyString() {
        String source = "";
        StringBuilder sb = CharArrayConversions.toStringBuilder(source, realConverter);
        assertNotNull(sb);
        assertEquals(0, sb.length());
    }

    @Test
    void shouldCreateStringBuilderFromEmptyCharArray() {
        char[] source = new char[0];
        StringBuilder sb = CharArrayConversions.toStringBuilder(source, realConverter);
        assertNotNull(sb);
        assertEquals(0, sb.length());
    }

    @Test
    void shouldCreateStringBuilderFromReadOnlyCharBuffer() {
        CharBuffer source = CharBuffer.wrap("readonly").asReadOnlyBuffer();
        StringBuilder sb = CharArrayConversions.toStringBuilder(source, realConverter);
        assertNotNull(sb);
        assertEquals("readonly", sb.toString());
    }

    @Test
    void shouldCreateStringBuilderFromCharBufferWithPositionAndLimit() {
        CharBuffer source = CharBuffer.wrap("prefix-suffix");
        // after "prefix-"
        source.position(7);
        // end of "suffix"
        source.limit(13);
        StringBuilder sb = CharArrayConversions.toStringBuilder(source, realConverter);
        assertNotNull(sb);
        assertEquals("suffix", sb.toString());
    }

    @Test
    void shouldCreateStringBuilderFromLargeString() {
        // 10 000 'x' characters
        char[] chars = new char[10_000];
        java.util.Arrays.fill(chars, 'x');
        String source = new String(chars);
        StringBuilder sb = CharArrayConversions.toStringBuilder(source, realConverter);
        assertNotNull(sb);
        assertEquals(10_000, sb.length());
        assertTrue(sb.toString().chars().allMatch(c -> c == 'x'));
    }

    @Test
    void shouldThrowNPEWhenBothArgumentsAreNull() {
        assertThrows(NullPointerException.class, () -> CharArrayConversions.toStringBuilder(null, null));
    }

    @Test
    void shouldReturnEmptyStringBuilderWhenSourceIsNullAndConverterIsNull() {
        StringBuilder sb = CharArrayConversions.toStringBuilder(null, null);
        assertNotNull(sb);
        assertEquals(0, sb.length());
    }

    @Test
    void shouldDelegateToConverterWhenSourceIsNullButConverterIsProvided() {
        Converter mock = mock(Converter.class);
        when(mock.convert(isNull(), eq(CharBuffer.class))).thenReturn(CharBuffer.wrap("fallback"));
        StringBuilder sb = CharArrayConversions.toStringBuilder(null, mock);
        assertNotNull(sb);
        assertEquals("fallback", sb.toString());
        verify(mock).convert(isNull(), eq(CharBuffer.class));
    }

    @Test
    void shouldThrowNPEWhenConverterReturnsNullCharBuffer() {
        Converter mock = mock(Converter.class);
        when(mock.convert(any(), eq(CharBuffer.class))).thenReturn(null);
        assertThrows(NullPointerException.class, () -> CharArrayConversions.toStringBuilder("any", mock));
    }

    @Test
    void shouldThrowIllegalArgumentWhenUnsupportedSourceAndNoConverter() {
        Integer source = 12345;
        assertThrows(IllegalArgumentException.class, () -> CharArrayConversions.toStringBuilder(source, null));
    }

    @Test
    void shouldThrowIllegalArgumentWhenUnsupportedPrimitiveArrayAndNoConverter() {
        int[] source = { 1, 2, 3 };
        assertThrows(IllegalArgumentException.class, () -> CharArrayConversions.toStringBuilder(source, null));
    }

    @Test
    void shouldUseConverterForByteArray() {
        byte[] source = "Hello".getBytes(StandardCharsets.UTF_8);
        Converter mock = mock(Converter.class);
        when(mock.convert(eq(source), eq(CharBuffer.class))).thenReturn(CharBuffer.wrap("Hello"));
        StringBuilder sb = CharArrayConversions.toStringBuilder(source, mock);
        assertNotNull(sb);
        assertEquals("Hello", sb.toString());
        verify(mock).convert(eq(source), eq(CharBuffer.class));
    }

    @Test
    void shouldThrowIllegalArgumentWhenByteArrayWithoutConverter() {
        byte[] source = { 65, 66, 67 };
        assertThrows(IllegalArgumentException.class, () -> CharArrayConversions.toStringBuilder(source, null));
    }

    @Test
    void shouldPropagateExceptionFromConverterForUnsupportedType() {
        Object source = new java.util.Date();
        Converter mock = mock(Converter.class);
        when(mock.convert(eq(source), eq(CharBuffer.class))).thenThrow(new IllegalArgumentException("unsupported"));
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> CharArrayConversions.toStringBuilder(source, mock));
        assertEquals("unsupported", ex.getMessage());
        verify(mock).convert(eq(source), eq(CharBuffer.class));
    }

    @Test
    void shouldPropagateRuntimeExceptionFromConverter() {
        Converter mock = mock(Converter.class);
        when(mock.convert(any(), eq(CharBuffer.class))).thenThrow(new RuntimeException("boom"));
        RuntimeException ex = assertThrows(RuntimeException.class, () -> CharArrayConversions.toStringBuilder("trigger", mock));
        assertEquals("boom", ex.getMessage());
        verify(mock).convert(eq("trigger"), eq(CharBuffer.class));
    }

    @Test
    void shouldNotInvokeConverterWhenSourceIsDirectlySupported() {
        Converter mock = mock(Converter.class);
        String source = "direct";
        // The method should never call the mock because String is a supported type.
        StringBuilder sb = CharArrayConversions.toStringBuilder(source, mock);
        assertNotNull(sb);
        assertEquals("direct", sb.toString());
        verifyNoInteractions(mock);
    }

    @ParameterizedTest(name = "{index} => source={0}")
    @MethodSource("nullSourceWithConverterReturningNullProvider")
    void nullSourceWithConverterReturningNull_ShouldThrowNPE(Object unused) {
        Converter mock = mock(Converter.class);
        when(mock.convert(isNull(), eq(CharBuffer.class))).thenReturn(null);
        assertThrows(NullPointerException.class, () -> CharArrayConversions.toStringBuilder(null, mock));
    }
}
