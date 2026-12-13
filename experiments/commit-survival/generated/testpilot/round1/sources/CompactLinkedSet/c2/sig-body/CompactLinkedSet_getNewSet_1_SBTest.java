package com.cedarsoftware.util;

import com.cedarsoftware.util.CompactLinkedSet;
import org.junit.Test;
import java.lang.reflect.Method;
import java.util.Set;
import java.util.LinkedHashSet;
import static org.junit.Assert.*;

public class CompactLinkedSet_getNewSet_1_SBTest {

    @Test
    public void testGetNewSet() throws Exception {
        // Create a CompactLinkedSet instance (it can be empty)
        CompactLinkedSet<Integer> compactSet = new CompactLinkedSet<>();

        // Use reflection to access the protected getNewSet() method
        Method getNewSetMethod = CompactLinkedSet.class.getDeclaredMethod("getNewSet");
        getNewSetMethod.setAccessible(true);

        // Invoke the method and capture the returned Set
        @SuppressWarnings("unchecked")
        Set<Integer> newSet = (Set<Integer>) getNewSetMethod.invoke(compactSet);

        // Verify that the returned Set is not null and is empty
        assertNotNull("getNewSet() should not return null", newSet);
        assertTrue("The new set should be empty", newSet.isEmpty());

        // Verify that the concrete implementation is a LinkedHashSet
        assertTrue("The new set should be an instance of LinkedHashSet",
                newSet instanceof LinkedHashSet);

        // Verify that the returned Set is a fresh instance (modifying it does not affect another call)
        newSet.add(42);
        assertEquals("The new set should contain the added element", 1, newSet.size());

        // Call getNewSet() again and ensure it returns a different empty set
        @SuppressWarnings("unchecked")
        Set<Integer> anotherSet = (Set<Integer>) getNewSetMethod.invoke(compactSet);
        assertNotSame("Each call to getNewSet() should return a new Set instance", newSet, anotherSet);
        assertTrue("The second set should also be empty", anotherSet.isEmpty());
    }
}
