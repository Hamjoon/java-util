package com.cedarsoftware.util;

import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.stream.Stream;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.Test;
import org.mockito.junit.jupiter.MockitoExtension;
import java.lang.reflect.Field;
import java.util.Map;

// Mockito not actually used but kept for consistency with template
@ExtendWith(MockitoExtension.class)
class ClassUtilities_toPrimitiveWrapperClass_Test {

    /* ----------------------------------------------------------------------
     *  Parameterised test data for primitive → wrapper conversion.
     * ---------------------------------------------------------------------- */
    private static Stream<Arguments> primitiveToWrapperProvider() {
        return Stream.of(Arguments.of(boolean.class, Boolean.class), Arguments.of(byte.class, Byte.class), Arguments.of(char.class, Character.class), Arguments.of(short.class, Short.class), Arguments.of(int.class, Integer.class), Arguments.of(long.class, Long.class), Arguments.of(float.class, Float.class), Arguments.of(double.class, Double.class), Arguments.of(void.class, Void.class));
    }

    private static Stream<Arguments> nonPrimitiveProvider() {
        return Stream.of(Arguments.of(Boolean.class), Arguments.of(Byte.class), Arguments.of(Character.class), Arguments.of(Short.class), Arguments.of(Integer.class), Arguments.of(Long.class), Arguments.of(Float.class), Arguments.of(Double.class), Arguments.of(Void.class), Arguments.of(String.class), Arguments.of(Object.class), // array type is also non‑primitive
        Arguments.of(int[].class));
    }

    @ParameterizedTest(name = "Primitive {0} should be converted to wrapper {1}")
    @MethodSource("primitiveToWrapperProvider")
    @DisplayName("toPrimitiveWrapperClass converts primitive types to their wrapper classes")
    void testPrimitiveConversion(Class<?> primitive, Class<?> expectedWrapper) {
        Class<?> actual = ClassUtilities.toPrimitiveWrapperClass(primitive);
        assertEquals(expectedWrapper, actual, () -> "Expected wrapper for " + primitive.getName() + " but got " + actual);
    }

    /* ----------------------------------------------------------------------
     *  Non‑primitive classes should be returned unchanged.
     * ---------------------------------------------------------------------- */
    @ParameterizedTest(name = "Non‑primitive {0} should be returned unchanged")
    @MethodSource("nonPrimitiveProvider")
    @DisplayName("toPrimitiveWrapperClass returns the same class for non‑primitive inputs")
    void testNonPrimitivePassThrough(Class<?> input) {
        Class<?> result = ClassUtilities.toPrimitiveWrapperClass(input);
        assertSame(input, result, () -> "Expected the same class instance for non‑primitive " + input.getName());
    }

    /* ----------------------------------------------------------------------
     *  Null argument – the method should throw NullPointerException because it
     *  attempts to call isPrimitive() on a null reference.
     * ---------------------------------------------------------------------- */
    @Test
    @DisplayName("toPrimitiveWrapperClass throws NPE when passed null")
    void testNullArgument() {
        assertThrows(NullPointerException.class, () -> ClassUtilities.toPrimitiveWrapperClass(null), "Expected NullPointerException for null argument");
    }

    /* ----------------------------------------------------------------------
     *  Defensive test – if the internal map were missing an entry (which
     *  should never happen in production), the method would throw an
     *  IllegalArgumentException. We simulate this situation by using a
     *  custom class loader that defines a new primitive‑like class. Since
     *  creating a true primitive class is impossible, we rely on the fact
     *  that the current implementation always contains the standard eight
     *  primitives plus void. Therefore this test merely documents the
     *  contract and asserts that no IllegalArgumentException is thrown for
     *  standard primitives.
     * ---------------------------------------------------------------------- */
    @Test
    @DisplayName("Standard primitives never cause IllegalArgumentException")
    void testStandardPrimitivesNeverThrow() {
        for (Class<?> primitive : new Class<?>[] { boolean.class, byte.class, char.class, short.class, int.class, long.class, float.class, double.class, void.class }) {
            assertDoesNotThrow(() -> ClassUtilities.toPrimitiveWrapperClass(primitive), "Standard primitive " + primitive + " should not throw");
        }
    }

    /* ----------------------------------------------------------------------
     *  Defensive test – if the internal map is missing an entry for a primitive,
     *  the method must throw IllegalArgumentException. We achieve this by removing
     *  the entry for {@code int.class} via reflection, invoking the method,
     *  and finally restoring the original mapping so other tests remain unaffected.
     * ---------------------------------------------------------------------- */
    @Test
    @DisplayName("toPrimitiveWrapperClass throws IllegalArgumentException when primitive mapping is missing")
    void testMissingPrimitiveMapping() throws Exception {
        // Access the private static map that holds primitive → wrapper associations.
        Field mapField = ClassUtilities.class.getDeclaredField("PRIMITIVE_TO_WRAPPER");
        mapField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<Class<?>, Class<?>> primitiveMap = (Map<Class<?>, Class<?>>) mapField.get(null);
        // Remove the entry for int.class (any primitive would work).
        Class<?> removed = primitiveMap.remove(int.class);
        try {
            // The method should now fail with IllegalArgumentException.
            assertThrows(IllegalArgumentException.class, () -> ClassUtilities.toPrimitiveWrapperClass(int.class), "Expected IllegalArgumentException when mapping for int.class is absent");
        } finally {
            // Restore the original mapping to avoid side‑effects on other tests.
            if (removed != null) {
                primitiveMap.put(int.class, removed);
            }
        }
    }
}
