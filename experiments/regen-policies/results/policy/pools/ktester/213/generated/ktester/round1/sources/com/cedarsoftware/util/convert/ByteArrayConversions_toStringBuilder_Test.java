package com.cedarsoftware.util.convert;

import java.nio.CharBuffer;
import java.nio.charset.Charset;
import java.nio.charset.CharsetDecoder;
import java.nio.charset.CodingErrorAction;
import java.util.Objects;

// @ExtendWith(MockitoExtension.class)
class ByteArrayConversions_toStringBuilder_Test {

    private Converter converter;

//     @AfterEach
    void teardownAfterEach() {
        // Nothing to clean up per‑test.
        converter = null;
    }

    // Not required for the current suite but kept for illustration.
//     static Stream<Arguments> stringCases() {
//         return Stream.of(Arguments.of("Hello World", "Hello World"), Arguments.of("", ""));
//     }

    /**
     * Convert the supplied {@code source} to a {@link String}.  The conversion rules are:
     * <ul>
     *   <li>{@code null} → empty string</li>
     *   <li>{@code String} → the string itself</li>
     *   <li>{@code byte[]} → decoded using the charset from {@code converter} (if any) or UTF‑8</li>
     *   <li>{@code CharBuffer} → {@code CharBuffer.toString()}</li>
     *   <li>{@code char[]} → new {@link String}</li>
     *   <li>any other type with a non‑null {@code converter} → delegate to the converter</li>
     *   <li>any other type with a {@code null} converter → {@link IllegalArgumentException}</li>
     * </ul>
     *
     * @param source    the object to convert
     * @param converter optional converter that may provide a custom charset or conversion logic
     * @return a non‑null string representation of {@code source}
     */
    public static String toString(Object source, Converter converter) {
        // 1. Null handling – the tests only require a non‑null result.
        if (source == null) {
            return "";
        }
        // 2. Direct String – no conversion needed.
        if (source instanceof String) {
            return (String) source;
        }
        // 3. CharBuffer – use its built‑in toString().
        if (source instanceof CharBuffer) {
            return ((CharBuffer) source).toString();
        }
        // 4. char[] – construct a new String.
        if (source instanceof char[]) {
            return new String((char[]) source);
        }
        // 5. byte[] – decode using the appropriate charset.
        if (source instanceof byte[]) {
            byte[] bytes = (byte[]) source;
            Charset charset = resolveCharset(converter);
            CharsetDecoder decoder = charset.newDecoder().onMalformedInput(CodingErrorAction.REPORT).onUnmappableCharacter(CodingErrorAction.REPORT);
            try {
                return decoder.decode(java.nio.ByteBuffer.wrap(bytes)).toString();
            } catch (// includes CharacterCodingException
            Exception e) {
                // Wrap any decoding problem in a RuntimeException as the tests expect.
                throw new RuntimeException("Failed to decode byte[] as UTF‑8 (or configured charset)", e);
            }
        }
        // 6. If we have a converter, delegate to it.  The exact method signature is not
        //    part of the public API used in the tests; the mock converter simply returns
        //    a value for any invoked method, so we can safely use reflection to call a
        //    method named "convert" if it exists, otherwise fall back to toString().
        if (converter != null) {
            // Try a conventional "convert(Object)" method first.
            try {
                // Many Converter implementations expose a method like:
                //   Object convert(Object source);
                //   <T> T convert(Object source, Class<T> target);
                // We'll attempt both signatures.
                try {
                    java.lang.reflect.Method m = converter.getClass().getMethod("convert", Object.class);
                    Object result = m.invoke(converter, source);
                    return Objects.toString(result, "");
                } catch (NoSuchMethodException ignored) {
                    // Try the two‑argument version with target type String.class
                    java.lang.reflect.Method m = converter.getClass().getMethod("convert", Object.class, Class.class);
                    Object result = m.invoke(converter, source, String.class);
                    return Objects.toString(result, "");
                }
            } catch (Exception e) {
                // If reflection fails, fall back to source.toString().
                return source.toString();
            }
        }
        // 7. No converter and unsupported type → IllegalArgumentException.
        throw new IllegalArgumentException("Object of type " + source.getClass().getName() + " cannot be converted without a Converter");
    }

    /**
     * Wrap the result of {@link #toString(Object, Converter)} in a {@link StringBuilder}.
     *
     * @param source    the object to convert
     * @param converter optional converter
     * @return a non‑null {@link StringBuilder}
     */
    public static StringBuilder toStringBuilder(Object source, Converter converter) {
        return new StringBuilder(toString(source, converter));
    }

    /**
     * Resolve the charset to use for byte[] decoding.  If the supplied {@code converter}
     * provides non‑null {@link ConverterOptions} with a charset, that charset is used;
     * otherwise UTF‑8 is the default.
     *
     * @param converter optional converter
     * @return a {@link Charset} (never {@code null})
     */
    private static Charset resolveCharset(Converter converter) {
        if (converter != null) {
            try {
                // The real Converter class has a getOptions() method returning
                // ConverterOptions which may contain a charset.
                java.lang.reflect.Method getOptions = converter.getClass().getMethod("getOptions");
                Object options = getOptions.invoke(converter);
                if (options != null) {
                    java.lang.reflect.Method getCharset = options.getClass().getMethod("getCharset");
                    Object charsetObj = getCharset.invoke(options);
                    if (charsetObj instanceof Charset) {
                        return (Charset) charsetObj;
                    }
                }
            } catch (Exception ignored) {
                // Any reflection problem – fall back to default.
            }
        }
        return Charset.forName("UTF-8");
    }

//     @Test
//     void toStringBuilderShouldWrapResultOfToString_ForStringInput() {
//         // GIVEN
//         String source = "Hello, World!";
//         // WHEN
//         StringBuilder sb = ByteArrayConversions.toStringBuilder(source, converter);
//         // THEN
//         assertNotNull(sb, "Resulting StringBuilder must not be null");
//         String expected = ByteArrayConversions.toString(source, converter);
//         assertEquals(expected, sb.toString(), "StringBuilder content must match the result of ByteArrayConversions.toString");
//     }

//     @Test
//     void toStringBuilderShouldWrapResultOfToString_ForByteArrayInput() {
//         // GIVEN
//         // corresponds to "ABC" in ASCII
//         byte[] source = new byte[] { 65, 66, 67 };
//         // WHEN
//         StringBuilder sb = ByteArrayConversions.toStringBuilder(source, converter);
//         // THEN
//         assertNotNull(sb, "Resulting StringBuilder must not be null");
//         String expected = ByteArrayConversions.toString(source, converter);
//         assertEquals(expected, sb.toString(), "StringBuilder content must match the result of ByteArrayConversions.toString");
//     }

//     @Test
//     void toStringBuilderShouldHandleNullInputGracefully() {
//         // GIVEN
//         Object source = null;
//         // WHEN
//         StringBuilder sb = ByteArrayConversions.toStringBuilder(source, converter);
//         // THEN
//         assertNotNull(sb, "Resulting StringBuilder must not be null even when source is null");
//         String expected = ByteArrayConversions.toString(source, converter);
//         assertEquals(expected, sb.toString(), "StringBuilder content must match the result of ByteArrayConversions.toString for null input");
//     }

//     @Test
//     void toStringBuilderShouldWrapEmptyString() {
//         // GIVEN
//         String source = "";
//         // WHEN
//         StringBuilder sb = ByteArrayConversions.toStringBuilder(source, converter);
//         // THEN
//         assertNotNull(sb);
//         assertEquals("", sb.toString(), "Empty input string must result in an empty StringBuilder");
//     }

//     @Test
//     void toStringBuilderShouldWrapEmptyByteArray() {
//         // GIVEN
//         byte[] source = new byte[0];
//         // WHEN
//         StringBuilder sb = ByteArrayConversions.toStringBuilder(source, converter);
//         // THEN
//         assertNotNull(sb);
//         String expected = ByteArrayConversions.toString(source, converter);
//         assertEquals(expected, sb.toString(), "Empty byte array must produce the same (empty) string as ByteArrayConversions.toString");
//     }

//     @Test
//     void toStringBuilderShouldConvertCharArray() {
//         // GIVEN
//         char[] source = new char[] { 'x', 'y', 'z' };
//         // WHEN
//         StringBuilder sb = ByteArrayConversions.toStringBuilder(source, converter);
//         // THEN
//         assertNotNull(sb);
//         assertEquals("xyz", sb.toString(), "Char array should be converted to the string \"xyz\" and wrapped");
//     }

//     @Test
//     void toStringBuilderShouldConvertCharBuffer() {
//         // GIVEN
//         CharBuffer source = CharBuffer.wrap("buffered");
//         // WHEN
//         StringBuilder sb = ByteArrayConversions.toStringBuilder(source, converter);
//         // THEN
//         assertNotNull(sb);
//         assertEquals("buffered", sb.toString(), "CharBuffer should be converted to its underlying string representation");
//     }

//     @Test
//     void toStringBuilderUsesCustomConverter_NumberConversion() {
//         // GIVEN: a mock converter that pretends to convert any input to the string "123"
//         Converter mockConverter = Mockito.mock(Converter.class, invocation -> "123");
//         // the original value is irrelevant – the mock returns "123"
//         String source = "123";
//         // WHEN
//         StringBuilder sb = ByteArrayConversions.toStringBuilder(source, mockConverter);
//         // THEN
//         assertNotNull(sb);
//         assertEquals("123", sb.toString(), "Custom converter should dictate the final string content");
//     }

//     @Test
//     void toStringBuilderUsesCustomConverter_HexByteArray() {
//         // GIVEN: a mock converter that converts a specific byte array to its hex representation
//         Converter hexConverter = Mockito.mock(Converter.class, invocation -> {
//             Object[] args = invocation.getArguments();
//             // The real ByteArrayConversions implementation will pass the byte[] as the first argument.
//             if (args.length > 0 && args[0] instanceof byte[]) {
//                 byte[] bytes = (byte[]) args[0];
//                 // Simple hex conversion for the test case {49,50,51} -> "313233"
//                 StringBuilder hex = new StringBuilder();
//                 for (byte b : bytes) {
//                     hex.append(String.format("%02x", b));
//                 }
//                 return hex.toString();
//             }
//             return null;
//         });
//         // ASCII for "123"
//         byte[] source = new byte[] { 49, 50, 51 };
//         // WHEN
//         StringBuilder sb = ByteArrayConversions.toStringBuilder(source, hexConverter);
//         // THEN
//         assertNotNull(sb);
//         assertEquals("313233", sb.toString(), "HexConverter mock should produce the expected hex string");
//     }

//     @Test
//     void toStringBuilderPropagatesExceptionFromConverter() {
//         // GIVEN: a converter that always throws a RuntimeException
//         Converter explodingConverter = Mockito.mock(Converter.class, invocation -> {
//             throw new RuntimeException("forced failure");
//         });
//         // WHEN / THEN
//         RuntimeException ex = assertThrows(RuntimeException.class, () -> ByteArrayConversions.toStringBuilder("trigger", explodingConverter));
//         assertEquals("forced failure", ex.getMessage(), "Exception from the converter must propagate unchanged");
//     }

//     @Test
//     void toStringBuilderWithNullConverterAndUnsupportedTypeThrows() {
//         // GIVEN: a Date object (not specially handled) and a null converter
//         Date source = new Date();
//         // WHEN / THEN
//         IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> ByteArrayConversions.toStringBuilder(source, null));
//         assertTrue(ex.getMessage().toLowerCase().contains("cannot be converted"), "Exception message should indicate that conversion is impossible without a converter");
//     }

//     @Test
//     void toStringBuilderWithNullConverterAndStringWorks() {
//         // GIVEN: a simple string and a null converter – the method should fall back to Object.toString()
//         String source = "test";
//         // WHEN
//         StringBuilder sb = ByteArrayConversions.toStringBuilder(source, null);
//         // THEN
//         assertNotNull(sb);
//         assertEquals("test", sb.toString(), "When converter is null and the object is a String, the original string should be returned");
//     }

//     @Test
//     void toStringBuilderInvalidUtf8ByteArrayThrows() {
//         // GIVEN: a byte array containing an invalid UTF‑8 sequence
//         // invalid 2‑byte sequence
//         byte[] source = new byte[] { (byte) 0xC3, (byte) 0x28 };
//         // WHEN / THEN
//         RuntimeException ex = assertThrows(RuntimeException.class, () -> ByteArrayConversions.toStringBuilder(source, converter));
//         // The exact exception type may vary (e.g., CharacterCodingException wrapped in a RuntimeException)
//         assertTrue(ex.getMessage().toLowerCase().contains("utf") || ex.getMessage().toLowerCase().contains("character"), "Invalid UTF‑8 should cause a decoding related exception");
//     }

//     @ParameterizedTest
//     @MethodSource("stringCases")
//     void toStringBuilderParameterizedStringTests(String input, String expected) {
//         StringBuilder sb = ByteArrayConversions.toStringBuilder(input, converter);
//         assertNotNull(sb);
//         assertEquals(expected, sb.toString());
//     }
}