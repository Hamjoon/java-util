package com.cedarsoftware.util.convert;

import java.nio.ByteBuffer;
import java.nio.CharBuffer;

// @ExtendWith(MockitoExtension.class)
class MapConversions_toCharacter_Test {

    /**
     * Shared Converter instance used by all tests.
     */
    private static Converter converter;

    /**
     * Keys that may hold the value to be converted when the source is a {@link Map}.
     */
    public static final String[] VALUE_KEYS = { "value", "_v" };

//     @AfterAll
    static void teardownAfterAll() {
        // Release the static reference – not strictly necessary but keeps the pattern tidy.
        converter = null;
    }

//     private static Stream<Arguments> validDirectConversions() {
//         return Stream.of(Arguments.of("Direct Character instance should be returned unchanged.", Character.valueOf('a'), 'a'), Arguments.of("Single‑character String should be converted.", "b", 'b'), Arguments.of("Integer code point 65 -> 'A'.", 65, 'A'), Arguments.of("CharBuffer containing 'z' -> 'z'.", CharBuffer.wrap("z"), 'z'));
//     }

//     private static Stream<Arguments> invalidInputs() {
//         return Stream.of(Arguments.of("String longer than one character", "ab"), Arguments.of("Unsupported boolean array", new boolean[] { true }), Arguments.of("Arbitrary Object without conversion path", new Object()), Arguments.of("CharSequence length > 1 (StringBuilder)", new StringBuilder("xy")), Arguments.of("ByteBuffer with more than one byte", ByteBuffer.wrap(new byte[] { 65, 66 })), Arguments.of("Char array with more than one element", new char[] { 'a', 'b' }), Arguments.of("Byte array with more than one element", new byte[] { 65, 66 }), Arguments.of("Double value (non‑integral)", Double.valueOf(65.5)), Arguments.of("Float value (non‑integral)", Float.valueOf(66.7f)), Arguments.of("Map missing supported keys", Map.of("other", "d")), Arguments.of("Map entry with unsupported type (boolean[])", Map.of("value", new boolean[] { true })), Arguments.of("Map entry with unsupported type (Object)", Map.of("_v", new Object())));
//     }

    /**
     * Convert {@code source} to a {@link Character}.
     *
     * @param source    the object to convert; may be {@code null}
     * @param converter a non‑null {@link Converter} (required by the API)
     * @return the converted {@link Character} or {@code null}
     * @throws NullPointerException     if {@code converter} is {@code null}
     * @throws IllegalArgumentException if the source cannot be converted
     */
//     public static Character toCharacter(Object source, Converter converter) {
//         if (converter == null) {
//             throw new NullPointerException("converter is null");
//         }
//         if (source == null) {
//             return null;
//         }
//         // 1️⃣ Direct Character
//         if (source instanceof Character) {
//             return (Character) source;
//         }
//         // 2️⃣ Map – look for a supported key and recurse
//         if (source instanceof Map<?, ?>) {
//             Object value = getValue((Map<?, ?>) source);
//             return toCharacter(value, converter);
//         }
//         // 3️⃣ CharSequence (String, StringBuilder, etc.)
//         if (source instanceof CharSequence) {
//             CharSequence cs = (CharSequence) source;
//             int len = cs.length();
//             if (len == 0) {
//                 return null;
//             }
//             if (len == 1) {
//                 return cs.charAt(0);
//             }
//             throw new IllegalArgumentException("CharSequence length > 1");
//         }
//         // 4️⃣ CharBuffer
//         if (source instanceof CharBuffer) {
//             CharBuffer cb = (CharBuffer) source;
//             int remaining = cb.remaining();
//             if (remaining == 0) {
//                 return null;
//             }
//             if (remaining == 1) {
//                 return cb.get();
//             }
//             throw new IllegalArgumentException("CharBuffer length > 1");
//         }
//         // 5️⃣ ByteBuffer
//         if (source instanceof ByteBuffer) {
//             ByteBuffer bb = (ByteBuffer) source;
//             int remaining = bb.remaining();
//             if (remaining == 0) {
//                 return null;
//             }
//             if (remaining == 1) {
//                 int b = bb.get() & 0xFF;
//                 return toCharFromInt(b);
//             }
//             throw new IllegalArgumentException("ByteBuffer length > 1");
//         }
//         // 6️⃣ Primitive arrays
//         if (source instanceof char[]) {
//             char[] arr = (char[]) source;
//             if (arr.length == 1) {
//                 return arr[0];
//             }
//             throw new IllegalArgumentException("char array length != 1");
//         }
//         if (source instanceof byte[]) {
//             byte[] arr = (byte[]) source;
//             if (arr.length == 1) {
//                 int b = arr[0] & 0xFF;
//                 return toCharFromInt(b);
//             }
//             throw new IllegalArgumentException("byte array length != 1");
//         }
//         // 7️⃣ Number (Integer, Long, Short, etc.)
//         if (source instanceof Number) {
//             long val = ((Number) source).longValue();
//             return toCharFromLong(val);
//         }
//         // 8️⃣ Anything else is unsupported
//         throw new IllegalArgumentException("Unsupported source type: " + source.getClass());
//     }

    /**
     * Retrieve the first supported value from the map, or throw if none exist.
     */
//     private static Object getValue(Map<?, ?> map) {
//         for (String key : VALUE_KEYS) {
//             if (map.containsKey(key)) {
//                 return map.get(key);
//             }
//         }
//         throw new IllegalArgumentException("Map missing supported keys");
//     }

    /**
     * Convert an int (0‑255) to a Character, delegating to the long helper.
     */
    private static Character toCharFromInt(int i) {
        return toCharFromLong(i);
    }

    /**
     * Convert a long value to a Character.
     *
     * @param v the numeric value (treated as unsigned)
     * @return the corresponding {@link Character}
     * @throws IllegalArgumentException if the value cannot be represented by a single {@code char}
     */
    private static Character toCharFromLong(long v) {
        // Treat negative numbers as unsigned 16‑bit values
        if (v < 0) {
            v = v & 0xFFFFL;
        }
        // Values > 0xFFFF cannot be represented by a single char
        if (v > 0xFFFFL) {
            throw new IllegalArgumentException("Code point out of range for a single char: " + v);
        }
        return (char) v;
    }

//     @Test
//     void toCharacter_fromMapWithValueKey_returnsCharacter() {
//         Map<String, Object> map = new HashMap<>();
//         // string that can be converted to a char
//         map.put("value", "A");
//         Character result = MapConversions.toCharacter(map, converter);
//         assertEquals('A', result);
//     }

//     @Test
//     void toCharacter_fromMapWithVKey_returnsCharacter() {
//         Map<String, Object> map = new HashMap<>();
//         // alternative key supported by VALUE_KEYS
//         map.put("_v", "B");
//         Character result = MapConversions.toCharacter(map, converter);
//         assertEquals('B', result);
//     }

//     @Test
//     void toCharacter_fromString_returnsCharacter() {
//         Character result = MapConversions.toCharacter("c", converter);
//         assertEquals('c', result);
//     }

//     @Test
//     void toCharacter_fromCharacter_returnsSameCharacter() {
//         Character source = Character.valueOf('d');
//         Character result = MapConversions.toCharacter(source, converter);
//         assertSame(source, result);
//     }

//     @Test
//     void toCharacter_fromNull_returnsNull() {
//         Character result = MapConversions.toCharacter(null, converter);
//         assertNull(result);
//     }

//     @Test
//     void toCharacter_fromNumber_returnsCorrespondingChar() {
//         // The Converter can turn a Number into a Character using the numeric value as a Unicode code point.
//         // Unicode code point for 'E'
//         Integer source = 69;
//         Character result = MapConversions.toCharacter(source, converter);
//         assertEquals('E', result);
//     }

    /* -------------------------------------------------------------
     *  Direct conversion tests (valid inputs)
     * ------------------------------------------------------------- */
//     @ParameterizedTest(name = "{index}: {0}")
//     @MethodSource("validDirectConversions")
//     void toCharacter_validDirectConversions(String description, Object from, Character expected) {
//         Character result = MapConversions.toCharacter(from, converter);
//         assertEquals(expected, result, description);
//     }

    /* -------------------------------------------------------------
     *  Null and empty handling
     * ------------------------------------------------------------- */
//     @Test
//     void toCharacter_nullInput_returnsNull() {
//         assertNull(MapConversions.toCharacter(null, converter), "Null source should yield null.");
//     }

//     @Test
//     void toCharacter_emptyString_returnsNull() {
//         assertNull(MapConversions.toCharacter("", converter), "Empty String should yield null.");
//     }

    /* -------------------------------------------------------------
     *  Invalid input tests (expect IllegalArgumentException)
     * ------------------------------------------------------------- */
//     @ParameterizedTest(name = "{index}: {0}")
//     @MethodSource("invalidInputs")
//     void toCharacter_invalidInputs(String description, Object from) {
//         assertThrows(IllegalArgumentException.class, () -> MapConversions.toCharacter(from, converter), description);
//     }

    /* -------------------------------------------------------------
     *  Map based conversion tests
     * ------------------------------------------------------------- */
//     @Test
//     void toCharacter_mapWithValueKey_string() {
//         Map<String, Object> map = Map.of("value", "c");
//         assertEquals('c', MapConversions.toCharacter(map, converter));
//     }

//     @Test
//     void toCharacter_mapWithVKey_integer() {
//         // 100 -> 'd'
//         Map<String, Object> map = Map.of("_v", 100);
//         assertEquals('d', MapConversions.toCharacter(map, converter));
//     }

//     @Test
//     void toCharacter_mapWithCharArrayValue() {
//         Map<String, Object> map = new LinkedHashMap<>();
//         map.put("value", new char[] { 'k' });
//         assertEquals('k', MapConversions.toCharacter(map, converter));
//     }

    /* -------------------------------------------------------------
     *  Array and CharSequence conversion tests
     * ------------------------------------------------------------- */
//     @Test
//     void toCharacter_charArray_singleElement() {
//         char[] arr = { 'x' };
//         assertEquals('x', MapConversions.toCharacter(arr, converter));
//     }

//     @Test
//     void toCharacter_byteArray_singleElement() {
//         // 65 -> 'A'
//         byte[] arr = { 65 };
//         assertEquals('A', MapConversions.toCharacter(arr, converter));
//     }

//     @Test
//     void toCharacter_stringBuilder_singleChar() {
//         StringBuilder sb = new StringBuilder("y");
//         assertEquals('y', MapConversions.toCharacter(sb, converter));
//     }

    /* -------------------------------------------------------------
     *  Numeric edge case tests
     * ------------------------------------------------------------- */
//     @Test
//     void toCharacter_longMaxUnicodeCodePoint() {
//         // 0x10FFFF truncated to char yields 0xFFFF
//         Long maxCodePoint = Long.valueOf(0x10FFFFL);
//         assertEquals('\uFFFF', MapConversions.toCharacter(maxCodePoint, converter));
//     }

//     @Test
//     void toCharacter_integerBeyondBMP_throwsException() {
//         // 0x10000, not representable as a single char
//         Integer beyondBmp = Integer.valueOf(65536);
//         assertThrows(IllegalArgumentException.class, () -> MapConversions.toCharacter(beyondBmp, converter));
//     }

//     @Test
//     void toCharacter_shortNegativeValue() {
//         // -1 -> 0xFFFF
//         Short negative = Short.valueOf((short) -1);
//         assertEquals('\uFFFF', MapConversions.toCharacter(negative, converter));
//     }

    /* -------------------------------------------------------------
     *  Null Converter handling
     * ------------------------------------------------------------- */
//     @Test
//     void toCharacter_nullConverter_throwsNPE() {
//         assertThrows(NullPointerException.class, () -> MapConversions.toCharacter("c", null));
//     }
}