package com.cedarsoftware.util;

import com.cedarsoftware.util.CompactSet;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.*;

public class CompactSet_addAll_9_SUTest {

    @Test
    public void testAddAll() {
        // Create a CompactSet with one initial element
        CompactSet<String> set = new CompactSet<>();
        assertTrue(set.add("one")); // ensure the set starts with a known element

        // Prepare a collection that contains new elements, a duplicate, and a null
        List<String> toAdd = Arrays.asList("two", "three", "one", null);

        // Call addAll and verify it reports a change
        boolean changed = set.addAll(toAdd);
        assertTrue("addAll should return true when new elements are added", changed);

        // Verify the set now contains exactly the expected elements
        Set<String> expected = new HashSet<>(Arrays.asList("one", "two", "three", null));
        assertEquals("Set size should match number of distinct elements added", expected.size(), set.size());
        assertTrue("Set should contain all expected elements", set.containsAll(expected));

        // Adding an empty collection should not modify the set and should return false
        List<String> empty = Collections.emptyList();
        boolean unchanged = set.addAll(empty);
        assertFalse("addAll should return false when the collection is empty", unchanged);
        assertEquals("Set size should remain unchanged after adding empty collection", expected.size(), set.size());

        // Adding a collection that only contains elements already present should return false
        List<String> duplicatesOnly = Arrays.asList("one", "two", null);
        boolean noNewElements = set.addAll(duplicatesOnly);
        assertFalse("addAll should return false when no new elements are added", noNewElements);
        assertEquals("Set size should remain unchanged when only duplicates are added", expected.size(), set.size());
    }
}
