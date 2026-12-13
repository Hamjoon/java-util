package com.cedarsoftware.util;

import com.cedarsoftware.util.CollectionUtilities;
import com.cedarsoftware.util.convert.CollectionsWrappers;
import org.junit.Test;

import java.util.*;
import java.util.concurrent.ConcurrentSkipListSet;

import static org.junit.Assert.*;

public class CollectionUtilitiesTest {

    /* ---------------------------------------------------------------------- */
    /*  Tests for null‑safe helpers                                            */
    /* ---------------------------------------------------------------------- */

    @Test
    public void testIsEmpty() {
        assertTrue(CollectionUtilities.isEmpty(null));

        List<String> empty = new ArrayList<>();
        assertTrue(CollectionUtilities.isEmpty(empty));

        List<String> notEmpty = Arrays.asList("a");
        assertFalse(CollectionUtilities.isEmpty(notEmpty));
    }

    @Test
    public void testHasContent() {
        assertFalse(CollectionUtilities.hasContent(null));

        Set<Integer> empty = new HashSet<>();
        assertFalse(CollectionUtilities.hasContent(empty));

        Set<Integer> notEmpty = new HashSet<>(Arrays.asList(1, 2));
        assertTrue(CollectionUtilities.hasContent(notEmpty));
    }

    @Test
    public void testSize() {
        assertEquals(0, CollectionUtilities.size(null));

        List<String> empty = Collections.emptyList();
        assertEquals(0, CollectionUtilities.size(empty));

        List<String> list = Arrays.asList("x", "y", "z");
        assertEquals(3, CollectionUtilities.size(list));
    }

    /* ---------------------------------------------------------------------- */
    /*  Tests for immutable collection factories                               */
    /* ---------------------------------------------------------------------- */

    @Test
    public void testListOf_NullArrayReturnsEmpty() {
        List<Object> result = CollectionUtilities.listOf((Object[]) null);
        assertNotNull(result);
        assertTrue(result.isEmpty());
        // should be unmodifiable
        try {
            result.add("boom");
            fail("Expected UnsupportedOperationException");
        } catch (UnsupportedOperationException ignored) {
        }
    }

    @Test
    public void testListOf_EmptyArrayReturnsEmpty() {
        List<String> result = CollectionUtilities.listOf();
        assertNotNull(result);
        assertTrue(result.isEmpty());
    }

    @Test
    public void testListOf_RegularElements() {
        List<String> result = CollectionUtilities.listOf("a", "b", "c");
        assertEquals(Arrays.asList("a", "b", "c"), result);
        // verify immutability
        try {
            result.add("d");
            fail("Expected UnsupportedOperationException");
        } catch (UnsupportedOperationException ignored) {
        }
    }

    @Test
    public void testListOf_NullElementAllowed() {
        List<String> result = CollectionUtilities.listOf((String) null);
        assertEquals(1, result.size());
        assertNull(result.get(0));
    }

    @Test
    public void testSetOf_NullArrayReturnsEmpty() {
        Set<Object> result = CollectionUtilities.setOf((Object[]) null);
        assertNotNull(result);
        assertTrue(result.isEmpty());
        try {
            result.add("boom");
            fail("Expected UnsupportedOperationException");
        } catch (UnsupportedOperationException ignored) {
        }
    }

    @Test
    public void testSetOf_EmptyArrayReturnsEmpty() {
        Set<String> result = CollectionUtilities.setOf();
        assertNotNull(result);
        assertTrue(result.isEmpty());
    }

    @Test
    public void testSetOf_RegularElements() {
        Set<String> result = CollectionUtilities.setOf("a", "b", "c", "a");
        // LinkedHashSet preserves insertion order and drops duplicates
        assertEquals(new LinkedHashSet<>(Arrays.asList("a", "b", "c")), result);
        try {
            result.add("d");
            fail("Expected UnsupportedOperationException");
        } catch (UnsupportedOperationException ignored) {
        }
    }

    @Test
    public void testSetOf_NullElementAllowed() {
        Set<String> result = CollectionUtilities.setOf((String) null);
        assertEquals(1, result.size());
        assertTrue(result.contains(null));
    }

    /* ---------------------------------------------------------------------- */
    /*  Tests for type‑identification helpers                                   */
    /* ---------------------------------------------------------------------- */

    @Test
    public void testIsUnmodifiable() {
        // class of an unmodifiable list
        List<Integer> modifiable = new ArrayList<>();
        List<Integer> unmod = Collections.unmodifiableList(modifiable);
        assertTrue(CollectionUtilities.isUnmodifiable(unmod.getClass()));

        // regular mutable class should be false
        assertFalse(CollectionUtilities.isUnmodifiable(ArrayList.class));
    }

    @Test(expected = NullPointerException.class)
    public void testIsUnmodifiable_NullArgument() {
        CollectionUtilities.isUnmodifiable(null);
    }

    @Test
    public void testIsSynchronized() {
        List<Integer> sync = Collections.synchronizedList(new ArrayList<>());
        assertTrue(CollectionUtilities.isSynchronized(sync.getClass()));
        assertFalse(CollectionUtilities.isSynchronized(ArrayList.class));
    }

    @Test(expected = NullPointerException.class)
    public void testIsSynchronized_NullArgument() {
        CollectionUtilities.isSynchronized(null);
    }

    /* ---------------------------------------------------------------------- */
    /*  Tests for collection wrappers                                           */
    /* ---------------------------------------------------------------------- */

    @Test(expected = NullPointerException.class)
    public void testGetUnmodifiableCollection_Null() {
        CollectionUtilities.getUnmodifiableCollection(null);
    }

    @Test
    public void testGetUnmodifiableCollection_List() {
        List<String> src = new ArrayList<>(Arrays.asList("x", "y"));
        Collection<String> wrapped = CollectionUtilities.getUnmodifiableCollection(src);
        assertTrue(wrapped instanceof List);
        try {
            ((List<String>) wrapped).add("z");
            fail("Expected UnsupportedOperationException");
        } catch (UnsupportedOperationException ignored) {
        }
    }

    @Test
    public void testGetUnmodifiableCollection_Set() {
        Set<Integer> src = new HashSet<>(Arrays.asList(1, 2));
        Collection<Integer> wrapped = CollectionUtilities.getUnmodifiableCollection(src);
        assertTrue(wrapped instanceof Set);
        try {
            ((Set<Integer>) wrapped).add(3);
            fail("Expected UnsupportedOperationException");
        } catch (UnsupportedOperationException ignored) {
        }
    }

    @Test
    public void testGetUnmodifiableCollection_NavigableSet() {
        NavigableSet<String> src = new TreeSet<>(Arrays.asList("a", "b"));
        Collection<String> wrapped = CollectionUtilities.getUnmodifiableCollection(src);
        assertTrue(wrapped instanceof NavigableSet);
        try {
            ((NavigableSet<String>) wrapped).add("c");
            fail("Expected UnsupportedOperationException");
        } catch (UnsupportedOperationException ignored) {
        }
    }

    @Test(expected = NullPointerException.class)
    public void testGetEmptyCollection_Null() {
        CollectionUtilities.getEmptyCollection(null);
    }

    @Test
    public void testGetEmptyCollection_VariousTypes() {
        List<String> list = new ArrayList<>();
        Collection<String> emptyList = CollectionUtilities.getEmptyCollection(list);
        assertSame(Collections.emptyList(), emptyList);
        try {
            emptyList.add("x");
            fail("Expected UnsupportedOperationException");
        } catch (UnsupportedOperationException ignored) {
        }

        Set<Integer> set = new HashSet<>();
        Collection<Integer> emptySet = CollectionUtilities.getEmptyCollection(set);
        assertSame(Collections.emptySet(), emptySet);
        try {
            emptySet.add(1);
            fail("Expected UnsupportedOperationException");
        } catch (UnsupportedOperationException ignored) {
        }

        NavigableSet<Double> navSet = new TreeSet<>();
        Collection<Double> emptyNav = CollectionUtilities.getEmptyCollection(navSet);
        assertSame(Collections.emptyNavigableSet(), emptyNav);
    }

    @Test(expected = NullPointerException.class)
    public void testGetCheckedCollection_NullCollection() {
        CollectionUtilities.getCheckedCollection(null, String.class);
    }

    @Test(expected = NullPointerException.class)
    public void testGetCheckedCollection_NullType() {
        CollectionUtilities.getCheckedCollection(new ArrayList<>(), null);
    }

    @Test
    public void testGetCheckedCollection_List_CorrectType() {
        List<Object> src = new ArrayList<>(Arrays.asList("one", "two"));
        Collection<String> checked = CollectionUtilities.getCheckedCollection(src, String.class);
        assertTrue(checked instanceof List);
        checked.add("three"); // ok
        try {
            // compile‑time allows Object, but runtime should reject Integer
            ((Collection) checked).add(42);
            fail("Expected ClassCastException");
        } catch (ClassCastException ignored) {
        }
    }

    @Test
    public void testGetCheckedCollection_Set_CorrectType() {
        Set<Object> src = new HashSet<>(Arrays.asList("a", "b"));
        Collection<String> checked = CollectionUtilities.getCheckedCollection(src, String.class);
        assertTrue(checked instanceof Set);
        checked.add("c");
        try {
            ((Collection) checked).add(100);
            fail("Expected ClassCastException");
        } catch (ClassCastException ignored) {
        }
    }

    @Test(expected = NullPointerException.class)
    public void testGetSynchronizedCollection_Null() {
        CollectionUtilities.getSynchronizedCollection(null);
    }

    @Test
    public void testGetSynchronizedCollection_List() {
        List<String> src = new ArrayList<>(Arrays.asList("a", "b"));
        Collection<String> sync = CollectionUtilities.getSynchronizedCollection(src);
        assertTrue(sync instanceof List);
        assertNotSame(src, sync); // wrapper should be a different object
        sync.add("c");
        assertEquals(3, src.size()); // underlying list is modified
    }

    @Test
    public void testGetSynchronizedCollection_NavigableSet() {
        NavigableSet<Integer> src = new TreeSet<>(Arrays.asList(1, 2));
        Collection<Integer> sync = CollectionUtilities.getSynchronizedCollection(src);
        assertTrue(sync instanceof NavigableSet);
        sync.add(3);
        assertTrue(src.contains(3));
    }
}
