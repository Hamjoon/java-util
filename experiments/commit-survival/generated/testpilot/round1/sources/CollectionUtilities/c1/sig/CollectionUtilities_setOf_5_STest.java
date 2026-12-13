package com.cedarsoftware.util;

import com.cedarsoftware.util.CollectionUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Set;
import java.util.Collections;
import java.util.ArrayList;

public class CollectionUtilities_setOf_5_STest {

    @Test
    public void testSetOf() {
        // Test normal usage with duplicates and a null element
        String[] items = {"alpha", "beta", "alpha", "gamma", null};
        Set<String> result = CollectionUtilities.setOf(items);

        // The set should contain each distinct element exactly once, including null
        assertEquals("Unexpected number of distinct elements", 4, result.size());
        assertTrue("Missing element 'alpha'", result.contains("alpha"));
        assertTrue("Missing element 'beta'", result.contains("beta"));
        assertTrue("Missing element 'gamma'", result.contains("gamma"));
        assertTrue("Missing null element", result.contains(null));

        // Verify that duplicates are eliminated (frequency of 'alpha' should be 1)
        assertEquals("Duplicate element 'alpha' was not removed",
                1, Collections.frequency(new ArrayList<>(result), "alpha"));

        // Test the var‑args overload with no arguments – should return an empty set
        Set<Integer> empty = CollectionUtilities.setOf();
        assertTrue("Expected an empty set for no arguments", empty.isEmpty());
    }
}
