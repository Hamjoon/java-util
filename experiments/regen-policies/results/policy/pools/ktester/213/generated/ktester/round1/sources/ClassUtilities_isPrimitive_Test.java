package com.cedarsoftware.util;

import org.junit.jupiter.api.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.stream.Stream;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class ClassUtilities_isPrimitive_Test {

    private static Stream<Arguments> primitiveAndWrapperProvider() {
        return Stream.of(// primitives – expected true
        Arguments.of(int.class, true), Arguments.of(long.class, true), Arguments.of(boolean.class, true), Arguments.of(double.class, true), Arguments.of(float.class, true), Arguments.of(short.class, true), Arguments.of(byte.class, true), Arguments.of(char.class, true), // wrapper classes – expected true
        Arguments.of(Integer.class, true), Arguments.of(Long.class, true), Arguments.of(Boolean.class, true), Arguments.of(Double.class, true), Arguments.of(Float.class, true), Arguments.of(Short.class, true), Arguments.of(Byte.class, true), Arguments.of(Character.class, true), // non‑primitive / non‑wrapper – expected false
        Arguments.of(String.class, false), Arguments.of(Object.class, false), Arguments.of(java.util.List.class, false), // void is a primitive type but not treated as a "value" primitive here
        Arguments.of(void.class, false));
    }

    @ParameterizedTest
    @MethodSource("primitiveAndWrapperProvider")
    @DisplayName("ClassUtilities.isPrimitive returns correct boolean for primitives, wrappers and others")
    void testIsPrimitive(Class<?> input, boolean expected) {
        boolean actual = ClassUtilities.isPrimitive(input);
        assertEquals(expected, actual, () -> "isPrimitive(" + input + ") expected " + expected + " but got " + actual);
    }

    @Test
    @DisplayName("ClassUtilities.isPrimitive throws NPE for null argument")
    void testIsPrimitive_NullArgument() {
        assertThrows(NullPointerException.class, () -> ClassUtilities.isPrimitive(null), "Calling isPrimitive(null) should throw NullPointerException");
    }
}
