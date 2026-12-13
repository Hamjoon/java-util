package com.cedarsoftware.util;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.stream.Stream;
import org.junit.jupiter.params.provider.Arguments;

@ExtendWith(MockitoExtension.class)
class CaseInsensitiveSet_toString_Test {

    private static final class BadToString {

        @Override
        public String toString() {
            throw new IllegalStateException("Deliberate failure in toString()");
        }
    }

    /**
     * Creates a {@code CaseInsensitiveSet} backed by a {@link TreeMap} (sorted order).
     */
    private <E> CaseInsensitiveSet<E> newTreeBackedSet() {
        Map<E, Object> backing = new CaseInsensitiveMap<>(new TreeMap<>());
        return new CaseInsensitiveSet<>(Collections.emptySet(), backing);
    }

    /**
     * Creates a {@code CaseInsensitiveSet} backed by a {@link LinkedHashMap} (insertion order).
     */
    private <E> CaseInsensitiveSet<E> newLinkedBackedSet() {
        Map<E, Object> backing = new CaseInsensitiveMap<>(new LinkedHashMap<>());
        return new CaseInsensitiveSet<>(Collections.emptySet(), backing);
    }

    private static Stream<Arguments> basicBehaviorProvider() {
        return Stream.of(// empty set
        Arguments.of(List.of(), "[]"), // single element
        Arguments.of(List.of("alpha"), "[alpha]"), // multiple elements – sorted case‑insensitively
        Arguments.of(List.of("beta", "alpha", "gamma"), "[alpha, beta, gamma]"), // after remove+add mutation
        Arguments.of(// final expected after ops
        List.of("delta", "epsilon", "zeta"), "[epsilon, zeta]"), // case‑insensitive duplicate
        Arguments.of(List.of("Case", "case"), "[case]"));
    }

    /**
     * Helper that creates a set backed by a LinkedHashMap (insertion order).
     */
    private CaseInsensitiveSet<Object> newCaseInsensitiveSetWithLinkedBacking() {
        Map<Object, Object> backing = new CaseInsensitiveMap<>(new LinkedHashMap<>());
        return new CaseInsensitiveSet<>(Collections.emptySet(), backing);
    }

    @Test
    void toStringEmptySet() {
        CaseInsensitiveSet<Object> set = new CaseInsensitiveSet<>();
        assertEquals("[]", set.toString(), "Empty set should render as []");
    }

    @Test
    void toStringPreservesOriginalCaseAndIgnoresDuplicates() {
        CaseInsensitiveSet<String> set = new CaseInsensitiveSet<>();
        set.add("Hello");
        // duplicate, different case – should be ignored
        set.add("HELLO");
        set.add("World");
        // duplicate, different case – should be ignored
        set.add("world");
        // The order of insertion is preserved, and the original case of the first
        // inserted value for each logical element is kept.
        assertEquals("[Hello, World]", set.toString(), "toString() must reflect case‑insensitive deduplication while preserving original case");
    }

    @Test
    void toStringHandlesMixedTypes() {
        CaseInsensitiveSet<Object> set = new CaseInsensitiveSet<>();
        set.add("Apple");
        set.add(42);
        // duplicate string, different case – ignored
        set.add("apple");
        set.add(3.14);
        // Expected order: insertion order of the first occurrence of each key.
        assertEquals("[Apple, 42, 3.14]", set.toString(), "Mixed‑type set should keep insertion order and ignore case‑duplicate strings");
    }

    @Test
    void toStringWithTreeMapBackingIsSorted() {
        // Build a set that uses a TreeMap (sorted) as its backing map.
        // The constructor (Collection, Map) lets us inject the map we want.
        Map<Object, Object> treeBacking = new CaseInsensitiveMap<>(new TreeMap<>());
        CaseInsensitiveSet<Object> set = new CaseInsensitiveSet<>(Collections.emptySet(), treeBacking);
        set.add("banana");
        set.add("Apple");
        set.add("cherry");
        // duplicate, ignored
        set.add("apple");
        // TreeMap sorts keys according to their natural order (case‑sensitive for strings),
        // but CaseInsensitiveMap wraps the keys with a case‑insensitive comparator.
        // Hence the logical order will be alphabetical ignoring case.
        assertEquals("[Apple, banana, cherry]", set.toString(), "When backed by a TreeMap, toString() should reflect the sorted order of keys");
    }

    @Test
    void toStringWithLinkedHashMapBackingPreservesInsertionOrder() {
        // LinkedHashMap preserves insertion order – this is the default backing map,
        // but we explicitly inject it to demonstrate that the order is not sorted.
        Map<Object, Object> linkedBacking = new CaseInsensitiveMap<>(new LinkedHashMap<>());
        CaseInsensitiveSet<Object> set = new CaseInsensitiveSet<>(Collections.emptySet(), linkedBacking);
        set.add("c");
        set.add("A");
        set.add("b");
        // duplicate of "A", ignored
        set.add("a");
        assertEquals("[c, A, b]", set.toString(), "LinkedHashMap backing must keep the original insertion order");
    }

    @ParameterizedTest(name = "toString basic behavior – elements={0}")
    @MethodSource("basicBehaviorProvider")
    void toStringBasicBehavior(List<String> elements, String expected) {
        // For the cases that involve mutation we need to perform the operations
        // explicitly; the provider supplies the final expected view.
        CaseInsensitiveSet<String> set = newTreeBackedSet();
        // Special handling for the “remove+add” scenario – identified by the
        // presence of both “delta” and “epsilon” in the expected result.
        if (expected.equals("[epsilon, zeta]")) {
            set.add("delta");
            set.add("epsilon");
            set.remove("delta");
            set.add("zeta");
        } else {
            elements.forEach(set::add);
        }
        assertEquals(expected, set.toString(), "toString() should produce the expected representation");
    }

    @Test
    void toStringNullElementThrowsNPE() {
        CaseInsensitiveSet<Object> set = new CaseInsensitiveSet<>();
        assertThrows(NullPointerException.class, () -> set.add(null), "Adding a null element should raise NullPointerException");
    }

    @Test
    void toStringIntegerElementsSorted() {
        CaseInsensitiveSet<Integer> set = newTreeBackedSet();
        set.add(5);
        set.add(2);
        set.add(9);
        assertEquals("[2, 5, 9]", set.toString(), "Integer elements should be ordered according to their natural ascending order");
    }

    @Test
    void toStringAfterClearIsEmpty() {
        CaseInsensitiveSet<String> set = newTreeBackedSet();
        set.add("x");
        set.add("y");
        set.clear();
        assertEquals("[]", set.toString(), "Calling clear() must result in an empty string representation");
    }

    @Test
    void toStringAddAllSorted() {
        CaseInsensitiveSet<String> set = newTreeBackedSet();
        List<String> toAdd = List.of("c", "a", "b");
        set.addAll(toAdd);
        assertEquals("[a, b, c]", set.toString(), "addAll should insert all elements and toString() must present them sorted case‑insensitively");
    }

    @Test
    void toStringRemoveNonExistentLeavesSetUnchanged() {
        CaseInsensitiveSet<String> set = newTreeBackedSet();
        set.add("m");
        set.add("n");
        boolean removed = set.remove("z");
        assertFalse(removed, "Removing a non‑existent element should return false");
        assertEquals("[m, n]", set.toString(), "Set content must remain unchanged after attempting to remove a missing element");
    }

    @Test
    void toStringDuplicateAddDoesNotChangeRepresentation() {
        CaseInsensitiveSet<String> set = newTreeBackedSet();
        set.add("alpha");
        // duplicate, different case
        set.add("ALPHA");
        assertEquals("[alpha]", set.toString(), "Adding a case‑insensitive duplicate should not alter the string representation");
    }

    @Test
    void toStringSpecialCharactersOrderedByUnicode() {
        CaseInsensitiveSet<String> set = newTreeBackedSet();
        set.add("!bang");
        set.add("#hash");
        set.add("$dollar");
        assertEquals("[!bang, #hash, $dollar]", set.toString(), "Elements with special characters must be ordered by Unicode code points");
    }

    @Test
    void toStringMixedCaseInsertionOrderIndependence() {
        CaseInsensitiveSet<String> set = newTreeBackedSet();
        set.add("beta");
        set.add("Alpha");
        set.add("gamma");
        // Sorted case‑insensitively, but original case of the first occurrence is kept.
        assertEquals("[Alpha, beta, gamma]", set.toString(), "Sorted output must preserve the original case of the first inserted key");
    }

    @Test
    void toStringHeterogeneousTypesCauseClassCastException() {
        // The TreeMap comparator used by CaseInsensitiveMap expects comparable keys.
        // Mixing String and Integer leads to a ClassCastException when the map tries to order them.
        CaseInsensitiveSet<Object> set = newTreeBackedSet();
        set.add("alpha");
        // The exception may be thrown on the second add or lazily during toString().
        assertThrows(ClassCastException.class, () -> {
            set.add(10);
            // Force evaluation of the ordering (some implementations defer until iteration)
            set.toString();
        }, "Mixing incomparable types should result in ClassCastException");
    }

    @Test
    void toStringElementWithFaultyToStringPropagatesException() {
        CaseInsensitiveSet<Object> set = newCaseInsensitiveSetWithLinkedBacking();
        set.add(new BadToString());
        IllegalStateException ex = assertThrows(IllegalStateException.class, set::toString, "Exception from an element's toString() must propagate unchanged");
        assertEquals("Deliberate failure in toString()", ex.getMessage());
    }
}