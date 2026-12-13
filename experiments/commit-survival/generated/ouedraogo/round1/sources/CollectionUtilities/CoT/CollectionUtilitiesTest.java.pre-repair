package com.cedarsoftware.util;

import com.cedarsoftware.util.CollectionUtilities;
import org.junit.Test;
import java.util.*;

import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

public class CollectionUtilitiesTest {

    /*--------------------------------------------------------------------
     *  PUBLIC METHOD SIGNATURES (extracted from CollectionUtilities)
     *--------------------------------------------------------------------
     * public static boolean isEmpty(Collection col)
     * public static boolean hasContent(Collection col)
     * public static int size(Collection col)
     * public static <T> List<T> listOf(T... items)
     * public static <T> Set<T> setOf(T... items)
     *--------------------------------------------------------------------*/

    // --------------------------------------------------------------------
    // Basic functional tests
    // --------------------------------------------------------------------
    @Test
    public void testIsEmpty_NullCollection() {
        assertTrue(CollectionUtilities.isEmpty(null));
    }

    @Test
    public void testIsEmpty_EmptyCollection() {
        Collection<String> empty = new ArrayList<>();
        assertTrue(CollectionUtilities.isEmpty(empty));
    }

    @Test
    public void testIsEmpty_NonEmptyCollection() {
        Collection<Integer> coll = Arrays.asList(1, 2, 3);
        assertFalse(CollectionUtilities.isEmpty(coll));
    }

    @Test
    public void testHasContent_NullCollection() {
        assertFalse(CollectionUtilities.hasContent(null));
    }

    @Test
    public void testHasContent_EmptyCollection() {
        Collection<Object> empty = new LinkedHashSet<>();
        assertFalse(CollectionUtilities.hasContent(empty));
    }

    @Test
    public void testHasContent_NonEmptyCollection() {
        Collection<String> coll = new HashSet<>(Arrays.asList("a"));
        assertTrue(CollectionUtilities.hasContent(coll));
    }

    @Test
    public void testSize_NullCollection() {
        assertEquals(0, CollectionUtilities.size(null));
    }

    @Test
    public void testSize_EmptyCollection() {
        assertEquals(0, CollectionUtilities.size(Collections.emptyList()));
    }

    @Test
    public void testSize_NonEmptyCollection() {
        List<Integer> list = Arrays.asList(10, 20, 30, 40);
        assertEquals(4, CollectionUtilities.size(list));
    }

    @Test
    public void testListOf_NullArray() {
        List<Object> list = CollectionUtilities.listOf((Object[]) null);
        assertNotNull(list);
        assertTrue(list.isEmpty());
        // verify unmodifiable
        try {
            list.add(new Object());
            fail("Expected UnsupportedOperationException");
        } catch (UnsupportedOperationException ignored) {
        }
    }

    @Test
    public void testListOf_EmptyArray() {
        List<String> list = CollectionUtilities.listOf();
        assertNotNull(list);
        assertTrue(list.isEmpty());
        // verify unmodifiable
        try {
            list.clear();
            fail("Expected UnsupportedOperationException");
        } catch (UnsupportedOperationException ignored) {
        }
    }

    @Test
    public void testListOf_WithElements() {
        List<String> list = CollectionUtilities.listOf("a", "b", "c");
        assertThat(list, contains("a", "b", "c"));
        assertEquals(3, list.size());
        // verify unmodifiable
        try {
            list.remove(0);
            fail("Expected UnsupportedOperationException");
        } catch (UnsupportedOperationException ignored) {
        }
    }

    @Test
    public void testListOf_WithNullElement() {
        List<String> list = CollectionUtilities.listOf("x", null, "y");
        assertThat(list, contains("x", null, "y"));
        assertEquals(3, list.size());
    }

    @Test
    public void testSetOf_NullArray() {
        Set<Object> set = CollectionUtilities.setOf((Object[]) null);
        assertNotNull(set);
        assertTrue(set.isEmpty());
        // verify unmodifiable
        try {
            set.add(new Object());
            fail("Expected UnsupportedOperationException");
        } catch (UnsupportedOperationException ignored) {
        }
    }

    @Test
    public void testSetOf_EmptyArray() {
        Set<Integer> set = CollectionUtilities.setOf();
        assertNotNull(set);
        assertTrue(set.isEmpty());
        // verify unmodifiable
        try {
            set.remove(1);
            fail("Expected UnsupportedOperationException");
        } catch (UnsupportedOperationException ignored) {
        }
    }

    @Test
    public void testSetOf_WithElements() {
        Set<String> set = CollectionUtilities.setOf("alpha", "beta", "gamma");
        assertThat(set, contains("alpha", "beta", "gamma"));
        assertEquals(3, set.size());
        // verify unmodifiable
        try {
            set.clear();
            fail("Expected UnsupportedOperationException");
        } catch (UnsupportedOperationException ignored) {
        }
    }

    @Test
    public void testSetOf_WithDuplicates() {
        Set<String> set = CollectionUtilities.setOf("dup", "unique", "dup", "another");
        // LinkedHashSet preserves insertion order of first occurrence
        assertThat(set, contains("dup", "unique", "another"));
        assertEquals(3, set.size());
    }

    @Test
    public void testSetOf_WithNullElement() {
        Set<String> set = CollectionUtilities.setOf("first", null, "second", null);
        // null is allowed as a single element; duplicates are removed
        assertThat(set, contains("first", null, "second"));
        assertEquals(3, set.size());
    }

    // --------------------------------------------------------------------
    // Edge‑case & exception handling tests
    // --------------------------------------------------------------------
    @Test
    public void testIsEmpty_WithMutableCollectionModifiedAfterCheck() {
        List<Integer> mutable = new ArrayList<>();
        assertTrue(CollectionUtilities.isEmpty(mutable));
        mutable.add(1);
        // The method itself does not keep a reference, so subsequent state changes do not affect prior result
        assertFalse(CollectionUtilities.isEmpty(mutable));
    }

    @Test
    public void testHasContent_WithMutableCollectionModifiedAfterCheck() {
        Set<String> mutable = new HashSet<>();
        assertFalse(CollectionUtilities.hasContent(mutable));
        mutable.add("elem");
        assertTrue(CollectionUtilities.hasContent(mutable));
    }

    @Test
    public void testSize_WithConcurrentModificationSimulation() {
        // Simulate a collection that changes size during call – use a custom implementation
        Collection<Integer> changing = new Collection<Integer>() {
            private List<Integer> inner = new ArrayList<>(Arrays.asList(1, 2, 3));

            @Override public int size() {
                // remove an element each time size() is called
                if (!inner.isEmpty()) {
                    inner.remove(0);
                }
                return inner.size();
            }

            // Minimal required implementations for abstract methods
            @Override public boolean isEmpty() { return inner.isEmpty(); }
            @Override public boolean contains(Object o) { return inner.contains(o); }
            @Override public Iterator<Integer> iterator() { return inner.iterator(); }
            @Override public Object[] toArray() { return inner.toArray(); }
            @Override public <T> T[] toArray(T[] a) { return inner.toArray(a); }
            @Override public boolean add(Integer integer) { return inner.add(integer); }
            @Override public boolean remove(Object o) { return inner.remove(o); }
            @Override public boolean containsAll(Collection<?> c) { return inner.containsAll(c); }
            @Override public boolean addAll(Collection<? extends Integer> c) { return inner.addAll(c); }
            @Override public boolean removeAll(Collection<?> c) { return inner.removeAll(c); }
            @Override public boolean retainAll(Collection<?> c) { return inner.retainAll(c); }
            @Override public void clear() { inner.clear(); }
        };

        // The first call should see 3 elements, but size() will shrink after returning
        int reportedSize = CollectionUtilities.size(changing);
        assertEquals(2, reportedSize); // because size() removed one element before returning
    }

    @Test
    public void testListOf_UnmodifiableBehaviourAfterCasting() {
        List<String> list = CollectionUtilities.listOf("one", "two");
        // Cast to raw List to attempt modification via reflection – should still fail
        List raw = list;
        try {
            raw.add("three");
            fail("Expected UnsupportedOperationException");
        } catch (UnsupportedOperationException ignored) {
        }
    }

    @Test
    public void testSetOf_UnmodifiableBehaviourAfterCasting() {
        Set<Integer> set = CollectionUtilities.setOf(1, 2, 3);
        Set raw = set;
        try {
            raw.remove(2);
            fail("Expected UnsupportedOperationException");
        } catch (UnsupportedOperationException ignored) {
        }
    }
}
