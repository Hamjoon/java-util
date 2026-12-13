package com.cedarsoftware.util;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.stream.Stream;
import static org.junit.jupiter.params.provider.Arguments.arguments;

@ExtendWith(MockitoExtension.class)
class ClassUtilities_isClassFinal_Test {

    /**
     * A user‑defined final class used for verification.
     */
    static final class MyFinalClass {
    }

    /**
     * A regular (non‑final) class used for verification.
     */
    static class MyNonFinalClass {
    }

    /**
     * Supplies all non‑null class/value pairs from the JSON test cases.
     *
     * @return a stream of {@link Arguments} containing a {@link Class} and the
     *         expected boolean result.
     */
    static Stream<Arguments> provideNonNullClasses() {
        return Stream.of(// Standard library final class
        arguments(String.class, true), // Regular non‑final class
        arguments(java.util.ArrayList.class, false), // Interface (implicitly abstract, never final)
        arguments(java.util.List.class, false), // Primitive type (no modifiers)
        arguments(int.class, false), // Enum type – enums are implicitly final
        arguments(java.time.DayOfWeek.class, true), // Wrapper class – declared final
        arguments(Integer.class, true), // Utility class – declared final
        arguments(Math.class, true), // Record (treated as final)
        arguments(java.time.LocalDate.class, true), // Collections utility class – final
        arguments(java.util.Collections.class, true), // Non‑final concurrent map implementation
        arguments(java.util.concurrent.ConcurrentHashMap.class, false), // Void class – final
        arguments(Void.class, true), // Primitive array – not final
        arguments(int[].class, false), // Reference‑type array – not final
        arguments(String[].class, false), // Annotation type – annotations are interfaces
        arguments(java.lang.annotation.Retention.class, false));
    }

    /**
     * Supplies a single {@code null} argument to verify exception handling.
     *
     * @return a stream containing a single {@code null} {@link Class}.
     */
    static Stream<Arguments> provideNullClass() {
        return Stream.of(arguments((Class<?>) null));
    }

    @Test
    void shouldReturnTrueForStandardLibraryFinalClass() {
        // java.lang.String is declared as final
        assertTrue(ClassUtilities.isClassFinal(String.class), "String.class should be reported as final");
    }

    @Test
    void shouldReturnTrueForCustomFinalClass() {
        assertTrue(ClassUtilities.isClassFinal(MyFinalClass.class), "MyFinalClass should be reported as final");
    }

    @Test
    void shouldReturnFalseForNonFinalClass() {
        assertFalse(ClassUtilities.isClassFinal(MyNonFinalClass.class), "MyNonFinalClass should not be reported as final");
    }

    @Test
    void shouldReturnFalseForInterface() {
        // Interfaces are implicitly abstract, never final
        assertFalse(ClassUtilities.isClassFinal(Runnable.class), "Runnable (an interface) should not be reported as final");
    }

    @Test
    void shouldReturnFalseForArrayClass() {
        // Array classes are not final
        assertFalse(ClassUtilities.isClassFinal(int[].class), "Array class should not be reported as final");
    }

    @Test
    void shouldReturnFalseForPrimitiveTypeClass() {
        // Primitive type classes have no modifiers
        assertFalse(ClassUtilities.isClassFinal(int.class), "Primitive type class should not be reported as final");
    }

    @Test
    void shouldThrowNullPointerExceptionWhenClassIsNull() {
        assertThrows(NullPointerException.class, () -> ClassUtilities.isClassFinal(null), "Calling isClassFinal with null should throw NPE");
    }

    /**
     * Parameterized test for all non‑null inputs defined in the JSON test cases.
     *
     * @param clazz    the class to examine
     * @param expected the expected boolean result from {@code isClassFinal}
     */
    @ParameterizedTest(name = "{index}: isClassFinal({0}) = {1}")
    @MethodSource("provideNonNullClasses")
    void shouldDetermineIfClassIsFinal(Class<?> clazz, boolean expected) {
        assertEquals(expected, ClassUtilities.isClassFinal(clazz), () -> "Expected isClassFinal(" + clazz + ") to be " + expected);
    }

    /**
     * Parameterized test that verifies a {@link NullPointerException} is thrown
     * when the supplied class reference is {@code null}.
     *
     * @param clazz the null reference (always {@code null})
     */
    @ParameterizedTest(name = "{index}: isClassFinal(null) throws NPE")
    @MethodSource("provideNullClass")
    void shouldThrowNPEWhenClassIsNullParameterized(Class<?> clazz) {
        assertThrows(NullPointerException.class, () -> ClassUtilities.isClassFinal(clazz), "Calling isClassFinal with null should throw NPE");
    }
}
