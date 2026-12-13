package com.cedarsoftware.util;

import org.junit.jupiter.api.*;
import java.util.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.*;
import java.util.stream.Stream;

class CompactSet_containsAll_Test {

    /**
     * The CompactSet instance used in the tests.
     */
    private CompactSet<String> set;

    /**
     * A minimal Collection implementation whose {@code iterator()} method
     * deliberately throws an exception. Used to verify that {@code containsAll}
     * propagates iterator‑time failures.
     */
    private static class FaultyCollection<E> extends AbstractCollection<E> {

        @Override
        public Iterator<E> iterator() {
            throw new IllegalStateException("Iterator failure");
        }

        @Override
        public int size() {
            // not used
            return 0;
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // By default we use a case‑sensitive, insertion‑order set.
        set = new CompactSet<>();
    }

    @AfterEach
    void teardownAfterEach() {
        // Help GC – not strictly required but keeps the pattern consistent
        set = null;
    }

    /**
     * Data provider for the "basic functionality" group (excluding the empty‑collection case).
     */
    private static Stream<Arguments> basicFunctionalityProvider() {
        return Stream.of(// collection empty – already covered, but kept for completeness
        Arguments.of(Collections.emptyList(), true, "empty collection"), // all present
        Arguments.of(Arrays.asList("apple", "banana"), true, "all elements present"), // missing element
        Arguments.of(Arrays.asList("apple", "cherry"), false, "one element missing"), // collection with null, set without null
        Arguments.of(Collections.singletonList(null), false, "null element not present"), // collection with null + apple, set contains both
        Arguments.of(Arrays.asList(null, "apple"), true, "null and apple present"), // duplicate elements in collection
        Arguments.of(Arrays.asList("apple", "apple", "banana"), true, "duplicate elements"), // collection non‑empty, set empty
        Arguments.of(Collections.singletonList("orange"), false, "set empty, collection non‑empty"));
    }

    @Test
    void containsAll_allElementsPresent_returnsTrue() {
        // given
        set.add("alpha");
        set.add("beta");
        set.add("gamma");
        Collection<String> query = Arrays.asList("beta", "gamma");
        // when
        boolean result = set.containsAll(query);
        // then
        assertTrue(result, "containsAll should return true when all queried elements are present");
    }

    @Test
    void containsAll_someElementsMissing_returnsFalse() {
        // given
        set.add("one");
        set.add("two");
        Collection<String> query = Arrays.asList("one", "three");
        // when
        boolean result = set.containsAll(query);
        // then
        assertFalse(result, "containsAll should return false when at least one queried element is missing");
    }

    @Test
    void containsAll_emptyCollection_returnsTrue() {
        // given – an empty set and an empty collection
        Collection<String> empty = Collections.emptyList();
        // when
        boolean result = set.containsAll(empty);
        // then
        assertTrue(result, "containsAll should return true for an empty collection, even if the set is empty");
    }

    @Test
    void containsAll_collectionContainsNull_returnsFalse() {
        // given
        set.add("foo");
        set.add("bar");
        List<String> query = new ArrayList<>();
        // collection contains a null element
        query.add(null);
        query.add("foo");
        // when
        boolean result = set.containsAll(query);
        // then
        assertFalse(result, "containsAll should return false when the collection contains null and the set does not");
    }

    @Test
    void containsAll_collectionWithDifferentType_returnsFalse() {
        // given
        set.add("x");
        set.add("y");
        // A collection of a different generic type (Integer) – containsAll works on raw objects
        Collection<Integer> query = Arrays.asList(1, 2);
        // when
        boolean result = set.containsAll(query);
        // then
        assertFalse(result, "containsAll should return false when the collection's elements are of an incompatible type");
    }

    @Test
    void containsAll_doesNotModifySet() {
        // given
        set.add("a");
        set.add("b");
        // capture current state
        Set<String> snapshot = new HashSet<>(set);
        Collection<String> query = Arrays.asList("a", "b");
        // when
        boolean result = set.containsAll(query);
        // then
        assertTrue(result);
        assertEquals(snapshot, new HashSet<>(set), "containsAll must not alter the contents of the set");
    }

    @ParameterizedTest(name = "containsAll basic – {2}")
    @MethodSource("basicFunctionalityProvider")
    void containsAll_basicFunctionality(List<String> query, boolean expected, String description) {
        // Populate the set according to the description requirements
        if (description.contains("null and apple")) {
            set.add(null);
            set.add("apple");
        } else if (description.contains("duplicate") || description.contains("all elements present") || description.contains("missing") || description.contains("null element not present")) {
            set.add("apple");
            set.add("banana");
        }
        // else leave the set empty (for the empty‑set case)
        boolean result = set.containsAll(query);
        assertEquals(expected, result, "Unexpected result for case: " + description);
    }

    /**
     * Null collection must throw NPE (Set contract).
     */
    @Test
    void containsAll_nullCollection_throwsNullPointerException() {
        assertThrows(NullPointerException.class, () -> set.containsAll(null), "Passing null collection must throw NullPointerException");
    }

    @Test
    void containsAll_caseInsensitive_trueWhenDifferentCase() {
        // Build a case‑insensitive set
        CompactSet<String> ciSet = CompactSet.<String>builder().caseSensitive(// case‑insensitive
        false).build();
        // lower‑case stored
        ciSet.add("apple");
        // Query with different case
        Collection<String> query = Collections.singletonList("Apple");
        assertTrue(ciSet.containsAll(query), "Case‑insensitive set should report true for different‑case match");
    }

    @Test
    void containsAll_caseInsensitive_falseWhenMissingElement() {
        CompactSet<String> ciSet = CompactSet.<String>builder().caseSensitive(false).build();
        // only "banana" present
        ciSet.add("banana");
        // "Cherry" missing
        Collection<String> query = Arrays.asList("Banana", "Cherry");
        assertFalse(ciSet.containsAll(query), "Case‑insensitive set should return false when any queried element is absent");
    }

    @Test
    void containsAll_typeMismatch_integersAgainstStrings() {
        // a String that looks like a number
        set.add("123");
        Collection<Integer> query = Arrays.asList(123, 456);
        assertFalse(set.containsAll(query), "Different runtime types should not be considered equal");
    }

    @Test
    void containsAll_typeMismatch_booleansAgainstStrings() {
        set.add("true");
        set.add("false");
        Collection<Boolean> query = Arrays.asList(Boolean.TRUE, Boolean.FALSE);
        assertFalse(set.containsAll(query), "Boolean objects should not match String elements");
    }

    @Test
    void containsAll_largeCollection_allPresent_returnsTrue() {
        // Populate set with 100 distinct values
        for (int i = 0; i < 100; i++) {
            set.add("val" + i);
        }
        List<String> query = new ArrayList<>();
        for (int i = 0; i < 100; i++) {
            query.add("val" + i);
        }
        assertTrue(set.containsAll(query), "containsAll must succeed for large collections when all elements are present");
    }

    @Test
    void containsAll_largeCollection_oneMissing_returnsFalse() {
        for (int i = 0; i < 100; i++) {
            set.add("val" + i);
        }
        List<String> query = new ArrayList<>(Arrays.asList("val0", "val1", "val2", "val3", "val4", "val5", "val6", "val7", "val8", "val9", "missingValue"));
        assertFalse(set.containsAll(query), "containsAll must return false if any element of a large collection is missing");
    }

    @Test
    void containsAll_duplicateNulls_collectionTrueWhenSetHasNull() {
        set.add(null);
        Collection<String> query = Arrays.asList(null, null);
        assertTrue(set.containsAll(query), "Duplicate nulls should not affect the result when null is present in the set");
    }

    @Test
    void containsAll_duplicateNulls_collectionFalseWhenMissingOther() {
        set.add(null);
        Collection<String> query = Arrays.asList(null, null, "apple");
        assertFalse(set.containsAll(query), "Result must be false if any non‑null element is missing, even with duplicate nulls");
    }

    @Test
    void containsAll_hashSetImplementation_true() {
        set.add("apple");
        set.add("banana");
        Set<String> query = new HashSet<>(Arrays.asList("apple", "banana"));
        assertTrue(set.containsAll(query), "HashSet collection with all elements present should return true");
    }

    @Test
    void containsAll_linkedHashSetImplementation_false() {
        set.add("apple");
        Set<String> query = new LinkedHashSet<>(Arrays.asList("apple", "cherry"));
        assertFalse(set.containsAll(query), "LinkedHashSet with a missing element should return false");
    }

    @Test
    void containsAll_distinctStringInstance_true() {
        // literal from constant pool
        set.add("apple");
        // new String instance with same characters
        String newString = new String("apple");
        Collection<String> query = Collections.singletonList(newString);
        assertTrue(set.containsAll(query), "Equality should succeed for distinct String objects with same content");
    }

    @Test
    void containsAll_distinctStringInstance_wrongCase_false() {
        set.add("apple");
        String newString = new String("Apple");
        Collection<String> query = Collections.singletonList(newString);
        assertFalse(set.containsAll(query), "Case‑sensitive set must treat differently‑cased strings as unequal");
    }

    @Test
    void containsAll_sortedOrdering_classCastException() {
        // Build a sorted CompactSet (uses TreeMap internally)
        CompactSet<String> sortedSet = CompactSet.<String>builder().sortedOrder().build();
        sortedSet.add("one");
        sortedSet.add("two");
        Collection<Integer> query = Arrays.asList(1, 2, 3);
        assertThrows(ClassCastException.class, () -> sortedSet.containsAll(query), "Sorted CompactSet with String keys should throw ClassCastException when queried with Integers");
    }

    @Test
    void containsAll_sortedOrdering_nullKey_nullPointerException() {
        CompactSet<String> sortedSet = CompactSet.<String>builder().sortedOrder().build();
        sortedSet.add("alpha");
        Collection<String> query = Collections.singletonList(null);
        assertThrows(NullPointerException.class, () -> sortedSet.containsAll(query), "Sorted CompactSet must throw NullPointerException when collection contains null");
    }

    @Test
    void containsAll_faultyCollection_propagatesRuntimeException() {
        FaultyCollection<String> faulty = new FaultyCollection<>();
        assertThrows(IllegalStateException.class, () -> set.containsAll(faulty), "Exception from collection.iterator() should propagate");
    }
}
