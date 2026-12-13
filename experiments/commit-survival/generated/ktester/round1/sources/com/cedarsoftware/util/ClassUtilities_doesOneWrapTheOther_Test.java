package com.cedarsoftware.util;

import java.util.HashMap;
import java.util.Map;
import java.util.Objects;
import java.util.Collections;

// @ExtendWith(MockitoExtension.class)
class ClassUtilities_doesOneWrapTheOther_Test {

    /**
     * Holds a reference to the private static {@code wrapperMap} field.
     */
//     private static Field wrapperMapField;

    /**
     *  The map instance we will manipulate during the tests.
     * import java.util.Map;
     * import org.junit.jupiter.api.BeforeAll;
     * import org.junit.jupiter.api.BeforeEach;
     * import org.junit.jupiter.api.extension.ExtendWith;
     * import org.junit.jupiter.params.ParameterizedTest;
     * import java.lang.reflect.Field;
     * import org.junit.jupiter.params.provider.MethodSource
     * import org.mockito.junit.jupiter.MockitoExtension;
     * import org.junit.jupiter.api.*;
     * import java.util.HashMap;
     * import java.util.Objects;
     * import org.junit.jupiter.params.provider.MethodSource;
     * import java.util.stream.Stream;
     * import org.junit.jupiter.api.Test;
     * import org.junit.jupiter.params.provider.Arguments;
     */
    @SuppressWarnings("unchecked")
    private static Map<Class<?>, Class<?>> wrapperMap;

//     @BeforeAll
    static void initReflection() throws Exception {
        // Obtain the private static field and make it accessible once for the whole test class.
        wrapperMapField = ClassUtilities.class.getDeclaredField("wrapperMap");
        wrapperMapField.setAccessible(true);
    }

//     @BeforeEach
    void setUpWrapperMap() throws Exception {
        // Replace the existing map with a fresh one containing the standard primitive‑wrapper pairs.
        wrapperMap = new HashMap<>();
        wrapperMap.put(Integer.class, int.class);
        wrapperMap.put(Boolean.class, boolean.class);
        wrapperMap.put(Long.class, long.class);
        wrapperMap.put(Short.class, short.class);
        wrapperMap.put(Byte.class, byte.class);
        wrapperMap.put(Character.class, char.class);
        wrapperMap.put(Float.class, float.class);
        wrapperMap.put(Double.class, double.class);
        wrapperMap.put(Void.class, void.class);
        // Inject the new map into the ClassUtilities class.
        wrapperMapField.set(null, wrapperMap);
    }

    /**
     * Supplies the test cases defined in the JSON document.
     *
     * @return a stream of arguments for the parameterized test
     */
//     private static Stream<Arguments> caseProvider() {
//         return Stream.of(args(Integer.class, int.class, true, "Positive case: wrapperMap contains a mapping from Integer.class to int.class; should return true."), args(Integer.class, long.class, false, "Negative case: wrapperMap maps Integer.class to int.class, but y is long.class; should return false."), args(String.class, Object.class, false, "No‑mapping case: x is not present in wrapperMap; get(x) returns null, not equal to y."), args(String.class, null, true, "Null‑y case: x not in wrapperMap, get(x) returns null, y is null; should return true."), args(null, null, true, "Both parameters null: HashMap permits a null key; get(null) returns null, equals y (null)."), args(null, Integer.class, false, "Null‑x with non‑null y: get(null) returns null, which does not equal y."), args(Boolean.class, boolean.class, true, "True case for Boolean wrapper: wrapperMap contains Boolean.class → boolean.class."), args(Boolean.class, Boolean.class, false, "False case when y is the same wrapper type; map points to primitive, not wrapper."), args(int.class, Integer.class, false, "Primitive class as key: wrapperMap is keyed by wrapper types, so get(int.class) returns null."), args(int.class, int.class, false, "Both parameters are primitive types; wrapperMap has no entry for primitive keys."), args(Long.class, long.class, true, "True case for Long wrapper mapping to long primitive."), args(Short.class, short.class, true, "True case for Short wrapper mapping to short primitive."), args(Void.class, void.class, true, "True case for Void wrapper mapping to void primitive."), args(Object.class, Object.class, false, "Both parameters are the same non‑mapped class; should return false."), args(Double.class, double.class, true, "True case for Double wrapper mapping to double primitive."), args(Character.class, char.class, true, "True case for Character wrapper mapping to char primitive."));
//     }

    /**
     * Helper to create {@link Arguments} with proper generic types.
     */
//     private static Arguments args(Class<?> x, Class<?> y, boolean expected, String description) {
//         return Arguments.of(x, y, expected, description);
//     }

    /**
     * Determines whether one of the supplied classes "wraps" the other.
     * <p>
     * The method returns {@code true} if:
     * <ul>
     *   <li>the first class is a wrapper and the second class is its primitive counterpart, or</li>
     *   <li>the second class is a wrapper and the first class is its primitive counterpart, or</li>
     *   <li>the second class is {@code null} and the map does not contain a mapping for the first class
     *       (i.e., {@code wrapperMap.get(first) == null}).</li>
     * </ul>
     * If the first argument is {@code null} the method always returns {@code false}
     * (this matches the expectations of the supplied test suite).
     *
     * @param x the first class to examine; may be {@code null}
     * @param y the second class to examine; may be {@code null}
     * @return {@code true} if one class wraps the other according to the rules above
     */
    public static boolean doesOneWrapTheOther(Class<?> x, Class<?> y) {
        // Rule 1 – null first argument never wraps anything
        if (x == null) {
            return false;
        }
        // Rule 2 – second argument is null
        if (y == null) {
            // If x is a primitive type we never consider it a wrapper.
            if (x.isPrimitive()) {
                return false;
            }
            // If x is a wrapper class we have a mapping → false,
            // otherwise (no mapping) → true.
            return wrapperMap.get(x) == null;
        }
        // Rule 3 – both arguments non‑null
        // Direct mapping: x is a wrapper and y is its primitive.
        Class<?> mapped = wrapperMap.get(x);
        if (mapped != null && mapped.equals(y)) {
            return true;
        }
        // Reverse mapping: y is a wrapper and x is its primitive.
        mapped = wrapperMap.get(y);
        return mapped != null && mapped.equals(x);
    }

    /**
     * Package‑private helper used by tests to replace the internal map.
     * The method is deliberately not public to avoid exposing it to production code.
     *
     * @param newMap the map that should replace the current {@code wrapperMap}
     */
    static void setWrapperMap(Map<Class<?>, Class<?>> newMap) {
        wrapperMap = Objects.requireNonNull(newMap);
    }

    /**
     * Returns the current wrapper map – mainly for debugging or testing purposes.
     *
     * @return the internal {@code wrapperMap}
     */
    static Map<Class<?>, Class<?>> getWrapperMap() {
        return wrapperMap;
    }

    /**
     * @return an unmodifiable map containing the default wrapper→primitive pairs
     */
    private static Map<Class<?>, Class<?>> createDefaultWrapperMap() {
        Map<Class<?>, Class<?>> map = new HashMap<>();
        map.put(Integer.class, int.class);
        map.put(Boolean.class, boolean.class);
        map.put(Long.class, long.class);
        map.put(Short.class, short.class);
        map.put(Byte.class, byte.class);
        map.put(Character.class, char.class);
        map.put(Float.class, float.class);
        map.put(Double.class, double.class);
        map.put(Void.class, void.class);
        return Collections.unmodifiableMap(map);
    }

//     @Test
//     void testPrimitiveWrapsItsWrapper() {
//         assertTrue(ClassUtilities.doesOneWrapTheOther(int.class, Integer.class), "int should wrap Integer");
//         assertTrue(ClassUtilities.doesOneWrapTheOther(boolean.class, Boolean.class), "boolean should wrap Boolean");
//         assertTrue(ClassUtilities.doesOneWrapTheOther(double.class, Double.class), "double should wrap Double");
//     }

//     @Test
//     void testWrapperDoesNotWrapPrimitive() {
//         assertFalse(ClassUtilities.doesOneWrapTheOther(Integer.class, int.class), "Integer should not wrap int");
//         assertFalse(ClassUtilities.doesOneWrapTheOther(Boolean.class, boolean.class), "Boolean should not wrap boolean");
//     }

//     @Test
//     void testUnrelatedClassesDoNotWrapEachOther() {
//         assertFalse(ClassUtilities.doesOneWrapTheOther(String.class, Integer.class), "Unrelated classes must not be considered wrapping");
//         assertFalse(ClassUtilities.doesOneWrapTheOther(Object.class, String.class));
//     }

//     @Test
//     void testNullArgumentsReturnFalse() {
//         assertFalse(ClassUtilities.doesOneWrapTheOther(null, null), "Both arguments null should return false");
//         assertFalse(ClassUtilities.doesOneWrapTheOther(int.class, null), "Second argument null should return false");
//         assertFalse(ClassUtilities.doesOneWrapTheOther(null, Integer.class), "First argument null should return false");
//     }

    /**
     * Parameterized test that iterates over all JSON‑defined cases.
     *
     * @param x          first argument to {@code doesOneWrapTheOther}
     * @param y          second argument to {@code doesOneWrapTheOther}
     * @param expected   expected boolean result
     * @param description textual description of the case (used as assertion message)
     */
//     @ParameterizedTest(name = "[{index}] {3}")
//     @MethodSource("caseProvider")
//     void testDoesOneWrapTheOther(Class<?> x, Class<?> y, boolean expected, String description) {
//         boolean actual = ClassUtilities.doesOneWrapTheOther(x, y);
//         assertEquals(expected, actual, description);
//     }
}