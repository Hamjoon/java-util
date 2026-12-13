package com.cedarsoftware.util;

import com.cedarsoftware.util.CompactSet;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;
import java.util.Collections;

/**
 * Tests for {@link CompactSet#size()}.
 */
public class CompactSet_size_2_SBTest {

    @Test
    public void testSize() {
        // Create an empty CompactSet and verify its size is zero.
        CompactSet<String> set = new CompactSet<>();
        assertEquals("Empty set should have size 0", 0, set.size());

        // Add distinct elements and verify the size increments correctly.
        set.add("alpha");
        assertEquals("Set should have size 1 after adding one element", 1, set.size());

        set.add("beta");
        set.add("gamma");
        assertEquals("Set should have size 3 after adding three distinct elements", 3, set.size());

        // Adding a duplicate element must not change the size.
        boolean addedDuplicate = set.add("alpha");
        assertFalse("Adding a duplicate should return false", addedDuplicate);
        assertEquals("Size should remain 3 after attempting to add a duplicate", 3, set.size());

        // Remove an element and verify the size decreases.
        boolean removed = set.remove("beta");
        assertTrue("Existing element should be removed successfully", removed);
        assertEquals("Size should be 2 after removing one element", 2, set.size());

        // Clear the set and verify size returns to zero.
        set.clear();
        assertEquals("Size should be 0 after clear()", 0, set.size());

        // Verify that size works correctly with a collection constructor.
        CompactSet<Integer> intSet = new CompactSet<>(Collections.singleton(42));
        assertEquals("Set constructed from a collection with one element should have size 1", 1, intSet.size());
    }
}
