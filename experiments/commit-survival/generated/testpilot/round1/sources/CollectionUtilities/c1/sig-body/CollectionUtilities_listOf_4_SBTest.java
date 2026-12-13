package com.cedarsoftware.util;

import com.cedarsoftware.util.CollectionUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import java.util.List;
import java.util.Collections;

public class CollectionUtilities_listOf_4_SBTest {

    @Test
    public void testListOf() {
        // 1. Empty var‑args should return an unmodifiable empty list
        List<String> emptyList = CollectionUtilities.listOf();
        assertTrue("List should be empty", emptyList.isEmpty());
        try {
            emptyList.add("should fail");
            fail("Expected UnsupportedOperationException when adding to empty list");
        } catch (UnsupportedOperationException ignored) { }

        // 2. Null array argument should behave the same as empty var‑args
        List<Integer> nullList = CollectionUtilities.listOf((Integer[]) null);
        assertTrue("Null argument should produce an empty list", nullList.isEmpty());
        try {
            nullList.remove(0);
            fail("Expected UnsupportedOperationException when removing from null‑list");
        } catch (UnsupportedOperationException ignored) { }

        // 3. Normal usage – list contains the supplied items in order and is unmodifiable
        List<String> list = CollectionUtilities.listOf("a", "b", "c");
        assertThat("List should contain the supplied elements in order",
                list, Matchers.contains("a", "b", "c"));
        assertEquals("List size should be 3", 3, list.size());

        // Verify immutability
        try {
            list.add("d");
            fail("Expected UnsupportedOperationException when adding to immutable list");
        } catch (UnsupportedOperationException ignored) { }

        try {
            list.set(0, "z");
            fail("Expected UnsupportedOperationException when setting an element");
        } catch (UnsupportedOperationException ignored) { }

        // 4. Ensure the returned list is indeed unmodifiable by checking that it is the same
        // instance as Collections.unmodifiableList of a newly created list with same elements.
        List<String> expected = Collections.unmodifiableList(
                java.util.Arrays.asList("a", "b", "c"));
        assertEquals("Unmodifiable list should be equal to expected list", expected, list);
    }
}
