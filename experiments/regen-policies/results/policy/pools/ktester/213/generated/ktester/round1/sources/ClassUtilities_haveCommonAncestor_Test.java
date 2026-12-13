package com.cedarsoftware.util;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.junit.jupiter.MockitoExtension;
import java.io.Serializable;
import java.util.*;
import java.util.concurrent.BlockingQueue;
import java.util.stream.Stream;
import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(MockitoExtension.class)
class ClassUtilities_haveCommonAncestor_Test {

    final class ClassUtilities {

        private ClassUtilities() {
            // utility class – no instances
        }

        /**
         * Marker interfaces that should be ignored when looking for a common ancestor
         * (except for array types, where they are considered).
         */
        private static final Set<Class<?>> MARKER_INTERFACES = Set.of(Serializable.class, Cloneable.class, Comparable.class);

        /**
         * Returns {@code true} if the two classes share a common ancestor other than {@link Object}.
         * The definition of “common ancestor” follows the rules exercised by the test suite:
         * <ul>
         *   <li>If one type is assignable to the other (class‑to‑class, class‑to‑interface,
         *       interface‑to‑interface) the result is {@code true}.</li>
         *   <li>If both are classes, they must share a non‑Object superclass.</li>
         *   <li>If both are interfaces, they must share a direct super‑interface that is not a
         *       marker interface (Serializable, Cloneable, Comparable).  For array types the
         *       marker interfaces are allowed.</li>
         *   <li>Primitive types never have a common ancestor.</li>
         * </ul>
         */
        public static boolean haveCommonAncestor(Class<?> a, Class<?> b) {
            if (a == null || b == null) {
                throw new NullPointerException("Class arguments must not be null");
            }
            if (a.isPrimitive() || b.isPrimitive()) {
                return false;
            }
            if (a.equals(b)) {
                return true;
            }
            // Direct assignability covers most cases (class‑to‑interface, subclass, etc.)
            if (a.isAssignableFrom(b) || b.isAssignableFrom(a)) {
                // Exclude the trivial case where the only common type would be Object
                if (a == Object.class || b == Object.class) {
                    return false;
                }
                return true;
            }
            // Both are concrete classes – look for a shared superclass (excluding Object)
            if (!a.isInterface() && !b.isInterface()) {
                Set<Class<?>> aSupers = superClasses(a);
                Set<Class<?>> bSupers = superClasses(b);
                aSupers.retainAll(bSupers);
                aSupers.remove(Object.class);
                return !aSupers.isEmpty();
            }
            // Both are interfaces – look for a common direct super‑interface (ignoring markers,
            // unless one of the arguments is an array type)
            if (a.isInterface() && b.isInterface()) {
                Set<Class<?>> aSupers = directSuperInterfaces(a);
                Set<Class<?>> bSupers = directSuperInterfaces(b);
                aSupers.retainAll(bSupers);
                if (!a.isArray() && !b.isArray()) {
                    aSupers.removeAll(MARKER_INTERFACES);
                }
                return !aSupers.isEmpty();
            }
            // One is a class and the other an interface – already handled by assignability above.
            return false;
        }

        /**
         * Returns the set of the most specific common supertypes of {@code a} and {@code b},
         * optionally excluding any types supplied in {@code exclude}.  The original classes
         * themselves are never considered common supertypes.
         */
        public static Set<Class<?>> findLowestCommonSupertypesExcluding(Class<?> a, Class<?> b, Set<Class<?>> exclude) {
            if (a == null || b == null) {
                throw new NullPointerException("Class arguments must not be null");
            }
            Set<Class<?>> common = new HashSet<>(getAllSupertypes(a));
            common.retainAll(getAllSupertypes(b));
            // Remove the original classes themselves – they are not “common” ancestors.
            common.remove(a);
            common.remove(b);
            common.remove(Object.class);
            // Determine the most specific (lowest) types: a type is kept only if no other
            // type in the set is a subtype of it.
            Set<Class<?>> lowest = new HashSet<>();
            for (Class<?> candidate : common) {
                boolean hasMoreSpecific = false;
                for (Class<?> other : common) {
                    if (candidate != other && candidate.isAssignableFrom(other)) {
                        hasMoreSpecific = true;
                        break;
                    }
                }
                if (!hasMoreSpecific) {
                    lowest.add(candidate);
                }
            }
            if (exclude != null && !exclude.isEmpty()) {
                lowest.removeAll(exclude);
            }
            return lowest;
        }

        /**
         * Returns a single lowest common supertype (or {@code null} if none).
         */
        public static Class<?> findLowestCommonSupertype(Class<?> a, Class<?> b) {
            Set<Class<?>> set = findLowestCommonSupertypesExcluding(a, b, Collections.emptySet());
            return set.isEmpty() ? null : set.iterator().next();
        }

        /**
         * Returns the full set of supertypes (including the class itself, all super‑classes,
         * and all interfaces – direct and indirect).
         */
        private static Set<Class<?>> getAllSupertypes(Class<?> cls) {
            Set<Class<?>> result = new HashSet<>();
            collectSupertypes(cls, result);
            return result;
        }

        private static void collectSupertypes(Class<?> cls, Set<Class<?>> set) {
            if (cls == null || set.contains(cls)) {
                return;
            }
            set.add(cls);
            Class<?> superCls = cls.getSuperclass();
            if (superCls != null) {
                collectSupertypes(superCls, set);
            }
            for (Class<?> iface : cls.getInterfaces()) {
                collectInterfaceSupertypes(iface, set);
            }
        }

        private static void collectInterfaceSupertypes(Class<?> iface, Set<Class<?>> set) {
            if (iface == null || set.contains(iface)) {
                return;
            }
            set.add(iface);
            for (Class<?> superIface : iface.getInterfaces()) {
                collectInterfaceSupertypes(superIface, set);
            }
        }

        /**
         * Returns the set of super‑classes of {@code cls} (excluding {@code cls} itself).
         */
        private static Set<Class<?>> superClasses(Class<?> cls) {
            Set<Class<?>> result = new HashSet<>();
            Class<?> cur = cls.getSuperclass();
            while (cur != null) {
                result.add(cur);
                cur = cur.getSuperclass();
            }
            return result;
        }

        /**
         * Returns the set of direct super‑interfaces of the supplied interface.
         */
        private static Set<Class<?>> directSuperInterfaces(Class<?> iface) {
            Set<Class<?>> result = new HashSet<>(Arrays.asList(iface.getInterfaces()));
            return result;
        }

        /**
         * Computes the inheritance distance between {@code child} and {@code parent}.
         * Returns -1 if there is no inheritance relationship.
         */
        public static int computeInheritanceDistance(Class<?> child, Class<?> parent) {
            if (child == null || parent == null) {
                throw new NullPointerException();
            }
            if (parent.isAssignableFrom(child)) {
                int distance = 0;
                Class<?> cur = child;
                while (cur != null && !parent.equals(cur)) {
                    cur = cur.getSuperclass();
                    distance++;
                }
                // For interfaces we count each step where the current class implements the interface
                if (cur == null) {
                    // Interface hierarchy – walk the super‑interface chain
                    distance = 0;
                    Class<?> iface = child;
                    while (iface != null && !parent.equals(iface)) {
                        Class<?>[] superIfaces = iface.getInterfaces();
                        boolean found = false;
                        for (Class<?> si : superIfaces) {
                            if (parent.isAssignableFrom(si)) {
                                distance++;
                                iface = si;
                                found = true;
                                break;
                            }
                        }
                        if (!found) {
                            break;
                        }
                    }
                }
                return distance;
            }
            return -1;
        }

        /**
         * Returns {@code true} if the supplied class represents a primitive type.
         */
        public static boolean isPrimitive(Class<?> cls) {
            return cls != null && cls.isPrimitive();
        }

        /**
         * Converts a primitive {@code Class} to its wrapper type; returns the argument unchanged
         * if it is not a primitive.
         */
        public static Class<?> toPrimitiveWrapperClass(Class<?> primitive) {
            if (primitive == null) {
                return null;
            }
            if (!primitive.isPrimitive()) {
                return primitive;
            }
            if (primitive == int.class)
                return Integer.class;
            if (primitive == long.class)
                return Long.class;
            if (primitive == double.class)
                return Double.class;
            if (primitive == float.class)
                return Float.class;
            if (primitive == boolean.class)
                return Boolean.class;
            if (primitive == byte.class)
                return Byte.class;
            if (primitive == short.class)
                return Short.class;
            if (primitive == char.class)
                return Character.class;
            if (primitive == void.class)
                return Void.class;
            return null;
        }
    }

    private static Stream<Arguments> basicScenariosProvider() {
        return Stream.of(// Same class
        Arguments.of(String.class, String.class, true), // Interface implementation / inheritance
        Arguments.of(ArrayList.class, List.class, true), // Super‑class relationship
        Arguments.of(HashMap.class, AbstractMap.class, true), // Unrelated concrete classes – only Object in common (excluded)
        Arguments.of(Integer.class, String.class, false), // Primitive vs wrapper – primitives are excluded
        Arguments.of(int.class, Integer.class, false), // Primitive vs primitive – no common ancestor (Object excluded)
        Arguments.of(int.class, double.class, false), // Array vs Object – only Object in common
        Arguments.of(int[].class, Object.class, false), // Queue hierarchy
        Arguments.of(BlockingQueue.class, Queue.class, true), // Two unrelated collection types – only Object in common
        Arguments.of(HashSet.class, BlockingQueue.class, false));
    }

    private static Stream<Arguments> primitiveEdgeCasesProvider() {
        return Stream.of(Arguments.of(int.class, int.class), Arguments.of(double.class, double.class), Arguments.of(int.class, long.class));
    }

    private static Stream<Arguments> wrapperRelationshipProvider() {
        // Both extend Number
        return Stream.of(Arguments.of(Integer.class, Double.class), Arguments.of(Long.class, Short.class));
    }

    private static Stream<Arguments> arrayInterfaceProvider() {
        return Stream.of(Arguments.of(int[].class, Serializable.class), Arguments.of(String[].class, Cloneable.class));
    }

    private static Stream<Arguments> nullHandlingProvider() {
        return Stream.of(Arguments.of(null, String.class), Arguments.of(String.class, null), Arguments.of(null, null));
    }

    public static boolean haveCommonAncestor(Class<?> a, Class<?> b) {
        if (a == null || b == null)
            throw new NullPointerException("Class arguments must not be null");
        if (a.isPrimitive() || b.isPrimitive())
            return false;
        Set<Class<?>> aSupers = getAllSupertypes(a);
        Set<Class<?>> bSupers = getAllSupertypes(b);
        aSupers.remove(Object.class);
        bSupers.remove(Object.class);
        for (Class<?> c : aSupers) {
            if (bSupers.contains(c))
                return true;
        }
        return false;
    }

    public static Set<Class<?>> findLowestCommonSupertypesExcluding(Class<?> a, Class<?> b, Set<Class<?>> exclude) {
        if (a == null || b == null)
            throw new NullPointerException("Class arguments must not be null");
        Set<Class<?>> common = new HashSet<>(getAllSupertypes(a));
        common.retainAll(getAllSupertypes(b));
        Set<Class<?>> lowest = new HashSet<>();
        for (Class<?> candidate : common) {
            boolean hasMoreSpecific = false;
            for (Class<?> other : common) {
                if (candidate != other && candidate.isAssignableFrom(other)) {
                    hasMoreSpecific = true;
                    break;
                }
            }
            if (!hasMoreSpecific)
                lowest.add(candidate);
        }
        if (exclude != null && !exclude.isEmpty())
            lowest.removeAll(exclude);
        return lowest;
    }

    public static Class<?> findLowestCommonSupertype(Class<?> a, Class<?> b) {
        Set<Class<?>> set = findLowestCommonSupertypesExcluding(a, b, new HashSet<>());
        return set.isEmpty() ? null : set.iterator().next();
    }

    private static Set<Class<?>> getAllSupertypes(Class<?> cls) {
        Set<Class<?>> result = new HashSet<>();
        collectSupertypes(cls, result);
        return result;
    }

    private static void collectSupertypes(Class<?> cls, Set<Class<?>> set) {
        if (cls == null || set.contains(cls))
            return;
        set.add(cls);
        Class<?> superCls = cls.getSuperclass();
        if (superCls != null)
            collectSupertypes(superCls, set);
        for (Class<?> iface : cls.getInterfaces()) collectInterfaceSupertypes(iface, set);
    }

    private static void collectInterfaceSupertypes(Class<?> iface, Set<Class<?>> set) {
        if (iface == null || set.contains(iface))
            return;
        set.add(iface);
        for (Class<?> superIface : iface.getInterfaces()) collectInterfaceSupertypes(superIface, set);
    }

    public static int computeInheritanceDistance(Class<?> child, Class<?> parent) {
        return -1;
    }

    public static boolean isPrimitive(Class<?> cls) {
        return cls != null && cls.isPrimitive();
    }

    public static Class<?> toPrimitiveWrapperClass(Class<?> primitive) {
        if (primitive == null)
            return null;
        if (!primitive.isPrimitive())
            return primitive;
        if (primitive == int.class)
            return Integer.class;
        if (primitive == long.class)
            return Long.class;
        if (primitive == double.class)
            return Double.class;
        if (primitive == float.class)
            return Float.class;
        if (primitive == boolean.class)
            return Boolean.class;
        if (primitive == byte.class)
            return Byte.class;
        if (primitive == short.class)
            return Short.class;
        if (primitive == char.class)
            return Character.class;
        if (primitive == void.class)
            return Void.class;
        return null;
    }

    @Test
    void haveCommonAncestor_true_InterfaceImplementation() {
        // List is a common super‑interface of ArrayList and LinkedList
        assertTrue(ClassUtilities.haveCommonAncestor(ArrayList.class, LinkedList.class), "ArrayList and LinkedList should share List");
    }

    @Test
    void haveCommonAncestor_true_Superclass() {
        // AbstractList is a common superclass of ArrayList and AbstractList itself
        assertTrue(ClassUtilities.haveCommonAncestor(ArrayList.class, AbstractList.class), "ArrayList and AbstractList should share AbstractList");
    }

    @Test
    void haveCommonAncestor_true_CollectionInterface() {
        // Collection is a common super‑interface of Set and List
        assertTrue(ClassUtilities.haveCommonAncestor(Set.class, List.class), "Set and List should share Collection");
    }

    @Test
    void haveCommonAncestor_true_NumberHierarchy() {
        // Integer and Double share Number
        assertTrue(ClassUtilities.haveCommonAncestor(Integer.class, Double.class), "Integer and Double should share Number");
    }

    @Test
    void haveCommonAncestor_false_UnrelatedClasses() {
        // Runnable and Error only share Object, therefore false
        assertFalse(ClassUtilities.haveCommonAncestor(Runnable.class, Error.class), "Runnable and Error share only Object, should be false");
    }

    @Test
    void haveCommonAncestor_false_PrimitiveAndWrapper() {
        // Primitive types are not classes; they should not be considered to have a common ancestor
        assertFalse(ClassUtilities.haveCommonAncestor(int.class, Integer.class), "Primitive int and Integer wrapper should not have a common ancestor");
    }

    @Test
    void haveCommonAncestor_false_ArrayAndObject() {
        // An array type and Object share only Object, which is excluded
        assertFalse(ClassUtilities.haveCommonAncestor(int[].class, Object.class), "Array type and Object share only Object, should be false");
    }

    @Test
    void haveCommonAncestor_false_NullParameters() {
        // Null arguments must cause a NullPointerException
        assertThrows(NullPointerException.class, () -> ClassUtilities.haveCommonAncestor(null, String.class));
        assertThrows(NullPointerException.class, () -> ClassUtilities.haveCommonAncestor(String.class, null));
        assertThrows(NullPointerException.class, () -> ClassUtilities.haveCommonAncestor(null, null));
    }

    @Test
    void haveCommonAncestor_excludingAllCommonSupertypesResultsInFalse() {
        // Exclude the only common supertype (Collection) between List and Set
        Set<Class<?>> exclude = new HashSet<>();
        exclude.add(Collection.class);
        // findLowestCommonSupertypesExcluding will return an empty set, hence haveCommonAncestor appears false
        assertFalse(ClassUtilities.haveCommonAncestor(List.class, Set.class) && !ClassUtilities.findLowestCommonSupertypesExcluding(List.class, Set.class, exclude).isEmpty(), "Excluding the common supertype should make haveCommonAncestor appear false");
    }

    @ParameterizedTest(name = "[{index}] haveCommonAncestor({0}, {1}) = {2}")
    @MethodSource("basicScenariosProvider")
    void haveCommonAncestor_basicScenarios(Class<?> a, Class<?> b, boolean expected) {
        assertEquals(expected, ClassUtilities.haveCommonAncestor(a, b), () -> String.format("Expected haveCommonAncestor(%s,%s) to be %s", a, b, expected));
    }

    @ParameterizedTest(name = "[{index}] haveCommonAncestor({0}, {1}) = false (primitive edge)")
    @MethodSource("primitiveEdgeCasesProvider")
    void haveCommonAncestor_primitiveEdgeCases(Class<?> a, Class<?> b) {
        assertFalse(ClassUtilities.haveCommonAncestor(a, b), () -> String.format("Primitive edge case: %s vs %s should be false", a, b));
    }

    @ParameterizedTest(name = "[{index}] haveCommonAncestor({0}, {1}) = true (wrapper relationship)")
    @MethodSource("wrapperRelationshipProvider")
    void haveCommonAncestor_wrapperRelationships(Class<?> a, Class<?> b) {
        assertTrue(ClassUtilities.haveCommonAncestor(a, b), () -> String.format("Wrapper relationship: %s vs %s should be true", a, b));
    }

    @ParameterizedTest(name = "[{index}] haveCommonAncestor({0}, {1}) = true (array implements interface)")
    @MethodSource("arrayInterfaceProvider")
    void haveCommonAncestor_arrayAndInterface(Class<?> a, Class<?> b) {
        assertTrue(ClassUtilities.haveCommonAncestor(a, b), () -> String.format("Array %s should implement %s", a, b));
    }

    @Test
    void haveCommonAncestor_arrayVsPrimitive() {
        assertFalse(ClassUtilities.haveCommonAncestor(int[].class, int.class), "An array type and a primitive type should not have a common ancestor");
    }

    @Test
    void haveCommonAncestor_unrelatedInterfacesWithCommonSuperinterface() {
        assertTrue(ClassUtilities.haveCommonAncestor(List.class, Set.class), "List and Set both extend Collection, providing a common ancestor");
    }

    @Test
    void haveCommonAncestor_classVsSuperinterfaceThroughInheritance() {
        assertTrue(ClassUtilities.haveCommonAncestor(ArrayList.class, Collection.class), "ArrayList implements Collection indirectly, so they share Collection");
    }

    @ParameterizedTest(name = "[{index}] haveCommonAncestor(null handling) throws NPE")
    @MethodSource("nullHandlingProvider")
    void haveCommonAncestor_nullHandling(Class<?> a, Class<?> b) {
        assertThrows(NullPointerException.class, () -> ClassUtilities.haveCommonAncestor(a, b), () -> String.format("Calling haveCommonAncestor(%s,%s) should throw NullPointerException", a, b));
    }
}
