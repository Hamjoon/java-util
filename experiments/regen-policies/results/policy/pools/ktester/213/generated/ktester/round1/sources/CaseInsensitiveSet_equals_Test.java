package com.cedarsoftware.util;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.concurrent.ConcurrentSkipListSet;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class CaseInsensitiveSet_equals_Test {

    private CaseInsensitiveSet<Object> referenceSet;

    private Set<Object> otherSet;

    @BeforeEach
    void setupBeforeEach() {
        // Initialise a canonical set containing three case‑insensitive strings
        referenceSet = new CaseInsensitiveSet<>();
        referenceSet.add("One");
        referenceSet.add("Two");
        referenceSet.add("Three");
        // A fresh mutable Set that can be configured per test
        otherSet = new CaseInsensitiveSet<>();
    }

    @AfterEach
    void teardownAfterEach() {
        // Clear references to help GC and avoid accidental cross‑test contamination
        referenceSet.clear();
        otherSet.clear();
    }

    private static Stream<Arguments> emptySetProvider() {
        return Stream.of(// empty HashSet
        Arguments.of(new HashSet<>()), // empty TreeSet
        Arguments.of(new TreeSet<>()));
    }

    private static Stream<Arguments> differentImplementationProvider() {
        // TreeSet with case‑insensitive comparator
        Set<String> treeSet = new TreeSet<>(String.CASE_INSENSITIVE_ORDER);
        treeSet.addAll(Arrays.asList("gamma", "Delta", "epsilon"));
        // ConcurrentSkipListSet with case‑insensitive comparator
        Set<String> concurrentSet = new ConcurrentSkipListSet<>(String.CASE_INSENSITIVE_ORDER);
        concurrentSet.addAll(Arrays.asList("GAMMA", "delta", "Epsilon"));
        return Stream.of(Arguments.of(treeSet), Arguments.of(concurrentSet));
    }

    @Test
    void equalsSameReferenceReturnsTrue() {
        assertTrue(referenceSet.equals(referenceSet), "A set should be equal to itself");
    }

    @Test
    void equalsNullReturnsFalse() {
        assertFalse(referenceSet.equals(null), "A set should not be equal to null");
    }

    @Test
    void equalsDifferentClassReturnsFalse() {
        assertFalse(referenceSet.equals("not a set"), "A set should not be equal to an object of another type");
    }

    @Test
    void equalsSameElementsCaseInsensitiveReturnsTrue() {
        // different case
        otherSet.add("ONE");
        // different case
        otherSet.add("two");
        // same case as original
        otherSet.add("Three");
        assertTrue(referenceSet.equals(otherSet), "Sets with same logical elements (case‑insensitive) must be equal");
    }

    @Test
    void equalsDifferentSizeReturnsFalse() {
        otherSet.addAll(referenceSet);
        otherSet.add("extra");
        assertFalse(referenceSet.equals(otherSet), "Sets of different size must not be equal");
    }

    @Test
    void equalsMissingElementReturnsFalse() {
        otherSet.addAll(referenceSet);
        otherSet.remove("Two");
        assertFalse(referenceSet.equals(otherSet), "Sets missing an element must not be equal");
    }

    @Test
    void equalsWithNonStringElements() {
        // Populate both sets with a mixture of Strings and non‑String objects
        referenceSet.add(42);
        referenceSet.add(UUID.randomUUID());
        otherSet.addAll(referenceSet);
        // Change case of the string elements – non‑String elements stay unchanged
        otherSet.remove("One");
        otherSet.add("ONE");
        otherSet.remove("Two");
        otherSet.add("two");
        otherSet.remove("Three");
        otherSet.add("THREE");
        assertTrue(referenceSet.equals(otherSet), "Mixed‑type sets with case‑insensitive strings must be equal");
    }

    @Test
    void equalsAgainstStandardHashSet() {
        // A regular HashSet that respects case – we need to add the same strings in the same case
        Set<Object> hashSet = new HashSet<>();
        hashSet.add("One");
        hashSet.add("Two");
        hashSet.add("Three");
        // Because HashSet is case‑sensitive, we must use the same case as the reference set
        assertTrue(referenceSet.equals(hashSet), "CaseInsensitiveSet should be equal to a standard Set with identical elements");
    }

    @Test
    void equalsAgainstTreeSetWithDifferentOrdering() {
        // TreeSet orders elements; ordering must not affect equality
        Set<Object> treeSet = new TreeSet<>(Comparator.comparing(Object::toString, String.CASE_INSENSITIVE_ORDER));
        // mixed case, different order
        treeSet.addAll(Arrays.asList("three", "ONE", "two"));
        assertTrue(referenceSet.equals(treeSet), "Equality must ignore ordering and case differences");
    }

    @Test
    void equalsWhenOtherSetContainsAdditionalNonStringElement() {
        otherSet.addAll(referenceSet);
        // extra non‑String element
        otherSet.add(99);
        assertFalse(referenceSet.equals(otherSet), "Extra non‑String element should cause inequality");
    }

    /**
     * Empty‑set equality – both the reference set and the other set are empty.
     */
    @ParameterizedTest(name = "[{index}] other = {0}")
    @MethodSource("emptySetProvider")
    void equalsEmptySets(Set<Object> other) {
        // Ensure the reference set is empty for this scenario
        referenceSet.clear();
        assertTrue(referenceSet.equals(other), "Two empty sets must be equal regardless of concrete implementation");
    }

    /**
     * Both sets contain a {@code null} element together with other strings.
     */
    @Test
    void equalsBothContainNullElement() {
        referenceSet.clear();
        referenceSet.add(null);
        referenceSet.add("Alpha");
        referenceSet.add("Beta");
        Set<Object> other = new HashSet<>();
        other.add(null);
        other.add("Alpha");
        other.add("Beta");
        assertTrue(referenceSet.equals(other), "Sets containing the same null element should be equal");
    }

    /**
     * Reference set contains {@code null} but the other set does not – sizes differ.
     */
    @Test
    void equalsNullElementMismatch() {
        referenceSet.clear();
        referenceSet.add(null);
        referenceSet.add("Alpha");
        referenceSet.add("Beta");
        Set<Object> other = new HashSet<>();
        other.add("Alpha");
        // no null
        other.add("Beta");
        assertFalse(referenceSet.equals(other), "Size mismatch caused by missing null should result in inequality");
    }

    /**
     * Different concrete Set implementations that hold the same elements case‑insensitively.
     */
    @ParameterizedTest(name = "[{index}] other = {0}")
    @MethodSource("differentImplementationProvider")
    void equalsDifferentImplementationWithSameElements(Set<String> other) {
        // Populate the reference set with lower‑case strings
        referenceSet.clear();
        referenceSet.add("gamma");
        referenceSet.add("Delta");
        referenceSet.add("epsilon");
        assertTrue(referenceSet.equals(other), "Equality must succeed across different Set implementations");
    }

    /**
     * Symmetry test: a case‑sensitive HashSet with matching elements (different case) should be
     * considered equal when the {@code CaseInsensitiveSet} is the left operand.
     */
    @Test
    void equalsSymmetryWithCaseSensitiveHashSet() {
        Set<String> hashSet = new HashSet<>(Arrays.asList("alpha", "Beta", "GAMMA"));
        // Reference set contains same logical strings but in a canonical case
        referenceSet.clear();
        referenceSet.add("Alpha");
        referenceSet.add("beta");
        referenceSet.add("gamma");
        assertTrue(referenceSet.equals(hashSet), "CaseInsensitiveSet should report equality even when the other Set is case‑sensitive");
    }
}
