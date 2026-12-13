package com.cedarsoftware.util;

import com.cedarsoftware.util.CompactCILinkedSet;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Method;
import java.util.Set;

public class CompactCILinkedSet_getNewSet_2_STest {

    @Test
    public void testGetNewSet() throws Exception {
        // Create a CompactCILinkedSet instance and add a few elements
        CompactCILinkedSet<String> original = new CompactCILinkedSet<>();
        original.add("alpha");
        original.add("beta");

        // Access the protected getNewSet() method via reflection
        Method getNewSetMethod = CompactCILinkedSet.class.getDeclaredMethod("getNewSet");
        getNewSetMethod.setAccessible(true);

        // Invoke the method twice to obtain two distinct Set instances
        @SuppressWarnings("unchecked")
        Set<String> set1 = (Set<String>) getNewSetMethod.invoke(original);
        @SuppressWarnings("unchecked")
        Set<String> set2 = (Set<String>) getNewSetMethod.invoke(original);

        // Verify that the returned sets are not null
        assertNotNull("First set should not be null", set1);
        assertNotNull("Second set should not be null", set2);

        // Verify that each set is empty (newly created)
        assertTrue("First set should be empty", set1.isEmpty());
        assertTrue("Second set should be empty", set2.isEmpty());

        // Verify that the two sets are distinct objects
        assertNotSame("Each call should return a new Set instance", set1, set2);

        // Modifying one set must not affect the other
        set1.add("gamma");
        assertEquals("set1 should contain the added element", 1, set1.size());
        assertTrue("set1 should contain 'gamma'", set1.contains("gamma"));
        assertTrue("set2 should remain empty after modifying set1", set2.isEmpty());

        // Ensure that modifications to the returned set do not affect the original CompactCILinkedSet
        set1.add("alpha");
        assertEquals("Original CompactCILinkedSet size should remain unchanged", 2, original.size());
        assertTrue("Original should still contain 'alpha'", original.contains("alpha"));
        assertTrue("Original should still contain 'beta'", original.contains("beta"));
    }
}
