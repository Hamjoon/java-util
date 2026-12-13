package com.cedarsoftware.util.convert;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import java.util.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.stream.Stream;

class Converter_isCollectionConversionSupported_Test {

    private Converter converter;

    @BeforeEach
    void setupBeforeEach() {
        // Converter needs a concrete (even empty) options instance.
        ConverterOptions options = new ConverterOptions() {

            @Override
            public <T> T getCustomOption(String name) {
                return null;
            }
        };
        converter = new Converter(options);
    }

    @AfterEach
    void teardownAfterEach() {
        // Nothing to clean up per‑test.
        converter = null;
    }

    /* -------------------------------------------------------------
     *  Helper to translate the string representation used in the
     *  JSON test data into actual {@link Class} objects.
     * ------------------------------------------------------------- */
    private static Class<?> resolveClass(String name) {
        // Primitive array handling
        if ("int[]".equals(name))
            return int[].class;
        if ("long[]".equals(name))
            return long[].class;
        // Regular array handling (reference types)
        switch(name) {
            case "java.lang.String[]":
                return String[].class;
            case "java.lang.Integer[]":
                return Integer[].class;
            case "java.lang.Long[]":
                return Long[].class;
            case "java.lang.Number[]":
                return Number[].class;
        }
        // Plain class handling
        switch(name) {
            case "java.lang.String":
                return String.class;
            case "java.lang.Integer":
                return Integer.class;
            case "java.lang.Long":
                return Long.class;
            case "java.util.ArrayList":
                return ArrayList.class;
            case "java.util.HashSet":
                return HashSet.class;
            case "java.util.TreeSet":
                return TreeSet.class;
            case "java.util.LinkedList":
                return LinkedList.class;
            case "java.util.List":
                return List.class;
            case "java.util.Set":
                return Set.class;
            case "java.util.Map":
                return Map.class;
            case "java.util.EnumSet":
                return EnumSet.class;
            case "java.time.DayOfWeek":
                return java.time.DayOfWeek.class;
            case "java.util.Collection":
                return Collection.class;
            default:
                // Fallback to Class.forName for any fully‑qualified name not covered above
                try {
                    return Class.forName(name);
                } catch (ClassNotFoundException e) {
                    throw new IllegalArgumentException("Unsupported class name in test data: " + name, e);
                }
        }
    }

    private static Stream<Arguments> nonCollectionSourceProvider() {
        return Stream.of(Arguments.of(resolveClass("java.lang.String"), resolveClass("java.lang.Integer")));
    }

    private static Stream<Arguments> targetEnumSetProvider() {
        return Stream.of(// array source
        Arguments.of(resolveClass("java.lang.String[]")), // collection source
        Arguments.of(resolveClass("java.util.LinkedList")));
    }

    private static Stream<Arguments> targetEnumProvider() {
        return Stream.of(// array → enum
        Arguments.of(resolveClass("java.lang.String[]"), resolveClass("java.time.DayOfWeek"), true), // collection → enum
        Arguments.of(resolveClass("java.util.ArrayList"), resolveClass("java.time.DayOfWeek"), true), // EnumSet → enum (should be false per spec)
        Arguments.of(resolveClass("java.util.EnumSet"), resolveClass("java.time.DayOfWeek"), false));
    }

    private static Stream<Arguments> sourceEnumSetProvider() {
        return Stream.of(Arguments.of(resolveClass("java.lang.String[]"), true), Arguments.of(resolveClass("java.util.List"), true), Arguments.of(resolveClass("java.lang.Integer"), false));
    }

    private static Stream<Arguments> sourceCollectionProvider() {
        return Stream.of(Arguments.of(resolveClass("java.util.ArrayList"), resolveClass("java.lang.Integer[]"), true), Arguments.of(resolveClass("java.util.HashSet"), resolveClass("java.util.LinkedList"), true), Arguments.of(resolveClass("java.util.TreeSet"), resolveClass("java.time.LocalDate"), false));
    }

    private static Stream<Arguments> sourceArrayProvider() {
        return Stream.of(Arguments.of(resolveClass("java.lang.String[]"), resolveClass("java.util.ArrayList"), true), Arguments.of(resolveClass("java.lang.String[]"), resolveClass("java.lang.Integer[]"), true), Arguments.of(resolveClass("java.lang.Integer[]"), resolveClass("java.lang.Integer[]"), false));
    }

    private static Stream<Arguments> primitiveArrayProvider() {
        return Stream.of(// int[] → Integer[] (different component types)
        Arguments.of(resolveClass("int[]"), resolveClass("java.lang.Integer[]"), true), // int[] → int[] (same component type)
        Arguments.of(resolveClass("int[]"), resolveClass("int[]"), false), // int[] → long[] (different primitive component types)
        Arguments.of(resolveClass("int[]"), resolveClass("long[]"), true), // Integer[] → Number[] (different reference component types)
        Arguments.of(resolveClass("java.lang.Integer[]"), resolveClass("java.lang.Number[]"), true), // int[] → Collection (array to collection)
        Arguments.of(resolveClass("int[]"), resolveClass("java.util.ArrayList"), true));
    }

    private static Stream<Arguments> assignableArrayProvider() {
        return Stream.of(Arguments.of(resolveClass("java.lang.Integer[]"), resolveClass("java.lang.Number[]")), Arguments.of(resolveClass("java.lang.Number[]"), resolveClass("java.lang.Integer[]")));
    }

    private static Stream<Arguments> nullArgumentProvider() {
        return Stream.of(Arguments.of(null, resolveClass("java.util.ArrayList")), Arguments.of(resolveClass("java.util.HashSet"), null), Arguments.of(null, null));
    }

//     @Test
//     void sourceNotArrayCollectionOrEnumSet_returnsFalse() {
//         assertFalse(converter.isCollectionConversionSupported(String.class, List.class));
//         assertFalse(converter.isCollectionConversionSupported(Integer.class, Day[].class));
//     }

//     @Test
//     void targetIsEnumSet_throwsIllegalArgumentException() {
//         assertThrows(IllegalArgumentException.class, () -> converter.isCollectionConversionSupported(Day[].class, EnumSet.class));
//     }

//     @Test
//     void targetIsEnum_andSourceIsArray_returnsTrue() {
//         assertTrue(converter.isCollectionConversionSupported(Day[].class, Day.class));
//     }

//     @Test
//     void targetIsEnum_andSourceIsCollection_returnsTrue() {
//         List<Day> list = Arrays.asList(Day.MON, Day.TUE);
//         assertTrue(converter.isCollectionConversionSupported(list.getClass(), Day.class));
//     }

//     @Test
//     void sourceIsEnumSet_targetArray_returnsTrue() {
//         EnumSet<Day> set = EnumSet.of(Day.MON);
//         assertTrue(converter.isCollectionConversionSupported(set.getClass(), Day[].class));
//     }

//     @Test
//     void sourceIsEnumSet_targetCollection_returnsTrue() {
//         EnumSet<Day> set = EnumSet.of(Day.MON);
//         assertTrue(converter.isCollectionConversionSupported(set.getClass(), List.class));
//     }

//     @Test
//     void sourceIsEnumSet_targetNonArrayNonCollection_returnsFalse() {
//         EnumSet<Day> set = EnumSet.of(Day.MON);
//         assertFalse(converter.isCollectionConversionSupported(set.getClass(), String.class));
//     }

    @Test
    void sourceIsCollection_targetArray_returnsTrue() {
        List<Integer> list = List.of(1, 2, 3);
        assertTrue(converter.isCollectionConversionSupported(list.getClass(), Integer[].class));
    }

    @Test
    void sourceIsCollection_targetCollection_returnsTrue() {
        Set<String> set = Set.of("a", "b");
        assertTrue(converter.isCollectionConversionSupported(set.getClass(), List.class));
    }

    @Test
    void sourceIsCollection_targetNonArrayNonCollection_returnsFalse() {
        List<String> list = List.of("x");
        assertFalse(converter.isCollectionConversionSupported(list.getClass(), Map.class));
    }

    @Test
    void sourceIsArray_targetCollection_returnsTrue() {
        String[] array = { "a", "b" };
        assertTrue(converter.isCollectionConversionSupported(array.getClass(), List.class));
    }

    @Test
    void sourceIsArray_targetArrayWithSameComponent_returnsFalse() {
        Integer[] source = { 1, 2 };
        assertFalse(converter.isCollectionConversionSupported(source.getClass(), Integer[].class));
    }

    @Test
    void sourceIsArray_targetArrayWithDifferentComponent_returnsTrue() {
        Integer[] source = { 1, 2 };
        assertTrue(converter.isCollectionConversionSupported(source.getClass(), Long[].class));
    }

    @Test
    void sourceIsArray_targetNonArrayNonCollection_returnsFalse() {
        Double[] source = { 1.0, 2.0 };
        assertFalse(converter.isCollectionConversionSupported(source.getClass(), String.class));
    }

    /* -------------------------------------------------------------
     *  1. Non‑collection source returns false
     * ------------------------------------------------------------- */
    @ParameterizedTest(name = "[{index}] source={0}, target={1} → false")
    @MethodSource("nonCollectionSourceProvider")
    void nonCollectionSource_returnsFalse(Class<?> source, Class<?> target) {
        assertFalse(converter.isCollectionConversionSupported(source, target));
    }

    /* -------------------------------------------------------------
     *  3. Target is Enum (enum conversion)
     * ------------------------------------------------------------- */
    @ParameterizedTest(name = "[{index}] source={0}, target=Enum → {2}")
    @MethodSource("targetEnumProvider")
    void targetIsEnum_conversionSupported(Class<?> source, Class<?> target, boolean expected) {
        assertEquals(expected, converter.isCollectionConversionSupported(source, target));
    }

    /* -------------------------------------------------------------
     *  4. Source is EnumSet conversion
     * ------------------------------------------------------------- */
    @ParameterizedTest(name = "[{index}] source=EnumSet, target={1} → {2}")
    @MethodSource("sourceEnumSetProvider")
    void sourceEnumSet_conversionSupported(Class<?> target, boolean expected) {
        assertEquals(expected, converter.isCollectionConversionSupported(EnumSet.class, target));
    }

    /* -------------------------------------------------------------
     *  5. Source is generic Collection conversion
     * ------------------------------------------------------------- */
    @ParameterizedTest(name = "[{index}] source={0}, target={1} → {2}")
    @MethodSource("sourceCollectionProvider")
    void sourceCollection_conversionSupported(Class<?> source, Class<?> target, boolean expected) {
        assertEquals(expected, converter.isCollectionConversionSupported(source, target));
    }

    /* -------------------------------------------------------------
     *  6. Source is array conversion
     * ------------------------------------------------------------- */
    @ParameterizedTest(name = "[{index}] source={0}, target={1} → {2}")
    @MethodSource("sourceArrayProvider")
    void sourceArray_conversionSupported(Class<?> source, Class<?> target, boolean expected) {
        assertEquals(expected, converter.isCollectionConversionSupported(source, target));
    }

    /* -------------------------------------------------------------
     *  7. Primitive array conversion support
     * ------------------------------------------------------------- */
    @ParameterizedTest(name = "[{index}] source={0}, target={1} → {2}")
    @MethodSource("primitiveArrayProvider")
    void primitiveArray_conversionSupported(Class<?> source, Class<?> target, boolean expected) {
        assertEquals(expected, converter.isCollectionConversionSupported(source, target));
    }

    /* -------------------------------------------------------------
     *  8. Array to array with assignable component types
     * ------------------------------------------------------------- */
    @ParameterizedTest(name = "[{index}] source={0}, target={1} → true")
    @MethodSource("assignableArrayProvider")
    void assignableArray_conversionSupported(Class<?> source, Class<?> target) {
        assertTrue(converter.isCollectionConversionSupported(source, target));
    }

    /* -------------------------------------------------------------
     *  9. Null arguments – expect NullPointerException
     * ------------------------------------------------------------- */
    @ParameterizedTest(name = "[{index}] source={0}, target={1} → NPE")
    @MethodSource("nullArgumentProvider")
    void nullArguments_throwNullPointerException(Class<?> source, Class<?> target) {
        assertThrows(NullPointerException.class, () -> converter.isCollectionConversionSupported(source, target));
    }

    /* -------------------------------------------------------------
     *  10. Source array to non‑collection, non‑array target returns false
     * ------------------------------------------------------------- */
    @Test
    void sourceArray_toNonCollectionNonArray_returnsFalse() {
        assertFalse(converter.isCollectionConversionSupported(resolveClass("java.lang.String[]"), resolveClass("java.lang.Integer")));
    }

    /* -------------------------------------------------------------
     *  11. Source collection to non‑collection, non‑array target returns false
     * ------------------------------------------------------------- */
    @Test
    void sourceCollection_toNonCollectionNonArray_returnsFalse() {
        assertFalse(converter.isCollectionConversionSupported(resolveClass("java.util.HashSet"), resolveClass("java.time.LocalDateTime")));
    }

    /* -------------------------------------------------------------
     *  12. Source EnumSet to EnumSet throws IllegalArgumentException
     * ------------------------------------------------------------- */
    @Test
    void sourceEnumSet_toEnumSet_throwsIllegalArgumentException() {
        assertThrows(IllegalArgumentException.class, () -> converter.isCollectionConversionSupported(EnumSet.class, EnumSet.class));
    }
}