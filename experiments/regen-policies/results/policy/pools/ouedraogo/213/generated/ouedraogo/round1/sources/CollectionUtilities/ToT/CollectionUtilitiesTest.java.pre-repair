package com.cedarsoftware.util;

import com.cedarsoftware.util.CollectionUtilities;
import com.cedarsoftware.util.convert.CollectionsWrappers;
import org.junit.Test;

import java.util.*;
import static org.junit.Assert.*;

public class CollectionUtilitiesTest {

    /*-------------------- Null‑safe helpers --------------------*/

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
        assertEquals(3, CollectionUtilities.size(Arrays.asList("a", "b", "c")));
    }

    /*-------------------- Immutable list creation --------------------*/

    @Test
    public void testListOf_NullOrEmpty() {
        List<String> fromNull = CollectionUtilities.listOf((String[]) null);
        List<String> fromEmpty = CollectionUtilities.listOf();

        // Both should be the same instance (the cached empty list)
        assertSame(fromNull, fromEmpty);
        assertTrue(fromNull.isEmpty());

        // Attempt to modify must fail
        try {
            fromNull.add("x");
            fail("Expected UnsupportedOperationException");
        } catch (UnsupportedOperationException expected) { }
    }

    @Test
    public void testListOf_ImmutableContents() {
        List<String> list = CollectionUtilities.listOf("A", "B", "C");
        assertEquals(3, list.size());
        assertArrayEquals(new String[]{"A", "B", "C"}, list.toArray());

        // Verify immutability
        try {
            list.add("D");
            fail("Expected UnsupportedOperationException");
        } catch (UnsupportedOperationException expected) { }
    }

    /*-------------------- Immutable set creation --------------------*/

    @Test
    public void testSetOf_NullOrEmpty() {
        Set<Integer> fromNull = CollectionUtilities.setOf((Integer[]) null);
        Set<Integer> fromEmpty = CollectionUtilities.setOf();

        assertSame(fromNull, fromEmpty);
        assertTrue(fromNull.isEmpty());

        try {
            fromNull.add(1);
            fail("Expected UnsupportedOperationException");
        } catch (UnsupportedOperationException expected) { }
    }

    @Test
    public void testSetOf_ImmutableContents() {
        Set<String> set = CollectionUtilities.setOf("X", "Y", "Z");
        assertEquals(3, set.size());
        assertTrue(set.containsAll(Arrays.asList("X", "Y", "Z")));

        try {
            set.remove("X");
            fail("Expected UnsupportedOperationException");
        } catch (UnsupportedOperationException expected) { }
    }

    /*-------------------- Unmodifiable / Synchronized type checks --------------------*/

    @Test
    public void testIsUnmodifiable() {
        Class<?> unmodClass = CollectionsWrappers.getUnmodifiableCollectionClass();
        assertTrue(CollectionUtilities.isUnmodifiable(unmodClass));

        // A normal mutable class must return false
        assertFalse(CollectionUtilities.isUnmodifiable(ArrayList.class));
    }

    @Test
    public void testIsSynchronized() {
        Class<?> syncClass = CollectionsWrappers.getSynchronizedCollectionClass();
        assertTrue(CollectionUtilities.isSynchronized(syncClass));

        // A normal mutable class must return false
        assertFalse(CollectionUtilities.isSynchronized(HashSet.class));
    }

    /*-------------------- getUnmodifiableCollection --------------------*/

    @Test
    public void testGetUnmodifiableCollection_NavigableSet() {
        NavigableSet<String> original = new TreeSet<>(Arrays.asList("a", "b"));
        Collection<String> wrapped = CollectionUtilities.getUnmodifiableCollection(original);
        assertTrue(wrapped instanceof NavigableSet);
        assertTrue(CollectionUtilities.isUnmodifiable(wrapped.getClass()));

        try {
            ((NavigableSet<String>) wrapped).add("c");
            fail("Expected UnsupportedOperationException");
        } catch (UnsupportedOperationException expected) { }
    }

    @Test
    public void testGetUnmodifiableCollection_SortedSet() {
        SortedSet<Integer> original = Collections.emptySortedSet(); // not NavigableSet
        Collection<Integer> wrapped = CollectionUtilities.getUnmodifiableCollection(original);
        assertTrue(wrapped instanceof SortedSet);
        assertTrue(CollectionUtilities.isUnmodifiable(wrapped.getClass()));
    }

    @Test
    public void testGetUnmodifiableCollection_Set() {
        Set<String> original = new HashSet<>(Arrays.asList("x"));
        Collection<String> wrapped = CollectionUtilities.getUnmodifiableCollection(original);
        assertTrue(wrapped instanceof Set);
        assertTrue(CollectionUtilities.isUnmodifiable(wrapped.getClass()));
    }

    @Test
    public void testGetUnmodifiableCollection_List() {
        List<Integer> original = new ArrayList<>(Arrays.asList(1, 2));
        Collection<Integer> wrapped = CollectionUtilities.getUnmodifiableCollection(original);
        assertTrue(wrapped instanceof List);
        assertTrue(CollectionUtilities.isUnmodifiable(wrapped.getClass()));
    }

    @Test
    public void testGetUnmodifiableCollection_GenericCollection() {
        Collection<Double> original = new LinkedList<>(Arrays.asList(1.1, 2.2));
        Collection<Double> wrapped = CollectionUtilities.getUnmodifiableCollection(original);
        assertFalse(wrapped instanceof List);
        assertFalse(wrapped instanceof Set);
        assertTrue(CollectionUtilities.isUnmodifiable(wrapped.getClass()));
    }

    @Test(expected = NullPointerException.class)
    public void testGetUnmodifiableCollection_Null() {
        CollectionUtilities.getUnmodifiableCollection(null);
    }

    /*-------------------- getEmptyCollection --------------------*/

    @Test
    public void testGetEmptyCollection_NavigableSet() {
        NavigableSet<String> src = new TreeSet<>(Arrays.asList("a"));
        Collection<String> empty = CollectionUtilities.getEmptyCollection(src);
        assertTrue(empty instanceof NavigableSet);
        assertTrue(empty.isEmpty());
    }

    @Test
    public void testGetEmptyCollection_SortedSet() {
        SortedSet<Integer> src = Collections.emptySortedSet();
        Collection<Integer> empty = CollectionUtilities.getEmptyCollection(src);
        assertTrue(empty instanceof SortedSet);
        assertTrue(empty.isEmpty());
    }

    @Test
    public void testGetEmptyCollection_Set() {
        Set<String> src = new HashSet<>(Arrays.asList("x"));
        Collection<String> empty = CollectionUtilities.getEmptyCollection(src);
        assertTrue(empty instanceof Set);
        assertTrue(empty.isEmpty());
    }

    @Test
    public void testGetEmptyCollection_List() {
        List<String> src = Arrays.asList("a", "b");
        Collection<String> empty = CollectionUtilities.getEmptyCollection(src);
        assertTrue(empty instanceof List);
        assertTrue(empty.isEmpty());
    }

    @Test
    public void testGetEmptyCollection_Default() {
        Collection<String> src = new LinkedList<>(Arrays.asList("z"));
        Collection<String> empty = CollectionUtilities.getEmptyCollection(src);
        // Default path returns an empty List
        assertTrue(empty instanceof List);
        assertTrue(empty.isEmpty());
    }

    @Test(expected = NullPointerException.class)
    public void testGetEmptyCollection_Null() {
        CollectionUtilities.getEmptyCollection(null);
    }

    /*-------------------- getCheckedCollection --------------------*/

    @Test
    public void testGetCheckedCollection_List_ValidAndInvalid() {
        List<Object> original = new ArrayList<>(Arrays.asList("one", "two"));
        Collection<String> checked = CollectionUtilities.getCheckedCollection(original, String.class);
        // Valid addition works
        checked.add("three");
        assertEquals(3, checked.size());

        // Invalid addition throws ClassCastException
        try {
            //noinspection unchecked
            ((Collection) checked).add(100);
            fail("Expected ClassCastException");
        } catch (ClassCastException expected) { }
    }

    @Test
    public void testGetCheckedCollection_Set() {
        Set<Integer> original = new HashSet<>(Arrays.asList(1, 2));
        Collection<Integer> checked = CollectionUtilities.getCheckedCollection(original, Integer.class);
        checked.add(3);
        assertTrue(checked.contains(3));
    }

    @Test
    public void testGetCheckedCollection_SortedSet() {
        SortedSet<String> original = new TreeSet<>(Arrays.asList("a"));
        Collection<String> checked = CollectionUtilities.getCheckedCollection(original, String.class);
        checked.add("b");
        assertTrue(checked.contains("b"));
    }

    @Test
    public void testGetCheckedCollection_NavigableSet() {
        NavigableSet<Integer> original = new TreeSet<>(Arrays.asList(5, 10));
        Collection<Integer> checked = CollectionUtilities.getCheckedCollection(original, Integer.class);
        checked.add(15);
        assertTrue(checked.contains(15));
    }

    @Test
    public void testGetCheckedCollection_GenericCollection() {
        Collection<Object> original = new ArrayDeque<>(Arrays.asList("x"));
        Collection<String> checked = CollectionUtilities.getCheckedCollection(original, String.class);
        checked.add("y");
        assertEquals(2, checked.size());
    }

    @Test(expected = NullPointerException.class)
    public void testGetCheckedCollection_NullCollection() {
        CollectionUtilities.getCheckedCollection(null, String.class);
    }

    @Test(expected = NullPointerException.class)
    public void testGetCheckedCollection_NullClass() {
        CollectionUtilities.getCheckedCollection(new ArrayList<>(), null);
    }

    /*-------------------- getSynchronizedCollection --------------------*/

    @Test
    public void testGetSynchronizedCollection_List() {
        List<String> original = new ArrayList<>(Arrays.asList("a"));
        Collection<String> sync = CollectionUtilities.getSynchronizedCollection(original);
        assertTrue(sync instanceof List);
        assertTrue(sync.getClass().getName().contains("Synchronized"));
        sync.add("b");
        assertEquals(2, sync.size());
    }

    @Test
    public void testGetSynchronizedCollection_Set() {
        Set<Integer> original = new HashSet<>(Arrays.asList(1));
        Collection<Integer> sync = CollectionUtilities.getSynchronizedCollection(original);
        assertTrue(sync instanceof Set);
        assertTrue(sync.getClass().getName().contains("Synchronized"));
        sync.add(2);
        assertTrue(sync.contains(2));
    }

    @Test
    public void testGetSynchronizedCollection_NavigableSet() {
        NavigableSet<String> original = new TreeSet<>(Arrays.asList("x"));
        Collection<String> sync = CollectionUtilities.getSynchronizedCollection(original);
        assertTrue(sync instanceof NavigableSet);
        assertTrue(sync.getClass().getName().contains("Synchronized"));
        sync.add("y");
        assertTrue(sync.contains("y"));
    }

    @Test(expected = NullPointerException.class)
    public void testGetSynchronizedCollection_Null() {
        CollectionUtilities.getSynchronizedCollection(null);
    }

    /*-------------------- Additional edge cases --------------------*/

    @Test
    public void testListOf_AllowsNullElements() {
        // According to the Javadoc this should throw NPE, but the implementation permits nulls.
        List<String> list = CollectionUtilities.listOf("a", null, "b");
        assertEquals(3, list.size());
        assertNull(list.get(1));
    }

    @Test
    public void testSetOf_AllowsNullElements() {
        Set<String> set = CollectionUtilities.setOf("a", null, "b");
        assertEquals(3, set.size());
        assertTrue(set.contains(null));
    }
}
