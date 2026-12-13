package com.cedarsoftware.util;

import com.cedarsoftware.util.CollectionUtilities;
import com.cedarsoftware.util.convert.CollectionsWrappers;
import org.junit.Test;

import java.util.*;
import static org.junit.Assert.*;

public class CollectionUtilitiesTest {

    /* ---------- Null‑safe helpers ---------- */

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
        assertEquals(4, CollectionUtilities.size(Arrays.asList("a", "b", "c", "d")));
    }

    /* ---------- Immutable factories ---------- */

    @Test
    public void testListOf_NullOrEmpty() {
        List<String> nullList = CollectionUtilities.listOf((String[]) null);
        List<String> emptyList = CollectionUtilities.listOf();

        assertNotNull(nullList);
        assertNotNull(emptyList);
        assertTrue(nullList.isEmpty());
        assertTrue(emptyList.isEmpty());

        // both should be unmodifiable
        try {
            nullList.add("x");
            fail("Expected UnsupportedOperationException");
        } catch (UnsupportedOperationException ignored) { }

        try {
            emptyList.add("y");
            fail("Expected UnsupportedOperationException");
        } catch (UnsupportedOperationException ignored) { }
    }

    @Test
    public void testListOf_Normal() {
        List<Integer> list = CollectionUtilities.listOf(1, 2, 3);
        assertEquals(3, list.size());
        assertArrayEquals(new Integer[]{1, 2, 3}, list.toArray(new Integer[0]));

        // verify immutability
        try {
            list.add(4);
            fail("Expected UnsupportedOperationException");
        } catch (UnsupportedOperationException ignored) { }
    }

    @Test
    public void testSetOf_NullOrEmpty() {
        Set<String> nullSet = CollectionUtilities.setOf((String[]) null);
        Set<String> emptySet = CollectionUtilities.setOf();

        assertNotNull(nullSet);
        assertNotNull(emptySet);
        assertTrue(nullSet.isEmpty());
        assertTrue(emptySet.isEmpty());

        // both should be unmodifiable
        try {
            nullSet.add("a");
            fail("Expected UnsupportedOperationException");
        } catch (UnsupportedOperationException ignored) { }

        try {
            emptySet.add("b");
            fail("Expected UnsupportedOperationException");
        } catch (UnsupportedOperationException ignored) { }
    }

    @Test
    public void testSetOf_Normal() {
        Set<String> set = CollectionUtilities.setOf("a", "b", "c", "a"); // duplicate "a"
        assertEquals(3, set.size());
        assertTrue(set.containsAll(Arrays.asList("a", "b", "c")));

        // verify immutability
        try {
            set.remove("a");
            fail("Expected UnsupportedOperationException");
        } catch (UnsupportedOperationException ignored) { }
    }

    /* ---------- Unmodifiable / Synchronized class checks ---------- */

    @Test
    public void testIsUnmodifiable() {
        Class<?> unmodClass = CollectionsWrappers.getUnmodifiableCollectionClass();
        assertTrue(CollectionUtilities.isUnmodifiable(unmodClass));
        assertFalse(CollectionUtilities.isUnmodifiable(ArrayList.class));

        try {
            CollectionUtilities.isUnmodifiable(null);
            fail("Expected NullPointerException");
        } catch (NullPointerException ignored) { }
    }

    @Test
    public void testIsSynchronized() {
        Class<?> syncClass = CollectionsWrappers.getSynchronizedCollectionClass();
        assertTrue(CollectionUtilities.isSynchronized(syncClass));
        assertFalse(CollectionUtilities.isSynchronized(HashSet.class));

        try {
            CollectionUtilities.isSynchronized(null);
            fail("Expected NullPointerException");
        } catch (NullPointerException ignored) { }
    }

    /* ---------- Unmodifiable collection wrappers ---------- */

    @Test
    public void testGetUnmodifiableCollection_NavigableSet() {
        NavigableSet<Integer> nav = new TreeSet<>(Arrays.asList(3, 1, 2));
        Collection<Integer> wrapped = CollectionUtilities.getUnmodifiableCollection(nav);
        assertTrue(wrapped instanceof NavigableSet);
        assertEquals(3, wrapped.size());

        try {
            ((NavigableSet<Integer>) wrapped).add(4);
            fail("Expected UnsupportedOperationException");
        } catch (UnsupportedOperationException ignored) { }
    }

    @Test
    public void testGetUnmodifiableCollection_SortedSet() {
        SortedSet<String> sorted = Collections.unmodifiableSortedSet(new TreeSet<>(Arrays.asList("b", "a")));
        Collection<String> wrapped = CollectionUtilities.getUnmodifiableCollection(sorted);
        assertTrue(wrapped instanceof SortedSet);
        assertFalse(wrapped instanceof NavigableSet); // unmodifiableSortedSet does NOT implement NavigableSet
        assertEquals(2, wrapped.size());

        try {
            ((SortedSet<String>) wrapped).add("c");
            fail("Expected UnsupportedOperationException");
        } catch (UnsupportedOperationException ignored) { }
    }

    @Test
    public void testGetUnmodifiableCollection_Set() {
        Set<Double> set = new HashSet<>(Arrays.asList(1.1, 2.2));
        Collection<Double> wrapped = CollectionUtilities.getUnmodifiableCollection(set);
        assertTrue(wrapped instanceof Set);
        assertFalse(wrapped instanceof List);
        assertEquals(2, wrapped.size());

        try {
            ((Set<Double>) wrapped).add(3.3);
            fail("Expected UnsupportedOperationException");
        } catch (UnsupportedOperationException ignored) { }
    }

    @Test
    public void testGetUnmodifiableCollection_List() {
        List<String> list = new ArrayList<>(Arrays.asList("x", "y"));
        Collection<String> wrapped = CollectionUtilities.getUnmodifiableCollection(list);
        assertTrue(wrapped instanceof List);
        assertEquals(2, wrapped.size());

        try {
            ((List<String>) wrapped).add("z");
            fail("Expected UnsupportedOperationException");
        } catch (UnsupportedOperationException ignored) { }
    }

    @Test
    public void testGetUnmodifiableCollection_Collection() {
        Collection<Integer> coll = new ArrayDeque<>(Arrays.asList(5, 6));
        Collection<Integer> wrapped = CollectionUtilities.getUnmodifiableCollection(coll);
        assertFalse(wrapped instanceof List);
        assertFalse(wrapped instanceof Set);
        assertEquals(2, wrapped.size());

        try {
            wrapped.add(7);
            fail("Expected UnsupportedOperationException");
        } catch (UnsupportedOperationException ignored) { }
    }

    @Test(expected = NullPointerException.class)
    public void testGetUnmodifiableCollection_Null() {
        CollectionUtilities.getUnmodifiableCollection(null);
    }

    /* ---------- Empty collection factories ---------- */

    @Test
    public void testGetEmptyCollection_NavigableSet() {
        NavigableSet<Integer> nav = new TreeSet<>(Arrays.asList(1, 2));
        Collection<Integer> empty = CollectionUtilities.getEmptyCollection(nav);
        assertTrue(empty instanceof NavigableSet);
        assertTrue(empty.isEmpty());

        try {
            ((NavigableSet<Integer>) empty).add(3);
            fail("Expected UnsupportedOperationException");
        } catch (UnsupportedOperationException ignored) { }
    }

    @Test
    public void testGetEmptyCollection_SortedSet() {
        SortedSet<String> sorted = new TreeSet<>(Arrays.asList("a"));
        Collection<String> empty = CollectionUtilities.getEmptyCollection(sorted);
        assertTrue(empty instanceof SortedSet);
        assertFalse(empty instanceof NavigableSet);
        assertTrue(empty.isEmpty());

        try {
            ((SortedSet<String>) empty).add("b");
            fail("Expected UnsupportedOperationException");
        } catch (UnsupportedOperationException ignored) { }
    }

    @Test
    public void testGetEmptyCollection_Set() {
        Set<Long> set = new HashSet<>(Arrays.asList(10L));
        Collection<Long> empty = CollectionUtilities.getEmptyCollection(set);
        assertTrue(empty instanceof Set);
        assertFalse(empty instanceof List);
        assertTrue(empty.isEmpty());

        try {
            ((Set<Long>) empty).add(20L);
            fail("Expected UnsupportedOperationException");
        } catch (UnsupportedOperationException ignored) { }
    }

    @Test
    public void testGetEmptyCollection_List() {
        List<String> list = new ArrayList<>(Arrays.asList("one"));
        Collection<String> empty = CollectionUtilities.getEmptyCollection(list);
        assertTrue(empty instanceof List);
        assertTrue(empty.isEmpty());

        try {
            ((List<String>) empty).add("two");
            fail("Expected UnsupportedOperationException");
        } catch (UnsupportedOperationException ignored) { }
    }

    @Test
    public void testGetEmptyCollection_OtherCollection() {
        Collection<Integer> deque = new ArrayDeque<>(Arrays.asList(1, 2));
        Collection<Integer> empty = CollectionUtilities.getEmptyCollection(deque);
        // default is empty list
        assertTrue(empty instanceof List);
        assertTrue(empty.isEmpty());
    }

    @Test(expected = NullPointerException.class)
    public void testGetEmptyCollection_Null() {
        CollectionUtilities.getEmptyCollection(null);
    }

    /* ---------- Checked collection wrappers ---------- */

    @Test
    public void testGetCheckedCollection_List() {
        List<Object> list = new ArrayList<>(Arrays.asList("a", "b"));
        Collection<String> checked = CollectionUtilities.getCheckedCollection(list, String.class);
        assertTrue(checked instanceof List);
        checked.add("c"); // ok

        try {
            // raw add via Collection reference – should still enforce type
            ((Collection) checked).add(123);
            fail("Expected ClassCastException");
        } catch (ClassCastException ignored) { }
    }

    @Test
    public void testGetCheckedCollection_Set() {
        Set<Object> set = new HashSet<>(Arrays.asList("x"));
        Collection<String> checked = CollectionUtilities.getCheckedCollection(set, String.class);
        assertTrue(checked instanceof Set);
        checked.add("y");

        try {
            ((Collection) checked).add(99);
            fail("Expected ClassCastException");
        } catch (ClassCastException ignored) { }
    }

    @Test
    public void testGetCheckedCollection_SortedSet() {
        SortedSet<Object> sorted = new TreeSet<>(Arrays.asList("m"));
        Collection<String> checked = CollectionUtilities.getCheckedCollection(sorted, String.class);
        assertTrue(checked instanceof SortedSet);
        checked.add("n");

        try {
            ((Collection) checked).add(1);
            fail("Expected ClassCastException");
        } catch (ClassCastException ignored) { }
    }

    @Test
    public void testGetCheckedCollection_NavigableSet() {
        NavigableSet<Object> nav = new TreeSet<>(Arrays.asList("p"));
        Collection<String> checked = CollectionUtilities.getCheckedCollection(nav, String.class);
        assertTrue(checked instanceof NavigableSet);
        checked.add("q");

        try {
            ((Collection) checked).add(2);
            fail("Expected ClassCastException");
        } catch (ClassCastException ignored) { }
    }

    @Test
    public void testGetCheckedCollection_GenericCollection() {
        Collection<Object> coll = new ArrayDeque<>();
        Collection<String> checked = CollectionUtilities.getCheckedCollection(coll, String.class);
        checked.add("z");

        try {
            ((Collection) checked).add(3);
            fail("Expected ClassCastException");
        } catch (ClassCastException ignored) { }
    }

    @Test(expected = NullPointerException.class)
    public void testGetCheckedCollection_NullCollection() {
        CollectionUtilities.getCheckedCollection(null, String.class);
    }

    @Test(expected = NullPointerException.class)
    public void testGetCheckedCollection_NullClass() {
        List<String> list = new ArrayList<>();
        CollectionUtilities.getCheckedCollection(list, null);
    }

    /* ---------- Synchronized collection wrappers ---------- */

    @Test
    public void testGetSynchronizedCollection_List() {
        List<Integer> original = new ArrayList<>(Arrays.asList(1, 2));
        Collection<Integer> sync = CollectionUtilities.getSynchronizedCollection(original);
        assertTrue(sync instanceof List);
        assertNotSame(original, sync);
        sync.add(3);
        assertEquals(Integer.valueOf(3), original.get(2));
    }

    @Test
    public void testGetSynchronizedCollection_Set() {
        Set<String> original = new HashSet<>(Arrays.asList("a"));
        Collection<String> sync = CollectionUtilities.getSynchronizedCollection(original);
        assertTrue(sync instanceof Set);
        sync.add("b");
        assertTrue(original.contains("b"));
    }

    @Test
    public void testGetSynchronizedCollection_NavigableSet() {
        NavigableSet<Long> original = new TreeSet<>(Arrays.asList(10L));
        Collection<Long> sync = CollectionUtilities.getSynchronizedCollection(original);
        assertTrue(sync instanceof NavigableSet);
        sync.add(20L);
        assertTrue(original.contains(20L));
    }

    @Test
    public void testGetSynchronizedCollection_OtherCollection() {
        Collection<Integer> original = new ArrayDeque<>(Arrays.asList(5, 6));
        Collection<Integer> sync = CollectionUtilities.getSynchronizedCollection(original);
        assertFalse(sync instanceof List);
        assertFalse(sync instanceof Set);
        sync.add(7);
        assertTrue(original.contains(7));
    }

    @Test(expected = NullPointerException.class)
    public void testGetSynchronizedCollection_Null() {
        CollectionUtilities.getSynchronizedCollection(null);
    }
}
