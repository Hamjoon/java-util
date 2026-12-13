package com.cedarsoftware.util;

import com.cedarsoftware.util.CollectionUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import java.util.Set;
import java.util.Collections;

public class CollectionUtilities_setOf_5_SBDTest {

    @Test
    public void testSetOf() {
        // null input should yield an empty, unmodifiable set
        Set<String> nullSet = CollectionUtilities.setOf((String[]) null);
        assertTrue("Set should be empty for null input", nullSet.isEmpty());
        try {
            nullSet.add("x");
            fail("Expected UnsupportedOperationException when adding to null-derived set");
        } catch (UnsupportedOperationException ignored) {}

        // empty array should also yield an empty, unmodifiable set
        Set<Integer> emptySet = CollectionUtilities.setOf(new Integer[0]);
        assertTrue("Set should be empty for empty array", emptySet.isEmpty());
        try {
            emptySet.add(1);
            fail("Expected UnsupportedOperationException when adding to empty set");
        } catch (UnsupportedOperationException ignored) {}

        // normal usage: elements are added, duplicates are removed, order is preserved
        Set<String> set = CollectionUtilities.setOf("a", "b", "a", "c");
        assertEquals("Set should contain 3 unique elements", 3, set.size());
        assertThat("Elements should be in insertion order without duplicates",
                set, Matchers.contains("a", "b", "c"));

        // the returned set must be unmodifiable
        try {
            set.add("d");
            fail("Expected UnsupportedOperationException when adding to unmodifiable set");
        } catch (UnsupportedOperationException ignored) {}

        // verify that the set is indeed unmodifiable via Collections methods as well
        try {
            Collections.addAll(set, "x");
            fail("Expected UnsupportedOperationException when modifying via Collections.addAll");
        } catch (UnsupportedOperationException ignored) {}
    }
}
