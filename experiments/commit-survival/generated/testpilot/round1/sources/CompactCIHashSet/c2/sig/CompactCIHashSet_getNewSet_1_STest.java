package com.cedarsoftware.util;

import com.cedarsoftware.util.CompactCIHashSet;
import org.junit.Test;

import java.lang.reflect.Method;
import java.util.Set;

import static org.junit.Assert.*;

public class CompactCIHashSet_getNewSet_1_STest {

    @Test
    public void testGetNewSet() throws Exception {
        // Arrange: create a CompactCIHashSet with a few elements
        CompactCIHashSet<String> original = new CompactCIHashSet<>();
        original.add("alpha");
        original.add("beta");

        // Act: obtain the protected getNewSet() method via reflection
        Method getNewSetMethod = CompactCIHashSet.class.getDeclaredMethod("getNewSet");
        getNewSetMethod.setAccessible(true);

        @SuppressWarnings("unchecked")
        Set<String> newSet1 = (Set<String>) getNewSetMethod.invoke(original);
        @SuppressWarnings("unchecked")
        Set<String> newSet2 = (Set<String>) getNewSetMethod.invoke(original);

        // Assert: the returned sets are non‑null, empty, and distinct objects
        assertNotNull("First new set should not be null", newSet1);
        assertNotNull("Second new set should not be null", newSet2);
        assertTrue("First new set should be empty", newSet1.isEmpty());
        assertTrue("Second new set should be empty", newSet2.isEmpty());
        assertNotSame("Each call should return a different Set instance", newSet1, newSet2);

        // Adding an element to the new set must not affect the original CompactCIHashSet
        newSet1.add("gamma");
        assertEquals("Original set size should remain unchanged", 2, original.size());
        assertFalse("Original set should not contain the element added to the new set",
                original.contains("gamma"));
    }
}
