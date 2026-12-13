package com.cedarsoftware.util;

import com.cedarsoftware.util.CompactCILinkedSet;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

import java.util.Set;
import java.util.LinkedHashSet;

/**
 * Tests the protected {@code getNewSet()} method of {@link CompactCILinkedSet}.
 * The method is accessed via a concrete subclass that exposes it publicly.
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

        // Assert: both sets are distinct objects
        assertNotSame("Each call should return a new Set instance", first, second);

        // Assert: both sets start empty
        assertTrue("First set should be empty initially", first.isEmpty());
        assertTrue("Second set should be empty initially", second.isEmpty());

        // Assert: the concrete implementation is a LinkedHashSet (the expected type for a linked set)
        assertThat("Returned Set should be a LinkedHashSet", first, Matchers.instanceOf(LinkedHashSet.class));

        // Mutate the first set and verify it does not affect the second
        first.add(42);
        assertEquals("First set should contain the added element", 1, first.size());
        assertFalse("Second set must remain unchanged", second.contains(42));
        assertTrue("Second set should still be empty", second.isEmpty());
    }
}
