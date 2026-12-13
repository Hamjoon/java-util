package com.cedarsoftware.util.convert;

import java.util.concurrent.atomic.AtomicBoolean;

// @ExtendWith(MockitoExtension.class)
class MapConversions_toBoolean_Test {

    /**
     * Real Converter instance used for the majority of tests.
     */
    private Converter realConverter;

//     private static Stream<Arguments> validSimpleInputs() {
//         return Stream.of(Arguments.of("String literal \"true\" (case‑insensitive) → true", "true", Boolean.TRUE), Arguments.of("String literal \"false\" (case‑insensitive) → false", "false", Boolean.FALSE), Arguments.of("Boolean.TRUE is returned unchanged", Boolean.TRUE, Boolean.TRUE), Arguments.of("Boolean.FALSE is returned unchanged", Boolean.FALSE, Boolean.FALSE), Arguments.of("Numeric value 1 (non‑zero) → true", 1, Boolean.TRUE), Arguments.of("Numeric value 0 → false", 0, Boolean.FALSE));
//     }

//     private static Stream<Arguments> nullAndEmptyInputs() {
//         return Stream.of(Arguments.of("null source → null", null, null), Arguments.of("Empty string → false (Boolean.valueOf)", "", Boolean.FALSE), Arguments.of("String with surrounding whitespace → false (no trim)", "   true   ", Boolean.FALSE), Arguments.of("Non‑standard truthy word \"yes\" → false", "yes", Boolean.FALSE), Arguments.of("Upper‑case literal \"FALSE\" → false", "FALSE", Boolean.FALSE));
//     }

//     private static Stream<Arguments> numericEdgeCases() {
//         return Stream.of(Arguments.of("Negative integer -5 → true", -5, Boolean.TRUE), Arguments.of("Long value 2L → true", 2L, Boolean.TRUE), Arguments.of("BigInteger zero → false", new BigInteger("0"), Boolean.FALSE), Arguments.of("BigDecimal zero (scale 0) → false", new BigDecimal("0.0"), Boolean.FALSE), Arguments.of("BigDecimal non‑zero 1.5 → true", new BigDecimal("1.5"), Boolean.TRUE));
//     }

//     private static Stream<Arguments> atomicAndMapSources() {
//         Map<String, Object> mapValueTrue = Collections.singletonMap("value", "true");
//         Map<String, Object> mapVFalse = Collections.singletonMap("_v", "false");
//         Map<String, Object> mapBoth = new HashMap<String, Object>() {
// 
//             {
//                 put("value", 0);
//                 put("_v", 1);
//             }
//         };
//         Map<String, Object> mapOther = Collections.singletonMap("other", "true");
//         Map<String, Object> mapNullValue = Collections.singletonMap("value", null);
//         Map<String, Object> mapUnsupported = Collections.singletonMap("value", new Thread());
//         return Stream.of(Arguments.of("AtomicBoolean true → true", new AtomicBoolean(true), Boolean.TRUE), Arguments.of("AtomicBoolean false → false", new AtomicBoolean(false), Boolean.FALSE), Arguments.of("Map with key \"value\" = \"true\" → true", mapValueTrue, Boolean.TRUE), Arguments.of("Map with key \"_v\" = \"false\" → false", mapVFalse, Boolean.FALSE), Arguments.of("Map with both keys, \"value\" takes precedence (0 → false)", mapBoth, Boolean.FALSE), Arguments.of("Map without recognized keys → null", mapOther, null), Arguments.of("Map with recognized key but null value → NullPointerException", mapNullValue, NullPointerException.class), Arguments.of("Map with unsupported value type (Thread) → ClassCastException", mapUnsupported, ClassCastException.class));
//     }

//     @Test
//     void toBoolean_fromMapWithValueKey_stringTrue() {
//         Map<String, Object> map = new HashMap<>();
//         map.put("value", "true");
//         Boolean result = MapConversions.toBoolean(map, realConverter);
//         assertTrue(result, "Expected Boolean.TRUE when map contains \"value\" = \"true\"");
//     }

//     @Test
//     void toBoolean_fromMapWithVKey_stringFalse() {
//         Map<String, Object> map = new HashMap<>();
//         map.put("_v", "false");
//         Boolean result = MapConversions.toBoolean(map, realConverter);
//         assertFalse(result, "Expected Boolean.FALSE when map contains \"_v\" = \"false\"");
//     }

//     @Test
//     void toBoolean_fromBoolean_isReturnedUnchanged() {
//         Boolean input = Boolean.FALSE;
//         Boolean result = MapConversions.toBoolean(input, realConverter);
//         assertSame(input, result, "When the source is already a Boolean it should be returned unchanged");
//     }

//     @Test
//     void toBoolean_fromNull_returnsNull() {
//         assertNull(MapConversions.toBoolean(null, realConverter), "A null source should result in a null Boolean");
//     }

//     @Test
//     void toBoolean_fromNonMap_usesConverter() {
//         Converter mockConverter = mock(Converter.class);
//         when(mockConverter.convert("yes", Boolean.class)).thenReturn(Boolean.TRUE);
//         Boolean result = MapConversions.toBoolean("yes", mockConverter);
//         assertTrue(result, "Mocked converter should be invoked and return Boolean.TRUE");
//         verify(mockConverter, times(1)).convert("yes", Boolean.class);
//     }

    // -----------------------------------------------------------------
//     @ParameterizedTest(name = "[{index}] {0}")
//     @MethodSource("validSimpleInputs")
//     void toBoolean_validSimpleInputs(String description, Object from, Boolean expected) {
//         Boolean result = MapConversions.toBoolean(from, realConverter);
//         assertEquals(expected, result, description);
//     }

    // -----------------------------------------------------------------
//     @ParameterizedTest(name = "[{index}] {0}")
//     @MethodSource("nullAndEmptyInputs")
//     void toBoolean_nullAndEmptyInputs(String description, Object from, Object expected) {
//         if (expected instanceof Class && Throwable.class.isAssignableFrom((Class<?>) expected)) {
//             assertThrows((Class<? extends Throwable>) expected, () -> MapConversions.toBoolean(from, realConverter), description);
//         } else {
//             Boolean result = MapConversions.toBoolean(from, realConverter);
//             assertEquals(expected, result, description);
//         }
//     }

    // -----------------------------------------------------------------
//     @ParameterizedTest(name = "[{index}] {0}")
//     @MethodSource("numericEdgeCases")
//     void toBoolean_numericEdgeCases(String description, Object from, Boolean expected) {
//         Boolean result = MapConversions.toBoolean(from, realConverter);
//         assertEquals(expected, result, description);
//     }

    // -----------------------------------------------------------------
//     @ParameterizedTest(name = "[{index}] {0}")
//     @MethodSource("atomicAndMapSources")
//     void toBoolean_atomicAndMapSources(String description, Object from, Object expected) {
//         if (expected instanceof Class && Throwable.class.isAssignableFrom((Class<?>) expected)) {
//             assertThrows((Class<? extends Throwable>) expected, () -> MapConversions.toBoolean(from, realConverter), description);
//         } else {
//             Boolean result = MapConversions.toBoolean(from, realConverter);
//             assertEquals(expected, result, description);
//         }
//     }

    // -----------------------------------------------------------------
//     @Test
//     void toBoolean_nullConverter_throwsNPE() {
//         assertThrows(NullPointerException.class, () -> MapConversions.toBoolean("true", null), "Passing a null Converter should result in a NullPointerException.");
//     }

    // -----------------------------------------------------------------
//     @Test
//     void toBoolean_unconvertibleObject_returnsNull() {
//         Object from = new Object();
//         Boolean result = MapConversions.toBoolean(from, realConverter);
//         assertNull(result, "An object that does not match any conversion rule should yield null.");
//     }

    // -----------------------------------------------------------------
//     @Test
//     void toBoolean_converterThrowsIllegalArgumentException_propagates() {
//         Converter badConverter = mock(Converter.class);
//         when(badConverter.convert(ArgumentMatchers.any(), ArgumentMatchers.eq(Boolean.class))).thenThrow(new IllegalArgumentException("forced"));
//         assertThrows(IllegalArgumentException.class, () -> MapConversions.toBoolean("true", badConverter), "IllegalArgumentException from the converter must propagate.");
//     }

    // -----------------------------------------------------------------
//     @Test
//     void toBoolean_converterThrowsRuntimeException_propagates() {
//         Converter badConverter = mock(Converter.class);
//         when(badConverter.convert(ArgumentMatchers.any(), ArgumentMatchers.eq(Boolean.class))).thenThrow(new RuntimeException("forced runtime"));
//         assertThrows(RuntimeException.class, () -> MapConversions.toBoolean("false", badConverter), "RuntimeException from the converter must propagate.");
//     }

    /**
     * Convert {@code source} to the requested {@code target} type.
     *
     * @param source the object to convert; may be {@code null}
     * @param target the class we want to convert to; only {@code Boolean.class}
     *               is supported in this simplified version
     * @param <T>    the target type
     * @return the converted value or {@code null} if {@code source} is {@code null}
     * @throws IllegalArgumentException if the conversion cannot be performed
     */
    @SuppressWarnings("unchecked")
    public <T> T convert(Object source, Class<T> target) {
        if (source == null) {
            return null;
        }
        if (target == Boolean.class) {
            // Boolean → Boolean
            if (source instanceof Boolean) {
                return (T) source;
            }
            // AtomicBoolean → Boolean
            if (source instanceof AtomicBoolean) {
                return (T) Boolean.valueOf(((AtomicBoolean) source).get());
            }
            // Number (including BigInteger, BigDecimal) → Boolean
            if (source instanceof Number) {
                return (T) Boolean.valueOf(((Number) source).intValue() != 0);
            }
            // String → Boolean (no trimming – matches test expectations)
            if (source instanceof String) {
                return (T) Boolean.valueOf((String) source);
            }
            // Anything else is not supported for Boolean conversion
            throw new IllegalArgumentException("Cannot convert type " + source.getClass() + " to Boolean");
        }
        // The simplified converter only knows how to produce Booleans.
        throw new IllegalArgumentException("Unsupported target type: " + target);
    }
}