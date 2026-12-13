/*
 * Test suite for com.cedarsoftware.util.CollectionUtilities
 *
 * This file was generated to comprehensively test all public static methods of
 * CollectionUtilities, covering normal operation as well as edge‑case and
 * exception scenarios.
 *
 * The tests use only standard JDK collections and the public API of
 * com.cedarsoftware.util.convert.CollectionsWrappers as supplied in the
 * problem statement.
 */

package com.cedarsoftware.util;

import com.cedarsoftware.util.CollectionUtilities;
import com.cedarsoftware.util.convert.CollectionsWrappers;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.*;

public class CollectionUtilitiesTest {

    /* ----------------------------------------------------------------------
     *  List of public methods (signatures) extracted from CollectionUtilities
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
    public void testIsEmpty_NullAndEmpty() {
        assertTrue(CollectionUtilities.isEmpty(null));
        assertTrue(CollectionUtilities.isEmpty(Collections.emptyList()));
        assertTrue(CollectionUtilities.isEmpty(Collections.emptySet()));
    }

    @Test
    public void testIsEmpty_NonEmpty() {
        List<Integer> list = Arrays.asList(1, 2, 3);
        Set<String> set = new HashSet<>(Arrays.asList("a"));
        assertFalse(CollectionUtilities.isEmpty(list));
        assertFalse(CollectionUtilities.isEmpty(set));
    }

    @Test
    public void testHasContent_NullAndEmpty() {
        assertFalse(CollectionUtilities.hasContent(null));
        assertFalse(CollectionUtilities.hasContent(Collections.emptyList()));
    }

    @Test
    public void testHasContent_NonEmpty() {
        List<String> list = Collections.singletonList("x");
        Set<Integer> set = new HashSet<>(Arrays.asList(1, 2));
        assertTrue(CollectionUtilities.hasContent(list));
        assertTrue(CollectionUtilities.hasContent(set));
    }

    @Test
    public void testSize_NullAndEmpty() {
        assertEquals(0, CollectionUtilities.size(null));
        assertEquals(0, CollectionUtilities.size(Collections.emptyList()));
    }

    @Test
    public void testSize_NonEmpty() {
        List<String> list = Arrays.asList("a", "b", "c");
        Set<Integer> set = new HashSet<>(Arrays.asList(1, 2));
        assertEquals(3, CollectionUtilities.size(list));
        assertEquals(2, CollectionUtilities.size(set));
    }

    @Test
    public void testListOf_NullOrEmptyInput() {
        List<Object> empty1 = CollectionUtilities.listOf();
        List<Object> empty2 = CollectionUtilities.listOf((Object[]) null);
        assertTrue(empty1.isEmpty());
        assertTrue(empty2.isEmpty());
        // verify they are unmodifiable
        try {
            empty1.add("x");
            fail("Expected UnsupportedOperationException");
        } catch (UnsupportedOperationException ignored) {}
    }

    @Test
    public void testListOf_NormalInput() {
        List<String> list = CollectionUtilities.listOf("a", "b", "c");
        assertEquals(Arrays.asList("a", "b", "c"), list);
        // unmodifiable check
        try {
            list.add("d");
            fail("Expected UnsupportedOperationException");
        } catch (UnsupportedOperationException ignored) {}
    }

    @Test
    public void testListOf_NullElementThrowsNPE() {
        try {
            CollectionUtilities.listOf("a", null, "c");
            fail("Expected NullPointerException");
        } catch (NullPointerException ignored) {}
    }

    @Test
    public void testSetOf_NullOrEmptyInput() {
        Set<Object> empty1 = CollectionUtilities.setOf();
        Set<Object> empty2 = CollectionUtilities.setOf((Object[]) null);
        assertTrue(empty1.isEmpty());
        assertTrue(empty2.isEmpty());
        // unmodifiable check
        try {
            empty1.add("x");
            fail("Expected UnsupportedOperationException");
        } catch (UnsupportedOperationException ignored) {}
    }

    @Test
    public void testSetOf_NormalInput() {
        Set<String> set = CollectionUtilities.setOf("a", "b", "c");
        assertEquals(new LinkedHashSet<>(Arrays.asList("a", "b", "c")), set);
        // unmodifiable check
        try {
            set.add("d");
            fail("Expected UnsupportedOperationException");
        } catch (UnsupportedOperationException ignored) {}
    }

    @Test
    public void testSetOf_NullElementThrowsNPE() {
        try {
            CollectionUtilities.setOf("a", null);
            fail("Expected NullPointerException");
        } catch (NullPointerException ignored) {}
    }

    @Test
    public void testIsUnmodifiable_NullArgument() {
        try {
            CollectionUtilities.isUnmodifiable(null);
            fail("Expected NullPointerException");
        } catch (NullPointerException ignored) {}
    }

    @Test
    public void testIsUnmodifiable_WithUnmodifiableClass() {
        List<Integer> mutable = new ArrayList<>();
        List<Integer> unmodifiable = Collections.unmodifiableList(mutable);
        assertTrue(CollectionUtilities.isUnmodifiable(unmodifiable.getClass()));
        // regular mutable class must return false
        assertFalse(CollectionUtilities.isUnmodifiable(ArrayList.class));
    }

    @Test
    public void testIsSynchronized_NullArgument() {
        try {
            CollectionUtilities.isSynchronized(null);
            fail("Expected NullPointerException");
        } catch (NullPointerException ignored) {}
    }

    @Test
    public void testIsSynchronized_WithSynchronizedClass() {
        List<Integer> mutable = new ArrayList<>();
        List<Integer> sync = Collections.synchronizedList(mutable);
        assertTrue(CollectionUtilities.isSynchronized(sync.getClass()));
        // non‑synchronized class must return false
        assertFalse(CollectionUtilities.isSynchronized(ArrayList.class));
    }

    @Test
    public void testGetUnmodifiableCollection_NullArgument() {
        try {
            CollectionUtilities.getUnmodifiableCollection(null);
            fail("Expected NullPointerException");
        } catch (NullPointerException ignored) {}
    }

    @Test
    public void testGetUnmodifiableCollection_ForList() {
        List<String> list = new ArrayList<>(Arrays.asList("a", "b"));
        Collection<String> result = CollectionUtilities.getUnmodifiableCollection(list);
        assertTrue(result instanceof List);
        assertEquals(2, result.size());
        try {
            result.add("c");
            fail("Expected UnsupportedOperationException");
        } catch (UnsupportedOperationException ignored) {}
    }

    @Test
    public void testGetUnmodifiableCollection_ForSet() {
        Set<Integer> set = new HashSet<>(Arrays.asList(1, 2));
        Collection<Integer> result = CollectionUtilities.getUnmodifiableCollection(set);
        assertTrue(result instanceof Set);
        try {
            result.add(3);
            fail("Expected UnsupportedOperationException");
        } catch (UnsupportedOperationException ignored) {}
    }

    @Test
    public void testGetUnmodifiableCollection_ForNavigableSet() {
        NavigableSet<String> nav = new TreeSet<>(Arrays.asList("a", "b"));
        Collection<String> result = CollectionUtilities.getUnmodifiableCollection(nav);
        assertTrue(result instanceof NavigableSet);
        try {
            ((NavigableSet<String>) result).add("c");
            fail("Expected UnsupportedOperationException");
        } catch (UnsupportedOperationException ignored) {}
    }

    @Test
    public void testGetEmptyCollection_NullArgument() {
        try {
            CollectionUtilities.getEmptyCollection(null);
            fail("Expected NullPointerException");
        } catch (NullPointerException ignored) {}
    }

    @Test
    public void testGetEmptyCollection_ForList() {
        List<String> list = new ArrayList<>();
        Collection<String> empty = CollectionUtilities.getEmptyCollection(list);
        assertTrue(empty instanceof List);
        assertTrue(empty.isEmpty());
        try {
            empty.add("x");
            fail("Expected UnsupportedOperationException");
        } catch (UnsupportedOperationException ignored) {}
    }

    @Test
    public void testGetEmptyCollection_ForSet() {
        Set<Integer> set = new HashSet<>();
        Collection<Integer> empty = CollectionUtilities.getEmptyCollection(set);
        assertTrue(empty instanceof Set);
        assertTrue(empty.isEmpty());
        try {
            empty.add(1);
            fail("Expected UnsupportedOperationException");
        } catch (UnsupportedOperationException ignored) {}
    }

    @Test
    public void testGetEmptyCollection_ForNavigableSet() {
        NavigableSet<String> nav = new TreeSet<>();
        Collection<String> empty = CollectionUtilities.getEmptyCollection(nav);
        assertTrue(empty instanceof NavigableSet);
        assertTrue(empty.isEmpty());
    }

    @Test
    public void testGetCheckedCollection_NullCollection() {
        try {
            CollectionUtilities.getCheckedCollection(null, String.class);
            fail("Expected NullPointerException");
        } catch (NullPointerException ignored) {}
    }

    @Test
    public void testGetCheckedCollection_NullType() {
        List<String> list = new ArrayList<>();
        try {
            CollectionUtilities.getCheckedCollection(list, null);
            fail("Expected NullPointerException");
        } catch (NullPointerException ignored) {}
    }

    @Test
    public void testGetCheckedCollection_ForList_CorrectAndWrongTypes() {
        List<Object> mutable = new ArrayList<>(Arrays.asList("a", "b"));
        Collection<String> checked = CollectionUtilities.getCheckedCollection(mutable, String.class);
        // adding correct type works
        checked.add("c");
        assertEquals(3, checked.size());

        // adding wrong type throws ClassCastException
        try {
            // unchecked cast required for compilation
            @SuppressWarnings("unchecked")
            Collection raw = checked;
            raw.add(100);
            fail("Expected ClassCastException");
        } catch (ClassCastException ignored) {}
    }

    @Test
    public void testGetCheckedCollection_ForSet() {
        Set<Object> mutable = new HashSet<>(Arrays.asList("x"));
        Collection<String> checked = CollectionUtilities.getCheckedCollection(mutable, String.class);
        checked.add("y");
        assertTrue(checked.contains("y"));
        try {
            @SuppressWarnings("unchecked")
            Collection raw = checked;
            raw.add(123);
            fail("Expected ClassCastException");
        } catch (ClassCastException ignored) {}
    }

    @Test
    public void testGetCheckedCollection_ForNavigableSet() {
        NavigableSet<Object> mutable = new TreeSet<>(Arrays.asList("m"));
        Collection<String> checked = CollectionUtilities.getCheckedCollection(mutable, String.class);
        checked.add("n");
        assertTrue(checked.contains("n"));
        try {
            @SuppressWarnings("unchecked")
            Collection raw = checked;
            raw.add(456);
            fail("Expected ClassCastException");
        } catch (ClassCastException ignored) {}
    }

    @Test
    public void testGetSynchronizedCollection_NullArgument() {
        try {
            CollectionUtilities.getSynchronizedCollection(null);
            fail("Expected NullPointerException");
        } catch (NullPointerException ignored) {}
    }

    @Test
    public void testGetSynchronizedCollection_ForList() {
        List<String> list = new ArrayList<>(Arrays.asList("a"));
        Collection<String> sync = CollectionUtilities.getSynchronizedCollection(list);
        assertTrue(sync instanceof List);
        sync.add("b");
        assertEquals(2, sync.size());
        assertTrue(sync.contains("a"));
        assertTrue(sync.contains("b"));
    }

    @Test
    public void testGetSynchronizedCollection_ForSet() {
        Set<Integer> set = new HashSet<>(Arrays.asList(1));
        Collection<Integer> sync = CollectionUtilities.getSynchronizedCollection(set);
        sync.add(2);
        assertTrue(sync.containsAll(Arrays.asList(1, 2)));
    }

    @Test
    public void testGetSynchronizedCollection_ForNavigableSet() {
        NavigableSet<String> nav = new TreeSet<>(Arrays.asList("x"));
        Collection<String> sync = CollectionUtilities.getSynchronizedCollection(nav);
        sync.add("y");
        assertTrue(sync.containsAll(Arrays.asList("x", "y")));
        // The returned collection should still be a NavigableSet
        assertTrue(sync instanceof NavigableSet);
    }

    /* ----------------------------------------------------------------------
     *  Additional edge‑case tests for var‑args handling
     * ---------------------------------------------------------------------- */

    @Test
    public void testListOf_SingleNullElementArray() {
        try {
            CollectionUtilities.listOf((Object) null);
            fail("Expected NullPointerException");
        } catch (NullPointerException ignored) {}
    }

    @Test
    public void testSetOf_SingleNullElementArray() {
        try {
            CollectionUtilities.setOf((Object) null);
            fail("Expected NullPointerException");
        } catch (NullPointerException ignored) {}
    }

    /* ----------------------------------------------------------------------
     *  Verify that isUnmodifiable / isSynchronized correctly identify wrapper classes
     * ---------------------------------------------------------------------- */

    @Test
    public void testIsUnmodifiable_IdentifiesWrapperFromCollectionsWrappers() {
        // The class obtained from CollectionsWrappers should be recognized
        Class<?> unmodClass = CollectionsWrappers.getUnmodifiableCollectionClass();
        assertTrue(CollectionUtilities.isUnmodifiable(unmodClass));
    }

    @Test
    public void testIsSynchronized_IdentifiesWrapperFromCollectionsWrappers() {
        Class<?> syncClass = CollectionsWrappers.getSynchronizedCollectionClass();
        assertTrue(CollectionUtilities.isSynchronized(syncClass));
    }
}
