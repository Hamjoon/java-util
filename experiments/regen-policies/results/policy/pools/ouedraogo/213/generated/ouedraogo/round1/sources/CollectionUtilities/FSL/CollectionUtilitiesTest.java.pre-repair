package com.cedarsoftware.util;

import com.cedarsoftware.util.CollectionUtilities;
import com.cedarsoftware.util.convert.CollectionsWrappers;
import org.junit.Test;
import java.util.*;
import static org.junit.Assert.*;

public class CollectionUtilitiesTest {

    /* --------------------------------------------------------------------- */
    /* Null‑safe checks                                                       */
    /* --------------------------------------------------------------------- */

    @Test
    public void testIsEmpty() {
        assertTrue(CollectionUtilities.isEmpty(null));

        List<String> emptyList = new ArrayList<>();
        assertTrue(CollectionUtilities.isEmpty(emptyList));

        List<String> nonEmpty = Arrays.asList("a");
        assertFalse(CollectionUtilities.isEmpty(nonEmpty));
    }

    @Test
    public void testHasContent() {
        assertFalse(CollectionUtilities.hasContent(null));

        Set<Integer> emptySet = new HashSet<>();
        assertFalse(CollectionUtilities.hasContent(emptySet));

        Set<Integer> set = new HashSet<>(Collections.singleton(1));
        assertTrue(CollectionUtilities.hasContent(set));
    }

    @Test
    public void testSize() {
        assertEquals(0, CollectionUtilities.size(null));

        List<Integer> list = Arrays.asList(1, 2, 3);
        assertEquals(3, CollectionUtilities.size(list));
    }

    /* --------------------------------------------------------------------- */
    /* Immutable collection factories                                         */
    /* --------------------------------------------------------------------- */

    @Test
    public void testListOf_NullArrayReturnsEmptyUnmodifiableList() {
        List<String> result = CollectionUtilities.listOf((String[]) null);
        assertNotNull(result);
        assertTrue(result.isEmpty());

        // should be unmodifiable
        try {
            result.add("x");
            fail("Expected UnsupportedOperationException");
        } catch (UnsupportedOperationException ignored) { }
    }

    @Test
    public void testListOf_EmptyArrayReturnsEmptyUnmodifiableList() {
        List<String> result = CollectionUtilities.listOf();
        assertNotNull(result);
        assertTrue(result.isEmpty());

        try {
            result.add("x");
            fail("Expected UnsupportedOperationException");
        } catch (UnsupportedOperationException ignored) { }
    }

    @Test
    public void testListOf_MultipleElements() {
        List<String> result = CollectionUtilities.listOf("a", "b", "c");
        assertEquals(Arrays.asList("a", "b", "c"), result);
        assertTrue(result instanceof java.util.Collections.UnmodifiableRandomAccessList
                || result.getClass().getName().contains("Unmodifiable"));
        try {
            result.add("d");
            fail("Expected UnsupportedOperationException");
        } catch (UnsupportedOperationException ignored) { }
    }

    @Test
    public void testSetOf_NullArrayReturnsEmptyUnmodifiableSet() {
        Set<String> result = CollectionUtilities.setOf((String[]) null);
        assertNotNull(result);
        assertTrue(result.isEmpty());

        try {
            result.add("x");
            fail("Expected UnsupportedOperationException");
        } catch (UnsupportedOperationException ignored) { }
    }

    @Test
    public void testSetOf_EmptyArrayReturnsEmptyUnmodifiableSet() {
        Set<String> result = CollectionUtilities.setOf();
        assertNotNull(result);
        assertTrue(result.isEmpty());

        try {
            result.add("x");
            fail("Expected UnsupportedOperationException");
        } catch (UnsupportedOperationException ignored) { }
    }

    @Test
    public void testSetOf_MultipleElementsPreservesInsertionOrder() {
        Set<String> result = CollectionUtilities.setOf("first", "second", "third");
        // LinkedHashSet preserves order, the unmodifiable wrapper should keep it
        Iterator<String> it = result.iterator();
        assertEquals("first", it.next());
        assertEquals("second", it.next());
        assertEquals("third", it.next());

        try {
            result.add("fourth");
            fail("Expected UnsupportedOperationException");
        } catch (UnsupportedOperationException ignored) { }
    }

    /* --------------------------------------------------------------------- */
    /* isUnmodifiable / isSynchronized                                         */
    /* --------------------------------------------------------------------- */

    @Test
    public void testIsUnmodifiable() {
        Class<?> unmodListClass = CollectionsWrappers.getUnmodifiableListClass();
        assertTrue(CollectionUtilities.isUnmodifiable(unmodListClass));

        // a regular mutable class should be false
        assertFalse(CollectionUtilities.isUnmodifiable(ArrayList.class));

        // null argument must throw NPE
        try {
            CollectionUtilities.isUnmodifiable(null);
            fail("Expected NullPointerException");
        } catch (NullPointerException ignored) { }
    }

    @Test
    public void testIsSynchronized() {
        Class<?> syncSetClass = CollectionsWrappers.getSynchronizedSetClass();
        assertTrue(CollectionUtilities.isSynchronized(syncSetClass));

        // a regular mutable class should be false
        assertFalse(CollectionUtilities.isSynchronized(HashSet.class));

        // null argument must throw NPE
        try {
            CollectionUtilities.isSynchronized(null);
            fail("Expected NullPointerException");
        } catch (NullPointerException ignored) { }
    }

    /* --------------------------------------------------------------------- */
    /* getUnmodifiableCollection                                               */
    /* --------------------------------------------------------------------- */

    @Test
    public void testGetUnmodifiableCollection_NavigableSet() {
        NavigableSet<Integer> nav = new TreeSet<>(Arrays.asList(1, 2, 3));
        Collection<Integer> unmod = CollectionUtilities.getUnmodifiableCollection(nav);
        assertTrue(unmod instanceof NavigableSet);
        try {
            ((NavigableSet<Integer>) unmod).add(4);
            fail("Expected UnsupportedOperationException");
        } catch (UnsupportedOperationException ignored) { }
    }

    @Test
    public void testGetUnmodifiableCollection_SortedSetNotNavigable() {
        SortedSet<Integer> sorted = Collections.unmodifiableSortedSet(new TreeSet<>(Arrays.asList(5, 6)));
        Collection<Integer> unmod = CollectionUtilities.getUnmodifiableCollection(sorted);
        assertTrue(unmod instanceof SortedSet);
        assertFalse(unmod instanceof NavigableSet);
        try {
            ((SortedSet<Integer>) unmod).add(7);
            fail("Expected UnsupportedOperationException");
        } catch (UnsupportedOperationException ignored) { }
    }

    @Test
    public void testGetUnmodifiableCollection_Set() {
        Set<String> set = new HashSet<>(Arrays.asList("a", "b"));
        Collection<String> unmod = CollectionUtilities.getUnmodifiableCollection(set);
        assertTrue(unmod instanceof Set);
        try {
            ((Set<String>) unmod).add("c");
            fail("Expected UnsupportedOperationException");
        } catch (UnsupportedOperationException ignored) { }
    }

    @Test
    public void testGetUnmodifiableCollection_List() {
        List<String> list = new ArrayList<>(Arrays.asList("x", "y"));
        Collection<String> unmod = CollectionUtilities.getUnmodifiableCollection(list);
        assertTrue(unmod instanceof List);
        try {
            ((List<String>) unmod).add("z");
            fail("Expected UnsupportedOperationException");
        } catch (UnsupportedOperationException ignored) { }
    }

    @Test
    public void testGetUnmodifiableCollection_OtherCollection() {
        Queue<Integer> queue = new ArrayDeque<>(Arrays.asList(1, 2, 3));
        Collection<Integer> unmod = CollectionUtilities.getUnmodifiableCollection(queue);
        assertTrue(unmod instanceof Collection);
        assertFalse(unmod instanceof List);
        assertFalse(unmod instanceof Set);
        try {
            unmod.add(4);
            fail("Expected UnsupportedOperationException");
        } catch (UnsupportedOperationException ignored) { }
    }

    @Test(expected = NullPointerException.class)
    public void testGetUnmodifiableCollection_Null() {
        CollectionUtilities.getUnmodifiableCollection(null);
    }

    /* --------------------------------------------------------------------- */
    /* getEmptyCollection                                                      */
    /* --------------------------------------------------------------------- */

    @Test
    public void testGetEmptyCollection_NavigableSet() {
        NavigableSet<String> nav = new TreeSet<>();
        Collection<String> empty = CollectionUtilities.getEmptyCollection(nav);
        assertTrue(empty instanceof NavigableSet);
        assertTrue(empty.isEmpty());
        try {
            ((NavigableSet<String>) empty).add("x");
            fail("Expected UnsupportedOperationException");
        } catch (UnsupportedOperationException ignored) { }
    }

    @Test
    public void testGetEmptyCollection_SortedSet() {
        SortedSet<Integer> sorted = new TreeSet<>();
        Collection<Integer> empty = CollectionUtilities.getEmptyCollection(sorted);
        assertTrue(empty instanceof SortedSet);
        assertFalse(empty instanceof NavigableSet);
        assertTrue(empty.isEmpty());
    }

    @Test
    public void testGetEmptyCollection_Set() {
        Set<Double> set = new HashSet<>();
        Collection<Double> empty = CollectionUtilities.getEmptyCollection(set);
        assertTrue(empty instanceof Set);
        assertTrue(empty.isEmpty());
    }

    @Test
    public void testGetEmptyCollection_List() {
        List<String> list = new ArrayList<>();
        Collection<String> empty = CollectionUtilities.getEmptyCollection(list);
        assertTrue(empty instanceof List);
        assertTrue(empty.isEmpty());
    }

    @Test
    public void testGetEmptyCollection_OtherCollection() {
        Queue<String> queue = new ArrayDeque<>();
        Collection<String> empty = CollectionUtilities.getEmptyCollection(queue);
        assertTrue(empty instanceof List); // default is emptyList()
        assertTrue(empty.isEmpty());
    }

    @Test(expected = NullPointerException.class)
    public void testGetEmptyCollection_Null() {
        CollectionUtilities.getEmptyCollection(null);
    }

    /* --------------------------------------------------------------------- */
    /* getCheckedCollection                                                    */
    /* --------------------------------------------------------------------- */

    @Test
    public void testGetCheckedCollection_List() {
        List<Object> raw = new ArrayList<>(Arrays.asList("one", "two"));
        Collection<String> checked = CollectionUtilities.getCheckedCollection(raw, String.class);
        assertTrue(checked instanceof List);
        checked.add("three"); // ok
        try {
            // The raw list accepts Object, but the checked view should reject non‑String
            ((Collection) checked).add(10);
            fail("Expected ClassCastException");
        } catch (ClassCastException ignored) { }
    }

    @Test
    public void testGetCheckedCollection_Set() {
        Set<Object> raw = new HashSet<>(Arrays.asList("a", "b"));
        Collection<Integer> checked = CollectionUtilities.getCheckedCollection(raw, Integer.class);
        try {
            checked.add(1);
            fail("Expected ClassCastException because raw set contains Strings");
        } catch (ClassCastException ignored) { }
    }

    @Test
    public void testGetCheckedCollection_NavigableSet() {
        NavigableSet<Object> raw = new TreeSet<>();
        raw.add("x");
        Collection<String> checked = CollectionUtilities.getCheckedCollection(raw, String.class);
        checked.add("y"); // ok
        try {
            ((Collection) checked).add(5);
            fail("Expected ClassCastException");
        } catch (ClassCastException ignored) { }
    }

    @Test
    public void testGetCheckedCollection_SortedSet() {
        SortedSet<Object> raw = new TreeSet<>();
        raw.add("s");
        Collection<String> checked = CollectionUtilities.getCheckedCollection(raw, String.class);
        checked.add("t");
        try {
            ((Collection) checked).add(2);
            fail("Expected ClassCastException");
        } catch (ClassCastException ignored) { }
    }

    @Test
    public void testGetCheckedCollection_OtherCollection() {
        Queue<Object> raw = new ArrayDeque<>();
        raw.add("q");
        Collection<String> checked = CollectionUtilities.getCheckedCollection(raw, String.class);
        checked.add("r");
        try {
            ((Collection) checked).add(Boolean.TRUE);
            fail("Expected ClassCastException");
        } catch (ClassCastException ignored) { }
    }

    @Test(expected = NullPointerException.class)
    public void testGetCheckedCollection_NullCollection() {
        CollectionUtilities.getCheckedCollection(null, String.class);
    }

    @Test(expected = NullPointerException.class)
    public void testGetCheckedCollection_NullType() {
        List<String> list = new ArrayList<>();
        CollectionUtilities.getCheckedCollection(list, null);
    }

    /* --------------------------------------------------------------------- */
    /* getSynchronizedCollection                                               */
    /* --------------------------------------------------------------------- */

    @Test
    public void testGetSynchronizedCollection_List() {
        List<String> list = new ArrayList<>(Arrays.asList("a", "b"));
        Collection<String> sync = CollectionUtilities.getSynchronizedCollection(list);
        assertTrue(sync instanceof List);
        // The class should be the synchronized wrapper class returned by CollectionsWrappers
        Class<?> syncListClass = CollectionsWrappers.getSynchronizedListClass();
        assertTrue(syncListClass.isAssignableFrom(sync.getClass()));
        // modifications should work
        sync.add("c");
        assertEquals(3, sync.size());
    }

    @Test
    public void testGetSynchronizedCollection_Set() {
        Set<Integer> set = new HashSet<>(Arrays.asList(1, 2));
        Collection<Integer> sync = CollectionUtilities.getSynchronizedCollection(set);
        assertTrue(sync instanceof Set);
        Class<?> syncSetClass = CollectionsWrappers.getSynchronizedSetClass();
        assertTrue(syncSetClass.isAssignableFrom(sync.getClass()));
        sync.add(3);
        assertTrue(sync.contains(3));
    }

    @Test
    public void testGetSynchronizedCollection_NavigableSet() {
        NavigableSet<String> nav = new TreeSet<>(Arrays.asList("x"));
        Collection<String> sync = CollectionUtilities.getSynchronizedCollection(nav);
        assertTrue(sync instanceof NavigableSet);
        Class<?> syncNavClass = CollectionsWrappers.getSynchronizedNavigableSetClass();
        assertTrue(syncNavClass.isAssignableFrom(sync.getClass()));
        sync.add("y");
        assertTrue(sync.contains("y"));
    }

    @Test
    public void testGetSynchronizedCollection_OtherCollection() {
        Queue<String> queue = new ArrayDeque<>(Arrays.asList("first"));
        Collection<String> sync = CollectionUtilities.getSynchronizedCollection(queue);
        // default synchronizedCollectionClass applies to generic Collection
        Class<?> syncCollClass = CollectionsWrappers.getSynchronizedCollectionClass();
        assertTrue(syncCollClass.isAssignableFrom(sync.getClass()));
        sync.add("second");
        assertEquals(2, sync.size());
    }

    @Test(expected = NullPointerException.class)
    public void testGetSynchronizedCollection_Null() {
        CollectionUtilities.getSynchronizedCollection(null);
    }
}
