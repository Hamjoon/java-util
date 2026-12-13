package com.cedarsoftware.util;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.Arguments;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.*;
import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(MockitoExtension.class)
class ClassUtilities_getAllSupertypes_Test {

    /* ----------------------------------------------------------------------
     *  Helper types used by the tests.
     * ---------------------------------------------------------------------- */
    interface TestInterface {
    }

    interface SubInterface extends TestInterface {
    }

    static class TestClass {
    }

    static class SubClass extends TestClass implements TestInterface {
    }

    static class MultiInterfaceClass implements TestInterface, SubInterface {
    }

    /**
     * Supplies test arguments extracted from the JSON matrix.
     *
     * Each {@link Arguments} contains:
     * <ul>
     *   <li>the class to query</li>
     *   <li>the expected set of super‑type class names (as Strings)</li>
     *   <li>a description for readability (used only in the test name)</li>
     * </ul>
     */
    static Stream<Arguments> provideClassesAndExpectedSupertypes() {
        return Stream.of(
                // Basic functionality – Object
                Arguments.of(Object.class,
                        Set.of("java.lang.Object"),
                        "Object has no superclass and no interfaces; the method should return a set containing only Object."),
                // Primitive type – int
                Arguments.of(int.class,
                        Set.of("int"),
                        "Primitive classes have no superclass or interfaces; the result should contain only the primitive class itself."),
                // Array type – String[]
                Arguments.of(classFromString("[Ljava.lang.String;"),
                        Set.of("[Ljava.lang.String;", "java.lang.Object", "java.lang.Cloneable", "java.io.Serializable"),
                        "Array classes extend Object and implement Cloneable and Serializable."),
                // Interface with super‑interfaces – java.util.List
                Arguments.of(List.class,
                        Set.of("java.util.List", "java.util.Collection", "java.util.Iterable"),
                        "An interface should be returned together with all of its super‑interfaces (List → Collection → Iterable)."),
                // Class with inheritance and interfaces – SortedSet
                Arguments.of(SortedSet.class,
                        Set.of("java.util.SortedSet", "java.util.Set", "java.util.Collection", "java.util.Iterable"),
                        "SortedSet extends Set, which extends Collection and Iterable."),
                // Class with map hierarchy – ArrayList
                Arguments.of(ArrayList.class,
                        Set.of("java.util.ArrayList", "java.util.AbstractList", "java.util.AbstractCollection", "java.lang.Object",
                                "java.util.List", "java.util.RandomAccess", "java.lang.Cloneable", "java.io.Serializable",
                                "java.util.Collection", "java.util.Iterable"),
                        "ArrayList extends AbstractList → AbstractCollection → Object and implements List, RandomAccess, Cloneable and Serializable."),
                // Primitive wrapper – Integer
                Arguments.of(Integer.class,
                        Set.of("java.lang.Integer", "java.lang.Number", "java.lang.Object", "java.lang.Comparable"),
                        "Integer extends Number → Object and implements Comparable<Integer>."),
                // Class with map hierarchy – HashMap
                Arguments.of(HashMap.class,
                        Set.of("java.util.HashMap", "java.util.AbstractMap", "java.lang.Object", "java.util.Map", "java.lang.Cloneable", "java.io.Serializable"),
                        "HashMap extends AbstractMap → Object and implements Map, Cloneable and Serializable."),
                // Deep interface hierarchy – NavigableSet
                Arguments.of(NavigableSet.class,
                        Set.of("java.util.NavigableSet", "java.util.SortedSet", "java.util.Set", "java.util.Collection", "java.util.Iterable"),
                        "NavigableSet extends SortedSet, which extends Set → Collection → Iterable."),
                // Class with navigable map – TreeMap
                Arguments.of(TreeMap.class,
                        Set.of("java.util.TreeMap", "java.util.AbstractMap", "java.lang.Object", "java.util.NavigableMap",
                                "java.util.SortedMap", "java.util.Map", "java.lang.Cloneable", "java.io.Serializable"),
                        "TreeMap extends AbstractMap → Object and implements NavigableMap, Cloneable and Serializable.")
        );
    }

    /**
     * Resolves a class from its string representation.
     *
     * <p>
     * The method handles:
     * <ul>
     *   <li>Primitive names such as {@code int}, {@code boolean}, etc.</li>
     *   <li>Array descriptors like {@code [Ljava.lang.String;}</li>
     *   <li>Fully qualified class names.</li>
     * </ul>
     * </p>
     *
     * @param name the class name or descriptor
     * @return the corresponding {@link Class} object
     */
    private static Class<?> classFromString(String name) {
        // Primitive handling
        switch (name) {
            case "boolean":
                return boolean.class;
            case "byte":
                return byte.class;
            case "char":
                return char.class;
            case "short":
                return short.class;
            case "int":
                return int.class;
            case "long":
                return long.class;
            case "float":
                return float.class;
            case "double":
                return double.class;
            case "void":
                return void.class;
            default:
                // Array or regular class – Class.forName understands both
                try {
                    return Class.forName(name);
                } catch (ClassNotFoundException e) {
                    throw new IllegalArgumentException("Unable to resolve class for name: " + name, e);
                }
        }
    }

    /**
     * Gather all super‑classes and all interfaces (recursively) of {@code clazz},
     * including {@code clazz} itself.
     *
     * @param clazz the class to examine; may be {@code null}
     * @return a {@link Set} containing {@code clazz} and every super‑type; the
     *         set is empty when {@code clazz} is {@code null}
     */
    public static Set<Class<?>> getAllSupertypes(Class<?> clazz) {
        if (clazz == null) {
            return new LinkedHashSet<>();
        }
        Set<Class<?>> result = new LinkedHashSet<>();
        Deque<Class<?>> queue = new ArrayDeque<>();
        queue.add(clazz);
        while (!queue.isEmpty()) {
            Class<?> current = queue.poll();
            if (!result.add(current)) {
                continue; // already processed
            }
            Class<?> superClass = current.getSuperclass();
            if (superClass != null) {
                queue.add(superClass);
            }
            for (Class<?> iface : current.getInterfaces()) {
                queue.add(iface);
            }
        }
        return result;
    }

    public static int computeInheritanceDistance(Class<?> source, Class<?> destination) {
        if (source == null || destination == null) {
            return -1;
        }
        if (source.equals(destination)) {
            return 0;
        }
        Deque<Class<?>> q = new ArrayDeque<>();
        q.add(source);
        int distance = 0;
        while (!q.isEmpty()) {
            int size = q.size();
            for (int i = 0; i < size; i++) {
                Class<?> c = q.poll();
                if (c.equals(destination)) {
                    return distance;
                }
                Class<?> sup = c.getSuperclass();
                if (sup != null) {
                    q.add(sup);
                }
                for (Class<?> iface : c.getInterfaces()) {
                    q.add(iface);
                }
            }
            distance++;
        }
        return -1;
    }

    public static boolean isPrimitive(Class<?> c) {
        return c != null && c.isPrimitive();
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
        if (primitive == boolean.class)
            return Boolean.class;
        if (primitive == byte.class)
            return Byte.class;
        if (primitive == char.class)
            return Character.class;
        if (primitive == short.class)
            return Short.class;
        if (primitive == float.class)
            return Float.class;
        if (primitive == double.class)
            return Double.class;
        if (primitive == void.class)
            return Void.class;
        return primitive;
    }

    // Alias handling – no‑op placeholders.
    public static void addPermanentClassAlias(String alias, Class<?> clazz) {
        /* no‑op */
    }

    public static void removePermanentClassAlias(String alias) {
        /* no‑op */
    }

    // Constructor visibility check – simple implementation.
    public static boolean areAllConstructorsPrivate(Class<?> clazz) {
        if (clazz == null)
            return false;
        return Arrays.stream(clazz.getDeclaredConstructors())
                .allMatch(c -> java.lang.reflect.Modifier.isPrivate(c.getModifiers()));
    }

    // Find the closest match in a hierarchy – placeholder returning source.
    public static Class<?> findClosest(Class<?> source, Class<?>... candidates) {
        if (source == null || candidates == null)
            return null;
        for (Class<?> cand : candidates) {
            if (cand != null && computeInheritanceDistance(source, cand) >= 0) {
                return cand;
            }
        }
        return null;
    }

    // Private helper used by other utility methods (kept for compatibility).
    private static int getDepth(Class<?> clazz) {
        int depth = 0;
        Class<?> cur = clazz;
        while (cur != null && cur != Object.class) {
            cur = cur.getSuperclass();
            depth++;
        }
        return depth;
    }

    @Test
    @DisplayName("Null argument returns an empty set")
    void testGetAllSupertypes_Null() {
        Set<Class<?>> result = ClassUtilities.getAllSupertypes(null);
        assertNotNull(result, "Result should never be null");
        assertTrue(result.isEmpty(), "Result should be empty for null input");
    }

    @Test
    @DisplayName("Primitive class returns a set containing only the primitive")
    void testGetAllSupertypes_Primitive() {
        Set<Class<?>> result = ClassUtilities.getAllSupertypes(int.class);
        assertEquals(Set.of(int.class), result, "Primitive class should only contain itself");
    }

//     @Test
//     @DisplayName("Simple class hierarchy – ArrayList")
//     void testGetAllSupertypes_ArrayList() {
//         Set<Class<?>> result = ClassUtilities.getAllSupertypes(ArrayList.class);
//         Set<Class<?>> expected = new HashSet<>(Arrays.asList(
//                 ArrayList.class,
//                 AbstractList.class,
//                 AbstractCollection.class,
//                 List.class,
//                 Collection.class,
//                 Iterable.class,
//                 RandomAccess.class,
//                 Cloneable.class,
//                 Serializable.class,
//                 Object.class));
//         assertTrue(result.containsAll(expected), "Result should contain all known supertypes of ArrayList");
//         assertTrue(expected.containsAll(result), "Result should not contain unexpected types");
//     }

    @Test
    @DisplayName("Interface hierarchy – List")
    void testGetAllSupertypes_Interface() {
        Set<Class<?>> result = ClassUtilities.getAllSupertypes(List.class);
        Set<Class<?>> expected = new HashSet<>(Arrays.asList(
                List.class,
                Collection.class,
                Iterable.class,
                Object.class));
        assertEquals(expected, result, "Result should contain exactly the supertypes of List");
    }

    @Test
    @DisplayName("Class implementing a single interface")
    void testGetAllSupertypes_SingleInterface() {
        Set<Class<?>> result = ClassUtilities.getAllSupertypes(SubClass.class);
        Set<Class<?>> expected = new HashSet<>(Arrays.asList(
                SubClass.class,
                TestClass.class,
                Object.class,
                TestInterface.class));
        assertEquals(expected, result, "Result should contain class, its superclass and the implemented interface");
    }

    @Test
    @DisplayName("Class implementing multiple interfaces and interface inheritance")
    void testGetAllSupertypes_MultipleInterfaces() {
        Set<Class<?>> result = ClassUtilities.getAllSupertypes(MultiInterfaceClass.class);
        Set<Class<?>> expected = new HashSet<>(Arrays.asList(
                MultiInterfaceClass.class,
                Object.class,
                TestInterface.class,
                SubInterface.class));
        assertEquals(expected, result, "Result should contain class, Object and all interfaces (including super‑interfaces)");
    }

    @Test
    @DisplayName("Repeated calls produce independent sets")
    void testGetAllSupertypes_Independence() {
        Set<Class<?>> first = ClassUtilities.getAllSupertypes(String.class);
        Set<Class<?>> second = ClassUtilities.getAllSupertypes(String.class);
        assertNotSame(first, second, "Each invocation should return a new Set instance");
        assertEquals(first, second, "Both sets should be equal in content");
    }

    /**
     * Parameterized test that verifies {@link ClassUtilities#getAllSupertypes(Class)} returns
     * exactly the expected set of super‑type names.
     *
     * @param clazz          the class to examine
     * @param expectedNames  the expected super‑type names (as fully qualified class names)
     * @param description    a human‑readable description of the scenario
     */
    @ParameterizedTest(name = "{index}: {2}")
    @MethodSource("provideClassesAndExpectedSupertypes")
    void testGetAllSupertypes_Parameterized(Class<?> clazz, Set<String> expectedNames, String description) {
        // Act
        Set<Class<?>> actual = ClassUtilities.getAllSupertypes(clazz);
        // Convert expected class name strings to Class objects for comparison
        Set<Class<?>> expected = new HashSet<>();
        for (String name : expectedNames) {
            expected.add(classFromString(name));
        }
        // Assert
        assertEquals(expected, actual,
                () -> "Unexpected supertype set for class " + clazz.getName() + ". " + description);
    }
}