package com.cedarsoftware.util;

import com.cedarsoftware.util.CompactSet;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

import java.util.Set;
import java.util.HashSet;
import java.util.Arrays;

/**
 * Tests the protected {@code getNewSet(int)} method of {@link CompactSet}.
 * The method is accessed via a concrete subclass that exposes it publicly.
 */
public class CompactSet_getNewSet_9_STest {

    @Test
    public void testGetNewSet() {
        // A concrete subclass that makes the protected method visible for testing.
        class TestCompactSet extends CompactSet<Integer> {
            public Set<Integer> exposeGetNewSet(int size) {
                return super.getNewSet(size);
            }
        }

        TestCompactSet testSet = new TestCompactSet();

        // 1. Request a set with size 0 – should be a non‑null, empty Set.
        Set<Integer> emptySet = testSet.exposeGetNewSet(0);
        assertNotNull("Returned set must not be null", emptySet);
        assertTrue("Returned set should be empty", emptySet.isEmpty());

        // 2. Request a set with a positive size – should be a HashSet (the typical
        //    implementation used by CompactSet for larger capacities) and empty.
        Set<Integer> sizedSet = testSet.exposeGetNewSet(5);
        assertNotNull("Returned set must not be null", sizedSet);
        assertTrue("Returned set should be empty", sizedSet.isEmpty());
        assertThat("Returned set should be a HashSet", sizedSet, Matchers.instanceOf(HashSet.class));

        // 3. Verify that the returned Set behaves like a normal mutable Set.
        sizedSet.add(1);
        sizedSet.add(2);
        assertEquals("Set should contain two elements after adds", 2, sizedSet.size());
        assertTrue("Set should contain the added elements", sizedSet.containsAll(Arrays.asList(1, 2)));

        // 4. Edge case – negative size. The contract of getNewSet is not documented for
        //    negative values; the implementation may either treat it as zero or throw.
        //    The test accepts either behaviour but ensures no unexpected exception type.
        try {
            Set<Integer> negativeSet = testSet.exposeGetNewSet(-1);
            assertNotNull("Even for negative size a non‑null Set should be returned", negativeSet);
            assertTrue("Set returned for negative size should be empty", negativeSet.isEmpty());
        } catch (Exception e) {
            // If an exception is thrown, it should be an IllegalArgumentException (or a subclass).
            assertTrue("Exception for negative size should be IllegalArgumentException",
                    e instanceof IllegalArgumentException);
        }
    }
}
