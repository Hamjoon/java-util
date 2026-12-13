package com.cedarsoftware.util;

import com.cedarsoftware.util.CompactCIHashSet;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Method;
import java.util.Set;

/**
 * Tests the protected {@code getNewSet()} method of {@link CompactCIHashSet}.
 * The method is accessed via reflection because it is not public.
 */
public class CompactCIHashSet_getNewSet_1_SDTest {

    @Test
    public void testGetNewSet() throws Exception {
        // Create a CompactCIHashSet with a small compact size so we can trigger the
        // internal logic that would normally call getNewSet(). The actual size does not
        // matter for this test – we only need an instance to invoke the method.
        CompactCIHashSet<String> compactSet = new CompactCIHashSet<>();

        // Use reflection to obtain the protected getNewSet() method.
        Method getNewSetMethod = CompactCIHashSet.class.getDeclaredMethod("getNewSet");
        getNewSetMethod.setAccessible(true);

        // Invoke the method – it should return a new, empty Set instance.
        @SuppressWarnings("unchecked")
        Set<String> newSet = (Set<String>) getNewSetMethod.invoke(compactSet);

        // Verify that the returned set is not null.
        assertNotNull("getNewSet() must not return null", newSet);

        // Verify that the returned set is empty.
        assertTrue("The new set must be empty", newSet.isEmpty());

        // Verify that the returned set is a different object from the original CompactCIHashSet.
        assertNotSame("The new set must be a distinct instance", compactSet, newSet);

        // Verify that the returned set is not itself a CompactCIHashSet (it should be a regular Set implementation).
        assertFalse("The new set should not be an instance of CompactCIHashSet",
                newSet instanceof CompactCIHashSet);

        // Verify that we can add elements to the new set without affecting the original CompactCIHashSet.
        newSet.add("alpha");
        newSet.add("beta");
        assertEquals("The new set should contain exactly 2 elements", 2, newSet.size());
        assertFalse("Original CompactCIHashSet should still be empty", compactSet.contains("alpha"));
        assertFalse("Original CompactCIHashSet should still be empty", compactSet.contains("beta"));
    }
}
