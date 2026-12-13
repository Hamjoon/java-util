package com.cedarsoftware.util;

import com.cedarsoftware.util.CompactSet;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import java.util.Arrays;

/**
 * Tests for {@link CompactSet#toArray()}.
 */
public class CompactSet_toArray_13_SUTest {

    @Test
    public void testToArray() {
        // Arrange: create a set with known elements
        CompactSet<String> set = new CompactSet<>();
        set.add("alpha");
        set.add("beta");
        set.add("gamma");

        // Act: obtain the array representation
        Object[] array = set.toArray();

        // Keep a pristine copy for later comparison
        Object[] originalArray = Arrays.copyOf(array, array.length);

        // Assert: array length matches set size
        assertEquals("Array length should equal set size", set.size(), array.length);

        // Assert: array contains exactly the elements that were added (order not guaranteed)
        assertThat("Array should contain all set elements in any order",
                array, Matchers.arrayContainingInAnyOrder("alpha", "beta", "gamma"));

        // Assert: the returned array is a fresh copy (modifying it does not affect the set)
        array[0] = "delta";
        assertFalse("Modifying the returned array must not affect the set",
                set.contains("delta"));

        // Assert: each call to toArray returns a new array instance
        Object[] secondArray = set.toArray();
        assertNotSame("Each call to toArray should return a new array instance", array, secondArray);
        assertArrayEquals("Both arrays should contain the same elements as originally returned",
                originalArray, secondArray);

        // Additional sanity: after removing an element from the set, the previously obtained array stays unchanged
        set.remove("beta");
        assertEquals("Array length should remain unchanged after set mutation", 3, array.length);
        assertTrue("Previously obtained array should still contain the removed element",
                Arrays.asList(array).contains("beta"));
    }
}
