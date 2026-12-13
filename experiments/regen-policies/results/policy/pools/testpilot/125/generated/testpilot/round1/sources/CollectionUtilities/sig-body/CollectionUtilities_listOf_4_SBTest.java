package com.cedarsoftware.util;

import com.cedarsoftware.util.CollectionUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

/**
 * Tests for {@link CollectionUtilities#listOf(Object...)}.
 */
public class CollectionUtilities_listOf_4_SBTest {

    @Test
    public void testListOf() {
        // 1. No arguments – should return an empty, unmodifiable list
        java.util.List<String> emptyNoArgs = CollectionUtilities.listOf();
        assertTrue("List should be empty when called with no arguments", emptyNoArgs.isEmpty());
        try {
            emptyNoArgs.add("x");
            fail("Expected UnsupportedOperationException when adding to empty list");
        } catch (UnsupportedOperationException ignored) {
            // expected
        }

        // 2. Null array – should also return an empty, unmodifiable list
        java.util.List<Integer> emptyNull = CollectionUtilities.listOf((Integer[]) null);
        assertTrue("List should be empty when called with null array", emptyNull.isEmpty());
        try {
            emptyNull.add(1);
            fail("Expected UnsupportedOperationException when adding to list created from null array");
        } catch (UnsupportedOperationException ignored) {
            // expected
        }

        // 3. Normal usage – list should contain the supplied items in order and be unmodifiable
        java.util.List<String> list = CollectionUtilities.listOf("alpha", "beta", "gamma");
        assertThat("List should contain the supplied elements in order",
                list, Matchers.contains("alpha", "beta", "gamma"));
        assertEquals("List size should match number of supplied elements", 3, list.size());

        try {
            list.remove(0);
            fail("Expected UnsupportedOperationException when removing from the list");
        } catch (UnsupportedOperationException ignored) {
            // expected
        }

        try {
            list.add("delta");
            fail("Expected UnsupportedOperationException when adding to the list");
        } catch (UnsupportedOperationException ignored) {
            // expected
        }
    }
}
