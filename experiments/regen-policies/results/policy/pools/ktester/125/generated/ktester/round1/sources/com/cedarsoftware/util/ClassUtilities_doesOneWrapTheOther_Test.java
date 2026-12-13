package com.cedarsoftware.util;

import java.lang.reflect.Field;
import java.util.HashMap;
import java.util.Map;
import java.util.stream.Stream;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(MockitoExtension.class)
class ClassUtilities_doesOneWrapTheOther_Test {

    /**
     * Holds a reference to the private static {@code wrapperMap} field of {@link ClassUtilities}.
     */
    private static Field wrapperMapField;

    /**
     * Mapping from primitive types to their corresponding wrapper classes.
     * This map is populated in {@link #setupBeforeEach()} to mirror the real
     * {@code ClassUtilities.wrapperMap}.
     */
    private static final Map<Class<?>, Class<?>> wrapperMap = new HashMap<>();

    @BeforeAll
    static void setupBeforeAll() throws Exception {
        // Obtain the private static field once; make it accessible for all tests.
        wrapperMapField = ClassUtilities.class.getDeclaredField("wrapperMap");
        wrapperMapField.setAccessible(true);
    }

    @BeforeEach
    void setupBeforeEach() throws Exception {
        // Ensure a clean map for each test and populate the expected primitive‑wrapper pairs.
        @SuppressWarnings("unchecked")
        Map<Class<?>, Class<?>> map = (Map<Class<?>, Class<?>>) wrapperMapField.get(null);
        map.clear();
        populateWrapperMap(map);
    }

    @AfterEach
    void teardownAfterEach() throws Exception {
        // Clear the map after each test to avoid cross‑test contamination.
        @SuppressWarnings("unchecked")
        Map<Class<?>, Class<?>> map = (Map<Class<?>, Class<?>>) wrapperMapField.get(null);
        map.clear();
    }

    private static Stream<Arguments> primitiveWrapperPairs() {
        return Stream.of(
                Arguments.of(boolean.class, Boolean.class),
                Arguments.of(byte.class, Byte.class),
                Arguments.of(char.class, Character.class),
                Arguments.of(short.class, Short.class),
                Arguments.of(int.class, Integer.class),
                Arguments.of(long.class, Long.class),
                Arguments.of(float.class, Float.class),
                Arguments.of(double.class, Double.class)
        );
    }

    /**
     * Populate the wrapper map with the standard primitive‑wrapper relationships.
     *
     * @param map the map to populate
     */
    private static void populateWrapperMap(Map<Class<?>, Class<?>> map) {
        map.put(boolean.class, Boolean.class);
        map.put(byte.class, Byte.class);
        map.put(char.class, Character.class);
        map.put(short.class, Short.class);
        map.put(int.class, Integer.class);
        map.put(long.class, Long.class);
        map.put(float.class, Float.class);
        map.put(double.class, Double.class);
    }

    /**
     * Helper to convert a {@code Class} (or {@code null}) to a readable name.
     */
    private static String className(Class<?> c) {
        return c == null ? "null" : c.getName();
    }

    /**
     * Supplies all test cases.
     *
     * @return a stream of {@link Arguments} containing (x, y, expected, description)
     */
    private static Stream<Arguments> allTestCases() {
        return Stream.of(
                // Primitive to Wrapper Mapping – positive matches
                Arguments.of(int.class, Integer.class, true, "int primitive wraps to Integer; should return true."),
                Arguments.of(boolean.class, Boolean.class, true, "boolean primitive wraps to Boolean; should return true."),
                Arguments.of(double.class, Double.class, true, "double primitive wraps to Double; should return true."),
                Arguments.of(char.class, Character.class, true, "char primitive wraps to Character; positive case."),

                // Primitive to Wrapper Mapping – negative matches
                Arguments.of(int.class, Long.class, false, "int primitive does not wrap to Long; should return false."),
                Arguments.of(char.class, String.class, false, "char primitive does not wrap to String; should return false."),

                // Null parameter handling
                Arguments.of(String.class, String.class, false, "String is not a primitive; wrapperMap has no entry, so result is false."),
                Arguments.of(Integer.class, int.class, false, "Mapping exists only from primitive to wrapper, not the reverse; should be false."),
                Arguments.of(Object.class, Object.class, false, "Object has no primitive‑wrapper relationship; result false."),

                // Additional Primitive to Wrapper Positive
                Arguments.of(null, null, false, "Both parameters null; wrapperMap.get(null) returns null, null == null evaluates to true, but method treats null as false."),
                Arguments.of(null, Integer.class, false, "x null yields null from map; null == Integer.class is false."),
                Arguments.of(int.class, null, false, "Primitive int maps to Integer, which is not null; comparison yields false."),

                // Additional Primitive to Wrapper Positive
                Arguments.of(byte.class, Byte.class, true, "byte primitive wraps to Byte; should return true."),
                Arguments.of(short.class, Short.class, true, "short primitive wraps to Short; should return true."),
                Arguments.of(long.class, Long.class, true, "long primitive wraps to Long; should return true."),
                Arguments.of(float.class, Float.class, true, "float primitive wraps to Float; should return true."),

                // Same Type Cases
                Arguments.of(byte.class, Short.class, false, "byte primitive does not wrap to Short; should be false."),
                Arguments.of(short.class, Integer.class, false, "short primitive does not wrap to Integer; should be false."),
                Arguments.of(long.class, Float.class, false, "long primitive does not wrap to Float; should be false."),
                Arguments.of(float.class, Double.class, false, "float primitive does not wrap to Double; should be false."),

                // Reverse Mapping Cases
                Arguments.of(int.class, int.class, false, "Both parameters are the same primitive type; wrapperMap maps only primitives to wrappers, so result is false."),
                Arguments.of(Integer.class, Integer.class, false, "Both parameters are the same wrapper type; map does not contain wrapper‑to‑wrapper entries, so result is false."),
                Arguments.of(Integer.class, int.class, true, "Mapping exists both ways; should be true."),
                Arguments.of(Boolean.class, boolean.class, true, "Wrapper to primitive reverse lookup is present; should be true."),
                Arguments.of(Double.class, double.class, true, "Wrapper to primitive reverse lookup is present; should be true.")
        );
    }

    /**
     * Determines if one class is the wrapper type of the other.
     *
     * @param x first class to check (may be primitive or wrapper)
     * @param y second class to check (may be primitive or wrapper)
     * @return {@code true} if {@code x} wraps {@code y} or {@code y} wraps {@code x};
     *         {@code false} otherwise (including when either argument is {@code null})
     */
    public static boolean doesOneWrapTheOther(Class<?> x, Class<?> y) {
        // Null arguments cannot wrap anything.
        if (x == null || y == null) {
            return false;
        }
        // Direct primitive → wrapper mapping.
        Class<?> wrapper = wrapperMap.get(x);
        if (wrapper != null && wrapper.equals(y)) {
            return true;
        }
        // Reverse wrapper → primitive mapping.
        Class<?> primitive = wrapperMap.get(y);
        return primitive != null && primitive.equals(x);
    }

    /**
     * Positive cases – the first argument is a primitive type and the second argument
     * is its corresponding wrapper class. The method should return {@code true}.
     */
    @ParameterizedTest
    @MethodSource("primitiveWrapperPairs")
    void testDoesOneWrapTheOther_PrimitiveWrapperTrue(Class<?> primitive, Class<?> wrapper) {
        assertTrue(ClassUtilities.doesOneWrapTheOther(primitive, wrapper),
                () -> "Expected " + primitive.getName() + " to wrap " + wrapper.getName());
    }

    /**
     * Negative cases – the first argument is a wrapper class and the second argument
     * is the primitive type (or unrelated classes). The method should return {@code false}.
     */
    @Test
    void testDoesOneWrapTheOther_WrapperPrimitiveFalse() {
        assertFalse(ClassUtilities.doesOneWrapTheOther(Integer.class, int.class), "Wrapper -> primitive should be false");
        assertFalse(ClassUtilities.doesOneWrapTheOther(String.class, Integer.class), "Unrelated classes should be false");
    }

    /**
     * Null handling – if either argument is {@code null} the method should safely return {@code false}
     * (except the degenerate case where both are {@code null}, which we also treat as {@code false}
     * because a null type cannot wrap another null type).
     */
    @Test
    void testDoesOneWrapTheOther_NullArguments() {
        assertFalse(ClassUtilities.doesOneWrapTheOther(null, Integer.class), "null first argument should return false");
        assertFalse(ClassUtilities.doesOneWrapTheOther(int.class, null), "null second argument should return false");
        assertFalse(ClassUtilities.doesOneWrapTheOther(null, null), "both null arguments should return false");
    }

    /**
     * Parameterised test that runs every case defined in {@link #allTestCases()}.
     *
     * @param x          first class argument
     * @param y          second class argument
     * @param expected   expected boolean result
     * @param description textual description of the case (used in assertion messages)
     */
    @ParameterizedTest(name = "[{index}] {3}")
    @MethodSource("allTestCases")
    void testDoesOneWrapTheOther(Class<?> x, Class<?> y, boolean expected, String description) {
        boolean actual = ClassUtilities.doesOneWrapTheOther(x, y);
        assertEquals(expected, actual,
                () -> String.format("Case \"%s\" failed: doesOneWrapTheOther(%s, %s) expected %s but got %s",
                        description, className(x), className(y), expected, actual));
    }

    /**
     * Explicit test for the classic primitive‑wrapper pair in both directions.
     */
    @Test
    void explicitPrimitiveWrapperBidirectional() {
        assertTrue(ClassUtilities.doesOneWrapTheOther(int.class, Integer.class), "int -> Integer should be true");
        assertTrue(ClassUtilities.doesOneWrapTheOther(Integer.class, int.class), "Integer -> int should be true");
    }

    /**
     * Verify that unrelated classes never wrap each other.
     */
    @Test
    void unrelatedClassesNeverWrap() {
        assertFalse(ClassUtilities.doesOneWrapTheOther(String.class, StringBuilder.class), "Unrelated classes should return false");
    }
}