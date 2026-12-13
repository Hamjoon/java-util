package com.cedarsoftware.util;

import com.cedarsoftware.util.CompactSet;
import org.junit.Test;

import java.util.Arrays;

import static org.junit.Assert.*;

public class CompactSet_builder_18_STest {

    @Test
    public void testBuilder() {
        // Build a set with a few elements, including a duplicate, and verify its contents.
        CompactSet.Builder<String> builder = CompactSet.builder();
        // The current CompactSet.Builder API provides an addAll method rather than a single add.
        builder.addAll(Arrays.asList("apple", "banana", "apple")); // duplicate should be ignored
        CompactSet<String> fruitSet = builder.build();

        // The set should contain exactly the two distinct elements.
        assertEquals("Set should contain 2 distinct elements", 2, fruitSet.size());
        assertTrue("Set should contain 'apple'", fruitSet.contains("apple"));
        assertTrue("Set should contain 'banana'", fruitSet.contains("banana"));

        // Verify that an empty builder produces an empty CompactSet.
        CompactSet<Integer> emptySet = CompactSet.<Integer>builder().build();
        assertTrue("Empty builder should produce an empty set", emptySet.isEmpty());

        // CompactSet instances are immutable – attempts to modify them should throw
        // UnsupportedOperationException. This also confirms that the returned object
        // is indeed a Set implementation.
        try {
            fruitSet.add("cherry");
            fail("Expected UnsupportedOperationException when modifying an immutable CompactSet");
        } catch (UnsupportedOperationException expected) {
            // expected behaviour
        }
    }
}
