package com.cedarsoftware.util;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.Arguments;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class ClassUtilities_computeInheritanceDistance_Test {

    /* --------------------------------------------------------------------- *
     *  Test fixtures – simple class / interface hierarchy used by many tests *
     * --------------------------------------------------------------------- */
    interface TestInterface {
    }

    interface SubInterface extends TestInterface {
    }

    static class BaseClass {
    }

    static class DerivedClass extends BaseClass implements TestInterface {
    }

    static class UnrelatedClass {
    }

    /**
     * Provides all test cases described in the JSON matrix.
     *
     * Each {@link Arguments} consists of:
     * <ul>
     *   <li>source {@link Class}</li>
     *   <li>destination {@link Class}</li>
     *   <li>expected distance {@code int}</li>
     *   <li>human‑readable description (used as the test name)</li>
     * </ul>
     */
    private static Stream<Arguments> inheritanceDistanceCases() {
        return Stream.of(// Null handling
        Arguments.of(null, String.class, -1, "source is null → -1"), Arguments.of(Integer.class, null, -1, "destination is null → -1"), Arguments.of(null, null, -1, "both null → -1"), // Identical classes
        Arguments.of(String.class, String.class, 0, "identical class String → 0"), Arguments.of(int.class, int.class, 0, "identical primitive int → 0"), // Primitive to wrapper
        Arguments.of(int.class, Integer.class, 0, "primitive int → Integer wrapper → 0"), Arguments.of(boolean.class, Boolean.class, 0, "primitive boolean → Boolean wrapper → 0"), // Wrapper to primitive
        Arguments.of(Double.class, double.class, 0, "wrapper Double → primitive double → 0"), // Mismatched primitive/wrapper
        Arguments.of(int.class, Long.class, -1, "primitive int → Long wrapper (mismatch) → -1"), Arguments.of(Short.class, byte.class, -1, "wrapper Short → primitive byte (mismatch) → -1"), // Superclass distance (java.util.ArrayList hierarchy)
        Arguments.of(ArrayList.class, java.util.AbstractList.class, 1, "ArrayList → AbstractList (direct) → 1"), Arguments.of(ArrayList.class, java.util.AbstractCollection.class, 2, "ArrayList → AbstractList → AbstractCollection → 2"), Arguments.of(ArrayList.class, Object.class, 3, "ArrayList → AbstractList → AbstractCollection → Object → 3"), // Interface implementation distance
        Arguments.of(ArrayList.class, List.class, 1, "ArrayList implements List directly → 1"), Arguments.of(ArrayList.class, Collection.class, 2, "ArrayList implements List → Collection → 2"), Arguments.of(HashSet.class, Set.class, 1, "HashSet implements Set directly → 1"), Arguments.of(HashSet.class, Collection.class, 2, "HashSet implements Set → Collection → 2"), // Interface inheritance distance
        Arguments.of(List.class, Collection.class, 1, "Interface List extends Collection directly → 1"), Arguments.of(List.class, Object.class, -1, "Interface List does not extend Object → -1"), // No relationship
        Arguments.of(java.util.HashMap.class, Collection.class, -1, "HashMap has no relationship to Collection → -1"), Arguments.of(Thread.class, List.class, -1, "Thread does not implement List → -1"), // Array inheritance
        Arguments.of(int[].class, Object.class, 1, "int[] extends Object directly → 1"), Arguments.of(String[].class, java.io.Serializable.class, 1, "String[] implements Serializable → 1"), Arguments.of(int[][].class, Cloneable.class, 1, "int[][] implements Cloneable → 1"), // Primitive mismatch
        Arguments.of(int.class, long.class, -1, "different primitives int vs long → -1"), Arguments.of(boolean.class, char.class, -1, "different primitives boolean vs char → -1"));
    }

    /* --------------------------------------------------------------------- *
     *                     Null‑argument handling tests                      *
     * --------------------------------------------------------------------- */
    @Test
    void computeInheritanceDistance_nullArguments() {
        assertEquals(-1, ClassUtilities.computeInheritanceDistance(null, null), "Both arguments null should yield -1");
        assertEquals(-1, ClassUtilities.computeInheritanceDistance(String.class, null), "Destination null should yield -1");
        assertEquals(-1, ClassUtilities.computeInheritanceDistance(null, Object.class), "Source null should yield -1");
    }

    /* --------------------------------------------------------------------- *
     *                     Same‑class shortcut tests                         *
     * --------------------------------------------------------------------- */
    @Test
    void computeInheritanceDistance_sameClass() {
        assertEquals(0, ClassUtilities.computeInheritanceDistance(Integer.class, Integer.class));
        assertEquals(0, ClassUtilities.computeInheritanceDistance(BaseClass.class, BaseClass.class));
    }

    /* --------------------------------------------------------------------- *
     *                     Direct superclass tests                         *
     * --------------------------------------------------------------------- */
    @Test
    void computeInheritanceDistance_directSuperclass() {
        assertEquals(1, ClassUtilities.computeInheritanceDistance(String.class, Object.class));
        assertEquals(1, ClassUtilities.computeInheritanceDistance(DerivedClass.class, BaseClass.class));
        assertEquals(1, ClassUtilities.computeInheritanceDistance(Integer.class, Number.class));
    }

    /* --------------------------------------------------------------------- *
     *                     Multi‑level superclass tests                     *
     * --------------------------------------------------------------------- */
    @Test
    void computeInheritanceDistance_multiLevelSuperclass() {
        // CharSequence → Object is 2 steps (CharSequence -> Object via String is 1, but we test via a class that
        // extends CharSequence directly – String does not extend CharSequence, it implements it, so we use a known
        // hierarchy: String -> Object = 1, CharSequence -> Object = 2)
        assertEquals(2, ClassUtilities.computeInheritanceDistance(String.class, CharSequence.class.getSuperclass()));
    }

    /* --------------------------------------------------------------------- *
     *                     Interface implementation tests                    *
     * --------------------------------------------------------------------- */
    @Test
    void computeInheritanceDistance_interfaceImplementation() {
        // Direct implementation
        assertEquals(1, ClassUtilities.computeInheritanceDistance(DerivedClass.class, TestInterface.class));
        // Interface extends another interface
        assertEquals(1, ClassUtilities.computeInheritanceDistance(SubInterface.class, TestInterface.class));
        // Class -> superinterface via inheritance chain (ArrayList -> List)
        assertEquals(1, ClassUtilities.computeInheritanceDistance(ArrayList.class, List.class));
        // Two steps: HashSet -> Set -> Collection
        assertEquals(2, ClassUtilities.computeInheritanceDistance(HashSet.class, Collection.class));
    }

    @Test
    void computeInheritanceDistance_interfaceNoImplementation() {
        assertEquals(-1, ClassUtilities.computeInheritanceDistance(BaseClass.class, TestInterface.class), "Class without the interface should return -1");
        assertEquals(-1, ClassUtilities.computeInheritanceDistance(TestInterface.class, BaseClass.class), "Interface cannot inherit from a class");
    }

    /* --------------------------------------------------------------------- *
     *                     Unrelated classes tests                           *
     * --------------------------------------------------------------------- */
    @Test
    void computeInheritanceDistance_unrelated() {
        assertEquals(-1, ClassUtilities.computeInheritanceDistance(String.class, List.class));
        assertEquals(-1, ClassUtilities.computeInheritanceDistance(UnrelatedClass.class, TestInterface.class));
        assertEquals(-1, ClassUtilities.computeInheritanceDistance(TestInterface.class, UnrelatedClass.class));
    }

    /* --------------------------------------------------------------------- *
     *                     Primitive / wrapper handling                      *
     * --------------------------------------------------------------------- */
    @Test
    void computeInheritanceDistance_primitiveAndWrapper() {
        // Primitive source, wrapper destination – distance 0 (treated as same)
        assertEquals(0, ClassUtilities.computeInheritanceDistance(int.class, Integer.class));
        // Wrapper source, primitive destination – distance 0
        assertEquals(0, ClassUtilities.computeInheritanceDistance(Integer.class, int.class));
        // Different primitive types – not compatible
        assertEquals(-1, ClassUtilities.computeInheritanceDistance(int.class, long.class));
        // Primitive to non‑wrapper class – not compatible
        assertEquals(-1, ClassUtilities.computeInheritanceDistance(int.class, String.class));
        // Wrapper to unrelated class – not compatible
        assertEquals(-1, ClassUtilities.computeInheritanceDistance(Integer.class, String.class));
    }

    /* --------------------------------------------------------------------- *
     *                     Edge cases for primitive wrappers                 *
     * --------------------------------------------------------------------- */
    @Test
    void computeInheritanceDistance_primitiveEdgeCases() {
        // Both primitives but not the same – should be -1
        assertEquals(-1, ClassUtilities.computeInheritanceDistance(boolean.class, int.class));
        // Both wrappers but not related – should be -1
        assertEquals(-1, ClassUtilities.computeInheritanceDistance(Boolean.class, Integer.class));
    }

    @ParameterizedTest(name = "{3}")
    @MethodSource("inheritanceDistanceCases")
    void computeInheritanceDistance_parameterized(Class<?> source, Class<?> destination, int expected, String description) {
        assertEquals(expected, ClassUtilities.computeInheritanceDistance(source, destination), description);
    }
}
