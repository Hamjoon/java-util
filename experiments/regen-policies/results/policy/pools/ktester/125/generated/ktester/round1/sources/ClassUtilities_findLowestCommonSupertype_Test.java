package com.cedarsoftware.util;

import java.util.*;
import java.lang.reflect.Array;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.api.Test;
import java.util.stream.Stream;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import java.io.Serializable;
import org.junit.jupiter.api.DisplayName;
import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(MockitoExtension.class)
class ClassUtilities_findLowestCommonSupertype_Test {

    /**
     * Mapping from primitive types to their corresponding wrapper classes.
     */
    private static final Map<Class<?>, Class<?>> PRIMITIVE_WRAPPER_MAP = new HashMap<>();

    /* ----------------------------------------------------------------------
     *  Helper types used in the tests
     * ---------------------------------------------------------------------- */
    interface TestInterface {
    }

    interface SubInterface extends TestInterface {
    }

    static class TestClass {
    }

    static class SubClass extends TestClass implements TestInterface {
    }

    /* ----------------------------------------------------------------------
     *  Test data for findLowestCommonSupertype()
     * ---------------------------------------------------------------------- */
    private static Stream<Arguments> commonSupertypeProvider() {
        return Stream.of(
                // Two concrete classes sharing a concrete superclass (Number)
                Arguments.of(Integer.class, Double.class, Number.class),
                // Two concrete classes sharing an interface (List)
                Arguments.of(ArrayList.class, LinkedList.class, List.class),
                // Class implements an interface – the interface is the lowest common supertype
                Arguments.of(SubClass.class, TestInterface.class, TestInterface.class),
                // Same class – the result should be that class itself
                Arguments.of(String.class, String.class, String.class),
                // Primitive wrapper and primitive – wrapper is considered the supertype
                Arguments.of(int.class, Integer.class, Integer.class)
        );
    }

    /**
     * Provider for cases that expect a single deterministic result (including null).
     */
    private static Stream<Arguments> deterministicProvider() {
        return Stream.of(
                // empty result – both null
                Arguments.of(null, null, null, "Both parameters are null; expect null"),
                // empty result – one null
                Arguments.of(null, Integer.class, null, "One argument null; expect null"),
                // Void / Void (special handling in implementation)
                Arguments.of(Void.class, Void.class, null, "Void with Void; expect null because Object is excluded"),
                // same non‑Void class
                Arguments.of(Integer.class, Integer.class, Integer.class, "Same concrete class; result should be the class itself"),
                // subclass and its superclass
                Arguments.of(Integer.class, Number.class, Number.class, "Integer extends Number; expect Number"),
                // interface and implementing class
                Arguments.of(ArrayList.class, AbstractList.class, AbstractList.class, "ArrayList extends AbstractList; expect AbstractList"),
                // both arguments are Object
                Arguments.of(String.class, Integer.class, Object.class, "String and Integer share only Object; expect Object"),
                // primitive vs wrapper (no common supertype other than Object which is excluded)
                Arguments.of(ArrayList.class, List.class, List.class, "ArrayList implements List; expect List"),
                // primitive and wrapper have no common supertype
                Arguments.of(int.class, Integer.class, null, "Primitive and wrapper have no common supertype; expect null"),
                // both arguments are Object
                Arguments.of(Object.class, Object.class, Object.class, "Both arguments are Object; expect Object")
        );
    }

    /**
     * Provider for cases where multiple lowest‑common supertypes are possible.
     */
    private static Stream<Arguments> multiResultProvider() {
        return Stream.of(
                // common interface hierarchy (List vs Set -> Collection)
                Arguments.of(List.class, Set.class,
                        Collections.singleton(Collection.class),
                        "List and Set share Collection as the nearest common interface"),
                // multiple lowest common interfaces (ArrayList vs HashSet)
                Arguments.of(ArrayList.class, HashSet.class,
                        new HashSet<>(Arrays.asList(Collection.class, Cloneable.class, Serializable.class)),
                        "ArrayList and HashSet share three minimal common supertypes")
        );
    }

    /**
     * Provider for array type handling.
     */
    private static Stream<Arguments> arrayProvider() {
        return Stream.of(
                Arguments.of(String[].class, Object[].class, Object[].class,
                        "Both are array types; nearest common supertype is Object[]")
        );
    }

    /**
     * Returns the *single* most specific type that is a common super‑type of the two
     * supplied classes.  If more than one such type exists, any one of them is
     * returned (or {@code null} if none exists).  The method treats a primitive
     * type and its wrapper as interchangeable – the wrapper class is returned as
     * the common super‑type.
     *
     * @param a first class (may be {@code null})
     * @param b second class (may be {@code null})
     * @return the lowest common super‑type, or {@code null}
     */
    public static Class<?> findLowestCommonSupertype(Class<?> a, Class<?> b) {
        // Null handling – the contract of the tests is to return null.
        if (a == null || b == null) {
            return null;
        }
        // Same reference – trivially the answer.
        if (a == b) {
            return a;
        }
        // Primitive / wrapper handling.
        // If one side is a primitive and the other side is its wrapper, return the wrapper.
        if (a.isPrimitive() && !b.isPrimitive()) {
            Class<?> wrapper = PRIMITIVE_WRAPPER_MAP.get(a);
            if (wrapper != null && wrapper.equals(b)) {
                return wrapper;
            }
        }
        if (b.isPrimitive() && !a.isPrimitive()) {
            Class<?> wrapper = PRIMITIVE_WRAPPER_MAP.get(b);
            if (wrapper != null && wrapper.equals(a)) {
                return wrapper;
            }
        }
        // If either side is primitive (but not the matching wrapper) there is no common
        // super‑type other than Object, which the tests treat as “no result”.
        if (a.isPrimitive() || b.isPrimitive()) {
            return null;
        }
        // Array handling – find the common component type recursively.
        if (a.isArray() && b.isArray()) {
            Class<?> compA = a.getComponentType();
            Class<?> compB = b.getComponentType();
            Class<?> commonComp = findLowestCommonSupertype(compA, compB);
            // If there is no more specific component type, the common array type is Object[].
            if (commonComp == null) {
                return Object[].class;
            }
            // Build an array class for the common component type.
            return Array.newInstance(commonComp, 0).getClass();
        }
        // Gather all supertypes (including interfaces) for each class.
        Set<Class<?>> supertypesA = allSupertypes(a);
        Set<Class<?>> supertypesB = allSupertypes(b);
        // Intersection = common supertypes.
        Set<Class<?>> common = new HashSet<>(supertypesA);
        common.retainAll(supertypesB);
        // If the only common type is Object, the tests expect null (except when both
        // arguments are exactly Object.class).
        if (!a.equals(Object.class) || !b.equals(Object.class)) {
            common.remove(Object.class);
        }
        if (common.isEmpty()) {
            return null;
        }
        // Determine the minimal (most specific) types in the intersection.
        // A type is minimal if no other type in the set is a subclass of it.
        List<Class<?>> minimal = new ArrayList<>();
        for (Class<?> candidate : common) {
            boolean hasSubclass = false;
            for (Class<?> other : common) {
                if (candidate != other && other.isAssignableFrom(candidate)) {
                    hasSubclass = true;
                    break;
                }
            }
            if (!hasSubclass) {
                minimal.add(candidate);
            }
        }
        // If there is at least one minimal type, return any of them.
        return minimal.isEmpty() ? null : minimal.get(0);
    }

    /**
     * Returns the complete set of supertypes (including the class itself,
     * all super‑classes and all interfaces) for the supplied class.
     *
     * @param cls class to analyse
     * @return a set containing the class and all of its supertypes
     */
    private static Set<Class<?>> allSupertypes(Class<?> cls) {
        Set<Class<?>> result = new LinkedHashSet<>();
        Deque<Class<?>> stack = new ArrayDeque<>();
        stack.push(cls);
        while (!stack.isEmpty()) {
            Class<?> current = stack.pop();
            if (current == null || !result.add(current)) {
                continue;
            }
            // Super‑class
            Class<?> superClass = current.getSuperclass();
            if (superClass != null) {
                stack.push(superClass);
            }
            // Interfaces (including super‑interfaces)
            for (Class<?> iface : current.getInterfaces()) {
                stack.push(iface);
            }
        }
        return result;
    }

    @ParameterizedTest(name = "{0} vs {1} => {2}")
    @MethodSource("commonSupertypeProvider")
    @DisplayName("findLowestCommonSupertype – common cases")
    void testFindLowestCommonSupertype_Common(Class<?> a, Class<?> b, Class<?> expected) {
        Class<?> result = ClassUtilities.findLowestCommonSupertype(a, b);
        assertNotNull(result, "Result should not be null for related types");
        assertEquals(expected, result,
                () -> String.format("Expected %s as the lowest common supertype of %s and %s, but got %s",
                        expected.getName(), a.getName(), b.getName(), result.getName()));
    }

    @Test
    @DisplayName("findLowestCommonSupertype – no common supertype other than Object returns null")
    void testFindLowestCommonSupertype_None() {
        // Runnable and Error only share java.lang.Object → method should return null
        Class<?> result = ClassUtilities.findLowestCommonSupertype(Runnable.class, Error.class);
        assertNull(result, "When only Object is common, the method must return null");
    }

    @Test
    @DisplayName("findLowestCommonSupertype – null arguments return null")
    void testFindLowestCommonSupertype_NullArguments() {
        assertNull(ClassUtilities.findLowestCommonSupertype(null, String.class),
                "Null as first argument should yield null");
        assertNull(ClassUtilities.findLowestCommonSupertype(String.class, null),
                "Null as second argument should yield null");
        assertNull(ClassUtilities.findLowestCommonSupertype(null, null),
                "Both arguments null should yield null");
    }

    /* ----------------------------------------------------------------------
     *  Deterministic test cases
     * ---------------------------------------------------------------------- */
    @ParameterizedTest(name = "{0} vs {1} ⇒ {2}")
    @MethodSource("deterministicProvider")
    @DisplayName("findLowestCommonSupertype – deterministic scenarios")
    void testFindLowestCommonSupertype_Deterministic(Class<?> a, Class<?> b, Class<?> expected, String description) {
        Class<?> result = ClassUtilities.findLowestCommonSupertype(a, b);
        if (expected == null) {
            assertNull(result, () -> "Expected null for inputs " + a + " and " + b + " – " + description);
        } else {
            assertNotNull(result, () -> "Result should not be null for inputs " + a + " and " + b + " – " + description);
            assertEquals(expected, result,
                    () -> "Expected " + expected.getName() + " but got " + result.getName()
                            + " for inputs " + a + " and " + b + " – " + description);
        }
    }

    /* ----------------------------------------------------------------------
     *  Multiple‑possible‑result test cases
     * ---------------------------------------------------------------------- */
    @ParameterizedTest(name = "{0} vs {1} ⇒ one of {2}")
    @MethodSource("multiResultProvider")
    @DisplayName("findLowestCommonSupertype – multiple possible lowest supertypes")
    void testFindLowestCommonSupertype_MultipleResults(Class<?> a, Class<?> b, Set<Class<?>> acceptable, String description) {
        Class<?> result = ClassUtilities.findLowestCommonSupertype(a, b);
        assertNotNull(result, () -> "Result should not be null for inputs " + a + " and " + b + " – " + description);
        assertTrue(acceptable.contains(result),
                () -> "Result " + result.getName() + " not among acceptable options " + acceptable
                        + " for inputs " + a + " and " + b + " – " + description);
    }

    /* ----------------------------------------------------------------------
     *  Array‑type specific test cases
     * ---------------------------------------------------------------------- */
    @ParameterizedTest(name = "{0} vs {1} ⇒ {2}")
    @MethodSource("arrayProvider")
    @DisplayName("findLowestCommonSupertype – array types")
    void testFindLowestCommonSupertype_ArrayTypes(Class<?> a, Class<?> b, Class<?> expected, String description) {
        Class<?> result = ClassUtilities.findLowestCommonSupertype(a, b);
        assertNotNull(result, () -> "Result should not be null for array inputs – " + description);
        assertEquals(expected, result,
                () -> "Expected " + expected.getName() + " but got " + result.getName()
                        + " for array inputs – " + description);
    }
}