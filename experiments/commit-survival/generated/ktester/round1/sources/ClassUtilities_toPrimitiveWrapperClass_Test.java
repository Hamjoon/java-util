package com.cedarsoftware.util;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import java.lang.reflect.Field;
import java.util.*;
import java.util.stream.Stream;
import org.junit.jupiter.params.provider.Arguments;

class ClassUtilities_toPrimitiveWrapperClass_Test {

    @AfterEach
    void teardownAfterEach() {
        // Ensure map is cleared after each test to avoid cross‑test contamination.
        getPrimitiveToWrapperMap().clear();
    }

    /**
     * Clears the map and (optionally) populates it with the supplied entries.
     */
    private static void resetPrimitiveMap(Map.Entry<Class<?>, Class<?>>... entries) {
        Map<Class<?>, Class<?>> map = getPrimitiveToWrapperMap();
        map.clear();
        for (Map.Entry<Class<?>, Class<?>> e : entries) {
            map.put(e.getKey(), e.getValue());
        }
    }

    /**
     * Convenience factory for map entries.
     */
    private static Map.Entry<Class<?>, Class<?>> entry(Class<?> primitive, Class<?> wrapper) {
        return new AbstractMap.SimpleImmutableEntry<>(primitive, wrapper);
    }

    /**
     * Data provider for {@link #testPrimitiveWithMappingPresent(Class, Class)}.
     */
    private static Stream<Arguments> primitiveWithMappingProvider() {
        return Stream.of(Arguments.of(int.class, Integer.class), Arguments.of(double.class, Double.class));
    }

    /**
     * Data provider for {@link #testPrimitiveWithoutMappingThrows(Class)}.
     */
    private static Stream<Arguments> primitiveWithoutMappingProvider() {
        return Stream.of(Arguments.of(boolean.class), Arguments.of(char.class));
    }

    /**
     * Verify that primitive types are converted to their corresponding wrapper classes.
     */
    @Test
    @DisplayName("Primitive classes are mapped to their wrapper equivalents")
    void testPrimitiveToWrapperMapping() {
        // Populate the map with the standard Java primitive‑wrapper pairs.
        resetPrimitiveMap(entry(boolean.class, Boolean.class), entry(byte.class, Byte.class), entry(char.class, Character.class), entry(short.class, Short.class), entry(int.class, Integer.class), entry(long.class, Long.class), entry(float.class, Float.class), entry(double.class, Double.class), entry(void.class, Void.class));
        Object[][] data = { { boolean.class, Boolean.class }, { byte.class, Byte.class }, { char.class, Character.class }, { short.class, Short.class }, { int.class, Integer.class }, { long.class, Long.class }, { float.class, Float.class }, { double.class, Double.class }, { void.class, Void.class } };
        for (Object[] pair : data) {
            Class<?> primitive = (Class<?>) pair[0];
            Class<?> expectedWrapper = (Class<?>) pair[1];
            assertEquals(expectedWrapper, ClassUtilities.toPrimitiveWrapperClass(primitive), () -> "Expected wrapper for " + primitive.getName());
        }
    }

    /**
     * Verify that non‑primitive classes are returned unchanged.
     */
    @Test
    @DisplayName("Non‑primitive classes are returned unchanged")
    void testNonPrimitiveReturnsSameClass() {
        Class<?>[] nonPrimitives = { String.class, Object.class, // wrapper class – not primitive
        Integer.class, ClassUtilities.class, java.util.List.class };
        for (Class<?> clazz : nonPrimitives) {
            assertSame(clazz, ClassUtilities.toPrimitiveWrapperClass(clazz), () -> "Non‑primitive class " + clazz.getName() + " should be returned unchanged");
        }
    }

    /**
     * Verify that a {@code null} argument results in a {@link NullPointerException}.
     */
    @Test
    @DisplayName("Null argument throws NullPointerException")
    void testNullArgumentThrowsNPE() {
        // The method dereferences the argument before any map access, so NPE is expected.
        assertThrows(NullPointerException.class, () -> ClassUtilities.toPrimitiveWrapperClass(null), "Calling toPrimitiveWrapperClass(null) should throw NullPointerException");
    }

    /**
     * Returns the private static {@code primitiveToWrapper} map using reflection.
     */
    @SuppressWarnings("unchecked")
    private static Map<Class<?>, Class<?>> getPrimitiveToWrapperMap() {
        try {
            Field field = ClassUtilities.class.getDeclaredField("primitiveToWrapper");
            field.setAccessible(true);
            return (Map<Class<?>, Class<?>>) field.get(null);
        } catch (ReflectiveOperationException e) {
            throw new RuntimeException("Unable to access primitiveToWrapper map", e);
        }
    }

    /**
     * Group: Non‑primitive input.
     * The method should return the supplied class unchanged.
     */
    @Test
    @DisplayName("Non‑primitive input returns the same class")
    void testNonPrimitiveInput() {
        // No need to touch the map – the method returns early for non‑primitives.
        Class<?>[] inputs = { String.class, Object.class, // wrapper, not primitive
        Integer.class, ClassUtilities.class, java.util.List.class };
        for (Class<?> clazz : inputs) {
            assertSame(clazz, ClassUtilities.toPrimitiveWrapperClass(clazz), () -> "Expected unchanged class for non‑primitive: " + clazz.getName());
        }
    }

    /**
     * Group: Primitive with mapping present.
     * Populate the map only with the entries required for this test.
     */
    @ParameterizedTest(name = "{index} => primitive={0}, expected={1}")
    @MethodSource("primitiveWithMappingProvider")
    @DisplayName("Primitive types that have a mapping should return their wrapper")
    void testPrimitiveWithMappingPresent(Class<?> primitive, Class<?> expectedWrapper) {
        // Set up map containing only the current primitive → wrapper pair.
        resetPrimitiveMap(entry(primitive, expectedWrapper));
        assertEquals(expectedWrapper, ClassUtilities.toPrimitiveWrapperClass(primitive), () -> "Wrapper for " + primitive.getName() + " should be " + expectedWrapper.getName());
    }

    /**
     * Group: Primitive without mapping (exception path).
     * Ensure the map does NOT contain the primitive, then verify an
     * {@link IllegalArgumentException} is thrown with a message that mentions the primitive name.
     */
    @ParameterizedTest(name = "{index} => primitive={0}")
    @MethodSource("primitiveWithoutMappingProvider")
    @DisplayName("Primitive without mapping throws IllegalArgumentException")
    void testPrimitiveWithoutMappingThrows(Class<?> primitive) {
        // Empty map – no entry for the supplied primitive.
        resetPrimitiveMap();
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> ClassUtilities.toPrimitiveWrapperClass(primitive), () -> "Expected IllegalArgumentException for missing mapping of " + primitive.getName());
        assertTrue(ex.getMessage().contains(primitive.getName()), "Exception message should contain the primitive name");
    }

    /**
     * Group: Additional primitive mappings present.
     * Populate the map with a full set of primitive‑wrapper pairs and verify each conversion.
     */
    @Test
    @DisplayName("All additional primitive mappings return correct wrappers")
    void testAdditionalPrimitiveMappingsPresent() {
        // Populate the map with the complete set used in this test.
        resetPrimitiveMap(entry(long.class, Long.class), entry(float.class, Float.class), entry(short.class, Short.class), entry(byte.class, Byte.class));
        Object[][] data = { { long.class, Long.class }, { float.class, Float.class }, { short.class, Short.class }, { byte.class, Byte.class } };
        for (Object[] pair : data) {
            Class<?> primitive = (Class<?>) pair[0];
            Class<?> expected = (Class<?>) pair[1];
            assertEquals(expected, ClassUtilities.toPrimitiveWrapperClass(primitive), () -> "Expected wrapper for " + primitive.getName());
        }
    }
}