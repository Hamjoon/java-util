package com.cedarsoftware.util;

import com.cedarsoftware.util.CollectionUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

public class CollectionUtilities_setOf_5_STest {

    @Test
    public void testSetOf() {
        // Prepare an array with duplicate and distinct values
        String[] items = new String[] { "alpha", "beta", "gamma", "alpha", null, "beta" };

        // Call the method under test
        java.util.Set<String> result = CollectionUtilities.setOf(items);

        // The result must be non‑null
        assertNotNull("Resulting set should not be null", result);

        // The set should contain exactly the distinct non‑null elements plus the null (if supported)
        // Since Set permits a single null element, we expect one null entry.
        // Expected distinct values: "alpha", "beta", "gamma", null
        assertEquals("Set should contain 4 distinct elements (including null)", 4, result.size());

        // Verify that each expected element is present
        assertTrue("Set should contain \"alpha\"", result.contains("alpha"));
        assertTrue("Set should contain \"beta\"", result.contains("beta"));
        assertTrue("Set should contain \"gamma\"", result.contains("gamma"));
        assertTrue("Set should contain null", result.contains(null));

        // Verify that duplicates are eliminated
        // Adding a duplicate should not change the set size
        boolean added = result.add("alpha");
        assertFalse("Adding a duplicate element should return false", added);
        assertEquals("Set size should remain unchanged after adding duplicate", 4, result.size());

        // Use Hamcrest matcher to assert that the set contains exactly the expected items (order‑independent)
        assertThat(result, Matchers.containsInAnyOrder("alpha", "beta", "gamma", null));
    }
}
