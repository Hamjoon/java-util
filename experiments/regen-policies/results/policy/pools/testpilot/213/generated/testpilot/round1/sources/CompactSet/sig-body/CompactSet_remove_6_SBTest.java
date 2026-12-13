package com.cedarsoftware.util;

import com.cedarsoftware.util.CompactSet;
import org.junit.Test;
import static org.junit.Assert.*;

public class CompactSet_remove_6_SBTest {

    @Test
    public void testRemove() {
        // Create a CompactSet and populate it
        CompactSet<String> set = new CompactSet<>();
        set.add("alpha");
        set.add("beta");

        // Removing an existing element should return true and the element should no longer be present
        boolean removedExisting = set.remove("alpha");
        assertTrue("Removing an existing element must return true", removedExisting);
        assertFalse("Set should no longer contain the removed element", set.contains("alpha"));

        // Removing a non‑existent element should return false and not affect the set
        boolean removedNonExisting = set.remove("gamma");
        assertFalse("Removing a non‑existent element must return false", removedNonExisting);
        assertTrue("Set should still contain other elements", set.contains("beta"));

        // Removing null when it is not present should return false
        boolean removedNullAbsent = set.remove(null);
        assertFalse("Removing null when absent must return false", removedNullAbsent);

        // Add null, verify removal works and returns true
        set.add(null);
        assertTrue("Set should contain null after adding it", set.contains(null));
        boolean removedNullPresent = set.remove(null);
        assertTrue("Removing null when present must return true", removedNullPresent);
        assertFalse("Set should no longer contain null after removal", set.contains(null));
    }
}
