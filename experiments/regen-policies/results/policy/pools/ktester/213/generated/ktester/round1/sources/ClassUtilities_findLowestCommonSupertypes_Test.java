package com.cedarsoftware.util;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.*;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class ClassUtilities_findLowestCommonSupertypes_Test {

    /* ----------------------------------------------------------------------
     *  Test fixtures – simple hierarchy used by several test cases
     * ---------------------------------------------------------------------- */
    interface TestInterface {
    }

    interface SubInterface extends TestInterface {
    }

    static class TestClass {
    }

    static class SubClass extends TestClass implements TestInterface {
    }

    static class UnrelatedClass {
    }

    class Impl1 implements SubInterface {
    }

    class Impl2 implements TestInterface {
    }

    /**
     * Simple holder class used to pass arguments to the parameterized test.
     */
    private static class ArgumentsHolder {

        final Class<?> classA;

        final Class<?> classB;

        final Set<Class<?>> expected;

        final String description;

        ArgumentsHolder(Class<?> classA, Class<?> classB, Set<Class<?>> expected, String description) {
            this.classA = classA;
            this.classB = classB;
            this.expected = expected;
            this.description = description;
        }

        // JUnit5's @MethodSource expects a stream of objects; we wrap the holder in an Object[].
        @Override
        public String toString() {
            return description;
        }
    }

    /**
     * Provides a stream of arguments for the parameterized test covering most
     * of the JSON groups (those that expect a normal result, not an exception).
     */
    private static Stream<ArgumentsHolder> normalCaseProvider() {
        return Stream.of(// Same class
        new ArgumentsHolder(Integer.class, Integer.class, Set.of(Integer.class), "When both arguments refer to the same concrete class, the lowest common supertype set should contain only that class itself."), // Different concrete classes with common superclass
        new ArgumentsHolder(Integer.class, Long.class, Set.of(Number.class, Comparable.class), "Integer and Long share Number as the lowest common concrete superclass and also implement the raw Comparable interface. Object, Serializable, Cloneable and Externalizable are excluded."), // Different concrete classes with only common interface
        new ArgumentsHolder(Integer.class, String.class, Set.of(Comparable.class), "Integer and String have no common concrete superclass other than Object, but both implement the raw Comparable interface. After excluding Object and Serializable, only Comparable remains."), // Class and its direct superclass
        new ArgumentsHolder(ArrayList.class, AbstractList.class, Set.of(AbstractList.class), "ArrayList extends AbstractList, so the lowest common supertype is the superclass AbstractList itself."), // Interface and implementing class
        new ArgumentsHolder(List.class, ArrayList.class, Set.of(List.class), "ArrayList implements List; the interface List is the most specific common type."), // Two sibling interfaces with common superinterface
        new ArgumentsHolder(SortedSet.class, NavigableSet.class, Set.of(Set.class), "SortedSet and NavigableSet both extend Set; Set is the lowest common superinterface after exclusions."), // Primitive types vs wrapper types (expected empty set)
        new ArgumentsHolder(int.class, Integer.class, Collections.emptySet(), "Primitive int and its wrapper Integer have no common supertype in the class hierarchy (Object is excluded), resulting in an empty set."));
    }

    /* ----------------------------------------------------------------------
     *  1) Basic common‑supertype detection
     * ---------------------------------------------------------------------- */
    @Test
    @DisplayName("Common superclass is returned as the only lowest supertype")
    void testFindLowestCommonSupertypes_CommonSuperclass() {
        Set<Class<?>> result = ClassUtilities.findLowestCommonSupertypes(SubClass.class, TestClass.class);
        assertEquals(1, result.size(), "Exactly one lowest common supertype expected");
        assertTrue(result.contains(TestClass.class), "Result should contain TestClass");
    }

    /* ----------------------------------------------------------------------
     *  2) Common interface detection (multiple inheritance via interfaces)
     * ---------------------------------------------------------------------- */
    @Test
    @DisplayName("Common interface is returned when classes share it")
    void testFindLowestCommonSupertypes_CommonInterface() {
        class Impl1 implements SubInterface {
        }
        class Impl2 implements TestInterface {
        }
        Set<Class<?>> result = ClassUtilities.findLowestCommonSupertypes(Impl1.class, Impl2.class);
        // The lowest common supertype should be TestInterface (the shared interface)
        assertEquals(1, result.size(), "Exactly one lowest common supertype expected");
        assertTrue(result.contains(TestInterface.class), "Result should contain TestInterface");
    }

    /* ----------------------------------------------------------------------
     *  3) No common supertype other than the default excluded ones
     * ---------------------------------------------------------------------- */
    @Test
    @DisplayName("When only Object (and other defaults) are common, the result is empty")
    void testFindLowestCommonSupertypes_NoneOtherThanDefaults() {
        Set<Class<?>> result = ClassUtilities.findLowestCommonSupertypes(Runnable.class, Error.class);
        assertTrue(result.isEmpty(), "Result should be empty because only Object/Serializable/etc. are common");
    }

    /* ----------------------------------------------------------------------
     *  4) Excluding a custom set – the public overload delegates to the core
     * ---------------------------------------------------------------------- */
    @Test
    @DisplayName("Excluding a custom set works as expected")
    void testFindLowestCommonSupertypesExcludingCustomSet() {
        Set<Class<?>> excluded = new HashSet<>(Collections.singletonList(TestInterface.class));
        Set<Class<?>> result = ClassUtilities.findLowestCommonSupertypesExcluding(SubClass.class, SubClass.class, excluded);
        // SubClass is the same class, but we excluded its only interface, so the lowest
        // common supertype should be the class itself.
        assertEquals(1, result.size(), "One lowest common supertype expected after exclusion");
        assertTrue(result.contains(SubClass.class), "Result should contain SubClass itself");
    }

    /* ----------------------------------------------------------------------
     *  5) Null arguments – the utility is expected to reject nulls
     * ---------------------------------------------------------------------- */
    @Test
    @DisplayName("Null arguments cause NullPointerException")
    void testFindLowestCommonSupertypes_NullArguments() {
        assertThrows(NullPointerException.class, () -> ClassUtilities.findLowestCommonSupertypes(null, String.class));
        assertThrows(NullPointerException.class, () -> ClassUtilities.findLowestCommonSupertypes(String.class, null));
        assertThrows(NullPointerException.class, () -> ClassUtilities.findLowestCommonSupertypes(null, null));
    }

    @ParameterizedTest(name = "{index}: {3}")
    @MethodSource("normalCaseProvider")
    @DisplayName("Parameterized tests for findLowestCommonSupertypes (normal cases)")
    void testFindLowestCommonSupertypes_Parameterized(ArgumentsHolder holder) {
        Set<Class<?>> actual = ClassUtilities.findLowestCommonSupertypes(holder.classA, holder.classB);
        assertEquals(holder.expected.size(), actual.size(), "Expected size mismatch for inputs: " + holder.classA + " & " + holder.classB);
        assertTrue(actual.containsAll(holder.expected), "Result set does not contain all expected types for inputs: " + holder.classA + " & " + holder.classB);
    }

    /**
     * Tests that a NullPointerException is thrown when either or both arguments are null.
     */
    @Test
    @DisplayName("Both arguments null should throw NullPointerException")
    void testFindLowestCommonSupertypes_BothNull() {
        assertThrows(NullPointerException.class, () -> ClassUtilities.findLowestCommonSupertypes(null, null));
    }

    /**
     * Tests that a NullPointerException is thrown when the first argument is null.
     */
    @Test
    @DisplayName("First argument null should throw NullPointerException")
    void testFindLowestCommonSupertypes_FirstNull() {
        assertThrows(NullPointerException.class, () -> ClassUtilities.findLowestCommonSupertypes(null, String.class));
    }

    /**
     * Tests that a NullPointerException is thrown when the second argument is null.
     */
    @Test
    @DisplayName("Second argument null should throw NullPointerException")
    void testFindLowestCommonSupertypes_SecondNull() {
        assertThrows(NullPointerException.class, () -> ClassUtilities.findLowestCommonSupertypes(String.class, null));
    }
}
