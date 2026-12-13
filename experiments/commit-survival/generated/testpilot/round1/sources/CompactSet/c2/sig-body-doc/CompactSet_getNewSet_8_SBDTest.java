package com.cedarsoftware.util;

import com.cedarsoftware.util.CompactSet;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.instanceOf;
import java.util.Set;
import java.util.HashSet;

/**
 * Tests the protected {@code getNewSet()} method of {@link CompactSet}.
 * The method is accessed via a concrete subclass that exposes it as a public method.
 */
public class CompactSet_getNewSet_8_SBDTest {

    /**
     * Simple subclass that makes {@code getNewSet()} visible for testing.
     */
    private static class ExposedCompactSet<E> extends CompactSet<E> {
        public ExposedCompactSet() {
            super();
        }

        public Set<E> exposeGetNewSet() {
            return super.getNewSet();
        }
    }

    @Test
    public void testGetNewSet() {
        // Arrange: create an instance of the subclass.
        ExposedCompactSet<String> set = new ExposedCompactSet<>();

        // Act: obtain a fresh set via the protected method.
        Set<String> newSet = set.exposeGetNewSet();

        // Assert: the returned set should be non‑null, empty and a HashSet.
        assertNotNull("getNewSet() must not return null", newSet);
        assertTrue("The new set should be empty", newSet.isEmpty());
        assertThat("The new set should be a HashSet", newSet, instanceOf(HashSet.class));

        // Additional sanity check: modifications to the new set must not affect the original CompactSet.
        newSet.add("test");
        assertEquals("Original CompactSet should still be empty", 0, set.size());
        assertEquals("New set should contain exactly one element", 1, newSet.size());
        assertTrue("New set should contain the added element", newSet.contains("test"));
    }
}
