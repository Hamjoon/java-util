package com.cedarsoftware.util;

import org.junit.jupiter.api.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.stream.Stream;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.provider.Arguments;
import org.mockito.junit.jupiter.MockitoExtension;
import java.lang.reflect.Field;
import java.util.Map;

@ExtendWith(MockitoExtension.class)
class ClassUtilities_toPrimitiveWrapperClass_Test {

    @BeforeEach
    void setupBeforeEach() {
        // Ensure the internal map is in its default state before each test.
        // (The test that removes an entry restores it in a finally block,
        //  but this defensive reset guarantees isolation.)
        restorePrimitiveToWrapperMap();
    }

    @AfterEach
    void teardownAfterEach() {
        // Clean up any modifications that might have been left behind.
        restorePrimitiveToWrapperMap();
    }

    private static Stream<Arguments> primitiveToWrapperProvider() {
        return Stream.of(Arguments.of(boolean.class, Boolean.class), Arguments.of(byte.class, Byte.class), Arguments.of(char.class, Character.class), Arguments.of(short.class, Short.class), Arguments.of(int.class, Integer.class), Arguments.of(long.class, Long.class), Arguments.of(float.class, Float.class), Arguments.of(double.class, Double.class), Arguments.of(void.class, Void.class));
    }

    private static Stream<Arguments> nonPrimitiveProvider() {
        return Stream.of(Arguments.of(String.class), Arguments.of(Object.class), Arguments.of(java.util.List.class), // wrapper, not primitive
        Arguments.of(Integer.class), Arguments.of(Boolean.class), // primitive array – not a primitive type
        Arguments.of(int[].class), // reference array
        Arguments.of(String[].class));
    }

    /**
     * Restores the original content of the {@code primitiveToWrapper} map.
     * This method is deliberately simple – it clears the map and re‑populates
     * the well‑known primitive‑wrapper pairs that the library expects.
     */
    private static void restorePrimitiveToWrapperMap() {
        Map<Class<?>, Class<?>> map = getPrimitiveToWrapperMap();
        map.clear();
        map.put(boolean.class, Boolean.class);
        map.put(byte.class, Byte.class);
        map.put(char.class, Character.class);
        map.put(short.class, Short.class);
        map.put(int.class, Integer.class);
        map.put(long.class, Long.class);
        map.put(float.class, Float.class);
        map.put(double.class, Double.class);
        map.put(void.class, Void.class);
    }

    @ParameterizedTest(name = "primitive {0} → wrapper {1}")
    @MethodSource("primitiveToWrapperProvider")
    void toPrimitiveWrapperClass_returnsWrapperForPrimitive(Class<?> primitive, Class<?> expectedWrapper) {
        // GIVEN a primitive class
        // WHEN we ask for its wrapper
        Class<?> actual = ClassUtilities.toPrimitiveWrapperClass(primitive);
        // THEN the expected wrapper class is returned
        assertEquals(expectedWrapper, actual, () -> "Expected wrapper for " + primitive.getName() + " to be " + expectedWrapper.getName());
    }

    @ParameterizedTest(name = "non‑primitive {0} is returned unchanged")
    @MethodSource("nonPrimitiveProvider")
    void toPrimitiveWrapperClass_returnsSameWhenNotPrimitive(Class<?> input) {
        // GIVEN a class that is not a primitive (or already a wrapper)
        // WHEN we invoke the method
        Class<?> result = ClassUtilities.toPrimitiveWrapperClass(input);
        // THEN the same class instance is returned
        assertSame(input, result, () -> "Expected the same class to be returned for non‑primitive input " + input.getName());
    }

    @Test
    void toPrimitiveWrapperClass_nullArgument_throwsNullPointerException() {
        assertThrows(NullPointerException.class, () -> ClassUtilities.toPrimitiveWrapperClass(null), "Calling with null should raise NullPointerException");
    }

    /**
     * Returns the internal {@code primitiveToWrapper} map via reflection.
     */
    @SuppressWarnings("unchecked")
    private static Map<Class<?>, Class<?>> getPrimitiveToWrapperMap() {
        try {
            Field field = ClassUtilities.class.getDeclaredField("primitiveToWrapper");
            field.setAccessible(true);
            return (Map<Class<?>, Class<?>>) field.get(null);
        } catch (ReflectiveOperationException e) {
            throw new IllegalStateException("Unable to access primitiveToWrapper map", e);
        }
    }

    @Test
    void toPrimitiveWrapperClass_voidReturnsVoidWrapper() {
        // void is a primitive; the default map contains a mapping to Void.class
        Class<?> result = ClassUtilities.toPrimitiveWrapperClass(void.class);
        assertEquals(Void.class, result, "void.class should map to Void.class");
    }

    @Test
    void toPrimitiveWrapperClass_voidWithoutMapping_throwsIllegalArgumentException() {
        // Remove the void entry from the internal map to simulate a missing mapping.
        Map<Class<?>, Class<?>> map = getPrimitiveToWrapperMap();
        Class<?> removed = map.remove(void.class);
        try {
            assertThrows(IllegalArgumentException.class, () -> ClassUtilities.toPrimitiveWrapperClass(void.class), "Expected IllegalArgumentException when void mapping is absent");
        } finally {
            // Restore the entry so that other tests are not affected.
            if (removed != null) {
                map.put(void.class, removed);
            }
        }
    }
}
