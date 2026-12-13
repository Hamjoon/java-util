package com.cedarsoftware.util;

import com.cedarsoftware.util.CollectionUtilities;
import com.cedarsoftware.util.convert.CollectionsWrappers;
import org.junit.Test;

import java.util.*;
import static org.junit.Assert.*;

public class CollectionUtilitiesTest {

    /* ---------- Null‑safe checks ---------- */

    @Test
    public void testIsEmpty_Null() {
        assertTrue(CollectionUtilities.isEmpty(null));
    }

    @Test
    public void testIsEmpty_EmptyCollection() {
        assertTrue(CollectionUtilities.isEmpty(new ArrayList<>()));
        assertTrue(CollectionUtilities.isEmpty(new HashSet<>()));
    }

    @Test
    public void testIsEmpty_NonEmptyCollection() {
        List<Integer> list = Arrays.asList(1, 2, 3);
        assertFalse(CollectionUtilities.isEmpty(list));
    }

    @Test
    public void testHasContent_Null() {
        assertFalse(CollectionUtilities.hasContent(null));
    }

    @Test
    public void testHasContent_Empty() {
        assertFalse(CollectionUtilities.hasContent(new LinkedList<>()));
    }

    @Test
    public void testHasContent_NonEmpty() {
        Set<String> set = new HashSet<>(Arrays.asList("a"));
        assertTrue(CollectionUtilities.hasContent(set));
    }

    @Test
    public void testSize_Null() {
        assertEquals(0, CollectionUtilities.size(null));
    }

    @Test
    public void testSize_Empty() {
        assertEquals(0, CollectionUtilities.size(Collections.emptyList()));
    }

    @Test
    public void testSize_NonEmpty() {
        List<String> list = Arrays.asList("x", "y");
        assertEquals(2, CollectionUtilities.size(list));
    }

    /* ---------- Immutable collection factories ---------- */

    @Test
    public void testListOf_NullArrayReturnsEmpty() {
        List<Object> result = CollectionUtilities.listOf((Object[]) null);
        assertTrue(result.isEmpty());
        try {
            result.add("fail");
            fail("Expected UnsupportedOperationException");
        } catch (UnsupportedOperationException ignored) { }
    }

    @Test
    public void testListOf_EmptyArrayReturnsEmpty() {
        List<String> result = CollectionUtilities.listOf();
        assertTrue(result.isEmpty());
    }

    @Test
    public void testListOf_NonEmpty() {
        List<String> result = CollectionUtilities.listOf("a", "b", "c");
        assertEquals(Arrays.asList("a", "b", "c"), result);
        try {
            result.add("d");
            fail("Expected UnsupportedOperationException");
        } catch (UnsupportedOperationException ignored) { }
    }

    @Test(expected = NullPointerException.class)
    public void testListOf_NullElementThrows() {
        CollectionUtilities.listOf("good", null);
    }

    @Test
    public void testSetOf_NullArrayReturnsEmpty() {
        Set<Object> result = CollectionUtilities.setOf((Object[]) null);
        assertTrue(result.isEmpty());
        try {
            result.add("fail");
            fail("Expected UnsupportedOperationException");
        } catch (UnsupportedOperationException ignored) { }
    }

    @Test
    public void testSetOf_EmptyArrayReturnsEmpty() {
        Set<Integer> result = CollectionUtilities.setOf();
        assertTrue(result.isEmpty());
    }

    @Test
    public void testSetOf_NonEmptyPreservesInsertionOrder() {
        Set<String> result = CollectionUtilities.setOf("first", "second", "third");
        Iterator<String> it = result.iterator();
        assertEquals("first", it.next());
        assertEquals("second", it.next());
        assertEquals("third", it.next());
        try {
            result.add("fourth");
            fail("Expected UnsupportedOperationException");
        } catch (UnsupportedOperationException ignored) { }
    }

    @Test(expected = NullPointerException.class)
    public void testSetOf_NullElementThrows() {
        CollectionUtilities.setOf("ok", null);
    }

    /* ---------- isUnmodifiable / isSynchronized ---------- */

    @Test(expected = NullPointerException.class)
    public void testIsUnmodifiable_NullArgument() {
        CollectionUtilities.isUnmodifiable(null);
    }

    @Test
    public void testIsUnmodifiable_TrueForUnmodifiableListClass() {
        Class<?> unmodList = CollectionsWrappers.getUnmodifiableListClass();
        assertTrue(CollectionUtilities.isUnmodifiable(unmodList));
    }

    @Test
    public void testIsUnmodifiable_FalseForMutableClass() {
        assertFalse(CollectionUtilities.isUnmodifiable(ArrayList.class));
    }

    @Test(expected = NullPointerException.class)
    public void testIsSynchronized_NullArgument() {
        CollectionUtilities.isSynchronized(null);
    }

    @Test
    public void testIsSynchronized_TrueForSynchronizedSetClass() {
        Class<?> syncSet = CollectionsWrappers.getSynchronizedSetClass();
        assertTrue(CollectionUtilities.isSynchronized(syncSet));
    }

    @Test
    public void testIsSynchronized_FalseForMutableClass() {
        assertFalse(CollectionUtilities.isSynchronized(HashSet.class));
    }

    /* ---------- getUnmodifiableCollection ---------- */

    @Test(expected = NullPointerException.class)
    public void testGetUnmodifiableCollection_Null() {
        CollectionUtilities.getUnmodifiableCollection(null);
    }

    @Test
    public void testGetUnmodifiableCollection_NavigableSet() {
        NavigableSet<String> original = new TreeSet<>(Arrays.asList("a", "b"));
        Collection<String> unmod = CollectionUtilities.getUnmodifiableCollection(original);
        assertTrue(unmod instanceof NavigableSet);
        try {
            ((NavigableSet<String>) unmod).add("c");
            fail("Expected UnsupportedOperationException");
        } catch (UnsupportedOperationException ignored) { }
    }

    @Test
    public void testGetUnmodifiableCollection_SortedSet() {
        SortedSet<Integer> original = Collections.unmodifiableSortedSet(new TreeSet<>(Arrays.asList(1, 2)));
        Collection<Integer> unmod = CollectionUtilities.getUnmodifiableCollection(original);
        assertTrue(unmod instanceof SortedSet);
        assertFalse(unmod instanceof NavigableSet); // wrapper does not implement NavigableSet
        try {
            ((SortedSet<Integer>) unmod).add(3);
            fail("Expected UnsupportedOperationException");
        } catch (UnsupportedOperationException ignored) { }
    }

    @Test
    public void testGetUnmodifiableCollection_Set() {
        Set<String> original = new HashSet<>(Arrays.asList("x"));
        Collection<String> unmod = CollectionUtilities.getUnmodifiableCollection(original);
        assertTrue(unmod instanceof Set);
        try {
            unmod.add("y");
            fail("Expected UnsupportedOperationException");
        } catch (UnsupportedOperationException ignored) { }
    }

    @Test
    public void testGetUnmodifiableCollection_List() {
        List<Integer> original = new ArrayList<>(Arrays.asList(10, 20));
        Collection<Integer> unmod = CollectionUtilities.getUnmodifiableCollection(original);
        assertTrue(unmod instanceof List);
        try {
            unmod.add(30);
            fail("Expected UnsupportedOperationException");
        } catch (UnsupportedOperationException ignored) { }
    }

    @Test
    public void testGetUnmodifiableCollection_OtherCollection() {
        Collection<String> original = new ArrayDeque<>(Arrays.asList("a"));
        Collection<String> unmod = CollectionUtilities.getUnmodifiableCollection(original);
        assertFalse(unmod instanceof List);
        assertFalse(unmod instanceof Set);
        try {
            unmod.add("b");
            fail("Expected UnsupportedOperationException");
        } catch (UnsupportedOperationException ignored) { }
    }

    /* ---------- getEmptyCollection ---------- */

    @Test(expected = NullPointerException.class)
    public void testGetEmptyCollection_Null() {
        CollectionUtilities.getEmptyCollection(null);
    }

    @Test
    public void testGetEmptyCollection_NavigableSet() {
        Collection<String> empty = CollectionUtilities.getEmptyCollection(new TreeSet<>());
        assertTrue(empty instanceof NavigableSet);
        assertTrue(empty.isEmpty());
        try {
            empty.add("oops");
            fail("Expected UnsupportedOperationException");
        } catch (UnsupportedOperationException ignored) { }
    }

    @Test
    public void testGetEmptyCollection_SortedSet() {
        SortedSet<Integer> sorted = new TreeSet<>();
        Collection<Integer> empty = CollectionUtilities.getEmptyCollection(sorted);
        assertTrue(empty instanceof SortedSet);
        assertTrue(empty.isEmpty());
    }

    @Test
    public void testGetEmptyCollection_Set() {
        Set<String> set = new HashSet<>();
        Collection<String> empty = CollectionUtilities.getEmptyCollection(set);
        assertTrue(empty instanceof Set);
        assertTrue(empty.isEmpty());
    }

    @Test
    public void testGetEmptyCollection_List() {
        List<Double> list = new ArrayList<>();
        Collection<Double> empty = CollectionUtilities.getEmptyCollection(list);
        assertTrue(empty instanceof List);
        assertTrue(empty.isEmpty());
    }

    @Test
    public void testGetEmptyCollection_Other() {
        Collection<Integer> original = new ArrayDeque<>();
        Collection<Integer> empty = CollectionUtilities.getEmptyCollection(original);
        assertTrue(empty instanceof List); // fallback to emptyList()
        assertTrue(empty.isEmpty());
    }

    /* ---------- getCheckedCollection ---------- */

    @Test(expected = NullPointerException.class)
    public void testGetCheckedCollection_NullCollection() {
        CollectionUtilities.getCheckedCollection(null, String.class);
    }

    @Test(expected = NullPointerException.class)
    public void testGetCheckedCollection_NullType() {
        CollectionUtilities.getCheckedCollection(new ArrayList<>(), null);
    }

    @Test
    public void testGetCheckedCollection_ListValidAndInvalidAdds() {
        List<Object> original = new ArrayList<>(Arrays.asList("one", "two"));
        Collection<String> checked = CollectionUtilities.getCheckedCollection(original, String.class);
        // valid add
        checked.add("three");
        assertEquals(3, checked.size());
        // invalid add
        try {
            // unchecked cast required to compile the illegal add
            ((Collection)checked).add(42);
            fail("Expected ClassCastException");
        } catch (ClassCastException ignored) { }
    }

    @Test
    public void testGetCheckedCollection_Set() {
        Set<Integer> original = new HashSet<>(Arrays.asList(1, 2));
        Collection<Integer> checked = CollectionUtilities.getCheckedCollection(original, Integer.class);
        checked.add(3);
        assertTrue(checked.contains(3));
        try {
            ((Collection)checked).add("bad");
            fail("Expected ClassCastException");
        } catch (ClassCastException ignored) { }
    }

    @Test
    public void testGetCheckedCollection_NavigableSet() {
        NavigableSet<String> original = new TreeSet<>(Arrays.asList("a"));
        Collection<String> checked = CollectionUtilities.getCheckedCollection(original, String.class);
        checked.add("b");
        assertTrue(checked.contains("b"));
        try {
            ((Collection)checked).add(99);
            fail("Expected ClassCastException");
        } catch (ClassCastException ignored) { }
    }

    @Test
    public void testGetCheckedCollection_SortedSet() {
        SortedSet<Long> original = new TreeSet<>(Arrays.asList(10L, 20L));
        Collection<Long> checked = CollectionUtilities.getCheckedCollection(original, Long.class);
        checked.add(30L);
        assertTrue(checked.contains(30L));
        try {
            ((Collection)checked).add(5);
            fail("Expected ClassCastException");
        } catch (ClassCastException ignored) { }
    }

    /* ---------- getSynchronizedCollection ---------- */

    @Test(expected = NullPointerException.class)
    public void testGetSynchronizedCollection_Null() {
        CollectionUtilities.getSynchronizedCollection(null);
    }

    @Test
    public void testGetSynchronizedCollection_NavigableSet() {
        NavigableSet<String> original = new TreeSet<>(Arrays.asList("x"));
        Collection<String> sync = CollectionUtilities.getSynchronizedCollection(original);
        assertTrue(sync instanceof NavigableSet);
        sync.add("y");
        assertTrue(sync.contains("y"));
    }

    @Test
    public void testGetSynchronizedCollection_SortedSet() {
        SortedSet<Integer> original = new TreeSet<>(Arrays.asList(5, 6));
        Collection<Integer> sync = CollectionUtilities.getSynchronizedCollection(original);
        assertTrue(sync instanceof SortedSet);
        sync.add(7);
        assertTrue(sync.contains(7));
    }

    @Test
    public void testGetSynchronizedCollection_Set() {
        Set<String> original = new HashSet<>(Arrays.asList("a"));
        Collection<String> sync = CollectionUtilities.getSynchronizedCollection(original);
        assertTrue(sync instanceof Set);
        sync.add("b");
        assertTrue(sync.contains("b"));
    }

    @Test
    public void testGetSynchronizedCollection_List() {
        List<Integer> original = new ArrayList<>(Arrays.asList(1, 2));
        Collection<Integer> sync = CollectionUtilities.getSynchronizedCollection(original);
        assertTrue(sync instanceof List);
        sync.add(3);
        assertTrue(sync.contains(3));
    }

    @Test
    public void testGetSynchronizedCollection_Other() {
        Collection<String> original = new ArrayDeque<>(Arrays.asList("first"));
        Collection<String> sync = CollectionUtilities.getSynchronizedCollection(original);
        assertFalse(sync instanceof List);
        assertFalse(sync instanceof Set);
        sync.add("second");
        assertTrue(sync.contains("second"));
    }
}
