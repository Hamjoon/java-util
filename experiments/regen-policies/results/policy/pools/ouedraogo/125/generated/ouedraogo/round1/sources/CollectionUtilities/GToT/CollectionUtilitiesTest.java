package com.cedarsoftware.util;

import com.cedarsoftware.util.CollectionUtilities;
import com.cedarsoftware.util.convert.CollectionsWrappers;
import org.junit.Test;

import java.util.*;

import static org.junit.Assert.*;

public class CollectionUtilitiesTest {

    /* ---------------------------------------------------------------------- */
    /*  isEmpty, hasContent, size                                            */
    /* ---------------------------------------------------------------------- */

    @Test
    public void testIsEmpty_Null() {
        assertTrue(CollectionUtilities.isEmpty(null));
    }

    @Test
    public void testIsEmpty_EmptyCollection() {
        assertTrue(CollectionUtilities.isEmpty(new ArrayList<>()));
    }

    @Test
    public void testIsEmpty_NonEmptyCollection() {
        List<String> list = Arrays.asList("a");
        assertFalse(CollectionUtilities.isEmpty(list));
    }

    @Test
    public void testHasContent_Null() {
        assertFalse(CollectionUtilities.hasContent(null));
    }

    @Test
    public void testHasContent_Empty() {
        assertFalse(CollectionUtilities.hasContent(new HashSet<>()));
    }

    @Test
    public void testHasContent_NonEmpty() {
        Set<Integer> set = new HashSet<>(Collections.singleton(1));
        assertTrue(CollectionUtilities.hasContent(set));
    }

    @Test
    public void testSize_Null() {
        assertEquals(0, CollectionUtilities.size(null));
    }

    @Test
    public void testSize_Empty() {
        assertEquals(0, CollectionUtilities.size(new LinkedList<>()));
    }

    @Test
    public void testSize_NonEmpty() {
        List<String> list = Arrays.asList("x", "y", "z");
        assertEquals(3, CollectionUtilities.size(list));
    }

    /* ---------------------------------------------------------------------- */
    /*  listOf                                                               */
    /* ---------------------------------------------------------------------- */

    @Test
    public void testListOf_NullArray() {
        List<String> list = CollectionUtilities.listOf((String[]) null);
        assertNotNull(list);
        assertTrue(list.isEmpty());
    }

    @Test
    public void testListOf_EmptyArray() {
        List<Integer> list = CollectionUtilities.listOf();
        assertNotNull(list);
        assertTrue(list.isEmpty());
    }

    @Test
    public void testListOf_WithElements() {
        List<String> list = CollectionUtilities.listOf("A", "B", "C");
        assertEquals(3, list.size());
        assertEquals("A", list.get(0));
        assertEquals("B", list.get(1));
        assertEquals("C", list.get(2));

        // verify immutability
        try {
            list.add("D");
            fail("Expected UnsupportedOperationException");
        } catch (UnsupportedOperationException ignored) {
        }
    }

    @Test(expected = NullPointerException.class)
    public void testListOf_NullElement() {
        CollectionUtilities.listOf("good", null, "bad");
    }

    /* ---------------------------------------------------------------------- */
    /*  setOf                                                                */
    /* ---------------------------------------------------------------------- */

    @Test
    public void testSetOf_NullArray() {
        Set<String> set = CollectionUtilities.setOf((String[]) null);
        assertNotNull(set);
        assertTrue(set.isEmpty());
    }

    @Test
    public void testSetOf_EmptyArray() {
        Set<Integer> set = CollectionUtilities.setOf();
        assertNotNull(set);
        assertTrue(set.isEmpty());
    }

    @Test
    public void testSetOf_WithElements() {
        Set<String> set = CollectionUtilities.setOf("X", "Y", "Z");
        assertEquals(3, set.size());
        assertTrue(set.containsAll(Arrays.asList("X", "Y", "Z")));

        // immutability check
        try {
            set.add("W");
            fail("Expected UnsupportedOperationException");
        } catch (UnsupportedOperationException ignored) {
        }
    }

    @Test
    public void testSetOf_DuplicatesRemoved() {
        Set<String> set = CollectionUtilities.setOf("dup", "dup", "unique");
        assertEquals(2, set.size());
        assertTrue(set.contains("dup"));
        assertTrue(set.contains("unique"));
    }

    @Test(expected = NullPointerException.class)
    public void testSetOf_NullElement() {
        CollectionUtilities.setOf("ok", null);
    }

    /* ---------------------------------------------------------------------- */
    /*  isUnmodifiable                                                       */
    /* ---------------------------------------------------------------------- */

    @Test
    public void testIsUnmodifiable_WithUnmodifiableClass() {
        List<String> list = Collections.unmodifiableList(new ArrayList<>());
        assertTrue(CollectionUtilities.isUnmodifiable(list.getClass()));
    }

    @Test
    public void testIsUnmodifiable_WithModifiableClass() {
        assertFalse(CollectionUtilities.isUnmodifiable(ArrayList.class));
    }

    @Test(expected = NullPointerException.class)
    public void testIsUnmodifiable_NullClass() {
        CollectionUtilities.isUnmodifiable(null);
    }

    /* ---------------------------------------------------------------------- */
    /*  isSynchronized                                                       */
    /* ---------------------------------------------------------------------- */

    @Test
    public void testIsSynchronized_WithSynchronizedClass() {
        List<String> list = Collections.synchronizedList(new ArrayList<>());
        assertTrue(CollectionUtilities.isSynchronized(list.getClass()));
    }

    @Test
    public void testIsSynchronized_WithUnsynchronizedClass() {
        assertFalse(CollectionUtilities.isSynchronized(LinkedHashSet.class));
    }

    @Test(expected = NullPointerException.class)
    public void testIsSynchronized_NullClass() {
        CollectionUtilities.isSynchronized(null);
    }

    /* ---------------------------------------------------------------------- */
    /*  getUnmodifiableCollection                                            */
    /* ---------------------------------------------------------------------- */

    @Test(expected = NullPointerException.class)
    public void testGetUnmodifiableCollection_Null() {
        CollectionUtilities.getUnmodifiableCollection(null);
    }

    @Test
    public void testGetUnmodifiableCollection_List() {
        List<String> mutable = new ArrayList<>(Arrays.asList("a"));
        Collection<String> unmod = CollectionUtilities.getUnmodifiableCollection(mutable);
        assertTrue(unmod instanceof List);
        try {
            unmod.add("b");
            fail("Expected UnsupportedOperationException");
        } catch (UnsupportedOperationException ignored) {
        }
    }

    @Test
    public void testGetUnmodifiableCollection_NavigableSet() {
        NavigableSet<Integer> nav = new TreeSet<>(Arrays.asList(1, 2, 3));
        Collection<Integer> unmod = CollectionUtilities.getUnmodifiableCollection(nav);
        assertTrue(unmod instanceof NavigableSet);
        try {
            ((NavigableSet<Integer>) unmod).add(4);
            fail("Expected UnsupportedOperationException");
        } catch (UnsupportedOperationException ignored) {
        }
    }

    @Test
    public void testGetUnmodifiableCollection_SortedSet() {
        SortedSet<String> sorted = new TreeSet<>(Arrays.asList("b", "a"));
        Collection<String> unmod = CollectionUtilities.getUnmodifiableCollection(sorted);
        assertTrue(unmod instanceof SortedSet);
        try {
            ((SortedSet<String>) unmod).add("c");
            fail("Expected UnsupportedOperationException");
        } catch (UnsupportedOperationException ignored) {
        }
    }

    @Test
    public void testGetUnmodifiableCollection_Set() {
        Set<String> set = new HashSet<>(Collections.singleton("x"));
        Collection<String> unmod = CollectionUtilities.getUnmodifiableCollection(set);
        assertTrue(unmod instanceof Set);
        try {
            unmod.add("y");
            fail("Expected UnsupportedOperationException");
        } catch (UnsupportedOperationException ignored) {
        }
    }

    @Test
    public void testGetUnmodifiableCollection_OtherCollection() {
        Queue<String> queue = new ArrayDeque<>(Arrays.asList("q"));
        Collection<String> unmod = CollectionUtilities.getUnmodifiableCollection(queue);
        assertTrue(unmod instanceof Collection);
        try {
            unmod.add("r");
            fail("Expected UnsupportedOperationException");
        } catch (UnsupportedOperationException ignored) {
        }
    }

    /* ---------------------------------------------------------------------- */
    /*  getEmptyCollection                                                   */
    /* ---------------------------------------------------------------------- */

    @Test(expected = NullPointerException.class)
    public void testGetEmptyCollection_Null() {
        CollectionUtilities.getEmptyCollection(null);
    }

    @Test
    public void testGetEmptyCollection_List() {
        List<String> list = new ArrayList<>();
        Collection<String> empty = CollectionUtilities.getEmptyCollection(list);
        assertTrue(empty instanceof List);
        assertTrue(empty.isEmpty());
        try {
            ((List<String>) empty).add("x");
            fail("Expected UnsupportedOperationException");
        } catch (UnsupportedOperationException ignored) {
        }
    }

    @Test
    public void testGetEmptyCollection_NavigableSet() {
        NavigableSet<Integer> nav = new TreeSet<>();
        Collection<Integer> empty = CollectionUtilities.getEmptyCollection(nav);
        assertTrue(empty instanceof NavigableSet);
        assertTrue(empty.isEmpty());
        try {
            ((NavigableSet<Integer>) empty).add(1);
            fail("Expected UnsupportedOperationException");
        } catch (UnsupportedOperationException ignored) {
        }
    }

    @Test
    public void testGetEmptyCollection_SortedSet() {
        SortedSet<String> sorted = new TreeSet<>();
        Collection<String> empty = CollectionUtilities.getEmptyCollection(sorted);
        assertTrue(empty instanceof SortedSet);
        assertTrue(empty.isEmpty());
        try {
            ((SortedSet<String>) empty).add("a");
            fail("Expected UnsupportedOperationException");
        } catch (UnsupportedOperationException ignored) {
        }
    }

    @Test
    public void testGetEmptyCollection_Set() {
        Set<String> set = new HashSet<>();
        Collection<String> empty = CollectionUtilities.getEmptyCollection(set);
        assertTrue(empty instanceof Set);
        assertTrue(empty.isEmpty());
        try {
            empty.add("z");
            fail("Expected UnsupportedOperationException");
        } catch (UnsupportedOperationException ignored) {
        }
    }

    @Test
    public void testGetEmptyCollection_OtherCollection() {
        Deque<String> deque = new ArrayDeque<>();
        Collection<String> empty = CollectionUtilities.getEmptyCollection(deque);
        // default case returns emptyList (which is a List)
        assertTrue(empty instanceof List);
        assertTrue(empty.isEmpty());
        try {
            ((List<String>) empty).add("y");
            fail("Expected UnsupportedOperationException");
        } catch (UnsupportedOperationException ignored) {
        }
    }

    /* ---------------------------------------------------------------------- */
    /*  getCheckedCollection                                                 */
    /* ---------------------------------------------------------------------- */

    @Test(expected = NullPointerException.class)
    public void testGetCheckedCollection_NullCollection() {
        CollectionUtilities.getCheckedCollection(null, String.class);
    }

    @Test(expected = NullPointerException.class)
    public void testGetCheckedCollection_NullClass() {
        CollectionUtilities.getCheckedCollection(new ArrayList<>(), null);
    }

    @Test
    public void testGetCheckedCollection_List_CorrectType() {
        List<Object> mutable = new ArrayList<>(Arrays.asList("one", "two"));
        Collection<String> checked = CollectionUtilities.getCheckedCollection(mutable, String.class);
        checked.add("three");
        assertEquals(3, checked.size());
    }

    @Test
    public void testGetCheckedCollection_List_WrongType() {
        List<Object> mutable = new ArrayList<>(Arrays.asList("only"));
        Collection<String> checked = CollectionUtilities.getCheckedCollection(mutable, String.class);
        try {
            // raw cast to bypass compile‑time generics
            ((Collection) checked).add(42);
            fail("Expected ClassCastException");
        } catch (ClassCastException ignored) {
        }
    }

    @Test
    public void testGetCheckedCollection_Set_CorrectAndWrongType() {
        Set<Object> mutable = new HashSet<>(Arrays.asList("a", "b"));
        Collection<String> checked = CollectionUtilities.getCheckedCollection(mutable, String.class);
        checked.add("c");
        assertEquals(3, checked.size());

        try {
            ((Collection) checked).add(1);
            fail("Expected ClassCastException");
        } catch (ClassCastException ignored) {
        }
    }

    @Test
    public void testGetCheckedCollection_NavigableSet() {
        NavigableSet<Object> mutable = new TreeSet<>(Arrays.asList("x", "y"));
        Collection<String> checked = CollectionUtilities.getCheckedCollection(mutable, String.class);
        checked.add("z");
        assertTrue(checked.contains("z"));
    }

    /* ---------------------------------------------------------------------- */
    /*  getSynchronizedCollection                                            */
    /* ---------------------------------------------------------------------- */

    @Test(expected = NullPointerException.class)
    public void testGetSynchronizedCollection_Null() {
        CollectionUtilities.getSynchronizedCollection(null);
    }

    @Test
    public void testGetSynchronizedCollection_List() {
        List<String> mutable = new ArrayList<>(Arrays.asList("a"));
        Collection<String> sync = CollectionUtilities.getSynchronizedCollection(mutable);
        sync.add("b");
        assertEquals(2, sync.size());
        assertTrue(sync instanceof List);
    }

    @Test
    public void testGetSynchronizedCollection_NavigableSet() {
        NavigableSet<Integer> mutable = new TreeSet<>(Arrays.asList(1, 2));
        Collection<Integer> sync = CollectionUtilities.getSynchronizedCollection(mutable);
        sync.add(3);
        assertEquals(3, sync.size());
        assertTrue(sync instanceof NavigableSet);
    }

    @Test
    public void testGetSynchronizedCollection_Set() {
        Set<String> mutable = new HashSet<>(Collections.singleton("x"));
        Collection<String> sync = CollectionUtilities.getSynchronizedCollection(mutable);
        sync.add("y");
        assertTrue(sync.containsAll(Arrays.asList("x", "y")));
        assertTrue(sync instanceof Set);
    }

    @Test
    public void testGetSynchronizedCollection_OtherCollection() {
        Queue<String> mutable = new ArrayDeque<>(Arrays.asList("first"));
        Collection<String> sync = CollectionUtilities.getSynchronizedCollection(mutable);
        sync.add("second");
        assertEquals(2, sync.size());
    }
}
