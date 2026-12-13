package com.cedarsoftware.util;

import com.cedarsoftware.util.CollectionUtilities;
import org.junit.Test;
import java.util.*;

import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

public class CollectionUtilitiesTest {

    /* ------------------------------------------------------------
     *  isEmpty() tests
     * ------------------------------------------------------------ */
    @Test
    public void testIsEmpty_NullCollection_ReturnsTrue() {
        assertTrue(CollectionUtilities.isEmpty(null));
    }

    @Test
    public void testIsEmpty_EmptyCollection_ReturnsTrue() {
        Collection<String> empty = new ArrayList<>();
        assertTrue(CollectionUtilities.isEmpty(empty));
    }

    @Test
    public void testIsEmpty_NonEmptyCollection_ReturnsFalse() {
        Collection<Integer> list = new ArrayList<>(Arrays.asList(1, 2, 3));
        assertFalse(CollectionUtilities.isEmpty(list));
    }

    /* ------------------------------------------------------------
     *  hasContent() tests
     * ------------------------------------------------------------ */
    @Test
    public void testHasContent_NullCollection_ReturnsFalse() {
        assertFalse(CollectionUtilities.hasContent(null));
    }

    @Test
    public void testHasContent_EmptyCollection_ReturnsFalse() {
        Collection<Object> empty = new LinkedHashSet<>();
        assertFalse(CollectionUtilities.hasContent(empty));
    }

    @Test
    public void testHasContent_NonEmptyCollection_ReturnsTrue() {
        Collection<String> set = new HashSet<>(Collections.singleton("value"));
        assertTrue(CollectionUtilities.hasContent(set));
    }

    /* ------------------------------------------------------------
     *  size() tests
     * ------------------------------------------------------------ */
    @Test
    public void testSize_NullCollection_ReturnsZero() {
        assertEquals(0, CollectionUtilities.size(null));
    }

    @Test
    public void testSize_EmptyCollection_ReturnsZero() {
        assertEquals(0, CollectionUtilities.size(Collections.emptyList()));
    }

    @Test
    public void testSize_NonEmptyCollection_ReturnsCorrectSize() {
        List<Integer> numbers = Arrays.asList(10, 20, 30, 40);
        assertEquals(4, CollectionUtilities.size(numbers));
    }

    /* ------------------------------------------------------------
     *  listOf() tests
     * ------------------------------------------------------------ */
    @Test
    public void testListOf_NoArguments_ReturnsSameEmptyUnmodifiableList() {
        List<String> first = CollectionUtilities.listOf();
        List<String> second = CollectionUtilities.listOf();

        // Both should be empty
        assertTrue(first.isEmpty());
        assertTrue(second.isEmpty());

        // Both should be the same instance (the private static empty list)
        assertSame(first, second);
    }

    @Test
    public void testListOf_NullArray_ReturnsSameEmptyUnmodifiableList() {
        List<String> list = CollectionUtilities.listOf((String[]) null);
        assertTrue(list.isEmpty());

        // Verify that it is the same instance as a no‑arg call
        assertSame(list, CollectionUtilities.listOf());
    }

    @Test
    public void testListOf_WithElements_ReturnsUnmodifiableListPreservingOrder() {
        List<String> result = CollectionUtilities.listOf("a", "b", "c");
        assertEquals(Arrays.asList("a", "b", "c"), result);
        assertEquals(3, result.size());

        // Verify immutability
        try {
            result.add("d");
            fail("Expected UnsupportedOperationException when adding to unmodifiable list");
        } catch (UnsupportedOperationException ignored) {
        }

        // Verify that duplicates are preserved
        List<Integer> dup = CollectionUtilities.listOf(1, 2, 2, 3);
        assertEquals(Arrays.asList(1, 2, 2, 3), dup);
    }

    @Test
    public void testListOf_GenericsTypeInference() {
        List<Integer> ints = CollectionUtilities.listOf(5, 10, 15);
        assertThat(ints, contains(5, 10, 15));

        List<Object> mixed = CollectionUtilities.listOf((Object) "x", 42, true);
        assertThat(mixed, contains("x", 42, true));
    }

    /* ------------------------------------------------------------
     *  setOf() tests
     * ------------------------------------------------------------ */
    @Test
    public void testSetOf_NoArguments_ReturnsSameEmptyUnmodifiableSet() {
        Set<String> first = CollectionUtilities.setOf();
        Set<String> second = CollectionUtilities.setOf();

        assertTrue(first.isEmpty());
        assertTrue(second.isEmpty());

        // Both should be the same instance (the private static empty set)
        assertSame(first, second);
    }

    @Test
    public void testSetOf_NullArray_ReturnsSameEmptyUnmodifiableSet() {
        Set<String> set = CollectionUtilities.setOf((String[]) null);
        assertTrue(set.isEmpty());

        // Verify that it is the same instance as a no‑arg call
        assertSame(set, CollectionUtilities.setOf());
    }

    @Test
    public void testSetOf_WithElements_ReturnsUnmodifiableSetPreservingInsertionOrder() {
        Set<String> result = CollectionUtilities.setOf("first", "second", "third");
        // LinkedHashSet preserves order
        List<String> asList = new ArrayList<>(result);
        assertEquals(Arrays.asList("first", "second", "third"), asList);
        assertEquals(3, result.size());

        // Verify immutability
        try {
            result.add("fourth");
            fail("Expected UnsupportedOperationException when adding to unmodifiable set");
        } catch (UnsupportedOperationException ignored) {
        }

        // Duplicate elements should be collapsed, order of first occurrence retained
        Set<Integer> dup = CollectionUtilities.setOf(1, 2, 2, 3);
        List<Integer> dupList = new ArrayList<>(dup);
        assertEquals(Arrays.asList(1, 2, 3), dupList);
    }

    @Test
    public void testSetOf_GenericsTypeInference() {
        Set<Integer> ints = CollectionUtilities.setOf(7, 8, 9);
        assertThat(ints, containsInAnyOrder(7, 8, 9));

        Set<Object> mixed = CollectionUtilities.setOf((Object) "y", false, 12L);
        assertThat(mixed, containsInAnyOrder("y", false, 12L));
    }

    /* ------------------------------------------------------------
     *  Combined behavior checks
     * ------------------------------------------------------------ */
    @Test
    public void testCombinedNullSafetyAcrossAllMethods() {
        // Null collection handling
        assertTrue(CollectionUtilities.isEmpty(null));
        assertFalse(CollectionUtilities.hasContent(null));
        assertEquals(0, CollectionUtilities.size(null));

        // Null varargs handling for list and set
        List<Object> emptyList = CollectionUtilities.listOf((Object[]) null);
        Set<Object> emptySet = CollectionUtilities.setOf((Object[]) null);
        assertTrue(emptyList.isEmpty());
        assertTrue(emptySet.isEmpty());
        assertSame(emptyList, CollectionUtilities.listOf());
        assertSame(emptySet, CollectionUtilities.setOf());
    }
}
