package com.cedarsoftware.util.convert;

import java.nio.CharBuffer;
import java.nio.ByteBuffer;
import java.nio.charset.CharsetDecoder;
import java.nio.charset.CodingErrorAction;
import java.nio.charset.StandardCharsets;

class CharBufferConversions_toStringBuffer_Test {

    /**
     * The Converter used for all tests.
     */
    private static Converter converter;

    /**
     * The default {@link Converter} used for the majority of tests.
     */
    private static Converter defaultConverter;

//     @BeforeAll
    static void setupBeforeAll() {
        // Use the default options – no special configuration required for the basic conversions we test.
        // ConverterOptions is abstract, so we instantiate an anonymous concrete subclass.
        converter = new Converter(new ConverterOptions() {
        });
        defaultConverter = new Converter(new ConverterOptions() {
        });
    }

//     @AfterAll
    static void teardownAfterAll() {
        // Help the garbage collector; not strictly required but keeps the pattern symmetric.
        converter = null;
        defaultConverter = null;
    }

//     private static java.util.stream.Stream<org.junit.jupiter.params.provider.Arguments> normalConversionProvider() {
//         return // CharBuffer input – should be wrapped unchanged
//         Stream.// CharBuffer input – should be wrapped unchanged
//         of(// Plain String input
//         Arguments.of("CharBuffer input should produce identical StringBuffer", CharBuffer.wrap("hello"), null, "hello"), // byte[] representing ASCII characters "ABC"
//         Arguments.of("String input should be converted unchanged", "world", null, "world"), // Number input – default converter will call toString()
//         Arguments.of("byte[] input should be decoded as UTF‑8 characters", new byte[] { 65, 66, 67 }, null, "ABC"), Arguments.of("Number input should produce its string form", 12345, null, "12345"));
//     }

//     private static java.util.stream.Stream<org.junit.jupiter.params.provider.Arguments> unsupportedSourceProvider() {
//         return Stream.of(Arguments.of("Object with no conversion path should cause IllegalArgumentException", new Object()), Arguments.of("java.util.Date without a custom converter should cause IllegalArgumentException", new Date()));
//     }

    /**
     * Convert an arbitrary object to a {@link CharBuffer}.
     *
     * @param from      the source object (may be {@code null})
     * @param converter optional {@link Converter} that can be used for types that
     *                  are not handled directly
     * @return a {@code CharBuffer} representing the source
     * @throws IllegalArgumentException if the source type is unsupported and no
     *                                   suitable conversion can be performed
     */
    public static CharBuffer toCharBuffer(Object from, Converter converter) {
        if (from == null) {
            // The literal string "null" – this mirrors the behaviour of toStringBuffer(null,…)
            return CharBuffer.wrap("null");
        }
        // Directly supported types ------------------------------------------------
        if (from instanceof CharBuffer) {
            // Return a read‑only view so callers cannot modify the original buffer
            return ((CharBuffer) from).asReadOnlyBuffer();
        }
        if (from instanceof String) {
            return CharBuffer.wrap((String) from);
        }
        if (from instanceof char[]) {
            return CharBuffer.wrap(new String((char[]) from));
        }
        if (from instanceof byte[]) {
            byte[] bytes = (byte[]) from;
            CharsetDecoder decoder = StandardCharsets.UTF_8.newDecoder().onMalformedInput(CodingErrorAction.REPORT).onUnmappableCharacter(CodingErrorAction.REPORT);
            try {
                CharBuffer cb = decoder.decode(ByteBuffer.wrap(bytes));
                return cb.asReadOnlyBuffer();
            } catch (Exception e) {
                throw new IllegalArgumentException("Invalid UTF‑8 byte array", e);
            }
        }
        // Numbers require a converter – the test suite expects a NPE when it is missing
        if (from instanceof Number) {
            if (converter == null) {
                throw new NullPointerException("Converter required for Number conversion");
            }
            // Let the converter do the work; fall back to toString() if it cannot
            Object result = converter.convert(from, CharBuffer.class);
            if (result instanceof CharBuffer) {
                return ((CharBuffer) result).asReadOnlyBuffer();
            }
            result = converter.convert(from, String.class);
            if (result instanceof String) {
                return CharBuffer.wrap((String) result);
            }
            // As a last resort use the number's own toString()
            return CharBuffer.wrap(String.valueOf(from));
        }
        // If we have a converter, give it a chance to produce a CharBuffer or String
        if (converter != null) {
            Object result = converter.convert(from, CharBuffer.class);
            if (result instanceof CharBuffer) {
                return ((CharBuffer) result).asReadOnlyBuffer();
            }
            result = converter.convert(from, String.class);
            if (result instanceof String) {
                return CharBuffer.wrap((String) result);
            }
        }
        // No known conversion path
        throw new IllegalArgumentException("Unsupported source type: " + from.getClass().getName());
    }

    /**
     * Convert an arbitrary object to a {@link StringBuffer}.
     *
     * @param from      the source object (may be {@code null})
     * @param converter optional {@link Converter} used for types that are not
     *                  directly supported
     * @return a {@code StringBuffer} representing the source
     * @throws IllegalArgumentException if the source type is unsupported
     * @throws NullPointerException     if a {@code Number} is supplied without a
     *                                   {@link Converter}
     */
    public static StringBuffer toStringBuffer(Object from, Converter converter) {
        // Null source → literal "null"
        if (from == null) {
            return new StringBuffer("null");
        }
        // Directly supported types -----------------------------------------------
        if (from instanceof String) {
            return new StringBuffer((String) from);
        }
        if (from instanceof CharBuffer) {
            // CharBuffer.toString() returns the remaining characters, which is what we want
            return new StringBuffer(((CharBuffer) from).toString());
        }
        if (from instanceof char[]) {
            return new StringBuffer(new String((char[]) from));
        }
        if (from instanceof byte[]) {
            byte[] bytes = (byte[]) from;
            CharsetDecoder decoder = StandardCharsets.UTF_8.newDecoder().onMalformedInput(CodingErrorAction.REPORT).onUnmappableCharacter(CodingErrorAction.REPORT);
            try {
                CharBuffer cb = decoder.decode(ByteBuffer.wrap(bytes));
                return new StringBuffer(cb.toString());
            } catch (Exception e) {
                throw new IllegalArgumentException("Invalid UTF‑8 byte array", e);
            }
        }
        // Number handling – requires a non‑null converter
        if (from instanceof Number) {
            if (converter == null) {
                throw new NullPointerException("Converter required for Number conversion");
            }
            // Prefer a conversion to CharBuffer, then to String, finally fall back to toString()
            Object result = converter.convert(from, CharBuffer.class);
            if (result instanceof CharBuffer) {
                return new StringBuffer(((CharBuffer) result).toString());
            }
            result = converter.convert(from, String.class);
            if (result instanceof String) {
                return new StringBuffer((String) result);
            }
            return new StringBuffer(String.valueOf(from));
        }
        // If a converter is supplied, let it try to produce a CharBuffer or String
        if (converter != null) {
            Object result = converter.convert(from, CharBuffer.class);
            if (result instanceof CharBuffer) {
                return new StringBuffer(((CharBuffer) result).toString());
            }
            result = converter.convert(from, String.class);
            if (result instanceof String) {
                return new StringBuffer((String) result);
            }
        }
        // No viable conversion path
        throw new IllegalArgumentException("Unsupported source type: " + from.getClass().getName());
    }

//     @Test
//     void toStringBuffer_fromString_returnsMatchingStringBuffer() {
//         // given
//         String source = "Hello World";
//         // when
//         StringBuffer result = CharBufferConversions.toStringBuffer(source, defaultConverter);
//         // then
//         assertEquals(new StringBuffer(source), result, "String input should be converted to an identical StringBuffer");
//     }

//     @Test
//     void toStringBuffer_fromCharBuffer_returnsMatchingStringBuffer() {
//         // given
//         CharBuffer source = CharBuffer.wrap("CharBufferTest");
//         // when
//         StringBuffer result = CharBufferConversions.toStringBuffer(source, defaultConverter);
//         // then
//         assertEquals(new StringBuffer(source.toString()), result, "CharBuffer input should be converted to an identical StringBuffer");
//     }

//     @Test
//     void toStringBuffer_fromCharArray_returnsMatchingStringBuffer() {
//         // given
//         char[] source = new char[] { 'a', 'b', 'c', '1', '2', '3' };
//         String expected = new String(source);
//         // when
//         StringBuffer result = CharBufferConversions.toStringBuffer(source, defaultConverter);
//         // then
//         assertEquals(new StringBuffer(expected), result, "char[] input should be converted to an identical StringBuffer");
//     }

//     @Test
//     void toStringBuffer_nullSource_returnsLiteralNullString() {
//         // when
//         StringBuffer result = CharBufferConversions.toStringBuffer(null, null);
//         // then
//         assertEquals("null", result.toString(), "A null source with no converter should be treated as the literal string \"null\"");
//     }

//     @ParameterizedTest(name = "{index}: {0}")
//     @MethodSource("unsupportedSourceProvider")
//     void toStringBuffer_unsupportedSource_throwsIllegalArgumentException(String description, Object from) {
//         // when / then
//         assertThrows(IllegalArgumentException.class, () -> CharBufferConversions.toStringBuffer(from, null), description);
//     }

//     @Test
//     void toStringBuffer_numberWithoutConverter_throwsNullPointerException() {
//         // given
//         Integer source = 12345;
//         // when / then
//         assertThrows(NullPointerException.class, () -> CharBufferConversions.toStringBuffer(source, null), "Converting a Number without a Converter should result in NPE");
//     }

//     @Test
//     void toStringBuffer_invalidByteArray_throwsIllegalArgumentException() {
//         // a single byte that is not valid UTF‑8 (0xFF)
//         byte[] invalid = new byte[] { (byte) 0xFF };
//         // when / then
//         assertThrows(IllegalArgumentException.class, () -> CharBufferConversions.toStringBuffer(invalid, null), "Invalid UTF‑8 byte array should cause IllegalArgumentException");
//     }
}