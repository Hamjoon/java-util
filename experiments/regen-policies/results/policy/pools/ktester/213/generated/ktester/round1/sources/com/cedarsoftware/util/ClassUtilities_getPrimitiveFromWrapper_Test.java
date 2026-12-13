package com.cedarsoftware.util;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.stream.Stream;
import static org.junit.jupiter.api.Assertions.*;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class ClassUtilities_getPrimitiveFromWrapper_Test {

    private static Stream<Arguments> wrapperToPrimitiveProvider() {
        return Stream.of(Arguments.of(Boolean.class, boolean.class), Arguments.of(Byte.class, byte.class), Arguments.of(Character.class, char.class), Arguments.of(Short.class, short.class), Arguments.of(Integer.class, int.class), Arguments.of(Long.class, long.class), Arguments.of(Float.class, float.class), Arguments.of(Double.class, double.class), Arguments.of(Void.class, void.class));
    }

    private static Stream<Arguments> nonWrapperProvider() {
        return Stream.of(Arguments.of(String.class), Arguments.of(Object.class), Arguments.of(int[].class), Arguments.of(java.util.List.class), Arguments.of(java.time.LocalDate.class), Arguments.of(java.util.Map.class), Arguments.of(java.math.BigDecimal.class));
    }

    /**
     * Provides a mixed collection of classes that are **not** wrapper types.
     * This includes regular objects, primitive classes, and array types.
     */
    private static Stream<Arguments> nullResultProvider() {
        return Stream.of(// Non‑wrapper reference types
        Arguments.of(String.class), Arguments.of(Object.class), Arguments.of(java.util.List.class), Arguments.of(java.time.LocalDate.class), Arguments.of(java.util.Map.class), Arguments.of(java.math.BigDecimal.class), // Primitive types (should not be keys in the map)
        Arguments.of(int.class), Arguments.of(boolean.class), Arguments.of(double.class), // Array types (both wrapper and primitive arrays)
        Arguments.of(Boolean[].class), Arguments.of(Integer[].class), Arguments.of(int[].class));
    }

    /**
     * Verify that each known wrapper class maps to its corresponding primitive type.
     */
    @ParameterizedTest
    @MethodSource("wrapperToPrimitiveProvider")
    void testWrapperToPrimitive(Class<?> wrapper, Class<?> expectedPrimitive) {
        Class<?> actual = ClassUtilities.getPrimitiveFromWrapper(wrapper);
        assertEquals(expectedPrimitive, actual, () -> "Wrapper " + wrapper.getName() + " should map to primitive " + expectedPrimitive.getName());
    }

    /**
     * Verify that non‑wrapper classes return {@code null}.
     */
    @ParameterizedTest
    @MethodSource("nonWrapperProvider")
    void testNonWrapperReturnsNull(Class<?> nonWrapper) {
        assertNull(ClassUtilities.getPrimitiveFromWrapper(nonWrapper), () -> "Non‑wrapper class " + nonWrapper.getName() + " should return null");
    }

    /**
     * Verify that a {@code null} argument is rejected by the internal null‑check.
     */
    @Test
    void testNullArgumentThrowsException() {
        assertThrows(NullPointerException.class, () -> ClassUtilities.getPrimitiveFromWrapper(null), "Passing null should result in NullPointerException");
    }

    /**
     * Verify that classes which are not wrapper types (including primitives and arrays)
     * return {@code null}.
     */
    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("nullResultProvider")
    void testReturnsNullForNonWrapperOrPrimitiveOrArray(Class<?> input) {
        assertNull(ClassUtilities.getPrimitiveFromWrapper(input), () -> "Class " + input.getName() + " should return null");
    }

    /**
     * Verify that a {@code null} argument is rejected by the internal null‑check.
     * The contract specifies an {@link IllegalArgumentException} with a specific message.
     */
    @Test
    void testNullArgumentThrowsIllegalArgumentException() {
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> ClassUtilities.getPrimitiveFromWrapper(null), "Passing null should result in IllegalArgumentException");
        assertEquals("toType cannot be null", ex.getMessage(), "Exception message should match the contract");
    }
}
