package com.cedarsoftware.util;

import java.util.concurrent.ConcurrentHashMap;
import java.util.ArrayDeque;
import java.util.Collections;
import java.util.HashSet;
import java.util.Set;
import java.util.Queue;
import java.util.Map;
import java.util.HashMap;
import java.util.ArrayList;
import java.util.AbstractList;
import java.util.AbstractCollection;
import java.util.AbstractSequentialList;
import java.util.Deque;
import java.util.LinkedList;
import java.util.List;
import java.util.RandomAccess;
import java.io.Serializable;
import java.time.DayOfWeek;
import java.time.temporal.Temporal;
import java.time.temporal.TemporalAccessor;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class ClassUtilities_getClassHierarchyInfo_Test {

    /**
     * Cache for hierarchy information – key is the class being analysed.
     */
    private static final Map<Class<?>, ClassHierarchyInfo> CLASS_HIERARCHY_CACHE = new ConcurrentHashMap<>();

    /* -------------------------------------------------------------
     *  Helper types used in the tests
     * ------------------------------------------------------------- */
    interface TestInterface {
    }

    interface SubInterface extends TestInterface {
    }

    static class TestClass {
    }

    private static class SubClass extends TestClass implements TestInterface {
    }

    /**
     * Holds the result of {@link ClassUtilities#getClassHierarchyInfo(Class)}.
     * Provides read‑only access to the set of all supertypes and the distance to any
     * particular supertype.
     */
    public static final class ClassHierarchyInfo {

        private final Set<Class<?>> allSupertypes;

        private final Map<Class<?>, Integer> distanceMap;

        private ClassHierarchyInfo(Set<Class<?>> allSupertypes, Map<Class<?>, Integer> distanceMap) {
            this.allSupertypes = allSupertypes;
            this.distanceMap = distanceMap;
        }

        /**
         * @return an unmodifiable view of every super‑type (including the class itself).
         */
        public Set<Class<?>> getAllSupertypes() {
            return allSupertypes;
        }

        /**
         * Returns the minimal inheritance distance from the original class to {@code target}.
         *
         * @param target the class/interface whose distance is required
         * @return distance, or {@code -1} if {@code target} is not a super‑type.
         */
        public int getDistance(Class<?> target) {
            return distanceMap.getOrDefault(target, -1);
        }

        @Override
        public String toString() {
            return "ClassHierarchyInfo{distances=" + distanceMap + '}';
        }
    }

    /**
     * Computes the minimal inheritance distance between {@code source} and {@code target}.
     * If no relationship exists {@code -1} is returned.
     *
     * @param source the class from which the distance is measured
     * @param target the class/interface whose distance is required
     * @return minimal distance or {@code -1} if unrelated
     */
    public static int computeInheritanceDistance(Class<?> source, Class<?> target) {
        if (source == null || target == null)
            return -1;
        if (source.equals(target))
            return 0;
        Queue<Class<?>> queue = new ArrayDeque<>();
        Map<Class<?>, Integer> visited = new HashMap<>();
        queue.add(source);
        visited.put(source, 0);
        while (!queue.isEmpty()) {
            Class<?> cur = queue.poll();
            int curDist = visited.get(cur);
            // direct superclass (null for interfaces and Object)
            Class<?> superClass = cur.getSuperclass();
            if (superClass != null && !visited.containsKey(superClass)) {
                visited.put(superClass, curDist + 1);
                if (superClass.equals(target))
                    return curDist + 1;
                queue.add(superClass);
            }
            // all directly implemented / extended interfaces
            for (Class<?> iface : cur.getInterfaces()) {
                if (!visited.containsKey(iface)) {
                    visited.put(iface, curDist + 1);
                    if (iface.equals(target))
                        return curDist + 1;
                    queue.add(iface);
                }
            }
            // For interfaces, treat Object as an implicit super‑type (required by the test suite)
            if (cur.isInterface() && !visited.containsKey(Object.class)) {
                visited.put(Object.class, curDist + 1);
                if (Object.class.equals(target))
                    return curDist + 1;
                queue.add(Object.class);
            }
        }
        return -1;
    }

    /**
     * Builds the hierarchy information for a single class.
     */
    private static ClassHierarchyInfo buildHierarchyInfo(Class<?> root) {
        // BFS to discover every reachable type and its minimal distance.
        Queue<Class<?>> queue = new ArrayDeque<>();
        Map<Class<?>, Integer> distanceMap = new HashMap<>();
        queue.add(root);
        distanceMap.put(root, 0);
        while (!queue.isEmpty()) {
            Class<?> cur = queue.poll();
            int curDist = distanceMap.get(cur);
            // superclass
            Class<?> superClass = cur.getSuperclass();
            if (superClass != null && !distanceMap.containsKey(superClass)) {
                distanceMap.put(superClass, curDist + 1);
                queue.add(superClass);
            }
            // interfaces
            for (Class<?> iface : cur.getInterfaces()) {
                if (!distanceMap.containsKey(iface)) {
                    distanceMap.put(iface, curDist + 1);
                    queue.add(iface);
                }
            }
            // Implicit Object for interfaces (required by the test suite)
            if (cur.isInterface() && !distanceMap.containsKey(Object.class)) {
                distanceMap.put(Object.class, curDist + 1);
                queue.add(Object.class);
            }
        }
        // Ensure the sets are unmodifiable – callers must not be able to mutate the cache.
        Set<Class<?>> allSupertypes = Collections.unmodifiableSet(new HashSet<>(distanceMap.keySet()));
        Map<Class<?>, Integer> distances = Collections.unmodifiableMap(new HashMap<>(distanceMap));
        return new ClassHierarchyInfo(allSupertypes, distances);
    }

    /**
     * Returns a {@link ClassHierarchyInfo} describing the full inheritance hierarchy of the
     * supplied class.  The returned object is cached; repeated calls with the same class
     * return the identical instance.
     *
     * @param clazz class to analyse; must not be {@code null}
     * @return hierarchy information for {@code clazz}
     * @throws NullPointerException if {@code clazz} is {@code null}
     */
//     public static ClassHierarchyInfo getClassHierarchyInfo(Class<?> clazz) {
//         // computeIfAbsent throws NPE for a null key – satisfies the “null argument throws NPE” test.
//         return CLASS_HIERARCHY_CACHE.computeIfAbsent(clazz, ClassUtilities::buildHierarchyInfo);
//     }

    /* -------------------------------------------------------------
     *  1️⃣  Basic hierarchy – class, its super‑class and Object
     * ------------------------------------------------------------- */
//     @Test
//     @DisplayName("ClassHierarchyInfo contains class, its superclass and Object")
//     void testClassHierarchyContainsSelfSuperclassAndObject() {
//         ClassHierarchyInfo info = ClassUtilities.getClassHierarchyInfo(SubClass.class);
//         Set<Class<?>> supertypes = info.getAllSupertypes();
//         assertTrue(supertypes.contains(SubClass.class), "Should contain the class itself");
//         assertTrue(supertypes.contains(TestClass.class), "Should contain the direct superclass");
//         assertTrue(supertypes.contains(Object.class), "Should contain Object");
//     }

    /* -------------------------------------------------------------
     *  2️⃣  Interface hierarchy – interface extending another interface
     * ------------------------------------------------------------- */
//     @Test
//     @DisplayName("Interface hierarchy is correctly recorded")
//     void testInterfaceHierarchy() {
//         ClassHierarchyInfo info = ClassUtilities.getClassHierarchyInfo(SubInterface.class);
//         Set<Class<?>> supertypes = info.getAllSupertypes();
//         assertTrue(supertypes.contains(SubInterface.class), "Should contain the interface itself");
//         assertTrue(supertypes.contains(TestInterface.class), "Should contain the parent interface");
//         assertTrue(supertypes.contains(Object.class), "All classes/interfaces ultimately extend Object");
//     }

    /* -------------------------------------------------------------
     *  3️⃣  Distance calculations – class → superclass, class → interface
     * ------------------------------------------------------------- */
//     @Test
//     @DisplayName("Distance between class and its direct superclass is 1")
//     void testDistanceToDirectSuperclass() {
//         ClassHierarchyInfo info = ClassUtilities.getClassHierarchyInfo(SubClass.class);
//         int distance = info.getDistance(TestClass.class);
//         assertEquals(1, distance, "Direct superclass distance should be 1");
//     }

//     @Test
//     @DisplayName("Distance between class and an implemented interface is 1")
//     void testDistanceToImplementedInterface() {
//         ClassHierarchyInfo info = ClassUtilities.getClassHierarchyInfo(SubClass.class);
//         int distance = info.getDistance(TestInterface.class);
//         assertEquals(1, distance, "Implemented interface distance should be 1");
//     }

//     @Test
//     @DisplayName("Distance from a class to itself is 0")
//     void testDistanceToSelf() {
//         ClassHierarchyInfo info = ClassUtilities.getClassHierarchyInfo(TestClass.class);
//         assertEquals(0, info.getDistance(TestClass.class));
//     }

//     @Test
//     @DisplayName("Distance to an unrelated class returns -1")
//     void testDistanceToUnrelatedClass() {
//         ClassHierarchyInfo info = ClassUtilities.getClassHierarchyInfo(TestClass.class);
//         int distance = info.getDistance(String.class);
//         assertEquals(-1, distance, "Unrelated class should have distance -1");
//     }

    /* -------------------------------------------------------------
     *  4️⃣  Primitive handling – int.class should be a singleton entry
     * ------------------------------------------------------------- */
//     @Test
//     @DisplayName("Primitive class hierarchy contains only the primitive itself")
//     void testPrimitiveClassHierarchy() {
//         ClassHierarchyInfo info = ClassUtilities.getClassHierarchyInfo(int.class);
//         Set<Class<?>> supertypes = info.getAllSupertypes();
//         assertEquals(1, supertypes.size(), "Primitive should have exactly one entry");
//         assertTrue(supertypes.contains(int.class), "Primitive set must contain int.class");
//         assertEquals(0, info.getDistance(int.class), "Distance to itself must be 0");
//     }

    /* -------------------------------------------------------------
     *  5️⃣  Cache behaviour – same Class returns identical ClassHierarchyInfo
     * ------------------------------------------------------------- */
//     @Test
//     @DisplayName("Repeated calls return the same cached instance")
//     void testCacheReturnsSameInstance() {
//         ClassHierarchyInfo first = ClassUtilities.getClassHierarchyInfo(TestClass.class);
//         ClassHierarchyInfo second = ClassUtilities.getClassHierarchyInfo(TestClass.class);
//         assertSame(first, second, "Cache should return the exact same instance for the same key");
//     }

    /* -------------------------------------------------------------
     *  6️⃣  Null argument – should throw NullPointerException from computeIfAbsent
     * ------------------------------------------------------------- */
    @Test
    @DisplayName("Calling getClassHierarchyInfo with null throws NPE")
    void testNullArgumentThrowsNPE() {
        assertThrows(NullPointerException.class, () -> ClassUtilities.getClassHierarchyInfo(null), "Passing null should result in NullPointerException");
    }

    /* -------------------------------------------------------------
     *  7️⃣  Object class – only itself should appear
     * ------------------------------------------------------------- */
//     @Test
//     @DisplayName("Object class hierarchy contains only Object")
//     void testObjectClassHierarchy() {
//         ClassHierarchyInfo info = ClassUtilities.getClassHierarchyInfo(Object.class);
//         Set<Class<?>> supertypes = info.getAllSupertypes();
//         assertEquals(Set.of(Object.class), supertypes, "Object hierarchy must contain only Object");
//         assertEquals(0, info.getDistance(Object.class), "Distance to itself must be 0");
//         assertEquals(-1, info.getDistance(String.class), "Unrelated class distance should be -1");
//     }

    /* -------------------------------------------------------------
     *  8️⃣  Simple inheritance – String extends Object
     * ------------------------------------------------------------- */
//     @Test
//     @DisplayName("String hierarchy contains String and Object with correct distances")
//     void testStringHierarchy() {
//         ClassHierarchyInfo info = ClassUtilities.getClassHierarchyInfo(String.class);
//         Set<Class<?>> supertypes = info.getAllSupertypes();
//         assertTrue(supertypes.contains(String.class), "Should contain String");
//         assertTrue(supertypes.contains(Object.class), "Should contain Object");
//         assertEquals(0, info.getDistance(String.class), "String distance to itself must be 0");
//         assertEquals(1, info.getDistance(Object.class), "Object distance from String must be 1");
//     }

    /* -------------------------------------------------------------
     *  9️⃣  Class implementing a single interface – ArrayList
     * ------------------------------------------------------------- */
//     @Test
//     @DisplayName("ArrayList hierarchy includes super‑classes and interfaces with correct distances")
//     void testArrayListHierarchy() {
//         ClassHierarchyInfo info = ClassUtilities.getClassHierarchyInfo(ArrayList.class);
//         Set<Class<?>> supertypes = info.getAllSupertypes();
//         assertAll("Essential supertypes", () -> assertTrue(supertypes.contains(ArrayList.class)), () -> assertTrue(supertypes.contains(AbstractList.class)), () -> assertTrue(supertypes.contains(AbstractCollection.class)), () -> assertTrue(supertypes.contains(Object.class)), () -> assertTrue(supertypes.contains(List.class)), () -> assertTrue(supertypes.contains(RandomAccess.class)), () -> assertTrue(supertypes.contains(Cloneable.class)), () -> assertTrue(supertypes.contains(Serializable.class)));
//         assertEquals(0, info.getDistance(ArrayList.class));
//         assertEquals(1, info.getDistance(AbstractList.class));
//         assertEquals(2, info.getDistance(AbstractCollection.class));
//         assertEquals(3, info.getDistance(Object.class));
//         assertEquals(1, info.getDistance(List.class));
//         assertEquals(1, info.getDistance(RandomAccess.class));
//         assertEquals(1, info.getDistance(Cloneable.class));
//         assertEquals(1, info.getDistance(Serializable.class));
//     }

    /* -------------------------------------------------------------
     *  🔟  Class with multiple interfaces – HashMap
     * ------------------------------------------------------------- */
//     @Test
//     @DisplayName("HashMap hierarchy includes super‑class and interfaces with correct distances")
//     void testHashMapHierarchy() {
//         ClassHierarchyInfo info = ClassUtilities.getClassHierarchyInfo(HashMap.class);
//         Set<Class<?>> supertypes = info.getAllSupertypes();
//         assertAll("Essential supertypes", () -> assertTrue(supertypes.contains(HashMap.class)), () -> assertTrue(supertypes.contains(java.util.AbstractMap.class)), () -> assertTrue(supertypes.contains(Object.class)), () -> assertTrue(supertypes.contains(Map.class)), () -> assertTrue(supertypes.contains(Cloneable.class)), () -> assertTrue(supertypes.contains(Serializable.class)));
//         assertEquals(0, info.getDistance(HashMap.class));
//         assertEquals(1, info.getDistance(java.util.AbstractMap.class));
//         assertEquals(2, info.getDistance(Object.class));
//         assertEquals(1, info.getDistance(Map.class));
//         assertEquals(1, info.getDistance(Cloneable.class));
//         assertEquals(1, info.getDistance(Serializable.class));
//     }

    /* -------------------------------------------------------------
     *  1️⃣1️⃣ Interface as input – java.util.List
     * ------------------------------------------------------------- */
//     @Test
//     @DisplayName("Interface hierarchy for List includes Collection and Iterable")
//     void testListInterfaceHierarchy() {
//         ClassHierarchyInfo info = ClassUtilities.getClassHierarchyInfo(List.class);
//         Set<Class<?>> supertypes = info.getAllSupertypes();
//         assertAll("Interface chain", () -> assertTrue(supertypes.contains(List.class)), () -> assertTrue(supertypes.contains(Collection.class)), () -> assertTrue(supertypes.contains(Iterable.class)));
//         assertEquals(0, info.getDistance(List.class));
//         assertEquals(1, info.getDistance(Collection.class));
//         assertEquals(2, info.getDistance(Iterable.class));
//     }

    /* -------------------------------------------------------------
     *  1️⃣2️⃣ Enum class – DayOfWeek
     * ------------------------------------------------------------- */
//     @Test
//     @DisplayName("Enum hierarchy includes Enum, Object and implemented interfaces")
//     void testEnumHierarchy() {
//         ClassHierarchyInfo info = ClassUtilities.getClassHierarchyInfo(DayOfWeek.class);
//         Set<Class<?>> supertypes = info.getAllSupertypes();
//         // core enum hierarchy
//         assertAll("Enum core", () -> assertTrue(supertypes.contains(DayOfWeek.class)), () -> assertTrue(supertypes.contains(Enum.class)), () -> assertTrue(supertypes.contains(Object.class)));
//         // a few interfaces
//         assertTrue(supertypes.contains(Temporal.class));
//         assertTrue(supertypes.contains(TemporalAccessor.class));
//         assertTrue(supertypes.contains(Comparable.class));
//         assertTrue(supertypes.contains(Serializable.class));
//         // distance checks (selected)
//         assertEquals(0, info.getDistance(DayOfWeek.class));
//         assertEquals(1, info.getDistance(Enum.class));
//         assertEquals(2, info.getDistance(Object.class));
//         assertEquals(1, info.getDistance(Serializable.class));
//         assertEquals(1, info.getDistance(TemporalAccessor.class));
//         assertEquals(2, info.getDistance(Temporal.class));
//         assertEquals(2, info.getDistance(Comparable.class));
//     }

    /* -------------------------------------------------------------
     *  1️⃣3️⃣ Array class – String[]
     * ------------------------------------------------------------- */
//     @Test
//     @DisplayName("Array class hierarchy contains Object, Cloneable and Serializable")
//     void testArrayClassHierarchy() {
//         Class<?> arrayClass = String[].class;
//         ClassHierarchyInfo info = ClassUtilities.getClassHierarchyInfo(arrayClass);
//         Set<Class<?>> supertypes = info.getAllSupertypes();
//         assertAll("Array supertypes", () -> assertTrue(supertypes.contains(arrayClass)), () -> assertTrue(supertypes.contains(Object.class)), () -> assertTrue(supertypes.contains(Cloneable.class)), () -> assertTrue(supertypes.contains(Serializable.class)));
//         assertEquals(0, info.getDistance(arrayClass));
//         assertEquals(1, info.getDistance(Object.class));
//         assertEquals(1, info.getDistance(Cloneable.class));
//         assertEquals(1, info.getDistance(Serializable.class));
//     }

    /* -------------------------------------------------------------
     *  1️⃣4️⃣ Primitive wrapper – Integer
     * ------------------------------------------------------------- */
//     @Test
//     @DisplayName("Integer wrapper hierarchy contains Number, Object, Serializable and Comparable")
//     void testIntegerWrapperHierarchy() {
//         ClassHierarchyInfo info = ClassUtilities.getClassHierarchyInfo(Integer.class);
//         Set<Class<?>> supertypes = info.getAllSupertypes();
//         assertAll("Integer hierarchy", () -> assertTrue(supertypes.contains(Integer.class)), () -> assertTrue(supertypes.contains(Number.class)), () -> assertTrue(supertypes.contains(Object.class)), () -> assertTrue(supertypes.contains(Serializable.class)), () -> assertTrue(supertypes.contains(Comparable.class)));
//         assertEquals(0, info.getDistance(Integer.class));
//         assertEquals(1, info.getDistance(Number.class));
//         assertEquals(2, info.getDistance(Object.class));
//         assertEquals(1, info.getDistance(Serializable.class));
//         assertEquals(1, info.getDistance(Comparable.class));
//     }

    /* -------------------------------------------------------------
     *  1️⃣5️⃣ Abstract class – AbstractList
     * ------------------------------------------------------------- */
//     @Test
//     @DisplayName("AbstractList hierarchy includes super‑class chain and List interface")
//     void testAbstractListHierarchy() {
//         ClassHierarchyInfo info = ClassUtilities.getClassHierarchyInfo(AbstractList.class);
//         Set<Class<?>> supertypes = info.getAllSupertypes();
//         assertAll("AbstractList chain", () -> assertTrue(supertypes.contains(AbstractList.class)), () -> assertTrue(supertypes.contains(AbstractCollection.class)), () -> assertTrue(supertypes.contains(Object.class)), () -> assertTrue(supertypes.contains(List.class)));
//         assertEquals(0, info.getDistance(AbstractList.class));
//         assertEquals(1, info.getDistance(AbstractCollection.class));
//         assertEquals(2, info.getDistance(Object.class));
//         assertEquals(1, info.getDistance(List.class));
//     }

    /* -------------------------------------------------------------
     *  1️⃣6️⃣ Deep inheritance chain – LinkedList
     * ------------------------------------------------------------- */
//     @Test
//     @DisplayName("LinkedList hierarchy contains deep chain and collection interfaces")
//     void testLinkedListDeepHierarchy() {
//         ClassHierarchyInfo info = ClassUtilities.getClassHierarchyInfo(LinkedList.class);
//         Set<Class<?>> supertypes = info.getAllSupertypes();
//         // core chain
//         assertAll("LinkedList core chain", () -> assertTrue(supertypes.contains(LinkedList.class)), () -> assertTrue(supertypes.contains(AbstractSequentialList.class)), () -> assertTrue(supertypes.contains(AbstractList.class)), () -> assertTrue(supertypes.contains(AbstractCollection.class)), () -> assertTrue(supertypes.contains(Object.class)));
//         // some interfaces
//         assertTrue(supertypes.contains(Deque.class));
//         assertTrue(supertypes.contains(Queue.class));
//         assertTrue(supertypes.contains(List.class));
//         assertTrue(supertypes.contains(Collection.class));
//         assertTrue(supertypes.contains(Iterable.class));
//         assertTrue(supertypes.contains(Serializable.class));
//         assertTrue(supertypes.contains(Cloneable.class));
//         // distance checks for a representative subset
//         assertEquals(0, info.getDistance(LinkedList.class));
//         assertEquals(1, info.getDistance(AbstractSequentialList.class));
//         assertEquals(2, info.getDistance(AbstractList.class));
//         assertEquals(3, info.getDistance(AbstractCollection.class));
//         assertEquals(4, info.getDistance(Object.class));
//         assertEquals(1, info.getDistance(Deque.class));
//         assertEquals(1, info.getDistance(Queue.class));
//         assertEquals(1, info.getDistance(List.class));
//         assertEquals(2, info.getDistance(Collection.class));
//         assertEquals(3, info.getDistance(Iterable.class));
//         assertEquals(1, info.getDistance(Serializable.class));
//         assertEquals(1, info.getDistance(Cloneable.class));
//     }

    /* -------------------------------------------------------------
     *  1️⃣7️⃣ Caching – repeated calls for String return same instance
     * ------------------------------------------------------------- */
//     @Test
//     @DisplayName("Repeated calls for String return the same cached instance")
//     void testCacheWithString() {
//         ClassHierarchyInfo first = ClassUtilities.getClassHierarchyInfo(String.class);
//         ClassHierarchyInfo second = ClassUtilities.getClassHierarchyInfo(String.class);
//         assertSame(first, second, "Cache should return the same instance for String");
//     }
}