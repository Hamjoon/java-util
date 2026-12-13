package com.cedarsoftware.util;

import java.util.Set;
import java.util.stream.Stream;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(MockitoExtension.class)
class ClassUtilities_isPrimitive_Test {

    private static Stream<Arguments> primitiveClasses() {
        return Stream.of(
                Arguments.of(boolean.class),
                Arguments.of(byte.class),
                Arguments.of(char.class),
                Arguments.of(short.class),
                Arguments.of(int.class),
                Arguments.of(long.class),
                Arguments.of(float.class),
                Arguments.of(double.class),
                Arguments.of(void.class));
    }

    private static Stream<Arguments> wrapperClasses() {
        return Stream.of(
                Arguments.of(Boolean.class),
                Arguments.of(Byte.class),
                Arguments.of(Character.class),
                Arguments.of(Short.class),
                Arguments.of(Integer.class),
                Arguments.of(Long.class),
                Arguments.of(Float.class),
                Arguments.of(Double.class),
                Arguments.of(Void.class));
    }

    private static Stream<Arguments> nonPrimitiveClasses() {
        return Stream.of(
                Arguments.of(String.class),
                Arguments.of(Object.class),
                Arguments.of(java.util.ArrayList.class),
                Arguments.of(java.util.HashMap.class),
                Arguments.of(java.time.LocalDate.class));
    }

    @ParameterizedTest
    @MethodSource("primitiveClasses")
    void testIsPrimitive_WithPrimitiveTypes(Class<?> primitiveClass) {
        assertTrue(ClassUtilities.isPrimitive(primitiveClass),
                () -> "Expected primitive class " + primitiveClass.getName() + " to be recognized as primitive");
    }

    @ParameterizedTest
    @MethodSource("wrapperClasses")
    void testIsPrimitive_WithWrapperTypes(Class<?> wrapperClass) {
        assertFalse(ClassUtilities.isPrimitive(wrapperClass),
                () -> "Wrapper class " + wrapperClass.getName() + " should not be recognized as primitive");
    }

    @ParameterizedTest
    @MethodSource("nonPrimitiveClasses")
    void testIsPrimitive_WithNonPrimitiveClasses(Class<?> nonPrimitiveClass) {
        assertFalse(ClassUtilities.isPrimitive(nonPrimitiveClass),
                () -> "Class " + nonPrimitiveClass.getName() + " should not be recognized as primitive");
    }

    @Test
    void testIsPrimitive_NullArgument() {
        assertThrows(NullPointerException.class, () -> ClassUtilities.isPrimitive(null));
    }

    @Test
    void testIsPrimitive_WithAddedToPrimsSet() throws Exception {
        // Access the internal prims set of ClassUtilities via reflection
        java.lang.reflect.Field primsField = ClassUtilities.class.getDeclaredField("prims");
        primsField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Set<Class<?>> primsSet = (Set<Class<?>>) primsField.get(null);

        assertFalse(primsSet.contains(String.class), "String should not already be in prims set");
        try {
            primsSet.add(String.class);
            assertTrue(ClassUtilities.isPrimitive(String.class),
                    "String should be recognized as primitive after being added to prims set");
            assertFalse(ClassUtilities.isPrimitive(Integer.class),
                    "Integer should not be recognized as primitive when not added to prims set");
        } finally {
            primsSet.remove(String.class);
        }
    }
}