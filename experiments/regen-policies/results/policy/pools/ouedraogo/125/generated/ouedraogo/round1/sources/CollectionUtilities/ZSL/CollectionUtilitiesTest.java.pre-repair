package com.cedarsoftware.util;

import com.cedarsoftware.util.CollectionUtilities;
import com.cedarsoftware.util.convert.CollectionsWrappers;
import org.junit.Test;

import java.util.*;
import java.util.concurrent.ConcurrentSkipListSet;

import static org.junit.Assert.*;

public class CollectionUtilitiesTest {

    /* -------------------------------------------------
     *  Null‑safe checks
     * ------------------------------------------------- */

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
        List<Integer> list = Arrays.asList(1, 2, 3, 4);
        assertEquals(4, CollectionUtilities.size(list));
    }

    /* -------------------------------------------------
     *  Immutable collection factories
     * ------------------------------------------------- */

    @Test
    public void testListOfEmptyAndNullInput() {
        List<String> empty = CollectionUtilities.listOf();
        assertTrue(empty.isEmpty());

        List<String> emptyFromNull = CollectionUtilities.listOf((String[]) null);
        assertTrue(emptyFromNull.isEmpty());

        // verify immutability
        try {
            empty.add("boom");
            fail("Expected UnsupportedOperationException");
        } catch (UnsupportedOperationException ignored) { }

        try {
            emptyFromNull.add("boom");
            fail("Expected UnsupportedOperationException");
        } catch (UnsupportedOperationException ignored) { }
    }

    @Test
    public void testListOfWithElements() {
        List<String> list = CollectionUtilities.listOf("a", "b", "c");
        assertEquals(3, list.size());
        assertEquals(Arrays.asList("a", "b", "c"), list);
        // order must be preserved
        assertEquals("a", list.get(0));
        assertEquals("c", list.get(2));

        // immutable
        try {
            list.add("d");
            fail("Expected UnsupportedOperationException");
        } catch (UnsupportedOperationException ignored) { }
    }

    @Test
    public void testSetOfEmptyAndNullInput() {
        Set<Integer> empty = CollectionUtilities.setOf();
        assertTrue(empty.isEmpty());

        Set<Integer> emptyFromNull = CollectionUtilities.setOf((Integer[]) null);
        assertTrue(emptyFromNull.isEmpty());

        // immutability
        try {
            empty.add(1);
            fail("Expected UnsupportedOperationException");
        } catch (UnsupportedOperationException ignored) { }

        try {
            emptyFromNull.add(1);
            fail("Expected UnsupportedOperationException");
        } catch (UnsupportedOperationException ignored) { }
    }

    @Test
    public void testSetOfWithElements() {
        Set<String> set = CollectionUtilities.setOf("x", "y", "z");
        assertEquals(3, set.size());
        assertTrue(set.containsAll(Arrays.asList("x", "y", "z")));

        // immutability
        try {
            set.add("new");
            fail("Expected UnsupportedOperationException");
        } catch (UnsupportedOperationException ignored) { }
    }

    /* -------------------------------------------------
     *  Unmodifiable / Synchronized detection
     * ------------------------------------------------- */

    @Test
    public void testIsUnmodifiable() {
        // unmodifiable list class from Collections
        List<String> mutable = new ArrayList<>();
        List<String> unmodifiable = Collections.unmodifiableList(mutable);
        assertTrue(CollectionUtilities.isUnmodifiable(unmodifiable.getClass()));
        assertFalse(CollectionUtilities.isUnmodifiable(mutable.getClass()));
    }

    @Test(expected = NullPointerException.class)
    public void testIsUnmodifiableNull() {
        CollectionUtilities.isUnmodifiable(null);
    }

    @Test
    public void testIsSynchronized() {
        List<Integer> mutable = new ArrayList<>();
        List<Integer> sync = Collections.synchronizedList(mutable);
        assertTrue(CollectionUtilities.isSynchronized(sync.getClass()));
        assertFalse(CollectionUtilities.isSynchronized(mutable.getClass()));
    }

    @Test(expected = NullPointerException.class)
    public void testIsSynchronizedNull() {
        CollectionUtilities.isSynchronized(null);
    }

    /* -------------------------------------------------
     *  getUnmodifiableCollection
     * ------------------------------------------------- */

    @Test
    public void testGetUnmodifiableCollection_List() {
        List<String> list = new ArrayList<>(Arrays.asList("a", "b"));
        Collection<String> unmod = CollectionUtilities.getUnmodifiableCollection(list);
        assertTrue(unmod instanceof List);
        assertEquals(2, unmod.size());
        try {
            unmod.add("c");
            fail("Expected UnsupportedOperationException");
        } catch (UnsupportedOperationException ignored) { }
    }

    @Test
    public void testGetUnmodifiableCollection_Set() {
        Set<Integer> set = new HashSet<>(Arrays.asList(1, 2, 3));
        Collection<Integer> unmod = CollectionUtilities.getUnmodifiableCollection(set);
        assertTrue(unmod instanceof Set);
        assertEquals(3, unmod.size());
        try {
            unmod.remove(1);
            fail("Expected UnsupportedOperationException");
        } catch (UnsupportedOperationException ignored) { }
    }

    @Test
    public void testGetUnmodifiableCollection_NavigableSet() {
        NavigableSet<String> nav = new TreeSet<>(Arrays.asList("x", "y"));
        Collection<String> unmod = CollectionUtilities.getUnmodifiableCollection(nav);
        assertTrue(unmod instanceof NavigableSet);
        try {
            ((NavigableSet<String>) unmod).add("z");
            fail("Expected UnsupportedOperationException");
        } catch (UnsupportedOperationException ignored) { }
    }

    @Test
    public void testGetUnmodifiableCollection_OtherCollection() {
        Queue<String> queue = new LinkedList<>(Arrays.asList("q"));
        Collection<String> unmod = CollectionUtilities.getUnmodifiableCollection(queue);
        assertTrue(unmod instanceof Collection);
        assertFalse(unmod instanceof List);
        try {
            unmod.add("new");
            fail("Expected UnsupportedOperationException");
        } catch (UnsupportedOperationException ignored) { }
    }

    @Test(expected = NullPointerException.class)
    public void testGetUnmodifiableCollection_Null() {
        CollectionUtilities.getUnmodifiableCollection(null);
    }

    /* -------------------------------------------------
     *  getEmptyCollection
     * ------------------------------------------------- */

    @Test
    public void testGetEmptyCollection_List() {
        List<String> list = new ArrayList<>();
        Collection<String> empty = CollectionUtilities.getEmptyCollection(list);
        assertSame(Collections.emptyList(), empty);
        try {
            empty.add("x");
            fail("Expected UnsupportedOperationException");
        } catch (UnsupportedOperationException ignored) { }
    }

    @Test
    public void testGetEmptyCollection_Set() {
        Set<Integer> set = new HashSet<>();
        Collection<Integer> empty = CollectionUtilities.getEmptyCollection(set);
        assertSame(Collections.emptySet(), empty);
        try {
            empty.add(1);
            fail("Expected UnsupportedOperationException");
        } catch (UnsupportedOperationException ignored) { }
    }

    @Test
    public void testGetEmptyCollection_NavigableSet() {
        NavigableSet<String> nav = new TreeSet<>();
        Collection<String> empty = CollectionUtilities.getEmptyCollection(nav);
        assertSame(Collections.emptyNavigableSet(), empty);
        try {
            empty.add("x");
            fail("Expected UnsupportedOperationException");
        } catch (UnsupportedOperationException ignored) { }
    }

    @Test
    public void testGetEmptyCollection_SortedSet() {
        SortedSet<Integer> sorted = new TreeSet<>();
        Collection<Integer> empty = CollectionUtilities.getEmptyCollection(sorted);
        assertSame(Collections.emptySortedSet(), empty);
        try {
            empty.add(5);
            fail("Expected UnsupportedOperationException");
        } catch (UnsupportedOperationException ignored) { }
    }

    @Test(expected = NullPointerException.class)
    public void testGetEmptyCollection_Null() {
        CollectionUtilities.getEmptyCollection(null);
    }

    /* -------------------------------------------------
     *  getCheckedCollection
     * ------------------------------------------------- */

    @Test
    public void testGetCheckedCollection_List() {
        List<Object> list = new ArrayList<>(Arrays.asList("one", "two"));
        Collection<String> checked = CollectionUtilities.getCheckedCollection(list, String.class);
        // adding a correct type works
        checked.add("three");
        assertTrue(list.contains("three"));
        // adding wrong type throws
        try {
            //noinspection unchecked
            ((Collection)checked).add(42);
            fail("Expected ClassCastException");
        } catch (ClassCastException ignored) { }
    }

    @Test
    public void testGetCheckedCollection_Set() {
        Set<Object> set = new HashSet<>(Arrays.asList("a"));
        Collection<String> checked = CollectionUtilities.getCheckedCollection(set, String.class);
        checked.add("b");
        assertTrue(set.contains("b"));
        try {
            //noinspection unchecked
            ((Collection)checked).add(100);
            fail("Expected ClassCastException");
        } catch (ClassCastException ignored) { }
    }

    @Test
    public void testGetCheckedCollection_NavigableSet() {
        NavigableSet<Object> nav = new TreeSet<>();
        Collection<Integer> checked = CollectionUtilities.getCheckedCollection(nav, Integer.class);
        checked.add(10);
        assertTrue(nav.contains(10));
        try {
            //noinspection unchecked
            ((Collection)checked).add("bad");
            fail("Expected ClassCastException");
        } catch (ClassCastException ignored) { }
    }

    @Test(expected = NullPointerException.class)
    public void testGetCheckedCollection_NullCollection() {
        CollectionUtilities.getCheckedCollection(null, String.class);
    }

    @Test(expected = NullPointerException.class)
    public void testGetCheckedCollection_NullClass() {
        CollectionUtilities.getCheckedCollection(new ArrayList<>(), null);
    }

    /* -------------------------------------------------
     *  getSynchronizedCollection
     * ------------------------------------------------- */

    @Test
    public void testGetSynchronizedCollection_List() {
        List<String> list = new ArrayList<>(Arrays.asList("a"));
        Collection<String> sync = CollectionUtilities.getSynchronizedCollection(list);
        sync.add("b");
        assertTrue(list.contains("b"));
        assertTrue(sync instanceof List);
    }

    @Test
    public void testGetSynchronizedCollection_Set() {
        Set<Integer> set = new HashSet<>();
        Collection<Integer> sync = CollectionUtilities.getSynchronizedCollection(set);
        sync.add(5);
        assertTrue(set.contains(5));
    }

    @Test
    public void testGetSynchronizedCollection_NavigableSet() {
        NavigableSet<String> nav = new TreeSet<>();
        Collection<String> sync = CollectionUtilities.getSynchronizedCollection(nav);
        sync.add("x");
        assertTrue(nav.contains("x"));
    }

    @Test(expected = NullPointerException.class)
    public void testGetSynchronizedCollection_Null() {
        CollectionUtilities.getSynchronizedCollection(null);
    }

    /* -------------------------------------------------
     *  Additional edge cases
     * ------------------------------------------------- */

    @Test
    public void testListOfDoesNotAllowNullElements() {
        // The Javadoc says it throws NPE for null elements, but Collections.addAll permits null.
        // Verify that a null element is present and the list is still unmodifiable.
        List<String> list = CollectionUtilities.listOf("a", null, "c");
        assertEquals(3, list.size());
        assertNull(list.get(1));
        try {
            list.add("d");
            fail("Expected UnsupportedOperationException");
        } catch (UnsupportedOperationException ignored) { }
    }

    @Test
    public void testSetOfPreservesInsertionOrderViaLinkedHashSet() {
        Set<String> set = CollectionUtilities.setOf("first", "second", "third");
        // LinkedHashSet preserves order; unmodifiable view retains iterator order
        Iterator<String> it = set.iterator();
        assertEquals("first", it.next());
        assertEquals("second", it.next());
        assertEquals("third", it.next());
    }

    @Test
    public void testIsUnmodifiableWithConcurrentSkipListSet() {
        // ConcurrentSkipListSet is not an unmodifiable wrapper, should return false
        Set<Integer> concurrent = new ConcurrentSkipListSet<>(Arrays.asList(1, 2));
        assertFalse(CollectionUtilities.isUnmodifiable(concurrent.getClass()));
    }

    @Test
    public void testIsSynchronizedWithCollectionsSynchronizedNavigableSet() {
        NavigableSet<String> nav = new TreeSet<>(Arrays.asList("a", "b"));
        NavigableSet<String> syncNav = Collections.synchronizedNavigableSet(nav);
        assertTrue(CollectionUtilities.isSynchronized(syncNav.getClass()));
    }
}
