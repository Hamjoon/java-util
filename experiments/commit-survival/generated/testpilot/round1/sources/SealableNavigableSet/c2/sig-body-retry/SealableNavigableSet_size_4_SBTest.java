package com.cedarsoftware.util;

import com.cedarsoftware.util.SealableNavigableSet;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

/**
 * Tests the {@code size()} method of {@link SealableNavigableSet}.
 */
public class SealableNavigableSet_size_4_SBTest {

    @Test
    public void testSize() {
        // Create an empty SealableNavigableSet of Integers
        SealableNavigableSet<Integer> set = new SealableNavigableSet<Integer>();

        // Initially the size should be zero
        assertEquals("Empty set should have size 0", 0, set.size());

        // Add three distinct elements
        assertTrue(set.add(10));
        assertTrue(set.add(20));
        assertTrue(set.add(30));

        // Verify that size reflects the number of distinct elements added
        assertThat("Set should contain three elements", set.size(), Matchers.is(3));

        // Adding a duplicate element must not change the size
        assertFalse("Adding a duplicate should return false", set.add(10));
        assertThat("Size should remain unchanged after duplicate add", set.size(), Matchers.is(3));
    }
}
