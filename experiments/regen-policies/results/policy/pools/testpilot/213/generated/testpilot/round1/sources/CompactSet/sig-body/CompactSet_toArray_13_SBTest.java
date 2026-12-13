package com.cedarsoftware.util;

import com.cedarsoftware.util.CompactSet;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

/**
 * Tests the {@link CompactSet#toArray()} implementation.
 */
public class CompactSet_toArray_13_SBTest {

    @Test
    public void testToArray() {
        // Arrange: create a CompactSet and populate it with known elements
        CompactSet<String> set = new CompactSet<>();
        set.add("alpha");
        set.add("beta");
        set.add("gamma");

        // Act: retrieve the array representation
        Object[] array = set.toArray();

        // Assert: the array length must match the set size
        assertEquals("Array length should equal set size", set.size(), array.length);

        // Assert: the array must contain exactly the elements that were added,
        // regardless of order (the underlying map does not guarantee ordering)
        assertThat("Array should contain all set elements in any order",
                array, Matchers.arrayContainingInAnyOrder("alpha", "beta", "gamma"));

        // Additional sanity check: the returned array should be a new instance,
        // not the internal storage of the set.
        array[0] = "modified";
        assertFalse("Modifying the returned array must not affect the set",
                set.contains("modified"));
    }
}
