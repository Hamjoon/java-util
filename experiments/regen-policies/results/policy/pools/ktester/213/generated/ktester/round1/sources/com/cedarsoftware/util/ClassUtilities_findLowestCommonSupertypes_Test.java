import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.junit.jupiter.MockitoExtension;
import java.io.Externalizable;
import java.io.Serializable;
import java.util.ArrayList;
import java.util.AbstractList;
import java.util.Collections;
import java.util.HashSet;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.NavigableSet;
import java.util.Set;
import java.util.SortedSet;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class ClassUtilities_findLowestCommonSupertypes_Test {

    /**
     * Default set of types that are always excluded from the result.
     */
    private static final Set<Class<?>> DEFAULT_EXCLUDED;

    class Impl1 implements SubInterface {
    }

    class Impl2 implements TestInterface {
    }

    /* ----------------------------------------------------------------------
       Test fixtures – simple hierarchy used by several test cases
    ---------------------------------------------------------------------- */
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

//     class Impl1 implements SubInterface {
    }

//     class Impl2 implements TestInterface {
    }

    /**
     * Provides a stream of arguments for the parameterized test covering most
     * of the JSON groups (those that expect a normal result, not an exception).
     */
    private static Stream<ArgumentsHolder> normalCaseProvider() {
        return Stream.of(new ArgumentsHolder(Integer.class, Integer.class, Set.of(Integer.class), "When both arguments refer to the same concrete class, the lowest common supertype set should contain only that class itself."), new ArgumentsHolder(Integer.class, Long.class, Set.of(Number.class, Comparable.class), "Integer and Long share Number as the lowest common concrete superclass and also implement the raw Comparable interface. Object, Serializable, Cloneable and Externalizable are excluded."), new ArgumentsHolder(Integer.class, String.class, Set.of(Comparable.class), "Integer and String have no common concrete superclass other than Object, but both implement the raw Comparable interface. After excluding Object and Serializable, only Comparable remains."), new ArgumentsHolder(ArrayList.class, AbstractList.class, Set.of(AbstractList.class), "ArrayList extends AbstractList, so the lowest common supertype is the superclass AbstractList itself."), new ArgumentsHolder(List.class, ArrayList.class, Set.of(List.class), "ArrayList implements List; the interface List is the most specific common type."), new ArgumentsHolder(SortedSet.class, NavigableSet.class, Set.of(Set.class), "SortedSet and NavigableSet both extend Set; Set is the lowest common superinterface after exclusions."), new ArgumentsHolder(int.class, Integer.class, Collections.emptySet(), "Primitive int and its wrapper Integer have no common supertype in the class hierarchy (Object is excluded), resulting in an empty set."));
    }

    /**
     * Returns all equally “lowest” common supertypes (classes or interfaces) that both
     * {@code classA} and {@code classB} share, automatically excluding {@code Object,
     * Serializable, Externalizable, Cloneable}. If the only common ancestor is one of the
     * excluded types, an empty set is returned.
     *
     * @param classA
     * 		first class, must not be {@code null}
     * @param classB
     * 		second class, must not be {@code null}
     * @return set of lowest common supertypes (never {@code null})
     * @throws NullPointerException
     * 		if either argument is {@code null}
     */
    public static Set<Class<?>> findLowestCommonSupertypes(Class<?> classA, Class<?> classB) {
        return findLowestCommonSupertypesExcluding(classA, classB, DEFAULT_EXCLUDED);
    }

    /**
     * Core implementation that allows the caller to specify a custom exclusion set.
     *
     * @param classA
     * 		first class, must not be {@code null}
     * @param classB
     * 		second class, must not be {@code null}
     * @param excluded
     * 		set of types to exclude from the result (may be {@code null})
     * @return set of lowest common supertypes
     * @throws NullPointerException
     * 		if either {@code classA} or {@code classB} is {@code null}
     */
    public static Set<Class<?>> findLowestCommonSupertypesExcluding(Class<?> classA, Class<?> classB, Set<Class<?>> excluded) {
        if (classA == null || classB == null) {
            throw new NullPointerException("Both class arguments must be non‑null");
        }
        // Gather all supertypes (including the class itself) for each argument.
        Set<Class<?>> aSupers = getAllSupertypes(classA);
        Set<Class<?>> bSupers = getAllSupertypes(classB);
        // Intersection → common supertypes.
        Set<Class<?>> common = new LinkedHashSet<>(aSupers);
        common.retainAll(bSupers);
        // Apply the exclusion list.
        if (excluded != null && !excluded.isEmpty()) {
            common.removeAll(excluded);
        } else {
            common.removeAll(DEFAULT_EXCLUDED);
        }
        if (common.isEmpty()) {
            return Collections.emptySet();
        }
        // Separate classes and interfaces.
        Set<Class<?>> classSet = new LinkedHashSet<>();
        Set<Class<?>> interfaceSet = new LinkedHashSet<>();
        for (Class<?> c : common) {
            if (c.isInterface()) {
                interfaceSet.add(c);
            } else {
                classSet.add(c);
            }
        }
        // If any class survived the exclusion, we return only the most specific classes.
        if (!classSet.isEmpty()) {
            Set<Class<?>> mostSpecificClasses = filterMostSpecificClasses(classSet);
            return Collections.unmodifiableSet(mostSpecificClasses);
        }
        // No class left – work with interfaces.
        boolean bothInterfaces = classA.isInterface() && classB.isInterface();
        Set<Class<?>> resultInterfaces;
        if (bothInterfaces) {
            // Keep the most *general* interfaces (i.e., drop sub‑interfaces).
            resultInterfaces = filterMostGeneralInterfaces(interfaceSet);
        } else {
            // Keep the most *specific* interfaces (i.e., drop super‑interfaces).
            resultInterfaces = filterMostSpecificInterfaces(interfaceSet);
        }
        return Collections.unmodifiableSet(resultInterfaces);
    }

    /**
     * Returns a set containing the class itself, all its super‑classes and all interfaces
     *  (recursively) implemented by the class hierarchy.
     */
    private static Set<Class<?>> getAllSupertypes(Class<?> clazz) {
        Set<Class<?>> result = new LinkedHashSet<>();
        collectSupertypes(clazz, result);
        return result;
    }

    private static void collectSupertypes(Class<?> clazz, Set<Class<?>> dest) {
        if (clazz == null || dest.contains(clazz)) {
            return;
        }
        dest.add(clazz);
        for (Class<?> iface : clazz.getInterfaces()) {
            collectSupertypes(iface, dest);
        }
        Class<?> superCls = clazz.getSuperclass();
        if (superCls != null) {
            collectSupertypes(superCls, dest);
        }
    }

    /**
     * Keeps only those classes that are not super‑classes of any other class in the set.
     */
    private static Set<Class<?>> filterMostSpecificClasses(Set<Class<?>> classes) {
        Set<Class<?>> result = new LinkedHashSet<>(classes);
        for (Class<?> c1 : classes) {
            for (Class<?> c2 : classes) {
                if (c1 != c2 && c1.isAssignableFrom(c2)) {
                    result.remove(c1);
                    break;
                }
            }
        }
        return result;
    }

    /**
     * Keeps only those interfaces that are not sub‑interfaces of any other interface in the set
     *  (i.e., retains the most general interfaces).
     */
    private static Set<Class<?>> filterMostGeneralInterfaces(Set<Class<?>> interfaces) {
        Set<Class<?>> result = new LinkedHashSet<>(interfaces);
        for (Class<?> i1 : interfaces) {
            for (Class<?> i2 : interfaces) {
                if (i1 != i2 && i1.isAssignableFrom(i2)) {
                    result.remove(i2);
                }
            }
        }
        return result;
    }

    /**
     * Keeps only those interfaces that are not super‑interfaces of any other interface in the set
     *  (i.e., retains the most specific interfaces).
     */
    private static Set<Class<?>> filterMostSpecificInterfaces(Set<Class<?>> interfaces) {
        Set<Class<?>> result = new LinkedHashSet<>(interfaces);
        for (Class<?> i1 : interfaces) {
            for (Class<?> i2 : interfaces) {
                if (i1 != i2 && i2.isAssignableFrom(i1)) {
                    result.remove(i2);
                }
            }
        }
        return result;
    }

    /* ----------------------------------------------------------------------
    Simple assertion helpers to avoid static imports from JUnit.
    ----------------------------------------------------------------------
     */
    private static void assertEquals(int expected, int actual, String message) {
        Assertions.assertEquals(expected, actual, message);
    }

    private static void assertTrue(boolean condition, String message) {
        Assertions.assertTrue(condition, message);
    }

    private static void assertThrows(Class<? extends Throwable> expectedType, Runnable executable) {
        Assertions.assertThrows(expectedType, executable::run);
    }

    /* ----------------------------------------------------------------------
    1) Basic common‑supertype detection
    ----------------------------------------------------------------------
     */
//     @Test
//     @DisplayName("Common superclass is returned as the only lowest supertype")
//     void testFindLowestCommonSupertypes_CommonSuperclass() {
//         Set<Class<?>> result = ClassUtilities.findLowestCommonSupertypes(SubClass.class, TestClass.class);
//         assertEquals(1, result.size(), "Exactly one lowest common supertype expected");
//         assertTrue(result.contains(TestClass.class), "Result should contain TestClass");
//     }

    /* ----------------------------------------------------------------------
    2) Common interface detection (multiple inheritance via interfaces)
    ----------------------------------------------------------------------
     */
//     @Test
//     @DisplayName("Common interface is returned when classes share it")
//     void testFindLowestCommonSupertypes_CommonInterface() {
//         class Impl1 implements SubInterface {
//         }
//         class Impl2 implements TestInterface {
//         }
//         Set<Class<?>> result = ClassUtilities.findLowestCommonSupertypes(Impl1.class, Impl2.class);
//         // The lowest common supertype should be TestInterface (the shared interface)
//         assertEquals(1, result.size(), "Exactly one lowest common supertype expected");
//         assertTrue(result.contains(TestInterface.class), "Result should contain TestInterface");
//     }

    /* ----------------------------------------------------------------------
    3) No common supertype other than the default excluded ones
    ----------------------------------------------------------------------
     */
//     @Test
//     @DisplayName("When only Object (and other defaults) are common, the result is empty")
//     void testFindLowestCommonSupertypes_NoneOtherThanDefaults() {
//         Set<Class<?>> result = ClassUtilities.findLowestCommonSupertypes(Runnable.class, Error.class);
//         assertTrue(result.isEmpty(), "Result should be empty because only Object/Serializable/etc. are common");
//     }

    /* ----------------------------------------------------------------------
    4) Excluding a custom set – the public overload delegates to the core
    ----------------------------------------------------------------------
     */
//     @Test
//     @DisplayName("Excluding a custom set works as expected")
//     void testFindLowestCommonSupertypesExcludingCustomSet() {
//         Set<Class<?>> excluded = new HashSet<>(Collections.singletonList(TestInterface.class));
//         Set<Class<?>> result = ClassUtilities.findLowestCommonSupertypesExcluding(SubClass.class, SubClass.class, excluded);
//         // SubClass is the same class, but we excluded its only interface, so the lowest
//         // common supertype should be the class itself.
//         assertEquals(1, result.size(), "One lowest common supertype expected after exclusion");
//         assertTrue(result.contains(SubClass.class), "Result should contain SubClass itself");
//     }

    /* ----------------------------------------------------------------------
    5) Null arguments – the utility is expected to reject nulls
    ----------------------------------------------------------------------
     */
//     @Test
//     @DisplayName("Null arguments cause NullPointerException")
//     void testFindLowestCommonSupertypes_NullArguments() {
//         assertThrows(NullPointerException.class, () -> ClassUtilities.findLowestCommonSupertypes(null, String.class));
//         assertThrows(NullPointerException.class, () -> ClassUtilities.findLowestCommonSupertypes(String.class, null));
//         assertThrows(NullPointerException.class, () -> ClassUtilities.findLowestCommonSupertypes(null, null));
//     }

//     @ParameterizedTest(name = "{index}: {3}")
//     @MethodSource("normalCaseProvider")
//     @DisplayName("Parameterized tests for findLowestCommonSupertypes (normal cases)")
//     void testFindLowestCommonSupertypes_Parameterized(ArgumentsHolder holder) {
//         Set<Class<?>> actual = ClassUtilities.findLowestCommonSupertypes(holder.classA, holder.classB);
//         assertEquals(holder.expected.size(), actual.size(), "Expected size mismatch for inputs: " + holder.classA + " & " + holder.classB);
//         assertTrue(actual.containsAll(holder.expected), "Result set does not contain all expected types for inputs: " + holder.classA + " & " + holder.classB);
//     }

    /**
     * Tests that a NullPointerException is thrown when either or both arguments are null.
     */
//     @Test
//     @DisplayName("Both arguments null should throw NullPointerException")
//     void testFindLowestCommonSupertypes_BothNull() {
//         assertThrows(NullPointerException.class, () -> ClassUtilities.findLowestCommonSupertypes(null, null));
//     }

    /**
     * Tests that a NullPointerException is thrown when the first argument is null.
     */
//     @Test
//     @DisplayName("First argument null should throw NullPointerException")
//     void testFindLowestCommonSupertypes_FirstNull() {
//         assertThrows(NullPointerException.class, () -> ClassUtilities.findLowestCommonSupertypes(null, String.class));
//     }

    /**
     * Tests that a NullPointerException is thrown when the second argument is null.
     */
//     @Test
//     @DisplayName("Second argument null should throw NullPointerException")
//     void testFindLowestCommonSupertypes_SecondNull() {
//         assertThrows(NullPointerException.class, () -> ClassUtilities.findLowestCommonSupertypes(String.class, null));
//     }
}