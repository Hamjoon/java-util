package com.cedarsoftware.util;

import com.cedarsoftware.util.CompactLinkedSet;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Set;

/**
 * Tests the protected {@code getNewSet()} method of {@link CompactLinkedSet}.
 * The test verifies that a fresh, empty, mutable Set is returned and that it
 * is independent from the original CompactLinkedSet instance.
 */
public class CompactLinkedSet_getNewSet_1_STest {

    @Test
    public void testGetNewSet() {
        // Arrange: create a CompactLinkedSet with a couple of elements
        CompactLinkedSet<String> original = new CompactLinkedSet<>();
        original.add("alpha");
        original.add("beta");

        // Act: obtain a new Set via the protected method (accessible because
        // this test class is in the same package)
        Set<String> newSet = original.getNewSet();

        // Assert: the returned Set is not null, empty and a different instance
        assertNotNull("The new set should not be null", newSet);
        assertTrue("The new set should be empty", newSet.isEmpty());
        assertNotSame("The new set should be a different instance from the original", original, newSet);

        // Mutate the new set and verify it does not affect the original set
        newSet.add("gamma");
        assertEquals("Original set size should remain unchanged", 2, original.size());
        assertTrue("Original set should still contain 'alpha'", original.contains("alpha"));
        assertTrue("Original set should still contain 'beta'", original.contains("beta"));
        assertFalse("Original set should not contain 'gamma'", original.contains("gamma"));

        // Verify the new set reflects the mutation
        assertEquals("New set should contain exactly one element", 1, newSet.size());
        assertTrue("New set should contain 'gamma'", newSet.contains("gamma"));
    }
}
