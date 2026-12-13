package com.cedarsoftware.util;

import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

import java.util.*;

public class CollectionUtilitiesTest {

    /* -------------------------------------------------
     *  Tests for isEmpty(Collection)
     * ------------------------------------------------- */

    @Test
    public void isEmpty_nullCollection_returnsTrue() {
        assertTrue(CollectionUtilities.isEmpty(null));
    }

    @Test
    public void isEmpty_emptyCollection_returnsTrue() {
        List<Integer> empty = new ArrayList<>();
        assertTrue(CollectionUtilities.isEmpty(empty));
    }

    @Test
    public void isEmpty_nonEmptyCollection_returnsFalse() {
        Set<String> set = new HashSet<>(Arrays.asList("a", "b"));
        assertFalse(CollectionUtilities.isEmpty(set));
    }

    /* -------------------------------------------------
     *  Tests for hasContent(Collection)
     * ------------------------------------------------- */

    @Test
    public void hasContent_nullCollection_returnsFalse() {
        assertFalse(CollectionUtilities.hasContent(null));
    }

    @Test
    public void hasContent_emptyCollection_returnsFalse() {
        List<String> empty = new ArrayList<>();
        assertFalse(CollectionUtilities.hasContent(empty));
    }

    @Test
    public void hasContent_nonEmptyCollection_returnsTrue() {
        Set<Integer> set = new HashSet<>(Collections.singleton(42));
        assertTrue(CollectionUtilities.hasContent(set));
    }

    /* -------------------------------------------------
     *  Tests for size(Collection)
     * ------------------------------------------------- */

    @Test
    public void size_nullCollection_returnsZero() {
        assertEquals(0, CollectionUtilities.size(null));
    }

    @Test
    public void size_emptyCollection_returnsZero() {
        List<Object> empty = new ArrayList<>();
        assertEquals(0, CollectionUtilities.size(empty));
    }

    @Test
    public void size_nonEmptyCollection_returnsActualSize() {
        Set<String> set = new LinkedHashSet<>(Arrays.asList("x", "y", "z"));
        assertEquals(3, CollectionUtilities.size(set));
    }

    /* -------------------------------------------------
     *  Tests for listOf(T... items)
     * ------------------------------------------------- */

    @Test
    public void listOf_nullVarargs_returnsSharedUnmodifiableEmptyList() {
        List<Object> list = CollectionUtilities.listOf((Object[]) null);
        assertNotNull(list);
        assertTrue(list.isEmpty());
        // The implementation returns a static unmodifiable empty list,
        // so two calls should return the same instance.
        List<Object> list2 = CollectionUtilities.listOf((Object[]) null);
        assertSame(list, list2);
    }

    @Test
    public void listOf_emptyVarargs_returnsSharedUnmodifiableEmptyList() {
        List<String> list = CollectionUtilities.listOf();
        assertNotNull(list);
        assertTrue(list.isEmpty());

        List<String> list2 = CollectionUtilities.listOf();
        assertSame(list, list2);
    }

    @Test
    public void listOf_singleElement_returnsUnmodifiableListWithElement() {
        List<Integer> list = CollectionUtilities.listOf(7);
        assertThat(list, contains(7));
        assertEquals(1, list.size());

        // Verify immutability
        try {
            list.add(10);
            fail("Expected UnsupportedOperationException");
        } catch (UnsupportedOperationException expected) {
            // ok
        }
    }

    @Test
    public void listOf_multipleElementsIncludingNull_returnsUnmodifiableListInOrder() {
        List<String> list = CollectionUtilities.listOf("a", null, "b");
        assertThat(list, contains("a", null, "b"));
        assertEquals(3, list.size());

        // Verify immutability
        try {
            list.remove(0);
            fail("Expected UnsupportedOperationException");
        } catch (UnsupportedOperationException expected) {
            // ok
        }
    }

    @Test
    public void listOf_varargsArrayIsNotModifiedByReturnedList() {
        String[] source = {"x", "y"};
        List<String> result = CollectionUtilities.listOf(source);
        // result should be a copy; mutating source does not affect result
        source[0] = "changed";
        assertThat(result, contains("x", "y"));
    }

    /* -------------------------------------------------
     *  Tests for setOf(T... items)
     * ------------------------------------------------- */

    @Test
    public void setOf_nullVarargs_returnsSharedUnmodifiableEmptySet() {
        Set<Object> set = CollectionUtilities.setOf((Object[]) null);
        assertNotNull(set);
        assertTrue(set.isEmpty());

        Set<Object> set2 = CollectionUtilities.setOf((Object[]) null);
        assertSame(set, set2);
    }

    @Test
    public void setOf_emptyVarargs_returnsSharedUnmodifiableEmptySet() {
        Set<Integer> set = CollectionUtilities.setOf();
        assertNotNull(set);
        assertTrue(set.isEmpty());

        Set<Integer> set2 = CollectionUtilities.setOf();
        assertSame(set, set2);
    }

    @Test
    public void setOf_singleElement_returnsUnmodifiableSetWithElement() {
        Set<String> set = CollectionUtilities.setOf("solo");
        assertThat(set, contains("solo"));
        assertEquals(1, set.size());

        // Verify immutability
        try {
            set.add("another");
            fail("Expected UnsupportedOperationException");
        } catch (UnsupportedOperationException expected) {
            // ok
        }
    }

    @Test
    public void setOf_multipleElementsIncludingDuplicates_preservesInsertionOrderAndUniqueness() {
        Set<String> set = CollectionUtilities.setOf("first", "second", "first", "third");
        // LinkedHashSet preserves insertion order of first occurrences
        assertThat(set, contains("first", "second", "third"));
        assertEquals(3, set.size());

        // Verify immutability
        try {
            set.remove("first");
            fail("Expected UnsupportedOperationException");
        } catch (UnsupportedOperationException expected) {
            // ok
        }
    }

    @Test
    public void setOf_multipleElementsIncludingNull_returnsUnmodifiableSetContainingNull() {
        Set<Integer> set = CollectionUtilities.setOf(1, null, 2, null);
        // Null is treated as a regular element; duplicates are eliminated
        assertThat(set, containsInAnyOrder(1, null, 2));
        assertEquals(3, set.size());

        // Verify immutability
        try {
            set.add(5);
            fail("Expected UnsupportedOperationException");
        } catch (UnsupportedOperationException expected) {
            // ok
        }
    }

    @Test
    public void setOf_varargsArrayIsNotModifiedByReturnedSet() {
        String[] source = {"alpha", "beta"};
        Set<String> result = CollectionUtilities.setOf(source);
        source[0] = "changed";
        assertThat(result, contains("alpha", "beta"));
    }
}
