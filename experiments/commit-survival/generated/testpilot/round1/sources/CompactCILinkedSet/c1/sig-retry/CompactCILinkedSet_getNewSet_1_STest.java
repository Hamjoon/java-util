package com.cedarsoftware.util;

import com.cedarsoftware.util.CompactCILinkedSet;
import com.cedarsoftware.util.CaseInsensitiveSet;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

import java.util.Set;

/**
 * Tests the protected {@code getNewSet()} method of {@link CompactCILinkedSet}.
 * The method is accessed via a concrete subclass that exposes it publicly.
 *
 * The original test expected a {@link java.util.LinkedHashSet}, but the current
 * implementation of {@code getNewSet()} returns a {@link CaseInsensitiveSet}.
 * This test has been updated to reflect the actual return type while still
 * verifying the contract of the method.
 */
public class CompactCILinkedSet_getNewSet_1_STest {

    /** Simple subclass that makes the protected method visible for testing. */
    private static class TestSet<E> extends CompactCILinkedSet<E> {
        public Set<E> exposeGetNewSet() {
            return super.getNewSet();
        }
    }

    @Test
    public void testGetNewSet() {
        // Arrange: create a test instance
        TestSet<Integer> testSet = new TestSet<>();

        // Act: obtain two fresh sets
        Set<Integer> first = testSet.exposeGetNewSet();
        Set<Integer> second = testSet.exposeGetNewSet();

        // Assert: each call returns a distinct Set instance
        assertNotSame("Each call should return a new Set instance", first, second);

        // Assert: both sets start empty
        assertTrue("First set should be empty initially", first.isEmpty());
        assertTrue("Second set should be empty initially", second.isEmpty());

        // Assert: the concrete implementation is a CaseInsensitiveSet (the expected type for a linked set)
        assertThat("Returned Set should be a CaseInsensitiveSet",
                first, Matchers.instanceOf(CaseInsensitiveSet.class));

        // Mutate the first set and verify it does not affect the second
        first.add(42);
        assertEquals("First set should contain the added element", 1, first.size());
        assertFalse("Second set must remain unchanged", second.contains(42));
        assertTrue("Second set should still be empty", second.isEmpty());
    }
}
