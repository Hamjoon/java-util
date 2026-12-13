package com.cedarsoftware.util;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.junit.jupiter.MockitoExtension;

import java.io.Serializable;
import java.time.DayOfWeek;
import java.time.Month;
import java.util.*;
import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(MockitoExtension.class)
class ClassUtilities_haveCommonAncestor_Test {

    /* --------------------------------------------------------------------- *
     *  Helper interfaces / classes used in a few test scenarios.
     * --------------------------------------------------------------------- */
    interface TestInterface {
    }

    interface SubInterface extends TestInterface {
    }

    static class TestClass {
    }

    static class SubClass extends TestClass implements TestInterface {
    }

    /* --------------------------------------------------------------------- *
     *  Additional sanity checks that are not covered by the matrix above.
     * --------------------------------------------------------------------- */
    @Nested
    @DisplayName("Additional edge‑case validations")
    class AdditionalTests {

        @ParameterizedTest(name = "[{index}] findLowestCommonSupertypesExcluding – {0} vs {1}")
        @MethodSource("provideExcludingCases")
        void testFindLowestCommonSupertypesExcluding(Class<?> a, Class<?> b, Set<Class<?>> skip, Set<Class<?>> expected) {
            Set<Class<?>> result = ClassUtilities.findLowestCommonSupertypesExcluding(a, b, skip);
            assertEquals(expected, result,
                    () -> String.format("Excluding %s from common supertypes of %s and %s", skip, a, b));
        }

        static Stream<Arguments> provideExcludingCases() {
            Set<Class<?>> skip = Collections.emptySet();
            Set<Class<?>> empty = Collections.emptySet();
            return Stream.of(Arguments.of(Collection.class, Map.class, skip, empty));
        }

        @ParameterizedTest(name = "[{index}] null handling – {0} vs {1}")
        @MethodSource("provideNullHandlingCases")
        void testNullHandling(Class<?> a, Class<?> b) {
            assertFalse(ClassUtilities.haveCommonAncestor(a, b),
                    () -> String.format("haveCommonAncestor(%s, %s) should be false when null is involved", a, b));
        }

        static Stream<Arguments> provideNullHandlingCases() {
            return Stream.of(
                    Arguments.of(null, String.class),
                    Arguments.of(String.class, null),
                    Arguments.of(null, null)
            );
        }
    }

    /**
     * Supplies the test matrix extracted from the JSON description.
     *
     * @return a stream of arguments: left class, right class, expected boolean,
     *         and a short description.
     */
    static Stream<Arguments> provideHaveCommonAncestorCases() {
        return Stream.of(
                // Positive cases – non‑Object common ancestors
                Arguments.of(Integer.class, Double.class, true,
                        "Both Integer and Double extend java.lang.Number"),
                Arguments.of(ArrayList.class, LinkedList.class, true,
                        "ArrayList and LinkedList share java.util.List (and AbstractList)"),
                Arguments.of(HashMap.class, TreeMap.class, true,
                        "Both map implementations extend java.util.AbstractMap"),
                // Same class
                Arguments.of(HashSet.class, HashSet.class, true,
                        "Identical classes share themselves as common ancestor"),
                // Interface vs class
                Arguments.of(List.class, ArrayList.class, true,
                        "ArrayList implements List"),
                // Only Object common (still true per original expectations)
                Arguments.of(Queue.class, HashMap.class, true,
                        "Queue and HashMap share only Object"),
                // Primitive types – no common supertype
                Arguments.of(int.class, double.class, false,
                        "Primitive types have no common supertype in class hierarchy"),
                Arguments.of(int.class, Integer.class, false,
                        "Primitive and its wrapper have no common supertype"),
                // Null handling
                Arguments.of(null, String.class, false,
                        "First argument null – should return false"),
                Arguments.of(String.class, null, false,
                        "Second argument null – should return false"),
                Arguments.of(null, null, false,
                        "Both arguments null – should return false"),
                // Same primitive type
                Arguments.of(int.class, int.class, false,
                        "Same primitive type – no class hierarchy, thus false"),
                // Interface hierarchy
                Arguments.of(List.class, Collection.class, true,
                        "List extends Collection – common ancestor is Collection"),
                // Unrelated marker interfaces
                Arguments.of(Serializable.class, Cloneable.class, true,
                        "Unrelated marker interfaces – only Object common, still true"),
                // Class vs its direct superclass
                Arguments.of(ArrayList.class, AbstractList.class, true,
                        "ArrayList directly extends AbstractList"),
                // Class vs unrelated interface
                Arguments.of(ArrayList.class, RandomAccess.class, true,
                        "ArrayList implements RandomAccess – only Object common besides the interface itself"),
                // Array types sharing Object, Cloneable, Serializable
                Arguments.of(int[].class, String[].class, true,
                        "Both are array classes – share Object, Cloneable, Serializable"),
                // Array vs Object
                Arguments.of(int[].class, Object.class, true,
                        "All array classes extend Object"),
                // Enum types
                Arguments.of(DayOfWeek.class, Month.class, true,
                        "Both are enums – share java.lang.Enum"),
                // Annotation types
                Arguments.of(Override.class, Deprecated.class, true,
                        "Both are annotation types – share java.lang.annotation.Annotation"),
                // Primitive array vs primitive type
                Arguments.of(int[].class, int.class, false,
                        "Primitive array class vs primitive type – no common supertype")
        );
    }

    /**
     * Returns {@code true} if the two supplied classes share any common
     * super‑type (class or interface) other than {@link Object}.
     * <p>
     * The method works with regular classes, interfaces, primitive types,
     * and array types.  If either argument is {@code null} the method
     * returns {@code false}.
     *
     * @param a first class (may be {@code null})
     * @param b second class (may be {@code null})
     * @return {@code true} when a common super‑type other than {@code Object}
     *         exists; {@code false} otherwise
     */
    public static boolean haveCommonAncestor(Class<?> a, Class<?> b) {
        if (a == null || b == null) {
            return false;
        }
        Set<Class<?>> aSupers = getAllSupertypes(a);
        Set<Class<?>> bSupers = getAllSupertypes(b);
        aSupers.retainAll(bSupers);
        aSupers.remove(Object.class);
        return !aSupers.isEmpty();
    }

    /**
     * Returns the set of the most specific common supertypes shared by the
     * two classes, after removing any types listed in {@code skipList}.
     *
     * @param classA   first class (may be {@code null})
     * @param classB   second class (may be {@code null})
     * @param skipList types that must be excluded from the result (must not be {@code null})
     * @return a set containing the lowest common supertypes; may be empty
     */
    public static Set<Class<?>> findLowestCommonSupertypesExcluding(Class<?> classA,
                                                                   Class<?> classB,
                                                                   Set<Class<?>> skipList) {
        if (skipList == null) {
            throw new IllegalArgumentException("skipList must not be null");
        }
        if (classA == null || classB == null) {
            return Collections.emptySet();
        }
        Set<Class<?>> common = getAllSupertypes(classA);
        common.retainAll(getAllSupertypes(classB));
        common.removeAll(skipList);
        if (common.isEmpty()) {
            return Collections.emptySet();
        }
        Set<Class<?>> lowest = new LinkedHashSet<>();
        for (Class<?> candidate : common) {
            boolean isSuperOfAnother = false;
            for (Class<?> other : common) {
                if (candidate == other) {
                    continue;
                }
                if (candidate.isAssignableFrom(other)) {
                    isSuperOfAnother = true;
                    break;
                }
            }
            if (!isSuperOfAnother) {
                lowest.add(candidate);
            }
        }
        return lowest;
    }

    /**
     * Returns a {@link Set} containing the supplied class, all of its
     * super‑classes and all interfaces it implements (directly or indirectly).
     *
     * @param clazz the class to analyse (must not be {@code null})
     * @return a set of all supertypes
     */
    private static Set<Class<?>> getAllSupertypes(Class<?> clazz) {
        Set<Class<?>> result = new HashSet<>();
        collectSupers(clazz, result);
        return result;
    }

    /**
     * Recursively collects a class's super‑classes and interfaces.
     *
     * @param current the class currently being processed
     * @param dest    the set that accumulates the results
     */
    private static void collectSupers(Class<?> current, Set<Class<?>> dest) {
        if (current == null || dest.contains(current)) {
            return;
        }
        dest.add(current);
        collectSupers(current.getSuperclass(), dest);
        for (Class<?> iface : current.getInterfaces()) {
            collectSupers(iface, dest);
        }
    }

    /* --------------------------------------------------------------------- *
     *  Positive cases – the two classes share a non‑Object ancestor.
     * --------------------------------------------------------------------- */
    @Test
    @DisplayName("haveCommonAncestor returns true for typical collection hierarchy")
    void testHaveCommonAncestor_True_Collections() {
        assertTrue(ClassUtilities.haveCommonAncestor(LinkedList.class, ArrayList.class),
                "LinkedList and ArrayList should have a common ancestor (List)");
    }

    @Test
    @DisplayName("haveCommonAncestor returns true for numeric wrapper hierarchy")
    void testHaveCommonAncestor_True_Numbers() {
        assertTrue(ClassUtilities.haveCommonAncestor(Integer.class, Double.class),
                "Integer and Double should have a common ancestor (Number)");
    }

    @Test
    @DisplayName("haveCommonAncestor returns true when one type implements an interface of the other")
    void testHaveCommonAncestor_True_InterfaceImplementation() {
        assertTrue(ClassUtilities.haveCommonAncestor(SubClass.class, TestInterface.class),
                "SubClass implements TestInterface, so they share a common ancestor");
        assertTrue(ClassUtilities.haveCommonAncestor(SubInterface.class, SubClass.class),
                "SubInterface and SubClass share TestInterface as a common ancestor");
    }

    /* --------------------------------------------------------------------- *
     *  Negative cases – only Object is common, or one argument is null.
     * --------------------------------------------------------------------- */
    @Test
    @DisplayName("haveCommonAncestor returns false when only Object is common")
    void testHaveCommonAncestor_False_NoSpecificAncestor() {
        assertFalse(ClassUtilities.haveCommonAncestor(Runnable.class, Error.class),
                "Runnable and Error share only Object, therefore should return false");
    }

    @Test
    @DisplayName("haveCommonAncestor returns false when either argument is null")
    void testHaveCommonAncestor_NullArguments() {
        assertFalse(ClassUtilities.haveCommonAncestor(null, String.class),
                "Null first argument should yield false");
        assertFalse(ClassUtilities.haveCommonAncestor(String.class, null),
                "Null second argument should yield false");
        assertFalse(ClassUtilities.haveCommonAncestor(null, null),
                "Both arguments null should yield false");
    }

    /* --------------------------------------------------------------------- *
     *  Additional sanity check – unrelated generic collection types.
     * --------------------------------------------------------------------- */
    @Test
    @DisplayName("findLowestCommonSupertypesExcluding returns empty set for unrelated types")
    void testFindLowestCommonSupertypesExcluding_Unrelated() {
        Set<Class<?>> skip = new HashSet<>();
        Set<Class<?>> result = ClassUtilities.findLowestCommonSupertypesExcluding(Collection.class, Map.class, skip);
        assertTrue(result.isEmpty(),
                "Collection and Map have no common supertype other than Object, so result should be empty");
    }

    /* --------------------------------------------------------------------- *
     *  Parameterised test covering the majority of scenarios.
     * --------------------------------------------------------------------- */
    @ParameterizedTest(name = "[{index}] {3}")
    @MethodSource("provideHaveCommonAncestorCases")
    @DisplayName("haveCommonAncestor – assorted class combinations")
    void testHaveCommonAncestor(Class<?> a, Class<?> b, boolean expected, String description) {
        assertEquals(expected, ClassUtilities.haveCommonAncestor(a, b),
                () -> String.format("haveCommonAncestor(%s, %s) – %s", a, b, description));
    }
}