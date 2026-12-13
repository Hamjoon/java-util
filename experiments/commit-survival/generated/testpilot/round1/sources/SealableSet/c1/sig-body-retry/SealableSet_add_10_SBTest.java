package com.cedarsoftware.util;

import com.cedarsoftware.util.SealableSet;
import org.junit.Test;

import java.util.HashSet;

import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

/**
 * Tests the {@code add(T)} method of {@link SealableSet}.
 */
public class SealableSet_add_10_SBTest {

    @Test
    public void testAdd() {
        // Create a fresh SealableSet backed by a regular HashSet and verify normal add behaviour.
        SealableSet<Integer> set = new SealableSet<>(new HashSet<Integer>());
        assertTrue("First insertion of 1 should return true", set.add(1));
        assertFalse("Second insertion of the same element should return false", set.add(1));

        // Verify that the set contains the element.
        assertTrue("Set should contain the element 1", set.contains(1));

        // Seal the set and verify that further modifications are prohibited.
        set.seal(); // SealableSet provides a seal() method

        try {
            set.add(2);
            fail("Adding an element to a sealed set should throw IllegalStateException");
        } catch (IllegalStateException expected) {
            // Expected path – the set is sealed.
            assertThat("Exception message should mention sealing",
                    expected.getMessage(), Matchers.containsString("sealed"));
        }

        // Ensure that the original element is still present after sealing.
        assertTrue("Element 1 should still be present after sealing", set.contains(1));
    }
}
