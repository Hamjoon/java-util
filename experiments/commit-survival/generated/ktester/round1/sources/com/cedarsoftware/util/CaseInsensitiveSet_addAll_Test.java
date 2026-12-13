package com.cedarsoftware.util;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.function.Executable;
import org.mockito.Mockito;
import java.util.*;
import java.util.stream.Collectors;
import java.util.stream.IntStream;

class CaseInsensitiveSet_addAll_Test {

    private CaseInsensitiveSet<String> set;

    private Collection<String> input;

    @BeforeEach
    void setupBeforeEach() {
        set = new CaseInsensitiveSet<>();
        input = new ArrayList<>();
    }

    @AfterEach
    void teardownAfterEach() {
        // Clear references to help GC; not strictly necessary
        set = null;
        input = null;
    }

    @Test
    void addAllAddsElementsAndReturnsTrue() {
        // given
        input.add("Apple");
        input.add("Banana");
        input.add("Cherry");
        // when
        boolean changed = set.addAll(input);
        // then
        assertTrue(changed, "addAll should report a change when new elements are added");
        assertEquals(3, set.size(), "Set should contain all added elements");
        assertTrue(set.contains("Apple"));
        assertTrue(set.contains("Banana"));
        assertTrue(set.contains("Cherry"));
    }

    @Test
    void addAllWithExistingElementsReturnsFalse() {
        // given
        set.add("Alpha");
        set.add("Beta");
        input.add("Alpha");
        input.add("Beta");
        // when
        boolean changed = set.addAll(input);
        // then
        assertFalse(changed, "addAll should report no change when all elements already exist");
        assertEquals(2, set.size(), "Set size should remain unchanged");
    }

    @Test
    void addAllIsCaseInsensitive() {
        // given
        set.add("Test");
        // same letters, different case
        input.add("test");
        // another case variant
        input.add("TeSt");
        // when
        boolean changed = set.addAll(input);
        // then
        // The underlying map treats strings case‑insensitively, so no new entries should be added
        assertFalse(changed, "addAll should not report a change when adding case‑insensitive duplicates");
        assertEquals(1, set.size(), "Only one logical element should be present");
        assertTrue(set.contains("Test"));
    }

//     @Test
//     void addAllMixedTypesAndNulls() {
//         // given
//         // Using a heterogeneous collection (String and Integer) – the set supports heterogeneous types
//         input.add("One");
//         input.add(2);
//         // null is allowed in a Set implementation
//         input.add(null);
//         // when
//         boolean changed = set.addAll(input);
//         // then
//         assertTrue(changed, "addAll should report a change when new heterogeneous elements are added");
//         assertEquals(3, set.size());
//         assertTrue(set.contains("One"));
//         assertTrue(set.contains(2));
//         assertTrue(set.contains(null));
//     }

    @Test
    @DisplayName("addAll - empty collection")
    void testAddAllEmptyCollection() {
        // given: an empty collection
        Collection<String> empty = Collections.emptyList();
        // when
        boolean changed = set.addAll(empty);
        // then
        assertFalse(changed, "Adding an empty collection should not modify the set and therefore return false.");
        assertEquals(0, set.size());
    }

    @Test
    @DisplayName("addAll - all elements already present")
    void testAddAllAllElementsAlreadyPresent() {
        // given
        set.add("alpha");
        set.add("beta");
        input.addAll(Arrays.asList("alpha", "beta"));
        // when
        boolean changed = set.addAll(input);
        // then
        assertFalse(changed, "When the collection contains only elements that are already in the set, map size does not change and addAll returns false.");
        assertEquals(2, set.size());
    }

    @Test
    @DisplayName("addAll - new elements added")
    void testAddAllNewElementsAdded() {
        // given
        input.addAll(Arrays.asList("gamma", "delta"));
        // when
        boolean changed = set.addAll(input);
        // then
        assertTrue(changed, "Adding a collection with elements not present in the set increases the size, so addAll should return true.");
        assertEquals(2, set.size());
        assertTrue(set.contains("gamma"));
        assertTrue(set.contains("delta"));
    }

    @Test
    @DisplayName("addAll - mixed existing and new elements")
    void testAddAllMixedExistingAndNewElements() {
        // given
        set.add("alpha");
        input.addAll(Arrays.asList("alpha", "epsilon"));
        // when
        boolean changed = set.addAll(input);
        // then
        assertTrue(changed, "If at least one element from the collection is new, the set size changes and addAll returns true.");
        assertEquals(2, set.size());
        assertTrue(set.contains("alpha"));
        assertTrue(set.contains("epsilon"));
    }

    @Test
    @DisplayName("addAll - case‑insensitive duplicate handling")
    void testAddAllCaseInsensitiveDuplicateHandling() {
        // given
        set.add("alpha");
        set.add("beta");
        input.addAll(Arrays.asList("ALPHA", "Beta"));
        // when
        boolean changed = set.addAll(input);
        // then
        assertFalse(changed, "CaseInsensitiveSet treats keys case‑insensitively; \"ALPHA\" matches existing \"alpha\" and \"Beta\" matches \"beta\", so no size change and false is returned.");
        assertEquals(2, set.size());
    }

    @Test
    @DisplayName("addAll - null collection argument")
    void testAddAllNullCollectionArgument() {
        // when / then
        assertThrows(NullPointerException.class, () -> set.addAll(null), "Passing a null collection should cause a NullPointerException when the method attempts to iterate over it.");
    }

//     @Test
//     @DisplayName("addAll - collection containing null element")
//     void testAddAllCollectionContainingNullElement() {
//         // given
//         Collection<Object> collWithNull = new ArrayList<>();
//         collWithNull.add(null);
//         // when / then
//         assertThrows(NullPointerException.class, () -> set.addAll(collWithNull), "ConcurrentSkipListMap does not permit null keys; inserting a null element should throw NullPointerException.");
//     }

    @Test
    @DisplayName("addAll - collection with duplicate new elements")
    void testAddAllCollectionWithDuplicateNewElements() {
        // given
        input.addAll(Arrays.asList("zeta", "zeta"));
        // when
        boolean changed = set.addAll(input);
        // then
        assertTrue(changed, "The collection contains the same new element twice. The set size increases by one (zeta is added) and addAll returns true.");
        assertEquals(1, set.size());
        assertTrue(set.contains("zeta"));
    }

    @Test
    @DisplayName("addAll - collection with duplicate existing elements")
    void testAddAllCollectionWithDuplicateExistingElements() {
        // given
        set.add("alpha");
        input.addAll(Arrays.asList("alpha", "alpha"));
        // when
        boolean changed = set.addAll(input);
        // then
        assertFalse(changed, "Both elements already exist in the set (alpha). Adding duplicates does not change the size, so addAll returns false.");
        assertEquals(1, set.size());
    }

    @Test
    @DisplayName("addAll - self addAll")
    void testAddAllSelfAddAll() {
        // given
        set.add("one");
        set.add("two");
        // when
        // passing the set itself
        boolean changed = set.addAll(set);
        // then
        assertFalse(changed, "Passing the set itself as the collection to addAll should not modify the set; size remains unchanged and the method returns false.");
        assertEquals(2, set.size());
    }

    @Test
    @DisplayName("addAll - mixed case duplicate and new element")
    void testAddAllMixedCaseDuplicateAndNewElement() {
        // given
        set.add("alpha");
        input.addAll(Arrays.asList("ALPHA", "gamma"));
        // when
        boolean changed = set.addAll(input);
        // then
        assertTrue(changed, "ALPHA matches existing \"alpha\" (case‑insensitive) while gamma is new. Because at least one new element is added, addAll returns true.");
        assertEquals(2, set.size());
        assertTrue(set.contains("alpha"));
        assertTrue(set.contains("gamma"));
    }

    @Test
    @DisplayName("addAll - non‑String element type mismatch")
    void testAddAllNonStringElementTypeMismatch() {
        // given a collection of Integers (the set is typed to String at compile‑time, but we use raw access)
        Collection<Integer> intCollection = Arrays.asList(1, 2);
        // when / then
        assertThrows(ClassCastException.class, () -> {
            // The raw type is required because addAll expects Collection<? extends E>
            @SuppressWarnings("unchecked")
            Collection raw = (Collection) intCollection;
            set.addAll(raw);
        }, "The set is parameterized with String. Adding Integer elements triggers a ClassCastException from the underlying map's comparator.");
    }

    @Test
    @DisplayName("addAll - large collection of new elements")
    void testAddAllLargeCollectionOfNewElements() {
        // given 100 distinct strings
        List<String> largeList = IntStream.rangeClosed(1, 100).mapToObj(i -> "item" + String.format("%03d", i)).collect(Collectors.toList());
        // when
        boolean changed = set.addAll(largeList);
        // then
        assertTrue(changed, "Adding a large collection (100 distinct new strings) should increase the set size and cause addAll to return true.");
        assertEquals(100, set.size());
        // spot‑check a few entries
        assertTrue(set.contains("item001"));
        assertTrue(set.contains("item050"));
        assertTrue(set.contains("item100"));
    }

    @Test
    @DisplayName("addAll - collection iterator throws RuntimeException")
    void testAddAllCollectionIteratorThrowsRuntimeException() {
        // given a mock collection whose iterator throws RuntimeException
        @SuppressWarnings("unchecked")
        Collection<String> throwingCollection = Mockito.mock(Collection.class);
        Mockito.when(throwingCollection.iterator()).thenThrow(new RuntimeException("Iterator failure"));
        // when / then
        RuntimeException ex = assertThrows(RuntimeException.class, () -> set.addAll(throwingCollection), "A collection whose iterator throws a RuntimeException during iteration should cause addAll to propagate that exception.");
        assertEquals("Iterator failure", ex.getMessage());
    }
}