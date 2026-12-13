package com.cedarsoftware.util.convert;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import java.nio.CharBuffer;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.*;
import java.util.stream.Stream;

class ByteArrayConversions_toCharBuffer_Test {

    private static Converter converter;

    private static Converter defaultConverter;

    @BeforeAll
    static void setupBeforeAll() {
        // Use the public constructor that accepts a ConverterOptions instance.
//         defaultConverter = new Converter(new ConverterOptions());
    }

    @AfterAll
    static void teardownAfterAll() {
        defaultConverter = null;
    }

    private static Stream<Arguments> basicTypeHandlingProvider() {
        return Stream.of(// null source + null converter → literal "null"
        Arguments.of(null, null, "null", "Null source should be converted to the literal string \"null\""), // simple string
        Arguments.of("simple", null, "simple", "String source should be returned unchanged"), // byte array representing "hello"
        Arguments.of(new byte[] { 104, 101, 108, 108, 111 }, null, "hello", "Byte array should be decoded as UTF‑8 to \"hello\""), // StringBuilder (implements CharSequence)
        Arguments.of(new StringBuilder("builder"), null, "builder", "StringBuilder should be converted via its toString()"));
    }

    private static Stream<Arguments> charSequenceHandlingProvider() {
        return Stream.of(// CharBuffer wrapping "abc"
        Arguments.of(CharBuffer.wrap(new char[] { 'a', 'b', 'c' }), null, "abc", "CharBuffer (as CharSequence) should yield its content"), // StringBuffer
        Arguments.of(new StringBuffer("buffer"), null, "buffer", "StringBuffer should be converted via its toString()"));
    }

    private static Stream<Arguments> arrayHandlingProvider() {
        return Stream.of(// char[]
        Arguments.of(new char[] { 'x', 'y', 'z' }, null, "xyz", "char[] should be turned into a String via new String(char[])"), // empty byte[]
        Arguments.of(new byte[] {}, null, "", "Empty byte array should result in an empty CharBuffer"), // UTF‑8 multibyte for 'é'
        Arguments.of(new byte[] { (byte) 0xC3, (byte) 0xA9 }, null, "é", "Byte array containing UTF‑8 multibyte sequence for 'é' should be decoded correctly"));
    }

    private static Stream<Arguments> primitiveWrapperHandlingProvider() {
        return Stream.of(Arguments.of(Integer.valueOf(123), null, "123", "Integer wrapper should be converted via its toString()"), Arguments.of(Boolean.TRUE, null, "true", "Boolean wrapper should be converted via its toString()"));
    }

    @Test
    void toCharBuffer_givenString_returnsCharBufferWithSameContent() {
        String source = "hello world";
        CharBuffer result = ByteArrayConversions.toCharBuffer(source, defaultConverter);
        assertNotNull(result, "Resulting CharBuffer should not be null");
        assertEquals(source, result.toString(), "CharBuffer content should match the original String");
    }

    @Test
    void toCharBuffer_givenByteArray_returnsCharBufferWithDecodedString() {
        byte[] source = "byte array".getBytes();
        CharBuffer result = ByteArrayConversions.toCharBuffer(source, defaultConverter);
        assertNotNull(result, "Resulting CharBuffer should not be null");
        assertEquals("byte array", result.toString(), "CharBuffer should contain the string decoded from the byte array");
    }

    @Test
    void toCharBuffer_givenCharArray_returnsCharBufferWithSameContent() {
        char[] source = { 'a', 'b', 'c', '1', '2', '3' };
        String expected = new String(source);
        CharBuffer result = ByteArrayConversions.toCharBuffer(source, defaultConverter);
        assertNotNull(result, "Resulting CharBuffer should not be null");
        assertEquals(expected, result.toString(), "CharBuffer should contain the characters from the char array");
    }

    @Test
    void toCharBuffer_givenNull_throwsNullPointerException() {
        Object source = null;
        assertThrows(NullPointerException.class, () -> ByteArrayConversions.toCharBuffer(source, null), "Calling toCharBuffer with a null source should throw NPE");
    }

    @Test
    void toCharBuffer_givenNullSource_returnsCharBufferWrappingLiteralNull() {
        Object source = null;
        CharBuffer result = ByteArrayConversions.toCharBuffer(source, null);
        assertNotNull(result, "Resulting CharBuffer should not be null");
        assertEquals("null", result.toString(), "A null source should be converted to the literal string \"null\"");
    }

    // ---------- Basic type handling ----------
    @ParameterizedTest(name = "[{index}] {3}")
    @MethodSource("basicTypeHandlingProvider")
    void toCharBuffer_basicTypeHandling(Object from, Converter converter, String expected, String description) {
        CharBuffer result = ByteArrayConversions.toCharBuffer(from, converter);
        assertNotNull(result, "Result should never be null");
        assertEquals(expected, result.toString(), description);
    }

    // ---------- CharSequence handling ----------
    @ParameterizedTest(name = "[{index}] {3}")
    @MethodSource("charSequenceHandlingProvider")
    void toCharBuffer_charSequenceHandling(Object from, Converter converter, String expected, String description) {
        CharBuffer result = ByteArrayConversions.toCharBuffer(from, converter);
        assertNotNull(result);
        assertEquals(expected, result.toString(), description);
    }

    // ---------- Array handling ----------
    @ParameterizedTest(name = "[{index}] {3}")
    @MethodSource("arrayHandlingProvider")
    void toCharBuffer_arrayHandling(Object from, Converter converter, String expected, String description) {
        CharBuffer result = ByteArrayConversions.toCharBuffer(from, converter);
        assertNotNull(result);
        assertEquals(expected, result.toString(), description);
    }

    // ---------- Primitive wrapper handling ----------
    @ParameterizedTest(name = "[{index}] {3}")
    @MethodSource("primitiveWrapperHandlingProvider")
    void toCharBuffer_primitiveWrapperHandling(Object from, Converter converter, String expected, String description) {
        CharBuffer result = ByteArrayConversions.toCharBuffer(from, converter);
        assertNotNull(result);
        assertEquals(expected, result.toString(), description);
    }

    // ---------- Custom object handling ----------
    @Test
    void toCharBuffer_customObjectHandling() {
        Object custom = new Object() {

            @Override
            public String toString() {
                return "customObject";
            }
        };
        CharBuffer result = ByteArrayConversions.toCharBuffer(custom, null);
        assertNotNull(result);
        assertEquals("customObject", result.toString(), "Custom object's overridden toString() should be used");
    }

    // ---------- Unicode and emoji handling ----------
    @Test
    void toCharBuffer_unicodeAndEmojiHandling() {
        // "unicode 😀"
        String source = "unicode \uD83D\uDE00";
        CharBuffer result = ByteArrayConversions.toCharBuffer(source, null);
        assertNotNull(result);
        assertEquals(source, result.toString(), "String containing surrogate pair (emoji) should be preserved");
    }

    // ---------- Custom Converter usage ----------
//     @Test
//     void toCharBuffer_customConverterUsage() {
//         // Use a regular Converter instance; the test verifies that a non‑null
//         // Converter is accepted and its default conversion is applied.
//         Converter customConverter = new Converter(new ConverterOptions());
//         CharBuffer result = ByteArrayConversions.toCharBuffer("original", customConverter);
//         assertNotNull(result);
//         assertEquals("original", result.toString(), "When a non‑null Converter is supplied, its conversion result should be used (default behavior)");
//     }
}