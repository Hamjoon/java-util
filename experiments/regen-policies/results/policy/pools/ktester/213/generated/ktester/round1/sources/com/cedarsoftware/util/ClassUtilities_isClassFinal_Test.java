package com.cedarsoftware.util;

import org.junit.jupiter.api.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.stream.Stream;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.*;
import java.time.DayOfWeek;
import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(MockitoExtension.class)
class ClassUtilities_isClassFinal_Test {

    // -----------------------------------------------------------------
    static final class FinalClass {
    }

    static class NonFinalClass {
    }

    static abstract class AbstractClass {
    }

    // -----------------------------------------------------------------
    interface TestInterface {
    }

//     private static Stream<Arguments> classFinalProvider() {
//         return Stream.of(// String is a final class
//         Arguments.of(String.class, true), // ArrayList is not final
//         Arguments.of(ArrayList.class, false), // List is an interface (never final)
//         Arguments.of(List.class, false), // DayOfWeek is an enum (implicitly final)
//         Arguments.of(DayOfWeek.class, true), // Integer wrapper class is final
//         Arguments.of(Integer.class, true), // Object is concrete and non‑final
//         Arguments.of(Object.class, false), // AbstractList is abstract, not final
//         Arguments.of(AbstractList.class, false), // Collections is a public final utility class
//         Arguments.of(Collections.class, true), // Deprecated is an annotation type (an interface)
//         Arguments.of(Deprecated.class, false), // Primitive int – no FINAL modifier
//         Arguments.of(int.class, false), // String array – array classes are implicitly final
//         Arguments.of(String[].class, true), // Primitive int array – also implicitly final
//         Arguments.of(int[].class, true), // Map.Entry is a nested interface
//         Arguments.of(Map.Entry.class, false), // Additional sanity checks from the original framework
//         Arguments.of(FinalClass.class, true), Arguments.of(NonFinalClass.class, false), Arguments.of(TestInterface.class, false), Arguments.of(SampleEnum.class, true), Arguments.of(AbstractClass.class, false));
//     }

    // -----------------------------------------------------------------
    @ParameterizedTest(name = "{index}: isClassFinal({0}) == {1}")
    @MethodSource("classFinalProvider")
    void testIsClassFinal(Class<?> clazz, boolean expected) {
        assertEquals(expected, ClassUtilities.isClassFinal(clazz), () -> "Unexpected final status for class: " + clazz);
    }

    // -----------------------------------------------------------------
    @Test
    void testIsClassFinal_NullArgument() {
        assertThrows(NullPointerException.class, () -> ClassUtilities.isClassFinal(null), "Calling isClassFinal with null should throw NPE");
    }
}