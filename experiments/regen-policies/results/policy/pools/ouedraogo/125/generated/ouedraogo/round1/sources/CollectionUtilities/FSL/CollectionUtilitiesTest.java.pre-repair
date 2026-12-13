package com.cedarsoftware.util;

import com.cedarsoftware.util.CollectionUtilities;
import com.cedarsoftware.util.convert.CollectionsWrappers;
import org.junit.Test;

import java.util.*;

import static org.junit.Assert.*;

public class CollectionUtilitiesTest {

    /* ---------------------------------------------------------------------- */
    /*  Null‑safe checks                                                       */
    /* ---------------------------------------------------------------------- */

    @Test
    public void testIsEmpty() {
        assertTrue(CollectionUtilities.isEmpty(null));
        assertTrue(CollectionUtilities.isEmpty(Collections.emptyList()));
        assertTrue(CollectionUtilities.isEmpty(new HashSet<>()));

        List<String> list = new ArrayList<>();
        list.add("a");
        assertFalse(CollectionUtilities.isEmpty(list));

        Set<Integer> set = new HashSet<>(Arrays.asList(1, 2));
        assertFalse(CollectionUtilities.isEmpty(set));
    }

    @Test
    public void testHasContent() {
        assertFalse(CollectionUtilities.hasContent(null));
        assertFalse(CollectionUtilities.hasContent(Collections.emptySet()));

        List<String> list = new ArrayList<>();
        list.add("x");
        assertTrue(CollectionUtilities.hasContent(list));

        Set<Integer> set = new HashSet<>(Arrays.asList(42));
        assertTrue(CollectionUtilities.hasContent(set));
    }

    @Test
    public void testSize() {
        assertEquals(0, CollectionUtilities.size(null));
        assertEquals(0, CollectionUtilities.size(Collections.emptyList()));

        List<String> list = Arrays.asList("a", "b", "c");
        assertEquals(3, CollectionUtilities.size(list));

        Set<Integer> set = new HashSet<>(Arrays.asList(1, 2));
        assertEquals(2, CollectionUtilities.size(set));
    }

    /* ---------------------------------------------------------------------- */
    /*  Immutable collection factories                                         */
    /* ---------------------------------------------------------------------- */

    @Test
    public void testListOf_NullOrEmpty() {
        List<String> empty1 = CollectionUtilities.listOf((String[]) null);
        List<String> empty2 = CollectionUtilities.listOf();

        assertNotNull(empty1);
        assertNotNull(empty2);
        assertTrue(empty1.isEmpty());
        assertTrue(empty2.isEmpty());

        // both must be unmodifiable – attempt to add should fail
        try {
            empty1.add("fail");
            fail("Expected UnsupportedOperationException");
        } catch (UnsupportedOperationException ignored) {
        }
    }

    @Test
    public void testListOf_NormalElements() {
        List<String> list = CollectionUtilities.listOf("one", "two", "three");
        assertEquals(3, list.size());
        assertEquals("one", list.get(0));
        assertEquals("two", list.get(1));
        assertEquals("three", list.get(2));

        // verify immutability
        try {
            list.add("four");
            fail("Expected UnsupportedOperationException");
        } catch (UnsupportedOperationException ignored) {
        }
    }

    @Test
    public void testListOf_NullElementThrows() {
        try {
            CollectionUtilities.listOf("good", null, "bad");
            fail("Expected NullPointerException because of null element");
        } catch (NullPointerException ignored) {
        }
    }

    @Test
    public void testSetOf_NullOrEmpty() {
        Set<Integer> empty1 = CollectionUtilities.setOf((Integer[]) null);
        Set<Integer> empty2 = CollectionUtilities.setOf();

        assertNotNull(empty1);
        assertNotNull(empty2);
        assertTrue(empty1.isEmpty());
        assertTrue(empty2.isEmpty());

        // unmodifiable
        try {
            empty1.add(1);
            fail("Expected UnsupportedOperationException");
        } catch (UnsupportedOperationException ignored) {
        }
    }

    @Test
    public void testSetOf_NormalElements() {
        Set<String> set = CollectionUtilities.setOf("a", "b", "c");
        assertEquals(3, set.size());
        assertTrue(set.containsAll(Arrays.asList("a", "b", "c")));

        // order is not guaranteed, but set must be unmodifiable
        try {
            set.remove("a");
            fail("Expected UnsupportedOperationException");
        } catch (UnsupportedOperationException ignored) {
        }
    }

    @Test
    public void testSetOf_NullElementThrows() {
        try {
            CollectionUtilities.setOf("x", null);
            fail("Expected NullPointerException because of null element");
        } catch (NullPointerException ignored) {
        }
    }

    /* ---------------------------------------------------------------------- */
    /*  Unmodifiable / synchronized type detection                            */
    /* ---------------------------------------------------------------------- */

    @Test
    public void testIsUnmodifiable() {
        Class<?> unmodClass = CollectionsWrappers.getUnmodifiableCollectionClass();
        assertTrue(CollectionUtilities.isUnmodifiable(unmodClass));

        // A regular mutable class should return false
        assertFalse(CollectionUtilities.isUnmodifiable(ArrayList.class));
    }

    @Test(expected = NullPointerException.class)
    public void testIsUnmodifiable_NullArgument() {
        CollectionUtilities.isUnmodifiable(null);
    }

    @Test
    public void testIsSynchronized() {
        Class<?> syncClass = CollectionsWrappers.getSynchronizedCollectionClass();
        assertTrue(CollectionUtilities.isSynchronized(syncClass));

        // A regular mutable class should return false
        assertFalse(CollectionUtilities.isSynchronized(HashSet.class));
    }

    @Test(expected = NullPointerException.class)
    public void testIsSynchronized_NullArgument() {
        CollectionUtilities.isSynchronized(null);
    }

    /* ---------------------------------------------------------------------- */
    /*  getUnmodifiableCollection                                              */
    /* ---------------------------------------------------------------------- */

    @Test
    public void testGetUnmodifiableCollection_NavigableSet() {
        NavigableSet<String> original = new TreeSet<>(Arrays.asList("a", "b"));
        Collection<String> wrapped = CollectionUtilities.getUnmodifiableCollection(original);
        assertTrue(wrapped instanceof NavigableSet);
        assertEquals(2, wrapped.size());

        try {
            ((NavigableSet<String>) wrapped).add("c");
            fail("Expected UnsupportedOperationException");
        } catch (UnsupportedOperationException ignored) {
        }
    }

    @Test
    public void testGetUnmodifiableCollection_SortedSet() {
        SortedSet<Integer> original = Collections.emptySortedSet(); // not a NavigableSet
        Collection<Integer> wrapped = CollectionUtilities.getUnmodifiableCollection(original);
        assertTrue(wrapped instanceof SortedSet);
        assertFalse(wrapped instanceof NavigableSet);
        assertTrue(wrapped.isEmpty());

        try {
            ((SortedSet<Integer>) wrapped).add(1);
            fail("Expected UnsupportedOperationException");
        } catch (UnsupportedOperationException ignored) {
        }
    }

    @Test
    public void testGetUnmodifiableCollection_Set() {
        Set<String> original = new HashSet<>(Arrays.asList("x", "y"));
        Collection<String> wrapped = CollectionUtilities.getUnmodifiableCollection(original);
        assertTrue(wrapped instanceof Set);
        assertFalse(wrapped instanceof List);
        assertEquals(2, wrapped.size());

        try {
            wrapped.add("z");
            fail("Expected UnsupportedOperationException");
        } catch (UnsupportedOperationException ignored) {
        }
    }

    @Test
    public void testGetUnmodifiableCollection_List() {
        List<Integer> original = new ArrayList<>(Arrays.asList(1, 2, 3));
        Collection<Integer> wrapped = CollectionUtilities.getUnmodifiableCollection(original);
        assertTrue(wrapped instanceof List);
        assertEquals(3, wrapped.size());

        try {
            wrapped.add(4);
            fail("Expected UnsupportedOperationException");
        } catch (UnsupportedOperationException ignored) {
        }
    }

    @Test
    public void testGetUnmodifiableCollection_OtherCollection() {
        Queue<String> original = new ArrayDeque<>(Arrays.asList("q"));
        Collection<String> wrapped = CollectionUtilities.getUnmodifiableCollection(original);
        assertFalse(wrapped instanceof List);
        assertFalse(wrapped instanceof Set);
        assertEquals(1, wrapped.size());

        try {
            wrapped.add("new");
            fail("Expected UnsupportedOperationException");
        } catch (UnsupportedOperationException ignored) {
        }
    }

    @Test(expected = NullPointerException.class)
    public void testGetUnmodifiableCollection_NullArgument() {
        CollectionUtilities.getUnmodifiableCollection(null);
    }

    /* ---------------------------------------------------------------------- */
    /*  getEmptyCollection                                                     */
    /* ---------------------------------------------------------------------- */

    @Test
    public void testGetEmptyCollection_NavigableSet() {
        NavigableSet<String> src = new TreeSet<>(Arrays.asList("a"));
        Collection<String> empty = CollectionUtilities.getEmptyCollection(src);
        assertTrue(empty instanceof NavigableSet);
        assertTrue(empty.isEmpty());

        try {
            ((NavigableSet<String>) empty).add("b");
            fail("Expected UnsupportedOperationException");
        } catch (UnsupportedOperationException ignored) {
        }
    }

    @Test
    public void testGetEmptyCollection_SortedSet() {
        SortedSet<Integer> src = Collections.emptySortedSet();
        Collection<Integer> empty = CollectionUtilities.getEmptyCollection(src);
        assertTrue(empty instanceof SortedSet);
        assertFalse(empty instanceof NavigableSet);
        assertTrue(empty.isEmpty());

        try {
            ((SortedSet<Integer>) empty).add(5);
            fail("Expected UnsupportedOperationException");
        } catch (UnsupportedOperationException ignored) {
        }
    }

    @Test
    public void testGetEmptyCollection_Set() {
        Set<String> src = new HashSet<>(Arrays.asList("x"));
        Collection<String> empty = CollectionUtilities.getEmptyCollection(src);
        assertTrue(empty instanceof Set);
        assertFalse(empty instanceof List);
        assertTrue(empty.isEmpty());

        try {
            empty.add("y");
            fail("Expected UnsupportedOperationException");
        } catch (UnsupportedOperationException ignored) {
        }
    }

    @Test
    public void testGetEmptyCollection_List() {
        List<Integer> src = new ArrayList<>(Arrays.asList(1, 2));
        Collection<Integer> empty = CollectionUtilities.getEmptyCollection(src);
        assertTrue(empty instanceof List);
        assertTrue(empty.isEmpty());

        try {
            empty.add(3);
            fail("Expected UnsupportedOperationException");
        } catch (UnsupportedOperationException ignored) {
        }
    }

    @Test
    public void testGetEmptyCollection_OtherCollection() {
        Queue<String> src = new ArrayDeque<>();
        Collection<String> empty = CollectionUtilities.getEmptyCollection(src);
        assertTrue(empty instanceof List); // default fallback is emptyList()
        assertTrue(empty.isEmpty());

        try {
            empty.add("z");
            fail("Expected UnsupportedOperationException");
        } catch (UnsupportedOperationException ignored) {
        }
    }

    @Test(expected = NullPointerException.class)
    public void testGetEmptyCollection_NullArgument() {
        CollectionUtilities.getEmptyCollection(null);
    }

    /* ---------------------------------------------------------------------- */
    /*  getCheckedCollection                                                   */
    /* ---------------------------------------------------------------------- */

    @Test
    public void testGetCheckedCollection_NavigableSet() {
        NavigableSet<String> src = new TreeSet<>();
        Collection<String> checked = CollectionUtilities.getCheckedCollection(src, String.class);
        assertTrue(checked instanceof NavigableSet);
        checked.add("hello"); // allowed
        try {
            // unchecked cast to raw to provoke ClassCastException at runtime
            ((Collection) checked).add(123);
            fail("Expected ClassCastException");
        } catch (ClassCastException ignored) {
        }
    }

    @Test
    public void testGetCheckedCollection_SortedSet() {
        SortedSet<Integer> src = new TreeSet<>();
        Collection<Integer> checked = CollectionUtilities.getCheckedCollection(src, Integer.class);
        assertTrue(checked instanceof SortedSet);
        checked.add(10);
        try {
            ((Collection) checked).add("string");
            fail("Expected ClassCastException");
        } catch (ClassCastException ignored) {
        }
    }

    @Test
    public void testGetCheckedCollection_Set() {
        Set<Double> src = new HashSet<>();
        Collection<Double> checked = CollectionUtilities.getCheckedCollection(src, Double.class);
        assertTrue(checked instanceof Set);
        checked.add(3.14);
        try {
            ((Collection) checked).add("not a double");
            fail("Expected ClassCastException");
        } catch (ClassCastException ignored) {
        }
    }

    @Test
    public void testGetCheckedCollection_List() {
        List<Long> src = new ArrayList<>();
        Collection<Long> checked = CollectionUtilities.getCheckedCollection(src, Long.class);
        assertTrue(checked instanceof List);
        checked.add(100L);
        try {
            ((Collection) checked).add(5); // int autoboxes to Integer
            fail("Expected ClassCastException");
        } catch (ClassCastException ignored) {
        }
    }

    @Test
    public void testGetCheckedCollection_OtherCollection() {
        Queue<String> src = new ArrayDeque<>();
        Collection<String> checked = CollectionUtilities.getCheckedCollection(src, String.class);
        assertFalse(checked instanceof List);
        assertFalse(checked instanceof Set);
        checked.add("ok");
        try {
            ((Collection) checked).add(42);
            fail("Expected ClassCastException");
        } catch (ClassCastException ignored) {
        }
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

    /* ---------------------------------------------------------------------- */
    /*  getSynchronizedCollection                                               */
    /* ---------------------------------------------------------------------- */

    @Test
    public void testGetSynchronizedCollection_NavigableSet() {
        NavigableSet<Integer> src = new TreeSet<>(Arrays.asList(1, 2, 3));
        Collection<Integer> sync = CollectionUtilities.getSynchronizedCollection(src);
        assertTrue(sync instanceof NavigableSet);
        assertNotSame(src, sync); // should be a wrapper
        sync.add(4);
        assertTrue(src.contains(4));
    }

    @Test
    public void testGetSynchronizedCollection_SortedSet() {
        SortedSet<String> src = Collections.emptySortedSet(); // immutable, but wrapper still works
        Collection<String> sync = CollectionUtilities.getSynchronizedCollection(src);
        assertTrue(sync instanceof SortedSet);
        assertNotSame(src, sync);
    }

    @Test
    public void testGetSynchronizedCollection_Set() {
        Set<String> src = new HashSet<>(Arrays.asList("a"));
        Collection<String> sync = CollectionUtilities.getSynchronizedCollection(src);
        assertTrue(sync instanceof Set);
        assertNotSame(src, sync);
        sync.add("b");
        assertTrue(src.contains("b"));
    }

    @Test
    public void testGetSynchronizedCollection_List() {
        List<Integer> src = new ArrayList<>(Arrays.asList(1, 2));
        Collection<Integer> sync = CollectionUtilities.getSynchronizedCollection(src);
        assertTrue(sync instanceof List);
        assertNotSame(src, sync);
        sync.add(3);
        assertEquals(Integer.valueOf(3), src.get(2));
    }

    @Test
    public void testGetSynchronizedCollection_OtherCollection() {
        Queue<String> src = new ArrayDeque<>();
        src.add("first");
        Collection<String> sync = CollectionUtilities.getSynchronizedCollection(src);
        assertFalse(sync instanceof List);
        assertFalse(sync instanceof Set);
        assertNotSame(src, sync);
        sync.add("second");
        assertEquals(2, src.size());
    }

    @Test(expected = NullPointerException.class)
    public void testGetSynchronizedCollection_NullArgument() {
        CollectionUtilities.getSynchronizedCollection(null);
    }
}
