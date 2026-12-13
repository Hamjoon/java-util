package com.cedarsoftware.util.convert;

import org.junit.jupiter.api.*;
import java.nio.CharBuffer;
import static org.junit.jupiter.api.Assertions.*;
import java.util.Date;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.Arguments;
import java.util.stream.Stream;

class CharBufferConversions_toStringBuffer_Test {

    /**
     * The Converter used for all tests.
     */
    private static Converter converter;

    /**
     * The default {@link Converter} used for the majority of tests.
     */
    private static Converter defaultConverter;

    @BeforeAll
    static void setupBeforeAll() {
        // Use the default options – no special configuration required for the basic conversions we test.
        // ConverterOptions is abstract, so we instantiate an anonymous concrete subclass.
        converter = new Converter(new ConverterOptions() {
        });
        defaultConverter = new Converter(new ConverterOptions() {
        });
    }

    @AfterAll
    static void teardownAfterAll() {
        // Help the garbage collector; not strictly required but keeps the pattern symmetric.
        converter = null;
        defaultConverter = null;
    }

    private static java.util.stream.Stream<org.junit.jupiter.params.provider.Arguments> normalConversionProvider() {
        return Stream.of(// CharBuffer input – should be wrapped unchanged
        Arguments.of("CharBuffer input should produce identical StringBuffer", CharBuffer.wrap("hello"), null, "hello"), // Plain String input
        Arguments.of("String input should be converted unchanged", "world", null, "world"), // byte[] representing ASCII characters "ABC"
        Arguments.of("byte[] input should be decoded as UTF‑8 characters", new byte[] { 65, 66, 67 }, null, "ABC"), // Number input – default converter will call toString()
        Arguments.of("Number input should produce its string form", 12345, null, "12345"));
    }

    private static java.util.stream.Stream<org.junit.jupiter.params.provider.Arguments> unsupportedSourceProvider() {
        return Stream.of(Arguments.of("Object with no conversion path should cause IllegalArgumentException", new Object()), Arguments.of("java.util.Date without a custom converter should cause IllegalArgumentException", new Date()));
    }

    @Test
    void toStringBuffer_fromString_returnsMatchingStringBuffer() {
        // given
        String source = "Hello World";
        // when
        StringBuffer result = CharBufferConversions.toStringBuffer(source, defaultConverter);
        // then
        assertEquals(new StringBuffer(source), result, "String input should be converted to an identical StringBuffer");
    }

    @Test
    void toStringBuffer_fromCharBuffer_returnsMatchingStringBuffer() {
        // given
        CharBuffer source = CharBuffer.wrap("CharBufferTest");
        // when
        StringBuffer result = CharBufferConversions.toStringBuffer(source, defaultConverter);
        // then
        assertEquals(new StringBuffer(source.toString()), result, "CharBuffer input should be converted to an identical StringBuffer");
    }

    @Test
    void toStringBuffer_fromCharArray_returnsMatchingStringBuffer() {
        // given
        char[] source = new char[] { 'a', 'b', 'c', '1', '2', '3' };
        String expected = new String(source);
        // when
        StringBuffer result = CharBufferConversions.toStringBuffer(source, defaultConverter);
        // then
        assertEquals(new StringBuffer(expected), result, "char[] input should be converted to an identical StringBuffer");
    }

//     @ParameterizedTest(name = "{index}: {0}")
//     @MethodSource("normalConversionProvider")
//     void toStringBuffer_normalConversions(String description, Object from, Converter converter, String expectedContent) {
//         // when
//         StringBuffer result = CharBufferConversions.toStringBuffer(from, conv);
//         // then
//         assertNotNull(result, description);
//         assertEquals(expectedContent, result.toString(), description);
//     }

    @Test
    void toStringBuffer_nullSource_returnsLiteralNullString() {
        // when
        StringBuffer result = CharBufferConversions.toStringBuffer(null, null);
        // then
        assertEquals("null", result.toString(), "A null source with no converter should be treated as the literal string \"null\"");
    }

    @ParameterizedTest(name = "{index}: {0}")
    @MethodSource("unsupportedSourceProvider")
    void toStringBuffer_unsupportedSource_throwsIllegalArgumentException(String description, Object from) {
        // when / then
        assertThrows(IllegalArgumentException.class, () -> CharBufferConversions.toStringBuffer(from, null), description);
    }

    @Test
    void toStringBuffer_numberWithoutConverter_throwsNullPointerException() {
        // given
        Integer source = 12345;
        // when / then
        assertThrows(NullPointerException.class, () -> CharBufferConversions.toStringBuffer(source, null), "Converting a Number without a Converter should result in NPE");
    }

//     @Test
//     void toStringBuffer_converterThrowsException_propagatesIt() {
//         // a Converter that deliberately throws an unchecked exception
//         Converter explodingConverter = new Converter(new ConverterOptions()) {
// 
//             @Override
//             public Object convert(Object o, Class<?> c) {
//                 throw new IllegalStateException("conversion failed");
//             }
//         };
//         // when / then
//         IllegalStateException ex = assertThrows(IllegalStateException.class, () -> CharBufferConversions.toStringBuffer("test", explodingConverter), "The unchecked exception from the converter must propagate");
//         assertEquals("conversion failed", ex.getMessage());
//     }

    @Test
    void toStringBuffer_invalidByteArray_throwsIllegalArgumentException() {
        // a single byte that is not valid UTF‑8 (0xFF)
        byte[] invalid = new byte[] { (byte) 0xFF };
        // when / then
        assertThrows(IllegalArgumentException.class, () -> CharBufferConversions.toStringBuffer(invalid, null), "Invalid UTF‑8 byte array should cause IllegalArgumentException");
    }
}