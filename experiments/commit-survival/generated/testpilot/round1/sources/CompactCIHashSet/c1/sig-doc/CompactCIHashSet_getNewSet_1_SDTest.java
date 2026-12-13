package com.cedarsoftware.util;

import com.cedarsoftware.util.CompactCIHashSet;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

/**
 * Tests the protected {@code getNewSet()} method of {@link CompactCIHashSet}.
 * The test class resides in the same package, therefore it can invoke the
 * protected method directly.
 */
public class CompactCIHashSet_getNewSet_1_SDTest {

    @Test
    public void testGetNewSet() {
        // Create a CompactCIHashSet instance (empty, default compact size)
        CompactCIHashSet<String> ciSet = new CompactCIHashSet<>();

        // Invoke the protected method – it is visible because this test class
        // is in the same package.
        java.util.Set<String> firstNewSet = ciSet.getNewSet();

        // The returned set must be non‑null and empty.
        assertNotNull("getNewSet() should never return null", firstNewSet);
        assertThat("The new set must be empty", firstNewSet, Matchers.empty());

        // The returned set should be a fresh instance, not the same object as the
        // original CompactCIHashSet (which implements Set itself).
        assertNotSame("getNewSet() must return a new Set instance", ciSet, firstNewSet);

        // The concrete type used by CompactCIHashSet for the “large” set is a
        // regular java.util.HashSet.  This is an implementation detail, but
        // asserting it makes the test stricter and documents the expected
        // behaviour.
        assertTrue("Expected a HashSet implementation",
                firstNewSet instanceof java.util.HashSet);

        // Calling getNewSet() a second time must produce a different object.
        java.util.Set<String> secondNewSet = ciSet.getNewSet();
        assertNotSame("Each call to getNewSet() must return a distinct Set",
                firstNewSet, secondNewSet);
        assertThat("Second new set must also be empty", secondNewSet, Matchers.empty());
    }
}
