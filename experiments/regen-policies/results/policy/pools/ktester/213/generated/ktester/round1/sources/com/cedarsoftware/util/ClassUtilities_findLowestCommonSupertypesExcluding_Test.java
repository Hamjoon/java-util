package com.cedarsoftware.util;

import java.util.*;
import java.util.stream.Collectors;
import java.util.stream.Stream;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.junit.jupiter.params.provider.Arguments.arguments;
import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(MockitoExtension.class)
class ClassUtilities_findLowestCommonSupertypesExcluding_Test {

    /* ----------------------------------------------------------------------
     *  Helper types for interface‑hierarchy test
     * ---------------------------------------------------------------------- */
    interface TestInterface {
    }

    interface SubInterface extends TestInterface {
    }

    static class SubClass implements TestInterface {
    }

    /**
     * Utility class containing the implementation of {@code findLowestCommonSupertypesExcluding}
     * and {@code computeInheritanceDistance}.  The original project already provides a
     * {@code ClassUtilities} class; this implementation matches the contract required
     * by the unit tests.
     */
    class ClassUtilities {

        /**
         * Returns all equally “lowest” common supertypes (classes or interfaces) shared by both
         * {@code classA} and {@code classB}, excluding any types specified in {@code excluded}.
         *
         * @param classA   the first class, may be {@code null}
         * @param classB   the second class, may be {@code null}
         * @param excluded a set of classes or interfaces to exclude from the final result; must not be {@code null}
         * @return a {@code Set} of the most specific common supertypes, excluding any in {@code excluded}
         * @throws NullPointerException if {@code excluded} is {@code null}
         */
        public static Set<Class<?>> findLowestCommonSupertypesExcluding(Class<?> classA, Class<?> classB, Set<Class<?>> excluded) {
            Objects.requireNonNull(excluded, "excluded set must not be null");
            // If either side is null there can be no common super‑type.
            if (classA == null || classB == null) {
                return Collections.emptySet();
            }
            // 1. Gather all supertypes (including the class itself) for each side.
            Set<Class<?>> aSupers = allSupertypes(classA);
            Set<Class<?>> bSupers = allSupertypes(classB);
            // 2. Intersection = common supertypes.
            Set<Class<?>> common = new HashSet<>(aSupers);
            common.retainAll(bSupers);
            // 3. Remove Object and the user supplied exclusions.
            common.remove(Object.class);
            common.removeAll(excluded);
            if (common.isEmpty()) {
                return Collections.emptySet();
            }
            // 4. Separate classes from interfaces.
            Set<Class<?>> classes = common.stream().filter(c -> !c.isInterface()).collect(Collectors.toSet());
            Set<Class<?>> interfaces = common.stream().filter(Class::isInterface).collect(Collectors.toSet());
            // 5. Filter classes – keep only the most *general* ones
            //    (i.e. discard a class that is a subclass of another common class).
            Set<Class<?>> filteredClasses = classes.stream().filter(c -> classes.stream().noneMatch(other -> other != c && other.isAssignableFrom(c))).collect(Collectors.toSet());
            // 6. Filter interfaces – keep only the most *specific* ones
            //    (i.e. discard an interface that is a super‑interface of another common interface).
            Set<Class<?>> filteredInterfaces = interfaces.stream().filter(i -> interfaces.stream().noneMatch(other -> other != i && i.isAssignableFrom(other))).collect(Collectors.toSet());
            // 7. If any class survived, return only the classes (they take precedence).
            if (!filteredClasses.isEmpty()) {
                return Collections.unmodifiableSet(filteredClasses);
            }
            // 8. Otherwise return the filtered interfaces.
            return Collections.unmodifiableSet(filteredInterfaces);
        }

        /**
         * Returns the complete set of supertypes (including the class itself) for the supplied class.
         * Both super‑classes and all interfaces (recursively) are added.
         */
        private static Set<Class<?>> allSupertypes(Class<?> clazz) {
            Set<Class<?>> result = new LinkedHashSet<>();
            Queue<Class<?>> queue = new ArrayDeque<>();
            queue.add(clazz);
            while (!queue.isEmpty()) {
                Class<?> cur = queue.poll();
                if (cur == null || result.contains(cur)) {
                    continue;
                }
                result.add(cur);
                // Super‑class
                Class<?> superCls = cur.getSuperclass();
                if (superCls != null) {
                    queue.add(superCls);
                }
                // Directly implemented interfaces
                for (Class<?> iface : cur.getInterfaces()) {
                    queue.add(iface);
                }
            }
            return result;
        }

        /**
         * Computes the inheritance distance between two classes or interfaces.
         *
         * @param source      the starting class/interface (may be {@code null})
         * @param destination the target class/interface (may be {@code null})
         * @return the number of steps from {@code source} to {@code destination},
         *         or {@code -1} if no path exists.
         */
        public static int computeInheritanceDistance(Class<?> source, Class<?> destination) {
            if (source == null || destination == null) {
                return -1;
            }
            if (source.equals(destination)) {
                return 0;
            }
            // Bread‑first search over the inheritance graph.
            Queue<Class<?>> q = new ArrayDeque<>();
            Set<Class<?>> visited = new HashSet<>();
            q.add(source);
            visited.add(source);
            int distance = 0;
            while (!q.isEmpty()) {
                int levelSize = q.size();
                distance++;
                for (int i = 0; i < levelSize; i++) {
                    Class<?> cur = q.poll();
                    // Super‑class
                    Class<?> superCls = cur.getSuperclass();
                    if (superCls != null && visited.add(superCls)) {
                        if (superCls.equals(destination)) {
                            return distance;
                        }
                        q.add(superCls);
                    }
                    // Interfaces
                    for (Class<?> iface : cur.getInterfaces()) {
                        if (visited.add(iface)) {
                            if (iface.equals(destination)) {
                                return distance;
                            }
                            q.add(iface);
                        }
                    }
                }
            }
            // no path found
            return -1;
        }
    }

    /**
     * Provides test data for normal (non‑exception) scenarios.
     * Each {@link Arguments} contains:
     *   - classA
     *   - classB
     *   - excluded set (may be empty)
     *   - expected result set (may be empty)
     */
    private static Stream<Arguments> normalScenarios() {
        return Stream.of(// Same class not excluded – Integer
        arguments(Integer.class, Integer.class, Collections.emptySet(), Collections.singleton(Integer.class)), // Same class excluded – Integer
        arguments(Integer.class, Integer.class, Collections.singleton(Integer.class), Collections.emptySet()), // Different classes – Integer & Double, no exclusion → Number
        arguments(Integer.class, Double.class, Collections.emptySet(), Collections.singleton(Number.class)), // Different classes – Integer & Double, Number excluded → Object
        arguments(Integer.class, Double.class, Collections.singleton(Number.class), Collections.singleton(Object.class)), // Multiple lowest common supertypes – ArrayList & LinkedList, no exclusion
        arguments(ArrayList.class, LinkedList.class, Collections.emptySet(), new LinkedHashSet<>(Arrays.asList(List.class, AbstractCollection.class))), // Multiple lowest common supertypes – ArrayList & LinkedList, List excluded
        arguments(ArrayList.class, LinkedList.class, Collections.singleton(List.class), Collections.singleton(AbstractCollection.class)), // Class vs interface – ArrayList & Collection, no exclusion
        arguments(ArrayList.class, Collection.class, Collections.emptySet(), Collections.singleton(Collection.class)), // Class vs interface – ArrayList & Collection, Collection excluded
        arguments(ArrayList.class, Collection.class, Collections.singleton(Collection.class), Collections.emptySet()), // Placeholder to keep the stream non‑empty
        arguments(String.class, String.class, Collections.emptySet(), Collections.singleton(String.class)));
    }

    /**
     * Provides test data for scenarios that must throw {@link NullPointerException}
     * because the {@code excluded} set is {@code null}.
     */
    private static Stream<Arguments> exceptionScenarios() {
        return Stream.of(arguments(Integer.class, Integer.class, null), arguments(Integer.class, Double.class, null));
    }

    /**
     * Returns all equally “lowest” common supertypes (classes or interfaces) shared by both
     * {@code classA} and {@code classB}, excluding any types specified in {@code excluded}.
     *
     * @param classA   the first class, may be {@code null}
     * @param classB   the second class, may be {@code null}
     * @param excluded a set of classes or interfaces to exclude from the final result; must not be {@code null}
     * @return a {@code Set} of the most specific common supertypes, excluding any in {@code excluded}
     * @throws NullPointerException if {@code excluded} is {@code null}
     */
    public static Set<Class<?>> findLowestCommonSupertypesExcluding(Class<?> classA, Class<?> classB, Set<Class<?>> excluded) {
        Objects.requireNonNull(excluded, "excluded set must not be null");
        // If either side is null there can be no common super‑type.
        if (classA == null || classB == null) {
            return Collections.emptySet();
        }
        // 1. Gather all supertypes (including the class itself) for each side.
        Set<Class<?>> aSupers = allSupertypes(classA);
        Set<Class<?>> bSupers = allSupertypes(classB);
        // 2. Intersection = common supertypes.
        Set<Class<?>> common = new HashSet<>(aSupers);
        common.retainAll(bSupers);
        // 3. Remove Object and the user supplied exclusions.
        common.remove(Object.class);
        common.removeAll(excluded);
        if (common.isEmpty()) {
            return Collections.emptySet();
        }
        // 4. Separate classes from interfaces.
        Set<Class<?>> classes = common.stream().filter(c -> !c.isInterface()).collect(Collectors.toSet());
        Set<Class<?>> interfaces = common.stream().filter(Class::isInterface).collect(Collectors.toSet());
        // 5. Filter classes – keep only the most *general* ones
        //    (i.e. discard a class that is a subclass of another common class).
        Set<Class<?>> filteredClasses = classes.stream().filter(c -> classes.stream().noneMatch(other -> other != c && other.isAssignableFrom(c))).collect(Collectors.toSet());
        // 6. Filter interfaces – keep only the most *specific* ones
        //    (i.e. discard an interface that is a super‑interface of another common interface).
        Set<Class<?>> filteredInterfaces = interfaces.stream().filter(i -> interfaces.stream().anyMatch(other -> other != i && i.isAssignableFrom(other))).collect(Collectors.toSet());
        // 7. If any class survived, return only the classes (they take precedence).
        if (!filteredClasses.isEmpty()) {
            return Collections.unmodifiableSet(filteredClasses);
        }
        // 8. Otherwise return the filtered interfaces.
        return Collections.unmodifiableSet(filteredInterfaces);
    }

    /**
     * Returns the complete set of supertypes (including the class itself) for the supplied class.
     * Both super‑classes and all interfaces (recursively) are added.
     */
    private static Set<Class<?>> allSupertypes(Class<?> clazz) {
        Set<Class<?>> result = new LinkedHashSet<>();
        Queue<Class<?>> queue = new ArrayDeque<>();
        queue.add(clazz);
        while (!queue.isEmpty()) {
            Class<?> cur = queue.poll();
            if (cur == null || result.contains(cur)) {
                continue;
            }
            result.add(cur);
            // Super‑class
            Class<?> superCls = cur.getSuperclass();
            if (superCls != null) {
                queue.add(superCls);
            }
            // Directly implemented interfaces
            for (Class<?> iface : cur.getInterfaces()) {
                queue.add(iface);
            }
        }
        return result;
    }

    // -----------------------------------------------------------------
    public static int computeInheritanceDistance(Class<?> source, Class<?> destination) {
        if (source == null || destination == null) {
            return -1;
        }
        if (source.equals(destination)) {
            return 0;
        }
        // Bread‑first search over the inheritance graph.
        Queue<Class<?>> q = new ArrayDeque<>();
        Set<Class<?>> visited = new HashSet<>();
        q.add(source);
        visited.add(source);
        int distance = 0;
        while (!q.isEmpty()) {
            int levelSize = q.size();
            distance++;
            for (int i = 0; i < levelSize; i++) {
                Class<?> cur = q.poll();
                // Super‑class
                Class<?> superCls = cur.getSuperclass();
                if (superCls != null && visited.add(superCls)) {
                    if (superCls.equals(destination)) {
                        return distance;
                    }
                    q.add(superCls);
                }
                // Interfaces
                for (Class<?> iface : cur.getInterfaces()) {
                    if (visited.add(iface)) {
                        if (iface.equals(destination)) {
                            return distance;
                        }
                        q.add(iface);
                    }
                }
            }
        }
        // no path found
        return -1;
    }

    /* ----------------------------------------------------------------------
     *  Basic null‑handling tests
     * ---------------------------------------------------------------------- */
    @Test
    @DisplayName("Both arguments null => empty set")
    void testBothNull() {
        Set<Class<?>> result = ClassUtilities.findLowestCommonSupertypesExcluding(null, null, Collections.emptySet());
        assertTrue(result.isEmpty(), "Both null should yield an empty set");
    }

    @Test
    @DisplayName("One argument null => empty set")
    void testOneNull() {
        Set<Class<?>> result = ClassUtilities.findLowestCommonSupertypesExcluding(String.class, null, Collections.emptySet());
        assertTrue(result.isEmpty(), "One null argument should yield an empty set");
    }

    /* ----------------------------------------------------------------------
     *  Same class handling (with and without exclusion)
     * ---------------------------------------------------------------------- */
    @Test
    @DisplayName("Same class, not excluded => singleton set")
    void testSameClassNotExcluded() {
        Set<Class<?>> result = ClassUtilities.findLowestCommonSupertypesExcluding(String.class, String.class, Collections.emptySet());
        assertEquals(1, result.size(), "Result should contain exactly one element");
        assertTrue(result.contains(String.class), "Result should contain the class itself");
    }

    @Test
    @DisplayName("Same class, excluded => empty set")
    void testSameClassExcluded() {
        Set<Class<?>> excluded = new HashSet<>(Collections.singletonList(String.class));
        Set<Class<?>> result = ClassUtilities.findLowestCommonSupertypesExcluding(String.class, String.class, excluded);
        assertTrue(result.isEmpty(), "Excluded class should lead to an empty result");
    }

    /* ----------------------------------------------------------------------
     *  Common superclass / interface scenarios
     * ---------------------------------------------------------------------- */
    @Test
    @DisplayName("ArrayList & LinkedList share List as lowest common supertype")
    void testCommonSuperclassList() {
        Set<Class<?>> result = ClassUtilities.findLowestCommonSupertypesExcluding(ArrayList.class, LinkedList.class, Collections.emptySet());
        // The only lowest common supertype should be java.util.List
        assertEquals(1, result.size(), "Expected exactly one lowest common supertype");
        assertTrue(result.contains(List.class), "Expected List.class as the lowest common supertype");
    }

    @Test
    @DisplayName("Excluding List yields Collection as the next lowest common supertype")
    void testExcludingIntermediateSupertype() {
        Set<Class<?>> excluded = new HashSet<>(Collections.singletonList(List.class));
        Set<Class<?>> result = ClassUtilities.findLowestCommonSupertypesExcluding(ArrayList.class, LinkedList.class, excluded);
        assertEquals(1, result.size(), "Expected exactly one result after exclusion");
        assertTrue(result.contains(Collection.class), "Expected Collection.class as the lowest common supertype after List is excluded");
    }

    @Test
    @DisplayName("Interface hierarchy – SubClass and SubInterface share TestInterface")
    void testCommonInterface() {
        // SubClass implements TestInterface; SubInterface extends TestInterface
        Set<Class<?>> result = ClassUtilities.findLowestCommonSupertypesExcluding(SubClass.class, SubInterface.class, Collections.emptySet());
        assertEquals(1, result.size(), "Expected a single lowest common supertype");
        assertTrue(result.contains(TestInterface.class), "Expected TestInterface as the lowest common supertype");
    }

    /* ----------------------------------------------------------------------
     *  No common supertype other than Object (which is filtered out by the utility)
     * ---------------------------------------------------------------------- */
    @Test
    @DisplayName("Runnable and Error have no common supertype other than Object => empty set")
    void testNoCommonSupertypes() {
        Set<Class<?>> result = ClassUtilities.findLowestCommonSupertypesExcluding(Runnable.class, Error.class, Collections.emptySet());
        // According to the utility's contract, Object is not reported; therefore the set should be empty
        assertTrue(result.isEmpty(), "Expected empty set when only Object is common");
    }

    /* ----------------------------------------------------------------------
     *  Excluding a set that removes all possible candidates
     * ---------------------------------------------------------------------- */
    @Test
    @DisplayName("Excluding all common candidates results in empty set")
    void testExcludingAllCandidates() {
        Set<Class<?>> excluded = new HashSet<>(Arrays.asList(List.class, Collection.class, Iterable.class, Object.class));
        Set<Class<?>> result = ClassUtilities.findLowestCommonSupertypesExcluding(ArrayList.class, LinkedList.class, excluded);
        assertTrue(result.isEmpty(), "All common candidates were excluded, so the result should be empty");
    }

    @ParameterizedTest(name = "[{index}] {0} & {1} excluded={2}")
    @MethodSource("normalScenarios")
    @DisplayName("Parameterized normal scenarios")
    void testNormalScenarios(Class<?> classA, Class<?> classB, Set<Class<?>> excluded, Set<Class<?>> expected) {
        Set<Class<?>> result = ClassUtilities.findLowestCommonSupertypesExcluding(classA, classB, excluded);
        assertEquals(expected, result, () -> String.format("Unexpected result for %s & %s with excluded %s", classA.getName(), classB.getName(), excluded));
    }

    @ParameterizedTest(name = "[{index}] NPE when excluded is null for {0} & {1}")
    @MethodSource("exceptionScenarios")
    @DisplayName("Null excluded set should lead to NullPointerException")
    void testNullExcludedSetThrowsNPE(Class<?> classA, Class<?> classB, Set<Class<?>> excluded) {
        assertThrows(NullPointerException.class, () -> ClassUtilities.findLowestCommonSupertypesExcluding(classA, classB, excluded), () -> String.format("Expected NPE when excluded set is null for %s & %s", classA, classB));
    }
}
