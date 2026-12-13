package com.cedarsoftware.util;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import java.util.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class CollectionUtilities_getCheckedCollection_Test {

    /* --------------------------------------------------------------------- */
    @Test
    void getCheckedCollection_nullCollection_throwsNPE() {
        NullPointerException ex = assertThrows(NullPointerException.class, () -> CollectionUtilities.getCheckedCollection(null, String.class));
        assertEquals("Collection must not be null", ex.getMessage());
    }

    @Test
    void getCheckedCollection_nullType_throwsNPE() {
        List<String> list = new ArrayList<>();
        NullPointerException ex = assertThrows(NullPointerException.class, () -> CollectionUtilities.getCheckedCollection(list, null));
        assertEquals("Type (Class) must not be null", ex.getMessage());
    }

    /* --------------------------------------------------------------------- */
    @Test
    void getCheckedCollection_navigableSet_returnsCheckedNavigableSet() {
        NavigableSet<String> original = new TreeSet<>();
        Collection<String> checked = CollectionUtilities.getCheckedCollection(original, String.class);
        // The returned view should still be a NavigableSet
        assertTrue(checked instanceof NavigableSet, "Expected a NavigableSet view");
        // Adding a correct type works
        checked.add("alpha");
        assertTrue(original.contains("alpha"));
        // Adding an incorrect type throws ClassCastException
        assertThrows(ClassCastException.class, () -> ((Collection) checked).add(123));
    }

    /* --------------------------------------------------------------------- */
    @Test
    void getCheckedCollection_sortedSet_returnsCheckedSortedSet() {
        // An unmodifiableSortedSet does not implement NavigableSet
        SortedSet<Integer> original = Collections.unmodifiableSortedSet(new TreeSet<>(Set.of(1, 2, 3)));
        Collection<Integer> checked = CollectionUtilities.getCheckedCollection(original, Integer.class);
        assertTrue(checked instanceof SortedSet, "Expected a SortedSet view");
        // Adding a correct type should succeed (the wrapper is still modifiable)
        checked.add(4);
        assertTrue(original.contains(4));
        // Adding a wrong type throws ClassCastException
        assertThrows(ClassCastException.class, () -> ((Collection) checked).add("not an integer"));
    }

    /* --------------------------------------------------------------------- */
    @Test
    void getCheckedCollection_set_returnsCheckedSet() {
        Set<Long> original = new HashSet<>();
        Collection<Long> checked = CollectionUtilities.getCheckedCollection(original, Long.class);
        assertTrue(checked instanceof Set, "Expected a Set view");
        // Correct type
        checked.add(10L);
        assertTrue(original.contains(10L));
        // Wrong type
        assertThrows(ClassCastException.class, () -> ((Collection) checked).add("bad"));
    }

    /* --------------------------------------------------------------------- */
    @Test
    void getCheckedCollection_list_returnsCheckedList() {
        List<String> original = new ArrayList<>();
        Collection<String> checked = CollectionUtilities.getCheckedCollection(original, String.class);
        assertTrue(checked instanceof List, "Expected a List view");
        // Correct type
        checked.add("hello");
        assertEquals("hello", original.get(0));
        // Wrong type
        assertThrows(ClassCastException.class, () -> ((Collection) checked).add(42));
    }

    /* --------------------------------------------------------------------- */
    @Test
    void getCheckedCollection_genericCollection_returnsCheckedCollection() {
        // ArrayDeque implements Collection but not Set/List/SortedSet/NavigableSet
        Collection<Double> original = new ArrayDeque<>();
        Collection<Double> checked = CollectionUtilities.getCheckedCollection(original, Double.class);
        // The wrapper is still a Collection (no more specific interface)
        assertTrue(checked instanceof Collection, "Expected a generic Collection view");
        // Correct type
        checked.add(3.14);
        assertTrue(original.contains(3.14));
        // Wrong type
        assertThrows(ClassCastException.class, () -> ((Collection) checked).add("pi"));
    }

    @Test
    void getCheckedCollection_bothNull_throwsNPEOnCollectionFirst() {
        NullPointerException ex = assertThrows(NullPointerException.class, () -> CollectionUtilities.getCheckedCollection(null, null));
        // The method checks collection first, so this message must be about the collection
        assertEquals("Collection must not be null", ex.getMessage());
    }

    /* --------------------------------------------------------------------- */
    @Test
    void getCheckedCollection_interfacePrecedence_navigableSetChosen() {
        // TreeSet implements both NavigableSet and SortedSet
        TreeSet<Integer> original = new TreeSet<>();
        Collection<Integer> checked = CollectionUtilities.getCheckedCollection(original, Integer.class);
        // Because the method checks NavigableSet first, we expect a NavigableSet view
        assertTrue(checked instanceof NavigableSet, "Expected a NavigableSet view due to precedence");
        assertFalse(checked instanceof SortedSet && !(checked instanceof NavigableSet), "Should not be a plain SortedSet view");
        // Runtime type safety still works
        checked.add(5);
        assertTrue(original.contains(5));
        assertThrows(ClassCastException.class, () -> ((Collection) checked).add("bad"));
    }

    /* --------------------------------------------------------------------- */
    @Test
    void getCheckedCollection_runtimeTypeEnforcement() {
        Set<String> original = new LinkedHashSet<>(Arrays.asList("one", "two"));
        Collection<String> checked = CollectionUtilities.getCheckedCollection(original, String.class);
        // Adding a correct type succeeds
        checked.add("three");
        assertTrue(original.contains("three"));
        // Adding an incorrect type fails
        assertThrows(ClassCastException.class, () -> ((Collection) checked).add(123));
    }

    /* --------------------------------------------------------------------- */
    @Test
    void getCheckedCollection_emptyCollection_behavesCorrectly() {
        // empty list
        List<Double> original = new ArrayList<>();
        Collection<Double> checked = CollectionUtilities.getCheckedCollection(original, Double.class);
        assertTrue(checked instanceof List, "Expected a List view even when empty");
        // Adding a correct element works
        checked.add(2.718);
        assertEquals(2.718, original.get(0));
        // Adding a wrong type throws ClassCastException
        assertThrows(ClassCastException.class, () -> ((Collection) checked).add("not a double"));
    }
}
