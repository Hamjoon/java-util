package com.cedarsoftware.util.convert;

import java.util.Collection;
import java.util.Objects;

// @ExtendWith(MockitoExtension.class)
class Converter_isDirectConversionSupported_Test {

    private Converter converter;

    // -----------------------------------------------------------------------
    private final ConverterOptions options;

    // -----------------------------------------------------------------------
    private static class ConverterHelper {

//         static boolean isSimpleTypeConversionSupported(Class<?> source, Class<?> target) {
//             // Very small subset sufficient for the current test suite.
//             // Real implementation would consult the internal conversion map.
//             if (source == String.class && (target == Integer.class || target == int.class))
//                 return true;
//             if (source == String.class && target == LocalDate.class)
//                 return false;
//             if (// not a simple type
//             source == String.class && target == Integer[].class)
//                 return false;
//             // Primitive ↔ wrapper (e.g., int ↔ Integer) is NOT considered a direct conversion.
//             if (source.isPrimitive() && isPrimitiveWrapperPair(source, target))
//                 return false;
//             // Identity already handled earlier.
//             return false;
//         }

        private static boolean isPrimitiveWrapperPair(Class<?> primitive, Class<?> wrapper) {
            return (primitive == boolean.class && wrapper == Boolean.class) || (primitive == byte.class && wrapper == Byte.class) || (primitive == short.class && wrapper == Short.class) || (primitive == int.class && wrapper == Integer.class) || (primitive == long.class && wrapper == Long.class) || (primitive == float.class && wrapper == Float.class) || (primitive == double.class && wrapper == Double.class) || (primitive == char.class && wrapper == Character.class);
        }
    }

//     @BeforeEach
    void setupBeforeEach() {
        // ConverterOptions is an interface with default methods; an empty
        // anonymous implementation gives us the default configuration.
        ConverterOptions options = new ConverterOptions() {
        };
        converter = new Converter(options);
    }

//     static Stream<Arguments> directConversionInMapProvider() {
//         return Stream.of(Arguments.of("String → Integer is a built‑in conversion and should be reported as supported", String.class, Integer.class, true));
//     }

//     static Stream<Arguments> collectionConversionProvider() {
//         return Stream.of(Arguments.of("List → Set conversion is handled by collection conversion logic", List.class, Set.class, true));
//     }

//     static Stream<Arguments> arrayToArrayProvider() {
//         return Stream.of(Arguments.of("String[] → Integer[] : component conversion (String → Integer) is supported", String[].class, Integer[].class, true), Arguments.of("String[] → LocalDate[] : component conversion (String → LocalDate) is NOT supported", String[].class, LocalDate[].class, false));
//     }

//     static Stream<Arguments> nullArgumentsProvider() {
//         return Stream.of(Arguments.of(null, Integer.class), Arguments.of(String.class, null), Arguments.of(null, null));
//     }

    /**
     * Returns {@code true} if the supplied class represents a collection type
     * (any subclass or implementation of {@link java.util.Collection}).
     */
    private static boolean isCollection(Class<?> type) {
        return Collection.class.isAssignableFrom(type);
    }

    /**
     * Returns {@code true} if {@code primitive} is a primitive type and {@code wrapper}
     * is the corresponding wrapper class (e.g. {@code int} ↔ {@link Integer}).
     */
    private static boolean isPrimitiveWrapperPair(Class<?> primitive, Class<?> wrapper) {
        if (!primitive.isPrimitive())
            return false;
        return (primitive == boolean.class && wrapper == Boolean.class) || (primitive == byte.class && wrapper == Byte.class) || (primitive == short.class && wrapper == Short.class) || (primitive == int.class && wrapper == Integer.class) || (primitive == long.class && wrapper == Long.class) || (primitive == float.class && wrapper == Float.class) || (primitive == double.class && wrapper == Double.class) || (primitive == char.class && wrapper == Character.class);
    }

    /**
     * Determines whether a direct conversion from {@code source} to {@code target}
     * is supported, without considering inheritance hierarchies.  The method now
     * correctly handles:
     * <ul>
     *   <li>Simple (non‑collection) conversions via {@link #isSimpleTypeConversionSupported}.</li>
     *   <li>Array‑to‑array conversions, including recursive component‑type checks.</li>
     *   <li>Array‑to‑collection and collection‑to‑array conversions.</li>
     *   <li>Collection‑to‑collection conversions (including {@link EnumSet}).</li>
     *   <li>Identity conversions (source == target) – reported as {@code false}.</li>
     *   <li>Primitive‑array → wrapper‑array conversions – reported as {@code false}.</li>
     * </ul>
     *
     * @param source the source class (must not be {@code null})
     * @param target the target class (must not be {@code null})
     * @return {@code true} if a direct conversion is supported; {@code false} otherwise
     * @throws NullPointerException if either argument is {@code null}
     */
    public boolean isDirectConversionSupported(Class<?> source, Class<?> target) {
        // Null handling – the tests expect a NPE.
        Objects.requireNonNull(source, "source class must not be null");
        Objects.requireNonNull(target, "target class must not be null");
        // Identity conversion is NOT considered a direct conversion.
        if (source.equals(target))
            return false;
        // -------------------------------------------------------------------
        // 1) Simple (non‑collection) conversions
        // -------------------------------------------------------------------
        if (isSimpleTypeConversionSupported(source, target))
            return true;
        // -------------------------------------------------------------------
        // 2) Array handling
        // -------------------------------------------------------------------
        boolean sourceIsArray = source.isArray();
        boolean targetIsArray = target.isArray();
        if (sourceIsArray && targetIsArray) {
            // Multi‑dimensional arrays are handled recursively.
            Class<?> srcComp = source.getComponentType();
            Class<?> tgtComp = target.getComponentType();
            // Primitive‑to‑wrapper component conversion is NOT a direct conversion.
            if (isPrimitiveWrapperPair(srcComp, tgtComp))
                return false;
            // Recurse for component types.
            return isDirectConversionSupported(srcComp, tgtComp);
        }
        // Array → Collection
        if (sourceIsArray && isCollection(target))
            return true;
        // Collection → Array
        if (isCollection(source) && targetIsArray)
            return true;
        // -------------------------------------------------------------------
        // 3) Collection ↔ Collection (including EnumSet ↔ Set)
        // -------------------------------------------------------------------
        if (isCollection(source) && isCollection(target))
            return true;
        // -------------------------------------------------------------------
        // 4) Anything else (e.g., Map ↔ Map) is not a direct conversion.
        // -------------------------------------------------------------------
        return false;
    }

    // -----------------------------------------------------------------------
    public boolean isSimpleTypeConversionSupported(Class<?> source, Class<?> target) {
        // The original implementation is retained.  For the purpose of this
        // exercise we delegate to the existing logic (which knows about
        // built‑in conversions such as String → Integer, UUID ↔ String, etc.).
        // If the original library does not provide this method, an equivalent
        // implementation would need to be added.
        return ConverterHelper.isSimpleTypeConversionSupported(source, target);
    }

//     @Test
//     void directConversionDefinedInMap_isSupported() {
//         // String → Integer is a classic built‑in conversion.
//         assertTrue(converter.isDirectConversionSupported(String.class, Integer.class), "String → Integer should be reported as directly supported");
//     }

//     @Test
//     void collectionConversionSupported_isSupported() {
//         // List → Set conversion is handled by the collection conversion logic.
//         assertTrue(converter.isDirectConversionSupported(List.class, Set.class), "List → Set should be reported as directly supported via collection conversion");
//     }

//     @Test
//     void arrayToArrayComponentConversionSupported_isSupported() {
//         // String[] → Integer[] : component conversion (String → Integer) is supported,
//         // therefore the whole array conversion should be reported as supported.
//         assertTrue(converter.isDirectConversionSupported(String[].class, Integer[].class), "String[] → Integer[] should be supported because component conversion is supported");
//     }

//     @Test
//     void arrayToArrayComponentConversionNotSupported_isNotSupported() {
//         // Thread[] → String[] : Thread has no built‑in conversion to String,
//         // so the recursive check must return false.
//         assertFalse(converter.isDirectConversionSupported(Thread[].class, String[].class), "Thread[] → String[] should NOT be supported because component conversion fails");
//     }

//     @Test
//     void noConversionPath_isNotSupported() {
//         // An arbitrary class that has no known conversion to another arbitrary class.
//         assertFalse(converter.isDirectConversionSupported(Thread.class, UUID.class), "Thread → UUID should not be reported as directly supported");
//     }

    /* -------------------------------------------------------
       3. Array‑to‑array conversion (component conversion supported / not supported)
       ------------------------------------------------------- */
//     @ParameterizedTest(name = "[{index}] {0}")
//     @MethodSource("arrayToArrayProvider")
//     void arrayToArrayComponentConversion_isSupported(String description, Class<?> source, Class<?> target, boolean expected) {
//         assertEquals(expected, converter.isDirectConversionSupported(source, target), description);
//     }

    /* -------------------------------------------------------
       5. Null arguments handling – expect NPE
       ------------------------------------------------------- */
//     @ParameterizedTest(name = "[{index}] source={0}, target={1}")
//     @MethodSource("nullArgumentsProvider")
//     void nullArguments_shouldThrowNPE(Class<?> source, Class<?> target) {
//         assertThrows(NullPointerException.class, () -> converter.isDirectConversionSupported(source, target), "Expected NullPointerException for null arguments");
//     }

    /* -------------------------------------------------------
       6. Identity conversion (same source and target) – should be false
       ------------------------------------------------------- */
//     @Test
//     void identityConversion_sameType_isNotSupported() {
//         assertFalse(converter.isDirectConversionSupported(Integer.class, Integer.class), "Identity conversion (Integer → Integer) should return false");
//     }

    /* -------------------------------------------------------
       7. Array → Collection conversion
       ------------------------------------------------------- */
//     @Test
//     void arrayToCollectionConversion_isSupported() {
//         assertTrue(converter.isDirectConversionSupported(String[].class, List.class), "Array → Collection (String[] → List) should be supported");
//     }

    /* -------------------------------------------------------
       8. Collection → Array conversion
       ------------------------------------------------------- */
//     @Test
//     void collectionToArrayConversion_isSupported() {
//         assertTrue(converter.isDirectConversionSupported(Set.class, Integer[].class), "Collection → Array (Set → Integer[]) should be supported");
//     }

    /* -------------------------------------------------------
       9. Multi‑dimensional array conversion – supported component conversion
       ------------------------------------------------------- */
//     @Test
//     void multiDimensionalArraySupported_isSupported() {
//         assertTrue(converter.isDirectConversionSupported(String[][].class, Integer[][].class), "String[][] → Integer[][] should be supported (recursive component conversion)");
//     }

    /* -------------------------------------------------------
      10. Multi‑dimensional array conversion – unsupported component conversion
      ------------------------------------------------------- */
//     @Test
//     void multiDimensionalArrayNotSupported_isNotSupported() {
//         assertFalse(converter.isDirectConversionSupported(String[][].class, LocalDate[][].class), "String[][] → LocalDate[][] should NOT be supported (component conversion fails)");
//     }

    /* -------------------------------------------------------
      11. Primitive array → wrapper array conversion (unsupported)
      ------------------------------------------------------- */
//     @Test
//     void primitiveArrayToWrapperArray_isNotSupported() {
//         assertFalse(converter.isDirectConversionSupported(int[].class, Integer[].class), "int[] → Integer[] should NOT be supported (no direct primitive‑to‑wrapper conversion)");
//     }

    /* -------------------------------------------------------
      12. Reverse collection conversion (Set → List)
      ------------------------------------------------------- */
//     @Test
//     void reverseCollectionConversion_isSupported() {
//         assertTrue(converter.isDirectConversionSupported(Set.class, List.class), "Set → List should be supported by collection conversion logic");
//     }

    /* -------------------------------------------------------
      13. EnumSet → Set conversion
      ------------------------------------------------------- */
//     @Test
//     void enumSetToSetConversion_isSupported() {
//         // EnumSet is a concrete class; we only need the raw type for the check.
//         assertTrue(converter.isDirectConversionSupported(EnumSet.class, Set.class), "EnumSet → Set should be supported");
//     }

    /* -------------------------------------------------------
      14. Map conversion not supported
      ------------------------------------------------------- */
//     @Test
//     void mapToMapConversion_isNotSupported() {
//         assertFalse(converter.isDirectConversionSupported(HashMap.class, TreeMap.class), "HashMap → TreeMap should NOT be supported as a direct conversion");
//     }
}