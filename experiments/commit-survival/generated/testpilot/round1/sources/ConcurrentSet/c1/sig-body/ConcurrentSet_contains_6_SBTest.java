package com.cedarsoftware.util;

import com.cedarsoftware.util.ConcurrentSet;
import org.junit.Test;
import static org.junit.Assert.*;

public class ConcurrentSet_contains_6_SBTest {

    @Test
    public void testContains() {
        // Create an empty set and verify that it does not contain any element
        ConcurrentSet<Integer> set = new ConcurrentSet<>();
        assertFalse("Empty set should not contain 1", set.contains(1));

        // Add an element and verify that contains returns true for the same instance
        set.add(1);
        assertTrue("Set should contain the added element 1", set.contains(1));

        // Add a distinct instance that is equal to an existing value
        Integer a = new Integer(2);
        Integer b = new Integer(2); // a.equals(b) == true, but a != b
        set.add(a);
        assertTrue("Set should contain an equal but different instance (2)", set.contains(b));

        // Verify that a value not added is reported as absent
        assertFalse("Set should not contain 3", set.contains(3));

        // Verify that calling contains with null does not throw and returns false
        try {
            boolean containsNull = set.contains(null);
            assertFalse("Set should not contain null", containsNull);
        } catch (Exception e) {
            fail("contains(null) should not throw an exception, but threw: " + e);
        }
    }
}
