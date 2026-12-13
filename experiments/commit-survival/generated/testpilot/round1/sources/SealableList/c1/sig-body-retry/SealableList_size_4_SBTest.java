package com.cedarsoftware.util;

import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

/**
 * Tests for {@link SealableList#size()}.
 */
public class SealableList_size_4_SBTest {

    @Test
    public void testSize() {
        // Create an empty SealableList and verify its initial size
        // Use an explicit generic constructor argument because the class
        // does not provide a no‑arg constructor that can be inferred with <>
        SealableList<Integer> list = new SealableList<>(new java.util.ArrayList<>());

        assertEquals("New list should be empty", 0, list.size());

        // Add a few elements and verify the size updates correctly
        list.add(10);
        list.add(20);
        list.add(30);
        assertEquals("List should contain three elements", 3, list.size());

        // Remove an element and verify the size decreases
        list.remove(Integer.valueOf(20));
        assertEquals("List should contain two elements after removal", 2, list.size());

        // Verify size via Hamcrest matcher as an additional style check
        assertThat("Size matches expected value", list.size(), Matchers.is(2));
    }
}
