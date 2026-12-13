package com.cedarsoftware.util;

import com.cedarsoftware.util.CaseInsensitiveSet;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Arrays;
import java.util.Collection;

public class CaseInsensitiveSet_removeAll_14_SDUTest {

    @Test
    public void testRemoveAll() {
        // Create a case‑insensitive set and populate it with mixed‑case strings
        CaseInsensitiveSet<String> set = new CaseInsensitiveSet<>();
        set.addAll(Arrays.asList("One", "Two", "Three"));

        // Remove using a collection that contains the same values in different case
        Collection<String> toRemove = Arrays.asList("one", "THREE");
        boolean changed = set.removeAll(toRemove);

        // The set should report that it changed and only "Two" should remain
        assertTrue("removeAll should return true when elements are removed", changed);
        assertEquals("Set should contain exactly one element after removal", 1, set.size());
        assertTrue("Set should still contain \"Two\"", set.contains("Two"));
        assertFalse("Set should no longer contain \"One\"", set.contains("One"));
        assertFalse("Set should no longer contain \"Three\"", set.contains("Three"));

        // Attempt to remove an element that is not present – should return false and leave set unchanged
        boolean unchanged = set.removeAll(Arrays.asList("four"));
        assertFalse("removeAll should return false when no elements are removed", unchanged);
        assertEquals("Set size should remain unchanged after a no‑op removal", 1, set.size());

        // Verify that passing a null collection throws NullPointerException
        try {
            set.removeAll(null);
            fail("Expected NullPointerException when collection argument is null");
        } catch (NullPointerException expected) {
            // expected exception
        }
    }
}
