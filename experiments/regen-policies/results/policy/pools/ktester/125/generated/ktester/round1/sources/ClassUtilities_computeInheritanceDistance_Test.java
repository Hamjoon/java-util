package com.cedarsoftware.util;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.Arguments;
import java.io.Serializable;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class ClassUtilities_computeInheritanceDistance_Test {

    /* -----------------------------------------------------------------
     *  Helper types used in the tests
     * ----------------------------------------------------------------- */
    interface TestInterface {
    }

    interface SubInterface extends TestInterface {
    }

    static class TestClass {
    }

    private static class SubClass extends TestClass implements TestInterface {
    }

    /**
     * Provides every test case from the JSON specification.
     *
     * @return a stream of arguments: source class, destination class, expected distance, description
     */
    private static Stream<Arguments> provideComputeInheritanceDistanceCases() {
        return Stream.of(// Null handling
        Arguments.of(null, String.class, -1, "When source is null the method should return -1 regardless of destination."), Arguments.of(String.class, null, -1, "When destination is null the method should return -1 regardless of source."), Arguments.of(null, null, -1, "Both parameters null – method must return -1."), // Equality
        Arguments.of(String.class, String.class, 0, "Identical classes should yield distance 0."), // Primitive handling
        Arguments.of(int.class, long.class, -1, "Two different primitive types – no inheritance relationship, expect -1."), Arguments.of(int.class, String.class, -1, "Primitive source with non‑primitive, non‑wrapper destination – should return -1."), Arguments.of(int.class, Integer.class, 0, "Primitive int to its wrapper Integer – comparePrimitiveToWrapper returns 0."), Arguments.of(Integer.class, int.class, 0, "Wrapper Integer to primitive int – symmetric case, distance 0."), Arguments.of(Integer.class, long.class, -1, "Wrapper source with mismatching primitive destination – should return -1."), // Superclass distance
        Arguments.of(ArrayList.class, AbstractList.class, 1, "Direct superclass relationship – distance 1."), Arguments.of(Integer.class, Object.class, 2, "Integer → Number → Object – two steps, distance 2."), // Interface distance
        Arguments.of(ArrayList.class, List.class, 1, "ArrayList implements List directly – distance 1."), // Multi‑level distance
        Arguments.of(ArrayList.class, Collection.class, 2, "ArrayList → AbstractList (superclass) → AbstractCollection → Collection (via interface). Shortest path length is 2."), // No inheritance path
        Arguments.of(String.class, Integer.class, -1, "Unrelated classes – method should return -1."), // Primitive edge cases
        Arguments.of(int.class, int.class, 0, "Identical primitive types should return distance 0."), Arguments.of(int.class, Long.class, -1, "Primitive source with a wrapper of a different primitive should return -1."), Arguments.of(Long.class, int.class, -1, "Wrapper source with a mismatching primitive destination should return -1."), // Non‑primitive to primitive
        Arguments.of(String.class, int.class, -1, "Non‑primitive source with a primitive destination should return -1."), // Interface inheritance
        Arguments.of(List.class, Iterable.class, 1, "List extends Iterable directly; distance should be 1."), Arguments.of(Collection.class, List.class, -1, "Superclass‑to‑subinterface direction is not a valid inheritance path; expect -1."), Arguments.of(List.class, Collection.class, 1, "List extends Collection; distance should be 1."), // Class to interface via indirect path
        Arguments.of(ArrayList.class, Iterable.class, 2, "ArrayList implements List → Collection → Iterable; shortest path length is 2."), // Direct interface implementation
        Arguments.of(ArrayList.class, RandomAccess.class, 1, "ArrayList implements RandomAccess directly; distance 1."), Arguments.of(ArrayList.class, Serializable.class, 1, "ArrayList implements Serializable directly; distance 1."), // Array type handling
        Arguments.of(int[].class, Object.class, 1, "Array types have Object as direct superclass; distance 1."), Arguments.of(int[].class, Serializable.class, 1, "All array types implement Serializable; distance 1."), // Enum handling
        Arguments.of(java.time.DayOfWeek.class, Enum.class, 1, "Enum constants extend java.lang.Enum directly; distance 1."), Arguments.of(java.time.DayOfWeek.class, Object.class, 2, "Enum → Enum class → Object; distance 2."), // Object root handling
        Arguments.of(Object.class, String.class, -1, "Object has no supertype that matches String; expect -1."), Arguments.of(Object.class, Object.class, 0, "Identical Object class should return distance 0."), // Longer superclass chain
        Arguments.of(HashMap.class, Object.class, 2, "HashMap → AbstractMap → Object; distance 2."), Arguments.of(HashMap.class, Map.class, 1, "HashMap implements Map directly; distance 1."));
    }

    @Test
    @DisplayName("Both arguments null => -1")
    void testBothNull() {
        assertEquals(-1, ClassUtilities.computeInheritanceDistance(null, null));
    }

    @Test
    @DisplayName("One argument null => -1")
    void testOneNull() {
        assertEquals(-1, ClassUtilities.computeInheritanceDistance(String.class, null));
        assertEquals(-1, ClassUtilities.computeInheritanceDistance(null, Integer.class));
    }

    @Test
    @DisplayName("Same class => distance 0")
    void testSameClass() {
        assertEquals(0, ClassUtilities.computeInheritanceDistance(List.class, List.class));
        assertEquals(0, ClassUtilities.computeInheritanceDistance(int.class, int.class));
    }

    @Test
    @DisplayName("Direct superclass relationship")
    void testDirectSuperclass() {
        assertEquals(1, ClassUtilities.computeInheritanceDistance(ArrayList.class, AbstractList.class));
        assertEquals(1, ClassUtilities.computeInheritanceDistance(AbstractList.class, Object.class));
    }

    @Test
    @DisplayName("Interface implementation distance")
    void testInterfaceImplementation() {
        // LinkedList implements List directly
        assertEquals(1, ClassUtilities.computeInheritanceDistance(LinkedList.class, List.class));
        // SubClass implements TestInterface via class hierarchy
        assertEquals(1, ClassUtilities.computeInheritanceDistance(SubClass.class, TestInterface.class));
    }

    @Test
    @DisplayName("Multiple inheritance steps")
    void testMultipleSteps() {
        // ArrayList -> AbstractList -> AbstractCollection -> Object
        assertEquals(3, ClassUtilities.computeInheritanceDistance(ArrayList.class, Object.class));
        // SubClass -> TestClass -> Object
        assertEquals(2, ClassUtilities.computeInheritanceDistance(SubClass.class, Object.class));
    }

    @Test
    @DisplayName("Interface hierarchy")
    void testInterfaceHierarchy() {
        // SubInterface extends TestInterface
        assertEquals(1, ClassUtilities.computeInheritanceDistance(SubInterface.class, TestInterface.class));
    }

    @Test
    @DisplayName("Unrelated classes return -1")
    void testUnrelated() {
        assertEquals(-1, ClassUtilities.computeInheritanceDistance(String.class, Integer.class));
        assertEquals(-1, ClassUtilities.computeInheritanceDistance(Runnable.class, Error.class));
    }

    @Test
    @DisplayName("Primitive to wrapper distance")
    void testPrimitiveToWrapper() {
        // int (primitive) to Integer (wrapper) – considered interchangeable, distance 0
        assertEquals(0, ClassUtilities.computeInheritanceDistance(int.class, Integer.class));
        // Integer (wrapper) to int (primitive) – also distance 0
        assertEquals(0, ClassUtilities.computeInheritanceDistance(Integer.class, int.class));
    }

    @Test
    @DisplayName("Primitive to unrelated wrapper => -1")
    void testPrimitiveToUnrelatedWrapper() {
        // int primitive to Long wrapper – not the same primitive, should be -1
        assertEquals(-1, ClassUtilities.computeInheritanceDistance(int.class, Long.class));
        // double primitive to Integer wrapper – also -1
        assertEquals(-1, ClassUtilities.computeInheritanceDistance(double.class, Integer.class));
    }

    @Test
    @DisplayName("Wrapper to primitive distance")
    void testWrapperToPrimitive() {
        // Integer wrapper to int primitive – distance 0
        assertEquals(0, ClassUtilities.computeInheritanceDistance(Integer.class, int.class));
        // Long wrapper to long primitive – distance 0
        assertEquals(0, ClassUtilities.computeInheritanceDistance(Long.class, long.class));
    }

    @Test
    @DisplayName("Primitive to primitive (different) => -1")
    void testDifferentPrimitives() {
        assertEquals(-1, ClassUtilities.computeInheritanceDistance(int.class, long.class));
        assertEquals(-1, ClassUtilities.computeInheritanceDistance(boolean.class, char.class));
    }

    @Test
    @DisplayName("Complex mix: class hierarchy with interfaces")
    void testComplexMix() {
        // class hierarchy: SubClass -> TestClass -> Object
        // SubClass also implements TestInterface
        // Distance from SubClass to TestInterface = 1 (direct interface)
        assertEquals(1, ClassUtilities.computeInheritanceDistance(SubClass.class, TestInterface.class));
        // Distance from SubClass to Serializable (via TestInterface -> Serializable)
        // TestInterface extends nothing, but Serializable is a super‑interface of TestInterface
        // In this test suite, TestInterface is not declared to extend Serializable,
        // so the distance should be -1.
        assertEquals(-1, ClassUtilities.computeInheritanceDistance(SubClass.class, Serializable.class));
    }

    @ParameterizedTest(name = "{index}: {3}")
    @MethodSource("provideComputeInheritanceDistanceCases")
    @DisplayName("Parameterized computeInheritanceDistance test matrix")
    void testComputeInheritanceDistanceParameterized(Class<?> source, Class<?> destination, int expected, String description) {
        assertEquals(expected, ClassUtilities.computeInheritanceDistance(source, destination), description);
    }
}
