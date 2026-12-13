package com.cedarsoftware.util.convert;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import java.nio.CharBuffer;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import java.nio.ByteBuffer;
import java.util.stream.Stream;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ByteBufferConversions_toStringBuilder_Test {

    /**
     * Shared {@link Converter} instance used by all tests.
     */
    private static Converter sharedConverter;

    @BeforeAll
    static void setupBeforeAll() {
        // The Converter now requires a ConverterOptions instance.
//         sharedConverter = new Converter(new ConverterOptions());
    }

    @AfterAll
    static void teardownAfterAll() {
        // Release the static reference – helps the GC in long test suites.
        sharedConverter = null;
    }

    private static Stream<org.junit.jupiter.params.provider.Arguments> basicTypeProvider() {
        return Stream.of(// null → empty
        org.junit.jupiter.params.provider.Arguments.of(null, ""), // simple String
        org.junit.jupiter.params.provider.Arguments.of("simple string", "simple string"), // CharBuffer
        org.junit.jupiter.params.provider.Arguments.of(CharBuffer.wrap("char buffer"), "char buffer"), // char[]
        org.junit.jupiter.params.provider.Arguments.of(new char[] { 'a', 'b', 'c' }, "abc"), // byte[] (UTF‑8 "Hello")
        org.junit.jupiter.params.provider.Arguments.of(new byte[] { 72, 101, 108, 108, 111 }, "Hello"), // ByteBuffer ("World")
        org.junit.jupiter.params.provider.Arguments.of(ByteBuffer.wrap(new byte[] { 87, 111, 114, 108, 100 }), "World"));
    }

    @Test
    void toStringBuilder_fromString_returnsMatchingStringBuilder() {
        // GIVEN
        String source = "Hello, World!";
        // WHEN
        StringBuilder result = ByteBufferConversions.toStringBuilder(source, sharedConverter);
        // THEN
        assertNotNull(result, "Resulting StringBuilder must not be null");
        assertEquals(source, result.toString(), "StringBuilder content should match the original String");
    }

    @Test
    void toStringBuilder_fromCharBuffer_returnsMatchingStringBuilder() {
        // GIVEN
        CharBuffer source = CharBuffer.wrap("CharBufferContent");
        // WHEN
        StringBuilder result = ByteBufferConversions.toStringBuilder(source, sharedConverter);
        // THEN
        assertNotNull(result);
        assertEquals(source.toString(), result.toString(), "StringBuilder content should match the CharBuffer content");
    }

    @Test
    void toStringBuilder_fromByteArray_returnsMatchingStringBuilder() {
        // GIVEN
        // default charset (UTF‑8) is fine for ASCII
        byte[] source = "ByteArray".getBytes();
        // WHEN
        StringBuilder result = ByteBufferConversions.toStringBuilder(source, sharedConverter);
        // THEN
        assertNotNull(result);
        assertEquals("ByteArray", result.toString(), "StringBuilder should contain the decoded byte array");
    }

    @Test
    void toStringBuilder_fromEmptyByteArray_returnsEmptyStringBuilder() {
        // GIVEN
        byte[] source = new byte[0];
        // WHEN
        StringBuilder result = ByteBufferConversions.toStringBuilder(source, sharedConverter);
        // THEN
        assertNotNull(result);
        assertEquals("", result.toString(), "StringBuilder should be empty for an empty byte array");
    }

    @Test
    void toStringBuilder_fromNull_returnsEmptyStringBuilder() {
        // GIVEN
        Object source = null;
        // WHEN
        StringBuilder result = ByteBufferConversions.toStringBuilder(source, sharedConverter);
        // THEN
        assertNotNull(result);
        assertEquals("", result.toString(), "StringBuilder should be empty when the source object is null");
    }

    @Test
    void toStringBuilder_fromCharArray_returnsMatchingStringBuilder() {
        // GIVEN
        char[] source = new char[] { 'a', 'b', 'c' };
        // WHEN
        StringBuilder result = ByteBufferConversions.toStringBuilder(source, sharedConverter);
        // THEN
        assertNotNull(result);
        assertEquals("abc", result.toString(), "StringBuilder should contain the characters from the char array");
    }

    @Test
    void toStringBuilder_fromByteBuffer_returnsMatchingStringBuilder() {
        // GIVEN
        // "World"
        ByteBuffer source = ByteBuffer.wrap(new byte[] { 87, 111, 114, 108, 100 });
        // WHEN
        StringBuilder result = ByteBufferConversions.toStringBuilder(source, sharedConverter);
        // THEN
        assertNotNull(result);
        assertEquals("World", result.toString(), "StringBuilder should contain the decoded ByteBuffer content");
    }

    @Test
    void toStringBuilder_fromDirectByteBufferWithPosition_returnsRemainingContent() {
        // GIVEN – a direct buffer containing "Hello" with position set to 2 → remaining "llo"
        ByteBuffer source = ByteBuffer.allocateDirect(5);
        source.put(new byte[] { 72, 101, 108, 108, 111 });
        // limit = 5, position = 0
        source.flip();
        // now position = 2, remaining = "llo"
        source.position(2);
        // WHEN
        StringBuilder result = ByteBufferConversions.toStringBuilder(source, sharedConverter);
        // THEN
        assertNotNull(result);
        assertEquals("llo", result.toString(), "StringBuilder should reflect the remaining bytes after the position");
    }

    @Test
    void toStringBuilder_fromEmptyString_returnsEmptyStringBuilder() {
        // GIVEN
        String source = "";
        // WHEN
        StringBuilder result = ByteBufferConversions.toStringBuilder(source, sharedConverter);
        // THEN
        assertNotNull(result);
        assertEquals("", result.toString(), "Empty source string must produce an empty StringBuilder");
    }

    @Test
    void toStringBuilder_fromEmptyCharBuffer_returnsEmptyStringBuilder() {
        // GIVEN
        CharBuffer source = CharBuffer.wrap("");
        // WHEN
        StringBuilder result = ByteBufferConversions.toStringBuilder(source, sharedConverter);
        // THEN
        assertNotNull(result);
        assertEquals("", result.toString(), "Empty CharBuffer must produce an empty StringBuilder");
    }

    @Test
    void toStringBuilder_fromEmptyCharArray_returnsEmptyStringBuilder() {
        // GIVEN
        char[] source = new char[] {};
        // WHEN
        StringBuilder result = ByteBufferConversions.toStringBuilder(source, sharedConverter);
        // THEN
        assertNotNull(result);
        assertEquals("", result.toString(), "Empty char[] must produce an empty StringBuilder");
    }

    @Test
    void toStringBuilder_fromUnicodeString_preservesCharacters() {
        // GIVEN
        // Japanese greeting
        String source = "こんにちは";
        // WHEN
        StringBuilder result = ByteBufferConversions.toStringBuilder(source, sharedConverter);
        // THEN
        assertNotNull(result);
        assertEquals(source, result.toString(), "Unicode characters must be preserved during conversion");
    }

    @Test
    void toStringBuilder_fromByteBufferWithEuroSign_preservesMultiByteCharacter() {
        // UTF‑8 bytes for "€"
        byte[] euroBytes = new byte[] { (byte) 0xE2, (byte) 0x82, (byte) 0xAC };
        ByteBuffer source = ByteBuffer.wrap(euroBytes);
        // WHEN
        StringBuilder result = ByteBufferConversions.toStringBuilder(source, sharedConverter);
        // THEN
        assertNotNull(result);
        assertEquals("€", result.toString(), "Multi‑byte UTF‑8 sequences must be decoded correctly");
    }

    @Test
    void toStringBuilder_nullConverter_throwsNullPointerException() {
        // GIVEN
        String source = "any string";
        // WHEN / THEN
        assertThrows(NullPointerException.class, () -> ByteBufferConversions.toStringBuilder(source, null), "Passing a null Converter must result in NPE");
    }

    @Test
    void toStringBuilder_unsupportedSourceType_throwsIllegalArgumentException() {
        // GIVEN
        // not a supported type
        Integer source = 12345;
        // WHEN / THEN
        assertThrows(IllegalArgumentException.class, () -> ByteBufferConversions.toStringBuilder(source, sharedConverter), "Unsupported source types should cause IllegalArgumentException");
    }

//     @Test
//     void toStringBuilder_converterThrowsConversionException_propagates() {
//         // GIVEN
//         Converter throwingConverter = mock(Converter.class);
//         // The internal implementation of ByteBufferConversions uses Converter.convert(...).
//         // We stub any call to throw a ConversionException.
//         when(throwingConverter.convert(any(), any())).thenThrow(new ConversionException("forced"));
//         // WHEN / THEN
//         assertThrows(ConversionException.class, () -> ByteBufferConversions.toStringBuilder("trigger", throwingConverter), "ConversionException from the Converter must propagate");
//     }

    @Test
    void toStringBuilder_malformedByteBuffer_positionGreaterThanLimit_throwsIllegalArgumentException() {
        // GIVEN – position(5) > limit(3)
        ByteBuffer source = ByteBuffer.allocate(5);
        source.position(5);
        source.limit(3);
        // WHEN / THEN
        assertThrows(IllegalArgumentException.class, () -> ByteBufferConversions.toStringBuilder(source, sharedConverter), "Malformed ByteBuffer (position > limit) must cause IllegalArgumentException");
    }

    @Test
    void toStringBuilder_malformedByteBuffer_positionBeyondCapacity_throwsIllegalArgumentException() {
        // GIVEN – allocate(0) then set position(1)
        ByteBuffer source = ByteBuffer.allocate(0);
        // illegal
        source.position(1);
        // WHEN / THEN
        assertThrows(IllegalArgumentException.class, () -> ByteBufferConversions.toStringBuilder(source, sharedConverter), "ByteBuffer with position beyond capacity must cause IllegalArgumentException");
    }

    /* -------------------------------------------------------------
     *  Parameterized test for the basic type handling group.
     * ------------------------------------------------------------- */
    @ParameterizedTest(name = "{index}: from={0} => expected=\"{1}\"")
    @MethodSource("basicTypeProvider")
    void toStringBuilder_basicTypes(Object from, String expected) {
        // WHEN
        StringBuilder result = ByteBufferConversions.toStringBuilder(from, sharedConverter);
        // THEN
        assertNotNull(result);
        assertEquals(expected, result.toString());
    }
}