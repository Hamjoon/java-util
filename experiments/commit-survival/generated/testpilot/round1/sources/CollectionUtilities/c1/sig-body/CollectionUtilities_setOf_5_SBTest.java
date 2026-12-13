package com.cedarsoftware.util;

import com.cedarsoftware.util.CollectionUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import java.util.Set;
import java.util.Collections;
import java.util.UnsupportedOperationException;

public class CollectionUtilities_setOf_5_SBTest {

    @Test
    public void testSetOf() {
        // 1. Null varargs should return an empty, unmodifiable set
        Set<String> nullSet = CollectionUtilities.setOf((String[]) null);
        assertTrue("Set should be empty when null is passed", nullSet.isEmpty());
        try {
            nullSet.add("x");
            fail("Expected UnsupportedOperationException when adding to nullSet");
        } catch (UnsupportedOperationException ignored) {
        }

        // 2. Empty varargs should also return an empty, unmodifiable set
        Set<Integer> emptySet = CollectionUtilities.setOf();
        assertTrue("Set should be empty when no items are passed", emptySet.isEmpty());
        try {
            emptySet.add(1);
            fail("Expected UnsupportedOperationException when adding to emptySet");
        } catch (UnsupportedOperationException ignored) {
        }

        // 3. Normal usage with duplicates – should preserve insertion order and be unmodifiable
        Set<String> set = CollectionUtilities.setOf("a", "b", "a");
        assertEquals("Set should contain two distinct elements", 2, set.size());
        assertTrue("Set should contain 'a'", set.contains("a"));
        assertTrue("Set should contain 'b'", set.contains("b"));
        // Verify insertion order (LinkedHashSet semantics)
        assertThat("Set should preserve insertion order", set, Matchers.contains("a", "b"));
        try {
            set.add("c");
            fail("Expected UnsupportedOperationException when adding to set");
        } catch (UnsupportedOperationException ignored) {
        }

        // 4. Verify that the returned set is indeed unmodifiable via Collections methods as well
        try {
            Collections.addAll(set, "d");
            fail("Expected UnsupportedOperationException when using Collections.addAll on set");
        } catch (UnsupportedOperationException ignored) {
        }
    }
}
