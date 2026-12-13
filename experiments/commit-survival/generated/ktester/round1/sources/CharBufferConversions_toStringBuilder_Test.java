package com.cedarsoftware.util.convert;

import org.junit.jupiter.api.*;
import java.nio.CharBuffer;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.Mockito;
import org.mockito.junit.jupiter.MockitoExtension;
import java.nio.ByteBuffer;
import java.util.Date;
import java.util.stream.Stream;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.api.extension.ExtendWith;

@ExtendWith(MockitoExtension.class)
class CharBufferConversions_toStringBuilder_Test {

    /**
     * Converter used for all test cases.
     */
    private static Converter converter;

    @BeforeAll
    static void setupBeforeAll() {
        // No need for a real Converter instance for the majority of tests.
        // Setting it to null allows the method under test to use its internal handling.
        converter = null;
    }

    @AfterAll
    static void teardownAfterAll() {
        // Release the static reference.
        converter = null;
    }

    private static Stream<Arguments> directNullConverterProvider() {
        return Stream.of(Arguments.of("Hello World", "Hello World"), Arguments.of(CharBuffer.wrap("abc".toCharArray()), "abc"));
    }

    @Test
    void toStringBuilder_WithStringInput_ReturnsMatchingStringBuilder() {
        // GIVEN
        String source = "Hello, World!";
        // WHEN
        StringBuilder sb = CharBufferConversions.toStringBuilder(source, converter);
        // THEN
        assertNotNull(sb, "Resulting StringBuilder should not be null");
        assertEquals(source, sb.toString(), "StringBuilder content must match the original string");
    }

    @Test
    void toStringBuilder_WithCharBufferInput_ReturnsMatchingStringBuilder() {
        // GIVEN
        CharBuffer charBuffer = CharBuffer.wrap("CharBufferContent".toCharArray());
        // WHEN
        StringBuilder sb = CharBufferConversions.toStringBuilder(charBuffer, converter);
        // THEN
        assertNotNull(sb, "Resulting StringBuilder should not be null");
        assertEquals(charBuffer.toString(), sb.toString(), "StringBuilder content must match the CharBuffer content");
    }

    @Test
    void toStringBuilder_WithNullInput_ReturnsEmptyStringBuilder() {
        // GIVEN
        Object source = null;
        // WHEN
        StringBuilder sb = CharBufferConversions.toStringBuilder(source, converter);
        // THEN
        assertNotNull(sb, "Resulting StringBuilder should not be null even for null input");
        assertEquals(0, sb.length(), "StringBuilder should be empty for null input");
    }

    @Test
    void toStringBuilder_BothArgumentsNull_ThrowsNullPointerException() {
        assertThrows(NullPointerException.class, () -> CharBufferConversions.toStringBuilder(null, null));
    }

    @Test
    void toStringBuilder_NullFrom_NonNullConverter_ThrowsNullPointerException() {
        Converter mock = Mockito.mock(Converter.class);
        assertThrows(NullPointerException.class, () -> CharBufferConversions.toStringBuilder(null, mock));
    }

    @Test
    void toStringBuilder_NullConverter_WithStringInput_ReturnsStringBuilder() {
        String source = "Hello World";
        StringBuilder sb = CharBufferConversions.toStringBuilder(source, null);
        assertNotNull(sb);
        assertEquals(source, sb.toString());
    }

    @Test
    void toStringBuilder_NullConverter_WithCharBufferInput_ReturnsStringBuilder() {
        CharBuffer source = CharBuffer.wrap("abc".toCharArray());
        StringBuilder sb = CharBufferConversions.toStringBuilder(source, null);
        assertNotNull(sb);
        assertEquals("abc", sb.toString());
    }

    @Test
    void toStringBuilder_NullConverter_WithCharArrayInput_ReturnsStringBuilder() {
        char[] source = new char[] { 'x', 'y', 'z' };
        StringBuilder sb = CharBufferConversions.toStringBuilder(source, null);
        assertNotNull(sb);
        assertEquals("xyz", sb.toString());
    }

    @Test
    void toStringBuilder_ByteBufferWithConverter_ReturnsDecodedStringBuilder() {
        // Arrange a ByteBuffer containing ASCII bytes for "ABC"
        ByteBuffer source = ByteBuffer.wrap(new byte[] { 65, 66, 67 });
        // Mock a Converter that knows how to convert ByteBuffer -> CharBuffer using UTF‑8
        Converter mock = Mockito.mock(Converter.class);
        CharBuffer expected = CharBuffer.wrap("ABC");
        Mockito.when(mock.convert(eq(source), eq(CharBuffer.class))).thenReturn(expected);
        // Act
        StringBuilder sb = CharBufferConversions.toStringBuilder(source, mock);
        // Assert
        assertNotNull(sb);
        assertEquals("ABC", sb.toString());
        // Verify that the mock was indeed invoked
        Mockito.verify(mock).convert(eq(source), eq(CharBuffer.class));
    }

    @Test
    void toStringBuilder_UnsupportedType_Date_ThrowsIllegalArgumentException() {
        Date source = new Date();
        assertThrows(IllegalArgumentException.class, () -> CharBufferConversions.toStringBuilder(source, null));
    }

    @Test
    void toStringBuilder_LargeInput_NoConverter_HandlesAllCharacters() {
        // Build a very large string (10_000 repetitions of "a") followed by "END"
        StringBuilder expected = new StringBuilder();
        for (int i = 0; i < 10_000; i++) {
            expected.append('a');
        }
        expected.append("END");
        String source = expected.toString();
        StringBuilder sb = CharBufferConversions.toStringBuilder(source, null);
        assertNotNull(sb);
        assertEquals(expected.length(), sb.length());
        assertTrue(sb.toString().endsWith("END"));
        assertEquals(source, sb.toString());
    }

    @Test
    void toStringBuilder_UnicodeCharacters_NoConverter_PreservesSurrogatePairs() {
        // 😀☃
        String source = "\uD83D\uDE00\u2603";
        StringBuilder sb = CharBufferConversions.toStringBuilder(source, null);
        assertNotNull(sb);
        assertEquals(source, sb.toString());
    }

    @Test
    void toStringBuilder_ConverterThrowsException_PropagatesRuntimeException() {
        // Mock a converter that throws a RuntimeException for any conversion attempt
        Converter mock = Mockito.mock(Converter.class);
        Mockito.when(mock.convert(any(), eq(CharBuffer.class))).thenThrow(new RuntimeException("Conversion failed"));
        RuntimeException ex = assertThrows(RuntimeException.class, () -> CharBufferConversions.toStringBuilder("test", mock));
        assertEquals("Conversion failed", ex.getMessage());
    }

    @Test
    void toStringBuilder_ByteBuffer_NullConverter_ThrowsIllegalArgumentException() {
        ByteBuffer source = ByteBuffer.wrap(new byte[] { 65, 66, 67 });
        assertThrows(IllegalArgumentException.class, () -> CharBufferConversions.toStringBuilder(source, null));
    }

    @Test
    void toStringBuilder_ByteArray_NullConverter_ThrowsIllegalArgumentException() {
        byte[] source = new byte[] { 65, 66, 67 };
        assertThrows(IllegalArgumentException.class, () -> CharBufferConversions.toStringBuilder(source, null));
    }

    @Test
    void toStringBuilder_UnsupportedPrimitive_Integer_ThrowsIllegalArgumentException() {
        Integer source = Integer.valueOf(123);
        assertThrows(IllegalArgumentException.class, () -> CharBufferConversions.toStringBuilder(source, null));
    }

    @ParameterizedTest(name = "null converter with source {0}")
    @MethodSource("directNullConverterProvider")
    void toStringBuilder_NullConverter_DirectSources(Object source, String expected) {
        StringBuilder sb = CharBufferConversions.toStringBuilder(source, null);
        assertNotNull(sb);
        assertEquals(expected, sb.toString());
    }
}
