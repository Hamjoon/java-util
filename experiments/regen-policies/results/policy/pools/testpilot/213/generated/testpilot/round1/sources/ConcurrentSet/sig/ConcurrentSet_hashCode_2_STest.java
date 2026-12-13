package com.cedarsoftware.util;

import com.cedarsoftware.util.ConcurrentSet;
import org.junit.Test;
import static org.junit.Assert.*;

import java.util.HashSet;
import java.util.Set;

public class ConcurrentSet_hashCode_2_STest {

    @Test
    public void testHashCode() {
        // Empty set should have hash code 0 (sum of no elements)
        ConcurrentSet<String> set = new ConcurrentSet<>();
        assertEquals(0, set.hashCode());

        // Add several distinct elements
        set.add("alpha");
        set.add("beta");
        set.add("gamma");

        // Expected hash code is the sum of the element hash codes, per Set contract
        int expected = "alpha".hashCode() + "beta".hashCode() + "gamma".hashCode();
        assertEquals(expected, set.hashCode());

        // Remove an element and verify the hash code updates accordingly
        set.remove("beta");
        expected = "alpha".hashCode() + "gamma".hashCode();
        assertEquals(expected, set.hashCode());

        // Adding a duplicate element must not affect the hash code
        set.add("alpha");
        assertEquals(expected, set.hashCode());

        // Verify consistency with a regular HashSet containing the same elements
        Set<String> reference = new HashSet<>();
        reference.add("alpha");
        reference.add("gamma");
        assertEquals(reference.hashCode(), set.hashCode());
    }
}
