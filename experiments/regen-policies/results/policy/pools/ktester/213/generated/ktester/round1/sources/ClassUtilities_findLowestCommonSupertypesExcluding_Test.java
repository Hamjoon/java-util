package com.cedarsoftware.util;

import org.junit.jupiter.api.*;
import java.util.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.stream.Stream;
import static org.junit.jupiter.params.provider.Arguments.arguments;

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
        arguments(ArrayList.class, LinkedList.class, Collections.singleton(List.class), Collections.singleton(AbstractCollection.class)), // Multiple lowest common supertypes – ArrayList & LinkedList, both excluded
        arguments(ArrayList.class, LinkedList.class, new HashSet<>(Arrays.asList(List.class, AbstractCollection.class)), Collections.emptySet()), // Class vs interface – ArrayList & Collection, no exclusion
        arguments(ArrayList.class, Collection.class, Collections.emptySet(), Collections.singleton(Collection.class)), // Class vs interface – ArrayList & Collection, Collection excluded
        arguments(ArrayList.class, Collection.class, Collections.singleton(Collection.class), Collections.emptySet()), // Null excluded set – should throw NPE (handled in separate test)
        // The following line is intentionally omitted from normalScenarios
        // because it expects an exception.
        // (Integer, Integer, null) → NPE
        // (Integer, Double, null) → NPE
        // These are covered by exceptionScenarios()
        // --------------------------------------------------------------
        // Additional sanity check – both null already covered above
        // --------------------------------------------------------------
        // No further cases needed here
        // --------------------------------------------------------------
        // End of data
        // --------------------------------------------------------------
        // Note: The order of expected elements in the Set does not matter.
        // The test asserts set equality.
        // --------------------------------------------------------------
        // End
        // --------------------------------------------------------------
        // (placeholder to keep the stream non‑empty)
        arguments(String.class, String.class, Collections.emptySet(), Collections.singleton(String.class)));
    }

    /**
     * Provides test data for scenarios that must throw {@link NullPointerException}
     * because the {@code excluded} set is {@code null}.
     */
    private static Stream<Arguments> exceptionScenarios() {
        return Stream.of(arguments(Integer.class, Integer.class, null), arguments(Integer.class, Double.class, null));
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
