package com.cedarsoftware.util;

import com.cedarsoftware.util.CaseInsensitiveSet;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Arrays;
import java.util.Collections;

public class CaseInsensitiveSet_removeAll_14_SBUTest {

    @Test
    public void testRemoveAll() {
        // Create a case‑insensitive set and populate it with mixed‑case values
        CaseInsensitiveSet<String> set = new CaseInsensitiveSet<>();
        set.addAll(Arrays.asList("One", "Two", "Three"));

        // Remove a mixture of lower‑case and upper‑case strings that are present
        boolean modified = set.removeAll(Arrays.asList("one", "THREE"));
        assertTrue("removeAll should report modification when elements are removed", modified);
        assertEquals("Set should contain only the element that was not removed", 1, set.size());
        assertTrue("Remaining element should be 'Two'", set.contains("Two"));
        assertFalse("Removed element 'One' should no longer be present", set.contains("One"));
        assertFalse("Removed element 'Three' should no longer be present", set.contains("Three"));

        // Attempt to remove elements that are not present
        boolean modified2 = set.removeAll(Arrays.asList("four", "FIVE"));
        assertFalse("removeAll should report no modification when nothing is removed", modified2);
        assertEquals("Set size should remain unchanged after a no‑op removal", 1, set.size());
        assertTrue("Existing element should still be present", set.contains("Two"));

        // Removing with an empty collection should also report no modification
        boolean modified3 = set.removeAll(Collections.emptyList());
        assertFalse("removeAll on an empty collection should report no modification", modified3);
        assertEquals("Set size should stay the same after removing an empty collection", 1, set.size());
    }
}
