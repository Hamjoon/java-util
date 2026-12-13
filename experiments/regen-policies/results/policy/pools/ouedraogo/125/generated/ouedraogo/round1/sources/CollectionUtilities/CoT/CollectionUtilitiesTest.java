package com.cedarsoftware.util;

import com.cedarsoftware.util.convert.CollectionsWrappers;
import org.junit.Test;

import java.util.*;

import static org.junit.Assert.*;

public class CollectionUtilitiesTest {

    /* ----------------------------------------------------------------------
     *  Public methods in CollectionUtilities (signatures)
     * ---------------------------------------------------------------------- */
    // boolean isEmpty(Collection<?> col)
    // boolean hasContent(Collection<?> col)
    // int size(Collection<?> col)
    // <T> List<T> listOf(T... items)
    // <T> Set<T> setOf(T... items)
    // boolean isUnmodifiable(Class<?> targetType)
    // boolean isSynchronized(Class<?> targetType)
    // <T> Collection<T> getUnmodifiableCollection(Collection<T> collection)
    // <T> Collection<T> getEmptyCollection(Collection<T> collection)
    // <T extends Collection<?>, E> Collection<E> getCheckedCollection(T collection, Class<E> type)
    // <T> Collection<T> getSynchronizedCollection(Collection<T> collection)

    /* ----------------------------------------------------------------------
     *  Basic functionality tests
     * ---------------------------------------------------------------------- */

    @Test
    public void testIsEmpty() {
        assertTrue(CollectionUtilities.isEmpty(null));
        assertTrue(CollectionUtilities.isEmpty(Collections.emptyList()));
        assertFalse(CollectionUtilities.isEmpty(Arrays.asList(1, 2, 3)));
    }

    @Test
    public void testHasContent() {
        assertFalse(CollectionUtilities.hasContent(null));
        assertFalse(CollectionUtilities.hasContent(Collections.emptySet()));
        assertTrue(CollectionUtilities.hasContent(Collections.singleton("x")));
    }

    @Test
    public void testSize() {
        assertEquals(0, CollectionUtilities.size(null));
        assertEquals(0, CollectionUtilities.size(Collections.emptyList()));
        assertEquals(3, CollectionUtilities.size(Arrays.asList(1, 2, 3)));
    }

    @Test
    public void testListOfWithElements() {
        List<String> list = CollectionUtilities.listOf("A", "B", "C");
        assertEquals(Arrays.asList("A", "B", "C"), list);
        // verify unmodifiable
        try {
            list.add("D");
            fail("Expected UnsupportedOperationException");
        } catch (UnsupportedOperationException ignored) { }
    }

    @Test
    public void testListOfWithNullArray() {
        List<Object> empty = CollectionUtilities.listOf();
        assertTrue(empty.isEmpty());
        // should be the same empty instance as the constant
        assertSame(CollectionUtilities.listOf((Object[]) null), empty);
    }

    @Test(expected = NullPointerException.class)
    public void testListOfWithNullElement() {
        CollectionUtilities.listOf("valid", null);
    }

    @Test
    public void testSetOfWithElements() {
        Set<String> set = CollectionUtilities.setOf("X", "Y", "Z");
        assertEquals(new LinkedHashSet<>(Arrays.asList("X", "Y", "Z")), set);
        // verify unmodifiable
        try {
            set.add("A");
            fail("Expected UnsupportedOperationException");
        } catch (UnsupportedOperationException ignored) { }
    }

    @Test
    public void testSetOfWithNullArray() {
        Set<Object> empty = CollectionUtilities.setOf();
        assertTrue(empty.isEmpty());
        // same constant instance
        assertSame(CollectionUtilities.setOf((Object[]) null), empty);
    }

    @Test(expected = NullPointerException.class)
    public void testSetOfWithNullElement() {
        CollectionUtilities.setOf("valid", null);
    }

    @Test
    public void testIsUnmodifiable() {
        Class<?> unmodClass = CollectionsWrappers.getUnmodifiableCollectionClass();
        assertTrue(CollectionUtilities.isUnmodifiable(unmodClass));
        // a mutable class should be false
        assertFalse(CollectionUtilities.isUnmodifiable(ArrayList.class));
    }

    @Test(expected = NullPointerException.class)
    public void testIsUnmodifiableNull() {
        CollectionUtilities.isUnmodifiable(null);
    }

    @Test
    public void testIsSynchronized() {
        Class<?> syncClass = CollectionsWrappers.getSynchronizedCollectionClass();
        assertTrue(CollectionUtilities.isSynchronized(syncClass));
        assertFalse(CollectionUtilities.isSynchronized(HashSet.class));
    }

    @Test(expected = NullPointerException.class)
    public void testIsSynchronizedNull() {
        CollectionUtilities.isSynchronized(null);
    }

    @Test
    public void testGetUnmodifiableCollectionForVariousTypes() {
        // NavigableSet
        NavigableSet<Integer> navSet = new TreeSet<>(Arrays.asList(3, 1, 2));
        Collection<Integer> unmodNav = CollectionUtilities.getUnmodifiableCollection(navSet);
        assertTrue(unmodNav instanceof NavigableSet);
        try {
            ((NavigableSet<Integer>) unmodNav).add(4);
            fail("Expected UnsupportedOperationException");
        } catch (UnsupportedOperationException ignored) { }

        // SortedSet (but not NavigableSet)
        SortedSet<Integer> sortedSet = new TreeSet<>(Arrays.asList(5, 6));
        Collection<Integer> unmodSorted = CollectionUtilities.getUnmodifiableCollection(sortedSet);
        assertTrue(unmodSorted instanceof SortedSet);
        try {
            ((SortedSet<Integer>) unmodSorted).add(7);
            fail("Expected UnsupportedOperationException");
        } catch (UnsupportedOperationException ignored) { }

        // Set
        Set<String> hashSet = new HashSet<>(Arrays.asList("a", "b"));
        Collection<String> unmodSet = CollectionUtilities.getUnmodifiableCollection(hashSet);
        assertTrue(unmodSet instanceof Set);
        try {
            ((Set<String>) unmodSet).add("c");
            fail("Expected UnsupportedOperationException");
        } catch (UnsupportedOperationException ignored) { }

        // List
        List<String> arrayList = new ArrayList<>(Arrays.asList("x", "y"));
        Collection<String> unmodList = CollectionUtilities.getUnmodifiableCollection(arrayList);
        assertTrue(unmodList instanceof List);
        try {
            ((List<String>) unmodList).add("z");
            fail("Expected UnsupportedOperationException");
        } catch (UnsupportedOperationException ignored) { }

        // Generic Collection (e.g., LinkedList used as Collection)
        Collection<Integer> generic = new LinkedList<>(Arrays.asList(9, 8));
        Collection<Integer> unmodGeneric = CollectionUtilities.getUnmodifiableCollection(generic);
        assertTrue(unmodGeneric instanceof Collection);
        try {
            unmodGeneric.add(10);
            fail("Expected UnsupportedOperationException");
        } catch (UnsupportedOperationException ignored) { }
    }

    @Test(expected = NullPointerException.class)
    public void testGetUnmodifiableCollectionNull() {
        CollectionUtilities.getUnmodifiableCollection(null);
    }

    @Test
    public void testGetEmptyCollectionForVariousTypes() {
        // NavigableSet
        NavigableSet<String> nav = new TreeSet<>();
        Collection<String> emptyNav = CollectionUtilities.getEmptyCollection(nav);
        assertTrue(emptyNav instanceof NavigableSet);
        assertTrue(emptyNav.isEmpty());

        // SortedSet
        SortedSet<Integer> sorted = new TreeSet<>();
        Collection<Integer> emptySorted = CollectionUtilities.getEmptyCollection(sorted);
        assertTrue(emptySorted instanceof SortedSet);
        assertTrue(emptySorted.isEmpty());

        // Set
        Set<Double> set = new HashSet<>();
        Collection<Double> emptySet = CollectionUtilities.getEmptyCollection(set);
        assertTrue(emptySet instanceof Set);
        assertTrue(emptySet.isEmpty());

        // List
        List<Character> list = new ArrayList<>();
        Collection<Character> emptyList = CollectionUtilities.getEmptyCollection(list);
        assertTrue(emptyList instanceof List);
        assertTrue(emptyList.isEmpty());

        // Other Collection (e.g., Queue)
        Queue<String> queue = new LinkedList<>();
        Collection<String> emptyOther = CollectionUtilities.getEmptyCollection(queue);
        assertTrue(emptyOther instanceof List); // defaults to emptyList()
        assertTrue(emptyOther.isEmpty());
    }

    @Test(expected = NullPointerException.class)
    public void testGetEmptyCollectionNull() {
        CollectionUtilities.getEmptyCollection(null);
    }

    @Test
    public void testGetCheckedCollectionTypeSafety() {
        // List with correct type
        List<Object> rawList = new ArrayList<>(Arrays.asList("one", "two"));
        Collection<String> checkedList = CollectionUtilities.getCheckedCollection(rawList, String.class);
        assertTrue(checkedList instanceof List);
        checkedList.add("three"); // should succeed
        try {
            ((Collection) checkedList).add(42); // raw add to force compile, should throw ClassCastException
            fail("Expected ClassCastException");
        } catch (ClassCastException ignored) { }

        // Set with correct type
        Set<Integer> rawSet = new HashSet<>(Arrays.asList(1, 2));
        Collection<Integer> checkedSet = CollectionUtilities.getCheckedCollection(rawSet, Integer.class);
        assertTrue(checkedSet instanceof Set);
        checkedSet.add(3);
        try {
            ((Collection) checkedSet).add("bad");
            fail("Expected ClassCastException");
        } catch (ClassCastException ignored) { }
    }

    @Test(expected = NullPointerException.class)
    public void testGetCheckedCollectionNullCollection() {
        CollectionUtilities.getCheckedCollection(null, String.class);
    }

    @Test(expected = NullPointerException.class)
    public void testGetCheckedCollectionNullType() {
        CollectionUtilities.getCheckedCollection(new ArrayList<>(), null);
    }

    @Test
    public void testGetSynchronizedCollection() {
        // List
        List<String> list = new ArrayList<>(Arrays.asList("a", "b"));
        Collection<String> syncList = CollectionUtilities.getSynchronizedCollection(list);
        assertTrue(syncList instanceof List);
        assertNotSame(list, syncList);
        syncList.add("c");
        assertEquals(3, list.size());

        // Set
        Set<Integer> set = new HashSet<>(Arrays.asList(1, 2));
        Collection<Integer> syncSet = CollectionUtilities.getSynchronizedCollection(set);
        assertTrue(syncSet instanceof Set);
        assertNotSame(set, syncSet);
        syncSet.add(3);
        assertTrue(set.contains(3));

        // NavigableSet
        NavigableSet<String> nav = new TreeSet<>(Arrays.asList("x"));
        Collection<String> syncNav = CollectionUtilities.getSynchronizedCollection(nav);
        assertTrue(syncNav instanceof NavigableSet);
        assertNotSame(nav, syncNav);
        syncNav.add("y");
        assertTrue(nav.contains("y"));
    }

    @Test(expected = NullPointerException.class)
    public void testGetSynchronizedCollectionNull() {
        CollectionUtilities.getSynchronizedCollection(null);
    }

    /* ----------------------------------------------------------------------
     *  Additional edge‑case tests
     * ---------------------------------------------------------------------- */

    @Test
    public void testListOfImmutabilityAndIteration() {
        List<String> list = CollectionUtilities.listOf("alpha", "beta");
        Iterator<String> it = list.iterator();
        assertTrue(it.hasNext());
        assertEquals("alpha", it.next());
        assertEquals("beta", it.next());
        assertFalse(it.hasNext());

        // confirm that modifying via iterator throws
        try {
            it.remove();
            fail("Expected UnsupportedOperationException");
        } catch (UnsupportedOperationException ignored) { }
    }

    @Test
    public void testSetOfDuplicateElements() {
        // Duplicates should be collapsed as per Set semantics
        Set<String> set = CollectionUtilities.setOf("dup", "dup", "unique");
        assertEquals(2, set.size());
        assertTrue(set.containsAll(Arrays.asList("dup", "unique")));
    }

    @Test
    public void testIsUnmodifiableWithConcreteUnmodifiableListClass() {
        // The class returned by CollectionsWrappers is the actual unmodifiable list class
        Class<?> unmodListClass = CollectionsWrappers.getUnmodifiableListClass();
        assertTrue(CollectionUtilities.isUnmodifiable(unmodListClass));
    }

    @Test
    public void testIsSynchronizedWithConcreteSynchronizedSetClass() {
        Class<?> syncSetClass = CollectionsWrappers.getSynchronizedSetClass();
        assertTrue(CollectionUtilities.isSynchronized(syncSetClass));
    }
}
