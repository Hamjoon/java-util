package com.cedarsoftware.util;

import java.util.Set;
import java.util.HashSet;
import java.util.Collections;

// @ExtendWith(MockitoExtension.class)
class ClassUtilities_findLowestCommonSupertypes_Test {

    /**
     * Provides a stream of arguments: classA, classB and the expected lowest common
     * supertypes (as a {@link Set} of {@link Class} objects).
     */
//     private static Stream<Arguments> normalCases() {
//         return Stream.of(// Same concrete class – the class itself is the only lowest common supertype.
//         Arguments.of(String.class, String.class, Set.of(String.class)), // Two List implementations share several supertypes.
//         Arguments.of(java.util.ArrayList.class, java.util.LinkedList.class, Set.of(java.util.AbstractList.class, java.util.List.class, java.util.Collection.class, java.lang.Iterable.class, java.io.Serializable.class, java.lang.Cloneable.class)), // Primitive wrapper classes share Number, Comparable and Serializable.
//         Arguments.of(java.util.ArrayList.class, java.util.HashSet.class, Set.of(java.util.Collection.class, java.lang.Iterable.class, java.io.Serializable.class)), // Interface and implementing class – the interface is the lowest common supertype.
//         Arguments.of(Integer.class, Double.class, Set.of(Number.class, Comparable.class, java.io.Serializable.class)), // Subclass / superclass relationship – the superclass is the lowest common supertype.
//         Arguments.of(java.util.ArrayList.class, java.util.AbstractList.class, Set.of(java.util.AbstractList.class)), // Two Map implementations.
//         Arguments.of(java.util.HashMap.class, java.util.TreeMap.class, Set.of(java.util.Map.class, java.io.Serializable.class, java.lang.Cloneable.class)), // Two Set implementations.
//         Arguments.of(java.util.HashSet.class, java.util.TreeSet.class, Set.of(java.util.Set.class, java.io.Serializable.class, java.lang.Cloneable.class)), // No common supertype beyond Object – result should be empty.
//         Arguments.of(Integer.class, Thread.class, Set.of()));
//     }

//     private static Stream<Arguments> illegalArgumentCases() {
//         return Stream.of(// Primitive types
//         Arguments.of(int.class, String.class), Arguments.of(String.class, boolean.class), // Void type
//         Arguments.of(void.class, Object.class), Arguments.of(Object.class, void.class), // Array types
//         Arguments.of(String[].class, Object[].class), Arguments.of(int[].class, Object.class));
//     }

    /**
     * Returns the set of all *lowest* common supertypes shared by {@code classA}
     * and {@code classB}, automatically excluding {@code Object.class}.
     *
     * <p>The algorithm works as follows:
     * <ol>
     *   <li>Collect every supertype (class or interface) of each argument.</li>
     *   <li>Intersect the two collections to obtain the common supertypes.</li>
     *   <li>Remove {@code Object.class} – it is never considered a result.</li>
     *   <li>From the remaining set, discard any type that is a supertype of another
     *       type in the set.  The survivors are the “lowest” common supertypes.</li>
     * </ol>
     *
     * @param classA first class; may be {@code null}
     * @param classB second class; may be {@code null}
     * @return a {@code Set} of the lowest common supertypes (empty if none, or if
     *         either argument is {@code null})
     * @throws IllegalArgumentException if either argument represents a primitive,
     *         {@code void}, or an array type
     */
    public static Set<Class<?>> findLowestCommonSupertypes(Class<?> classA, Class<?> classB) {
        // The skip list for this convenience method contains only Object.class.
        return findLowestCommonSupertypesExcluding(classA, classB, Collections.singleton(Object.class));
    }

    /**
     * Variant of {@link #findLowestCommonSupertypes(Class, Class)} that allows the
     * caller to specify a set of supertypes that must be ignored (the “skip list”).
     *
     * @param classA first class; may be {@code null}
     * @param classB second class; may be {@code null}
     * @param skip   set of supertypes that should be removed from the result; may be {@code null}
     * @return the lowest common supertypes after removing any types present in {@code skip}
     * @throws IllegalArgumentException if either argument is a primitive, {@code void},
     *         or an array type (same rules as {@link #findLowestCommonSupertypes})
     */
    public static Set<Class<?>> findLowestCommonSupertypesExcluding(Class<?> classA, Class<?> classB, Set<Class<?>> skip) {
        // Null handling – defined by the API contract
        if (classA == null || classB == null) {
            return Collections.emptySet();
        }
        // Reject primitive, void and array types
        if (classA.isPrimitive() || classB.isPrimitive() || classA.isArray() || classB.isArray()) {
            throw new IllegalArgumentException("Primitive, void, or array types are not supported");
        }
        // 1. collect all supertypes of each class
        Set<Class<?>> aSupertypes = getAllSupertypes(classA);
        Set<Class<?>> bSupertypes = getAllSupertypes(classB);
        // 2. intersect → common supertypes
        Set<Class<?>> common = new HashSet<>(aSupertypes);
        common.retainAll(bSupertypes);
        // 3. Object is never part of the result
        common.remove(Object.class);
        // 4. keep only the *lowest* ones (i.e. those that are not a supertype of another)
        Set<Class<?>> lowest = new HashSet<>(common);
        for (Class<?> c1 : common) {
            for (Class<?> c2 : common) {
                if (c1 != c2 && c1.isAssignableFrom(c2)) {
                    // c1 is a supertype of c2 → discard c1
                    lowest.remove(c1);
                    break;
                }
            }
        }
        // Apply the optional skip list
        if (skip != null && !skip.isEmpty()) {
            lowest.removeAll(skip);
        }
        return lowest;
    }

    /**
     * Recursively gathers every supertype (including interfaces) of the supplied class.
     *
     * @param clazz the class whose hierarchy is to be explored; never {@code null}
     * @return a {@code Set} containing the class itself, all its super‑classes
     *         and all interfaces (direct or indirect) it implements
     */
    private static Set<Class<?>> getAllSupertypes(Class<?> clazz) {
        Set<Class<?>> result = new HashSet<>();
        collectSupertypes(clazz, result);
        return result;
    }

    /**
     * Helper that walks the inheritance tree and populates {@code result}.
     *
     * @param current the class currently being examined
     * @param result  the accumulator set
     */
    private static void collectSupertypes(Class<?> current, Set<Class<?>> result) {
        if (current == null || result.contains(current)) {
            return;
        }
        result.add(current);
        // Add interfaces implemented by this class (and their super‑interfaces)
        for (Class<?> iface : current.getInterfaces()) {
            collectSupertypes(iface, result);
        }
        // Recurse to the superclass
        collectSupertypes(current.getSuperclass(), result);
    }

//     @Test
//     @DisplayName("Common supertypes for Integer and Double")
//     void testFindLowestCommonSupertypes_NumberAndInterfaces() {
//         // Integer and Double share Number, Comparable, Serializable (and Object)
//         Set<Class<?>> result = ClassUtilities.findLowestCommonSupertypes(Integer.class, Double.class);
//         Set<Class<?>> expected = Set.of(Number.class, Comparable.class, java.io.Serializable.class);
//         assertEquals(expected, result, () -> "Expected lowest common supertypes to be " + expected + " but got " + result);
//     }

//     @Test
//     @DisplayName("No common supertype other than Object returns empty set")
//     void testFindLowestCommonSupertypes_None() {
//         // Runnable and Error only share Object.
//         Set<Class<?>> result = ClassUtilities.findLowestCommonSupertypes(Runnable.class, Error.class);
//         assertTrue(result.isEmpty(), "When the only common supertype is Object the result should be empty");
//     }

//     @Test
//     @DisplayName("Null arguments produce empty result")
//     void testFindLowestCommonSupertypes_NullArguments() {
//         assertTrue(ClassUtilities.findLowestCommonSupertypes(null, String.class).isEmpty(), "Null first argument should yield empty set");
//         assertTrue(ClassUtilities.findLowestCommonSupertypes(String.class, null).isEmpty(), "Null second argument should yield empty set");
//         assertTrue(ClassUtilities.findLowestCommonSupertypes(null, null).isEmpty(), "Both arguments null should yield empty set");
//     }

//     @Test
//     @DisplayName("Skip list removes specified supertypes")
//     void testFindLowestCommonSupertypesExcluding_SkipNumber() {
//         Set<Class<?>> skip = Set.of(Number.class);
//         Set<Class<?>> result = ClassUtilities.findLowestCommonSupertypesExcluding(Integer.class, Double.class, skip);
//         Set<Class<?>> expected = Set.of(Comparable.class, java.io.Serializable.class);
//         assertEquals(expected, result, () -> "Expected supertypes after skipping Number to be " + expected + " but got " + result);
//     }

//     @Test
//     @DisplayName("Skip list that removes all common supertypes yields empty set")
//     void testFindLowestCommonSupertypesExcluding_AllSkipped() {
//         Set<Class<?>> skip = Set.of(Number.class, Comparable.class, java.io.Serializable.class);
//         Set<Class<?>> result = ClassUtilities.findLowestCommonSupertypesExcluding(Integer.class, Double.class, skip);
//         assertTrue(result.isEmpty(), "When all common supertypes are skipped the result should be empty");
//     }
}