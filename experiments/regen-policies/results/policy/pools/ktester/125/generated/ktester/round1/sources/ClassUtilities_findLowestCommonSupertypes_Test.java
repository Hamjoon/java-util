package com.cedarsoftware.util;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.Set;
import java.util.HashSet;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class ClassUtilities_findLowestCommonSupertypes_Test {

    /**
     * Provides a stream of arguments: classA, classB and the expected lowest common
     * supertypes (as a {@link Set} of {@link Class} objects).
     */
    private static Stream<Arguments> normalCases() {
        return Stream.of(// Same concrete class – the class itself is the only lowest common supertype.
        Arguments.of(String.class, String.class, Set.of(String.class)), // Two List implementations share several supertypes.
        Arguments.of(java.util.ArrayList.class, java.util.LinkedList.class, Set.of(java.util.AbstractList.class, java.util.List.class, java.util.Collection.class, java.lang.Iterable.class, java.io.Serializable.class, java.lang.Cloneable.class)), // List vs Set – only collection‑related supertypes are common.
        Arguments.of(java.util.ArrayList.class, java.util.HashSet.class, Set.of(java.util.Collection.class, java.lang.Iterable.class, java.io.Serializable.class)), // Primitive wrapper classes share Number, Comparable and Serializable.
        Arguments.of(Integer.class, Double.class, Set.of(Number.class, Comparable.class, java.io.Serializable.class)), // Subclass / superclass relationship – the superclass is the lowest common supertype.
        Arguments.of(java.util.ArrayList.class, java.util.AbstractList.class, Set.of(java.util.AbstractList.class)), // Interface and implementing class – the interface is the lowest common supertype.
        Arguments.of(java.util.List.class, java.util.ArrayList.class, Set.of(java.util.List.class)), // Two Map implementations.
        Arguments.of(java.util.HashMap.class, java.util.TreeMap.class, Set.of(java.util.Map.class, java.io.Serializable.class, java.lang.Cloneable.class)), // Two Set implementations.
        Arguments.of(java.util.HashSet.class, java.util.TreeSet.class, Set.of(java.util.Set.class, java.io.Serializable.class, java.lang.Cloneable.class)), // No common supertype beyond Object – result should be empty.
        Arguments.of(Integer.class, Thread.class, Set.of()));
    }

    private static Stream<Arguments> illegalArgumentCases() {
        return Stream.of(// Primitive types
        Arguments.of(int.class, String.class), Arguments.of(String.class, boolean.class), Arguments.of(byte.class, short.class), // void type
        Arguments.of(void.class, Object.class), Arguments.of(Object.class, void.class), // Array types
        Arguments.of(String[].class, Object[].class), Arguments.of(int[].class, Object.class));
    }

    @Test
    @DisplayName("Common supertypes for Integer and Double")
    void testFindLowestCommonSupertypes_NumberAndInterfaces() {
        // Integer and Double share Number, Comparable, Serializable (and Object)
        Set<Class<?>> result = ClassUtilities.findLowestCommonSupertypes(Integer.class, Double.class);
        // The utility returns the *lowest* common supertypes, i.e. those that are not
        // super‑classes of another element in the result set.  Object is therefore
        // omitted because Number, Comparable and Serializable are lower in the hierarchy.
        Set<Class<?>> expected = Set.of(Number.class, Comparable.class, java.io.Serializable.class);
        assertEquals(expected, result, () -> "Expected lowest common supertypes to be " + expected + " but got " + result);
    }

    @Test
    @DisplayName("No common supertype other than Object returns empty set")
    void testFindLowestCommonSupertypes_None() {
        // Runnable and Error only share Object.
        Set<Class<?>> result = ClassUtilities.findLowestCommonSupertypes(Runnable.class, Error.class);
        assertTrue(result.isEmpty(), "When the only common supertype is Object the result should be empty");
    }

    @Test
    @DisplayName("Null arguments produce empty result")
    void testFindLowestCommonSupertypes_NullArguments() {
        assertTrue(ClassUtilities.findLowestCommonSupertypes(null, String.class).isEmpty(), "Null first argument should yield empty set");
        assertTrue(ClassUtilities.findLowestCommonSupertypes(String.class, null).isEmpty(), "Null second argument should yield empty set");
        assertTrue(ClassUtilities.findLowestCommonSupertypes(null, null).isEmpty(), "Both arguments null should yield empty set");
    }

    @Test
    @DisplayName("Skip list removes specified supertypes")
    void testFindLowestCommonSupertypesExcluding_SkipNumber() {
        Set<Class<?>> skip = Set.of(Number.class);
        Set<Class<?>> result = ClassUtilities.findLowestCommonSupertypesExcluding(Integer.class, Double.class, skip);
        // After removing Number, only the interfaces remain.
        Set<Class<?>> expected = Set.of(Comparable.class, java.io.Serializable.class);
        assertEquals(expected, result, () -> "Expected supertypes after skipping Number to be " + expected + " but got " + result);
    }

    @Test
    @DisplayName("Skip list that removes all common supertypes yields empty set")
    void testFindLowestCommonSupertypesExcluding_AllSkipped() {
        Set<Class<?>> skip = Set.of(Number.class, Comparable.class, java.io.Serializable.class);
        Set<Class<?>> result = ClassUtilities.findLowestCommonSupertypesExcluding(Integer.class, Double.class, skip);
        assertTrue(result.isEmpty(), "When all common supertypes are skipped the result should be empty");
    }

    @Test
    @DisplayName("Skip list does not affect unrelated class pair")
    void testFindLowestCommonSupertypesExcluding_UnrelatedClasses() {
        Set<Class<?>> skip = Set.of(Object.class);
        Set<Class<?>> result = ClassUtilities.findLowestCommonSupertypesExcluding(Runnable.class, Error.class, skip);
        // Runnable and Error only share Object, which is being skipped, so result should be empty.
        assertTrue(result.isEmpty(), "Skipping Object for unrelated classes should still produce an empty set");
    }

    @ParameterizedTest(name = "[{index}] {0} vs {1}")
    @MethodSource("normalCases")
    @DisplayName("findLowestCommonSupertypes – normal relationships")
    void testFindLowestCommonSupertypes_Normal(Class<?> classA, Class<?> classB, Set<Class<?>> expected) {
        Set<Class<?>> result = ClassUtilities.findLowestCommonSupertypes(classA, classB);
        assertEquals(expected, result, () -> String.format("Unexpected result for %s vs %s. Expected %s but got %s", classA.getName(), classB.getName(), expected, result));
    }

    @ParameterizedTest(name = "[{index}] IllegalArgumentException for {0} & {1}")
    @MethodSource("illegalArgumentCases")
    @DisplayName("IllegalArgumentException for unsupported class types")
    void testFindLowestCommonSupertypes_IllegalArguments(Class<?> classA, Class<?> classB) {
        assertThrows(IllegalArgumentException.class, () -> ClassUtilities.findLowestCommonSupertypes(classA, classB), () -> String.format("Expected IllegalArgumentException for parameters %s and %s", classA, classB));
    }
}
