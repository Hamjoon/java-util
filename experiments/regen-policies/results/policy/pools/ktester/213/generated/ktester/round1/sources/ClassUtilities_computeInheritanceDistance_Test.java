package com.cedarsoftware.util;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.*;
import java.util.stream.Stream;

class ClassUtilities_computeInheritanceDistance_Test {

    /* -----------------------------------------------------------------
     *  Test data – simple class hierarchy used by several tests.
     * ----------------------------------------------------------------- */
    interface TestInterface {
    }

    interface SubInterface extends TestInterface {
    }

    static class TestClass {
    }

    static class SubClass extends TestClass implements TestInterface {
    }

    /**
     * Supplies test arguments derived from the JSON test matrix.
     *
     * <p>The helper {@code resolveClass(String)} converts a textual representation
     * (e.g. {@code "int"} or {@code "java.util.ArrayList"}) into the appropriate
     * {@link Class} object, handling primitives, primitive wrappers and regular
     * reference types.</p>
     */
    private static Stream<Arguments> inheritanceDistanceProvider() {
        return Stream.of(// Null handling (already covered above, but kept for completeness)
        args(resolveClass(null), resolveClass("java.lang.String"), -1, "Source is null, destination non‑null → -1"), args(resolveClass("java.lang.String"), resolveClass(null), -1, "Destination is null, source non‑null → -1"), args(resolveClass(null), resolveClass(null), -1, "Both parameters null → -1"), // Identity
        args(resolveClass("java.lang.String"), resolveClass("java.lang.String"), 0, "Same class (String) → 0"), args(resolveClass("int"), resolveClass("int"), 0, "Same primitive (int) → 0"), // Direct Superclass
        args(resolveClass("java.util.ArrayList"), resolveClass("java.util.AbstractList"), 1, "ArrayList → AbstractList (direct) → 1"), args(resolveClass("java.util.AbstractList"), resolveClass("java.util.AbstractCollection"), 1, "AbstractList → AbstractCollection (direct) → 1"), // Interface Implementation
        args(resolveClass("java.util.ArrayList"), resolveClass("java.util.List"), 1, "ArrayList implements List directly → 1"), args(resolveClass("java.util.HashMap"), resolveClass("java.util.Map"), 1, "HashMap implements Map directly → 1"), // Multiple Level Inheritance
        args(resolveClass("java.util.ArrayList"), resolveClass("java.util.Collection"), 2, "ArrayList → AbstractList → AbstractCollection → Collection → 2"), args(resolveClass("java.util.ArrayList"), resolveClass("java.lang.Object"), 3, "ArrayList → AbstractList → AbstractCollection → Object → 3"), // Unrelated Classes
        args(resolveClass("java.lang.String"), resolveClass("java.util.List"), -1, "String unrelated to List → -1"), args(resolveClass("java.util.HashSet"), resolveClass("java.time.LocalDate"), -1, "HashSet unrelated to LocalDate → -1"), // Primitive Types
        args(resolveClass("int"), resolveClass("long"), -1, "Different primitives (int → long) → -1"), args(resolveClass("boolean"), resolveClass("boolean"), 0, "Same primitive (boolean) → 0"), args(resolveClass("int"), resolveClass("java.lang.Integer"), -1, "Primitive int → wrapper Integer (treated as unrelated) → -1"), // Wrapper Types
        args(resolveClass("java.lang.Integer"), resolveClass("java.lang.Number"), 1, "Integer → Number → 1"), args(resolveClass("java.lang.Double"), resolveClass("java.lang.Object"), 2, "Double → Number → Object → 2"), // Enum Types
        args(resolveClass("java.time.DayOfWeek"), resolveClass("java.lang.Enum"), 1, "Enum DayOfWeek → Enum → 1"), // Interface to Object
        args(resolveClass("java.util.List"), resolveClass("java.lang.Object"), 1, "Interface List → Object (implicit) → 1"));
    }

    /**
     * Helper to create an {@link Arguments} instance.
     */
    private static Arguments args(Class<?> source, Class<?> destination, int expected, String description) {
        return Arguments.of(source, destination, expected, description);
    }

    /**
     * Resolves a textual class name to a {@link Class} instance.
     *
     * <p>Supported formats:
     * <ul>
     *   <li>Fully‑qualified class name, e.g. {@code "java.util.ArrayList"}</li>
     *   <li>Primitive name, e.g. {@code "int"}, {@code "boolean"}, etc.</li>
     *   <li>Special case {@code null} (returns {@code null})</li>
     * </ul>
     * </p>
     *
     * @param name the textual representation, may be {@code null}
     * @return the corresponding {@link Class} object or {@code null}
     */
    private static Class<?> resolveClass(String name) {
        if (name == null) {
            return null;
        }
        switch(name) {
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
                try {
                    return Class.forName(name);
                } catch (ClassNotFoundException e) {
                    throw new IllegalArgumentException("Unable to resolve class name: " + name, e);
                }
        }
    }

    /* -----------------------------------------------------------------
     *  1. Null handling
     * ----------------------------------------------------------------- */
    @Test
    @DisplayName("computeInheritanceDistance returns -1 when either argument is null")
    void testNullArguments() {
        assertEquals(-1, ClassUtilities.computeInheritanceDistance(null, null), "Both null should yield -1");
        assertEquals(-1, ClassUtilities.computeInheritanceDistance(String.class, null), "Destination null should yield -1");
        assertEquals(-1, ClassUtilities.computeInheritanceDistance(null, Integer.class), "Source null should yield -1");
    }

    /* -----------------------------------------------------------------
     *  2. Same‑class cases
     * ----------------------------------------------------------------- */
    @Test
    @DisplayName("computeInheritanceDistance returns 0 when source equals destination")
    void testSameClass() {
        assertEquals(0, ClassUtilities.computeInheritanceDistance(String.class, String.class));
        assertEquals(0, ClassUtilities.computeInheritanceDistance(int.class, int.class));
        assertEquals(0, ClassUtilities.computeInheritanceDistance(void.class, void.class));
    }

    /* -----------------------------------------------------------------
     *  3. Primitive handling
     * ----------------------------------------------------------------- */
    @Test
    @DisplayName("Primitive types are only considered equal to the same primitive")
    void testPrimitiveMismatches() {
        // Different primitives → -1
        assertEquals(-1, ClassUtilities.computeInheritanceDistance(int.class, long.class));
        // Primitive vs. wrapper → falls back to hierarchy lookup, which yields -1
        assertEquals(-1, ClassUtilities.computeInheritanceDistance(int.class, Integer.class));
        // Wrapper vs. primitive → same logic
        assertEquals(-1, ClassUtilities.computeInheritanceDistance(Integer.class, int.class));
    }

    /* -----------------------------------------------------------------
     *  4. Direct inheritance (class → superclass)
     * ----------------------------------------------------------------- */
    @Test
    @DisplayName("Distance from subclass to its direct superclass is 1")
    void testSubclassToSuperclass() {
        int distance = ClassUtilities.computeInheritanceDistance(SubClass.class, TestClass.class);
        assertEquals(1, distance, "SubClass → TestClass should be distance 1");
    }

    /* -----------------------------------------------------------------
     *  5. Interface implementation distance
     * ----------------------------------------------------------------- */
    @Test
    @DisplayName("Distance from subclass to an implemented interface is 1")
    void testSubclassToInterface() {
        int distance = ClassUtilities.computeInheritanceDistance(SubClass.class, TestInterface.class);
        assertEquals(1, distance, "SubClass → TestInterface should be distance 1");
    }

    /* -----------------------------------------------------------------
     *  6. Multi‑step inheritance (including Object)
     * ----------------------------------------------------------------- */
    @Test
    @DisplayName("Distance to Object reflects the full inheritance chain")
    void testDistanceToObject() {
        // SubClass → TestClass → Object = 2 steps
        int distance = ClassUtilities.computeInheritanceDistance(SubClass.class, Object.class);
        assertEquals(2, distance, "SubClass → Object should be distance 2");
    }

    /* -----------------------------------------------------------------
     *  7. Interface hierarchy
     * ----------------------------------------------------------------- */
    @Test
    @DisplayName("Distance through an extended interface is 1")
    void testSubInterfaceToSuperInterface() {
        int distance = ClassUtilities.computeInheritanceDistance(SubInterface.class, TestInterface.class);
        assertEquals(1, distance, "SubInterface → TestInterface should be distance 1");
    }

    /* -----------------------------------------------------------------
     *  8. No relationship returns -1
     * ----------------------------------------------------------------- */
    @Test
    @DisplayName("Unrelated classes return -1")
    void testUnrelatedClasses() {
        int distance = ClassUtilities.computeInheritanceDistance(String.class, Integer.class);
        assertEquals(-1, distance, "String → Integer have no inheritance relationship");
    }

    /* -----------------------------------------------------------------
     *  Parameterized tests generated from the supplied JSON data.
     * ----------------------------------------------------------------- */
    @ParameterizedTest(name = "{index}: {3}")
    @MethodSource("inheritanceDistanceProvider")
    void testComputeInheritanceDistanceParameterized(Class<?> source, Class<?> destination, int expected, String description) {
        int actual = ClassUtilities.computeInheritanceDistance(source, destination);
        assertEquals(expected, actual, description);
    }
}
