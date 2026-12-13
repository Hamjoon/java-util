package com.cedarsoftware.util;

import com.cedarsoftware.util.ConcurrentSet;
import org.junit.Test;
import static org.junit.Assert.*;

public class ConcurrentSet_contains_6_SBTest {

    @Test
    public void testContains() {
        // Create an empty ConcurrentSet
        ConcurrentSet<String> set = new ConcurrentSet<>();

        // Empty set should not contain any element
        assertFalse(set.contains("foo"));
        assertFalse(set.contains(null));

        // Add a regular element and verify containment
        set.add("foo");
        assertTrue(set.contains("foo"));

        // The set should recognise equal objects, not just the same instance
        String anotherFoo = new String("foo");
        assertTrue(set.contains(anotherFoo));

        // A different element must not be reported as present
        assertFalse(set.contains("bar"));

        // Test null handling – add null and verify it is reported as present
        set.add(null);
        assertTrue(set.contains(null));

        // Remove null and verify it is no longer present
        set.remove(null);
        assertFalse(set.contains(null));

        // Remove the regular element and verify the set is empty again
        set.remove("foo");
        assertFalse(set.contains("foo"));
    }
}
