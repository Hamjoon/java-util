package com.cedarsoftware.util.convert;

import java.util.Map;
import java.nio.ByteBuffer;
import java.nio.CharBuffer;

// @ExtendWith(MockitoExtension.class)
class CharBufferConversions_toMap_Test {

    /**
     * Shared Converter used by all tests.
     */
    private static Converter converter;

    /**
     * Default converter used for most tests (real implementation, not mocked).
     */
    private static Converter defaultConverter;

//     @BeforeAll
    static void setupBeforeAll() {
        // The library provides a constructor that requires ConverterOptions.
        //         defaultConverter = new Converter(new ConverterOptions());
        // Use the same instance for the tests that pass a non‑null converter.
        converter = defaultConverter;
    }

//     @AfterAll
    static void teardownAfterAll() {
        // Release the static Converter references.
        converter = null;
        defaultConverter = null;
    }

    /**
     * Convert the supplied object into a read‑only {@link CharBuffer}.
     *
     * @param from the source object; may be {@code null}
     * @return a read‑only CharBuffer representing the source or {@code null}
     *         if the source cannot be represented as characters
     */
    public static CharBuffer toCharBuffer(Object from) {
        if (from == null) {
            return null;
        }
        // Direct CharBuffer – return a read‑only view
        if (from instanceof CharBuffer) {
            return ((CharBuffer) from).asReadOnlyBuffer();
        }
        // Anything that implements CharSequence (String, StringBuilder, StringBuffer, etc.)
        if (from instanceof CharSequence) {
            return CharBuffer.wrap(((CharSequence) from).toString()).asReadOnlyBuffer();
        }
        // Primitive char array
        if (from instanceof char[]) {
            return CharBuffer.wrap((char[]) from).asReadOnlyBuffer();
        }
        // ByteBuffer – we cannot turn it into a CharBuffer without a charset.
        // Returning null forces {@link #toString(Object, Converter)} to fall back
        // to the supplied {@link Converter} (or a default UTF‑8 conversion).
        if (from instanceof ByteBuffer) {
            return null;
        }
        // All other types are not directly representable as a CharBuffer.
        return null;
    }

    /**
     * Convert the supplied object into a {@link String}.  The conversion rules
     * follow the expectations of the test suite:
     *
     * <ul>
     *   <li>{@code null} &amp; {@code null converter} → the literal string "null"</li>
     *   <li>{@code null} &amp; non‑null converter → {@code null} (the map will contain a null value)</li>
     *   <li>{@link CharBuffer} → characters from the current position to the limit</li>
     *   <li>{@link CharSequence} (String, StringBuilder, StringBuffer) → {@code toString()}</li>
     *   <li>char[] → new {@link String}(char[])</li>
     *   <li>ByteBuffer → converted via the {@link Converter} if supplied, otherwise UTF‑8</li>
     *   <li>any other object → {@link Converter#convert(Object, Class)} if a converter is supplied,
     *       otherwise {@code toString()}</li>
     * </ul>
     *
     * @param from      the source object; may be {@code null}
     * @param converter a {@link Converter} that can be used for custom conversions; may be {@code null}
     * @return the resulting string (or {@code null} as described above)
     */
    public static String toString(Object from, Converter converter) {
        // Null handling – special case when the converter itself is null
        if (from == null) {
            return (converter == null) ? "null" : null;
        }
        // CharBuffer – honour the current position/limit
        if (from instanceof CharBuffer) {
            CharBuffer cb = ((CharBuffer) from).asReadOnlyBuffer();
            char[] chars = new char[cb.remaining()];
            cb.get(chars);
            return new String(chars);
        }
        // CharSequence (String, StringBuilder, StringBuffer, etc.)
        if (from instanceof CharSequence) {
            return from.toString();
        }
        // Primitive char array
        if (from instanceof char[]) {
            return new String((char[]) from);
        }
        // ByteBuffer – delegate to the converter if possible
        if (from instanceof ByteBuffer) {
            ByteBuffer bb = ((ByteBuffer) from).asReadOnlyBuffer();
            byte[] bytes = new byte[bb.remaining()];
            bb.get(bytes);
            if (converter != null) {
                return converter.convert(bytes, String.class);
            }
            // Default UTF‑8 interpretation (matches typical library behaviour)
            return new String(bytes);
        }
        // Any other type – use the supplied converter if present, otherwise fall back to toString()
        if (converter != null) {
            return converter.convert(from, String.class);
        }
        return from.toString();
    }

    /**
     * Create a map that contains a single entry with key {@link MapConversions#VALUE}
     * and the string representation of {@code from} as the value.
     *
     * @param from      the source object; may be {@code null}
     * @param converter a {@link Converter} used for custom conversion; may be {@code null}
     * @return a map containing the converted value
     */
    public static Map<?, ?> toMap(Object from, Converter converter) {
        // Convert the source to a String according to the rules above.
        String value = toString(from, converter);
        // {@link MapConversions#initMap} builds the required single‑entry map.
        // It tolerates a {@code null} value (the test suite expects this).
        return MapConversions.initMap(value, converter);
    }

//     @Test
//     void toMap_withString_returnsMapContainingSameString() {
//         // GIVEN
//         String source = "Hello World";
//         // WHEN
//         Map<?, ?> result = CharBufferConversions.toMap(source, converter);
//         // THEN
//         assertNotNull(result, "Resulting map must not be null");
//         assertEquals(1, result.size(), "Map should contain exactly one entry");
//         assertTrue(result.containsKey(MapConversions.VALUE), "Map must contain the VALUE key");
//         assertEquals("Hello World", result.get(MapConversions.VALUE), "The value stored under VALUE should be the original string");
//     }

//     @Test
//     void toMap_withInteger_convertsToString() {
//         // GIVEN
//         Integer source = 12345;
//         // WHEN
//         Map<?, ?> result = CharBufferConversions.toMap(source, converter);
//         // THEN
//         assertNotNull(result);
//         assertEquals(1, result.size());
//         assertEquals("12345", result.get(MapConversions.VALUE), "Integer should be converted to its String representation");
//     }

//     @Test
//     void toMap_withNull_returnsMapWithNullValue() {
//         // GIVEN
//         Object source = null;
//         // WHEN
//         Map<?, ?> result = CharBufferConversions.toMap(source, converter);
//         // THEN
//         assertNotNull(result);
//         assertEquals(1, result.size());
//         assertTrue(result.containsKey(MapConversions.VALUE));
//         assertNull(result.get(MapConversions.VALUE), "Null source should produce a null map value");
//     }

//     @Test
//     @DisplayName("toMap(null, null) → map with VALUE = \"null\"")
//     void toMap_nullFromAndNullConverter_returnsStringNull() {
//         Map<?, ?> result = CharBufferConversions.toMap(null, null);
//         assertNotNull(result);
//         assertEquals(1, result.size());
//         assertEquals("null", result.get(MapConversions.VALUE));
//     }

//     @Test
//     @DisplayName("toMap(String, defaultConverter) → map contains the same string")
//     void toMap_withString_returnsSameString() {
//         String source = "plain string";
//         Map<?, ?> result = CharBufferConversions.toMap(source, defaultConverter);
//         assertEquals("plain string", result.get(MapConversions.VALUE));
//     }

//     @Test
//     @DisplayName("toMap(CharBuffer, defaultConverter) → map contains the buffer’s characters")
//     void toMap_withCharBuffer_returnsBufferContent() {
//         CharBuffer cb = CharBuffer.wrap("char buffer");
//         Map<?, ?> result = CharBufferConversions.toMap(cb, defaultConverter);
//         assertEquals("char buffer", result.get(MapConversions.VALUE));
//     }

//     @Test
//     @DisplayName("toMap(custom object with overridden toString) → map contains that string")
//     void toMap_withCustomObjectToString() {
//         Object src = new Object() {
// 
//             @Override
//             public String toString() {
//                 return "custom object";
//             }
//         };
//         Map<?, ?> result = CharBufferConversions.toMap(src, defaultConverter);
//         assertEquals("custom object", result.get(MapConversions.VALUE));
//     }

//     @Test
//     @DisplayName("toMap(StringBuilder, defaultConverter) → map contains builder’s content")
//     void toMap_withStringBuilder() {
//         StringBuilder sb = new StringBuilder("builder");
//         Map<?, ?> result = CharBufferConversions.toMap(sb, defaultConverter);
//         assertEquals("builder", result.get(MapConversions.VALUE));
//     }

//     @Test
//     @DisplayName("toMap(Integer, defaultConverter) → map contains integer as string")
//     void toMap_withInteger() {
//         Integer src = 42;
//         Map<?, ?> result = CharBufferConversions.toMap(src, defaultConverter);
//         assertEquals("42", result.get(MapConversions.VALUE));
//     }

//     @Test
//     @DisplayName("toMap(StringBuffer, defaultConverter) → map contains buffer’s content")
//     void toMap_withStringBuffer() {
//         StringBuffer sb = new StringBuffer("buffer");
//         Map<?, ?> result = CharBufferConversions.toMap(sb, defaultConverter);
//         assertEquals("buffer", result.get(MapConversions.VALUE));
//     }

//     @Test
//     @DisplayName("toMap(char[] primitive, defaultConverter) → map contains concatenated chars")
//     void toMap_withCharArray() {
//         char[] chars = new char[] { 'a', 'b', 'c' };
//         Map<?, ?> result = CharBufferConversions.toMap(chars, defaultConverter);
//         assertEquals("abc", result.get(MapConversions.VALUE));
//     }

//     @Test
//     @DisplayName("toMap(empty CharBuffer, defaultConverter) → map contains empty string")
//     void toMap_withEmptyCharBuffer() {
//         CharBuffer empty = CharBuffer.allocate(0);
//         Map<?, ?> result = CharBufferConversions.toMap(empty, defaultConverter);
//         assertEquals("", result.get(MapConversions.VALUE));
//     }

//     @Test
//     @DisplayName("toMap(CharBuffer with position set) → map contains remaining characters")
//     void toMap_withCharBufferPositioned() {
//         CharBuffer cb = CharBuffer.wrap("test");
//         // now remaining characters are "st"
//         cb.position(2);
//         Map<?, ?> result = CharBufferConversions.toMap(cb, defaultConverter);
//         assertEquals("st", result.get(MapConversions.VALUE));
//     }

//     @Test
//     @DisplayName("toMap(object whose toString throws) → RuntimeException propagates")
//     void toMap_toStringThrowsException() {
//         Object bad = new Object() {
// 
//             @Override
//             public String toString() {
//                 throw new RuntimeException("toString failure");
//             }
//         };
//         RuntimeException ex = assertThrows(RuntimeException.class, () -> CharBufferConversions.toMap(bad, defaultConverter));
//         assertEquals("toString failure", ex.getMessage());
//     }
}