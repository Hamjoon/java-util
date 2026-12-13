package com.cedarsoftware.util;

import com.cedarsoftware.util.CompactSet;
import org.junit.Test;
import static org.junit.Assert.*;

public class CompactSet_remove_5_SBTest {

    @Test
    public void testRemove() {
        // Create an empty CompactSet
        CompactSet<String> set = new CompactSet<>();

        // Removing from an empty set should return false
        assertFalse(set.remove("nonexistent"));

        // Populate the set
        set.add("alpha");
        set.add("beta");
        set.add("gamma");

        // Remove an existing element – should return true
        assertTrue(set.remove("beta"));
        // The element must no longer be present
        assertFalse(set.contains("beta"));
        // Removing the same element again should now return false
        assertFalse(set.remove("beta"));

        // Attempt to remove an element that was never added – should return false
        assertFalse(set.remove("delta"));

        // Verify behavior with null (CompactSet permits null keys)
        set.add(null);
        assertTrue(set.remove(null));
        assertFalse(set.contains(null));
        // Subsequent removal of null should be false
        assertFalse(set.remove(null));
    }
}
