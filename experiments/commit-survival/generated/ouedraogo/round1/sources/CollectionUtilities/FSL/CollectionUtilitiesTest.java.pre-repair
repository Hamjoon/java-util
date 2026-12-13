package com.cedarsoftware.util;

import com.cedarsoftware.util.CollectionUtilities;
import org.junit.Test;

import java.util.*;

import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

public class CollectionUtilitiesTest {

    /*--------------------------------------------------------------------
     * isEmpty()
     *--------------------------------------------------------------------*/

    @Test
    public void testIsEmpty_NullCollection() {
        assertTrue("null collection should be considered empty", CollectionUtilities.isEmpty(null));
    }

    @Test
    public void testIsEmpty_EmptyCollection() {
        List<String> empty = new ArrayList<>();
        assertTrue("empty collection should be considered empty", CollectionUtilities.isEmpty(empty));
    }

    @Test
    public void testIsEmpty_NonEmptyCollection() {
        Set<Integer> set = new HashSet<>(Arrays.asList(1, 2, 3));
        assertFalse("non‑empty collection should not be considered empty", CollectionUtilities.isEmpty(set));
    }

    /*--------------------------------------------------------------------
     * hasContent()
     *--------------------------------------------------------------------*/

    @Test
    public void testHasContent_NullCollection() {
        assertFalse("null collection has no content", CollectionUtilities.hasContent(null));
    }

    @Test
    public void testHasContent_EmptyCollection() {
        List<Object> empty = new ArrayList<>();
        assertFalse("empty collection has no content", CollectionUtilities.hasContent(empty));
    }

    @Test
    public void testHasContent_NonEmptyCollection() {
        Collection<String> coll = Arrays.asList("a", "b");
        assertTrue("non‑empty collection has content", CollectionUtilities.hasContent(coll));
    }

    /*--------------------------------------------------------------------
     * size()
     *--------------------------------------------------------------------*/

    @Test
    public void testSize_NullCollection() {
        assertEquals("null collection size should be 0", 0, CollectionUtilities.size(null));
    }

    @Test
    public void testSize_EmptyCollection() {
        assertEquals("empty collection size should be 0", 0, CollectionUtilities.size(Collections.emptyList()));
    }

    @Test
    public void testSize_NonEmptyCollection() {
        List<Integer> list = Arrays.asList(10, 20, 30, 40);
        assertEquals("size should reflect number of elements", 4, CollectionUtilities.size(list));
    }

    /*--------------------------------------------------------------------
     * listOf()
     *--------------------------------------------------------------------*/

    @Test
    public void testListOf_NullArray() {
        List<Object> result = CollectionUtilities.listOf((Object[]) null);
        assertTrue("listOf(null) must be empty", result.isEmpty());
    }

    @Test
    public void testListOf_EmptyVarargs() {
        List<String> result = CollectionUtilities.listOf();
        assertTrue("listOf() with no arguments must be empty", result.isEmpty());
    }

    @Test
    public void testListOf_SingleElement() {
        List<String> result = CollectionUtilities.listOf("single");
        assertEquals(1, result.size());
        assertEquals("single", result.get(0));
    }

    @Test
    public void testListOf_MultipleElementsIncludingNulls() {
        List<String> result = CollectionUtilities.listOf("a", null, "b", "c");
        assertThat(result, contains("a", nullValue(), "b", "c"));
    }

    @Test
    public void testListOf_PreservesDuplicates() {
        List<Integer> result = CollectionUtilities.listOf(1, 2, 2, 3);
        assertThat(result, contains(1, 2, 2, 3));
    }

    @Test(expected = UnsupportedOperationException.class)
    public void testListOf_ReturnsUnmodifiableList() {
        List<String> result = CollectionUtilities.listOf("x", "y");
        result.add("z"); // should throw
        return;
    }

    /*--------------------------------------------------------------------
     * setOf()
     *--------------------------------------------------------------------*/

    @Test
    public void testSetOf_NullArray() {
        Set<Object> result = CollectionUtilities.setOf((Object[]) null);
        assertTrue("setOf(null) must be empty", result.isEmpty());
    }

    @Test
    public void testSetOf_EmptyVarargs() {
        Set<String> result = CollectionUtilities.setOf();
        assertTrue("setOf() with no arguments must be empty", result.isEmpty());
    }

    @Test
    public void testSetOf_SingleElement() {
        Set<String> result = CollectionUtilities.setOf("only");
        assertEquals(1, result.size());
        assertTrue(result.contains("only"));
    }

    @Test
    public void testSetOf_MultipleElementsIncludingNull() {
        Set<String> result = CollectionUtilities.setOf("first", null, "second");
        assertThat(result, contains("first", nullValue(), "second"));
    }

    @Test
    public void testSetOf_RemovesDuplicatesAndPreservesInsertionOrder() {
        Set<Integer> result = CollectionUtilities.setOf(5, 1, 3, 1, 2, 5);
        // Expected order: 5,1,3,2 (duplicates removed, first occurrence kept)
        List<Integer> asList = new ArrayList<>(result);
        assertThat(asList, contains(5, 1, 3, 2));
        assertEquals(4, result.size());
    }

    @Test(expected = UnsupportedOperationException.class)
    public void testSetOf_ReturnsUnmodifiableSet() {
        Set<String> result = CollectionUtilities.setOf("a", "b");
        result.add("c"); // should throw
        return;
    }
}
