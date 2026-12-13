package com.cedarsoftware.util;

import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;
import java.util.*;

public class CollectionUtilitiesTest {

    /* -------------------------------------------------
     * Tests for isEmpty(Collection)
     * ------------------------------------------------- */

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

    /* -------------------------------------------------
     * Tests for hasContent(Collection)
     * ------------------------------------------------- */

    @Test
    public void testHasContent_NullCollection_ReturnsFalse() {
        assertFalse(CollectionUtilities.hasContent(null));
    }

    @Test
    public void testHasContent_EmptyCollection_ReturnsFalse() {
        Collection<Object> empty = new HashSet<>();
        assertFalse(CollectionUtilities.hasContent(empty));
    }

    @Test
    public void testHasContent_NonEmptyCollection_ReturnsTrue() {
        Collection<String> set = new HashSet<>(Arrays.asList("a"));
        assertTrue(CollectionUtilities.hasContent(set));
    }

    /* -------------------------------------------------
     * Tests for size(Collection)
     * ------------------------------------------------- */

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
        List<Integer> list = Arrays.asList(10, 20, 30, 40);
        assertEquals(4, CollectionUtilities.size(list));
    }

    /* -------------------------------------------------
     * Tests for listOf(T...)
     * ------------------------------------------------- */

    @Test
    public void testListOf_NullArray_ReturnsEmptyUnmodifiableList() {
        List<Object> result = CollectionUtilities.listOf((Object[]) null);
        assertNotNull(result);
        assertTrue(result.isEmpty());
        assertThat(result, instanceOf(List.class));
        // Verify immutability
        try {
            result.add("should fail");
            fail("Expected UnsupportedOperationException");
        } catch (UnsupportedOperationException ignored) { }
    }

    @Test
    public void testListOf_EmptyArray_ReturnsEmptyUnmodifiableList() {
        List<String> result = CollectionUtilities.listOf();
        assertNotNull(result);
        assertTrue(result.isEmpty());
        // immutability check
        try {
            result.remove(0);
            fail("Expected UnsupportedOperationException");
        } catch (UnsupportedOperationException ignored) { }
    }

    @Test
    public void testListOf_WithElements_ReturnsCorrectUnmodifiableList() {
        List<String> result = CollectionUtilities.listOf("alpha", "beta", "gamma");
        assertThat(result, contains("alpha", "beta", "gamma"));
        assertEquals(3, result.size());

        // Verify immutability
        try {
            result.set(0, "delta");
            fail("Expected UnsupportedOperationException");
        } catch (UnsupportedOperationException ignored) { }
    }

    @Test
    public void testListOf_WithNullElement_IncludesNull() {
        List<String> result = CollectionUtilities.listOf("first", null, "third");
        assertThat(result, contains("first", nullValue(), "third"));
        assertEquals(3, result.size());
    }

    /* -------------------------------------------------
     * Tests for setOf(T...)
     * ------------------------------------------------- */

    @Test
    public void testSetOf_NullArray_ReturnsEmptyUnmodifiableSet() {
        Set<Object> result = CollectionUtilities.setOf((Object[]) null);
        assertNotNull(result);
        assertTrue(result.isEmpty());
        // Verify immutability
        try {
            result.add("fail");
            fail("Expected UnsupportedOperationException");
        } catch (UnsupportedOperationException ignored) { }
    }

    @Test
    public void testSetOf_EmptyArray_ReturnsEmptyUnmodifiableSet() {
        Set<Integer> result = CollectionUtilities.setOf();
        assertNotNull(result);
        assertTrue(result.isEmpty());

        // immutability check
        try {
            result.remove(0);
            fail("Expected UnsupportedOperationException");
        } catch (UnsupportedOperationException ignored) { }
    }

    @Test
    public void testSetOf_WithElements_ReturnsCorrectUnmodifiableSet() {
        Set<String> result = CollectionUtilities.setOf("one", "two", "three");
        assertThat(result, containsInAnyOrder("one", "two", "three"));
        assertEquals(3, result.size());

        // Verify immutability
        try {
            result.clear();
            fail("Expected UnsupportedOperationException");
        } catch (UnsupportedOperationException ignored) { }
    }

    @Test
    public void testSetOf_WithDuplicates_RemovesDuplicatesAndPreservesInsertionOrder() {
        Set<String> result = CollectionUtilities.setOf("a", "b", "a", "c", "b");
        // Expected order: a, b, c (LinkedHashSet preserves first occurrence order)
        List<String> asList = new ArrayList<>(result);
        assertThat(asList, contains("a", "b", "c"));
        assertEquals(3, result.size());
    }

    @Test
    public void testSetOf_WithNullElement_IncludesNull() {
        Set<String> result = CollectionUtilities.setOf("x", null, "y");
        assertTrue(result.contains(null));
        assertEquals(3, result.size());
    }

    /* -------------------------------------------------
     * Additional immutability checks for the shared empty
     * collections returned by listOf/setOf when input is null/empty.
     * ------------------------------------------------- */

    @Test
    public void testEmptyListIsSingletonAndUnmodifiable() {
        List<?> empty1 = CollectionUtilities.listOf();
        List<?> empty2 = CollectionUtilities.listOf((Object[]) null);
        assertSame(empty1, empty2);
        try {
            empty1.add("nope");
            fail("Expected UnsupportedOperationException");
        } catch (UnsupportedOperationException ignored) { }
    }

    @Test
    public void testEmptySetIsSingletonAndUnmodifiable() {
        Set<?> empty1 = CollectionUtilities.setOf();
        Set<?> empty2 = CollectionUtilities.setOf((Object[]) null);
        assertSame(empty1, empty2);
        try {
            empty1.add("nope");
            fail("Expected UnsupportedOperationException");
        } catch (UnsupportedOperationException ignored) { }
    }
}
