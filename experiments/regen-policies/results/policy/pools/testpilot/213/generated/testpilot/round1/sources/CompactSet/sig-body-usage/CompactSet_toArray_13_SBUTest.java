package com.cedarsoftware.util;

import com.cedarsoftware.util.CompactSet;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class CompactSet_toArray_13_SBUTest {

    @Test
    public void testToArray() {
        // Arrange: create a CompactSet and populate it
        CompactSet<String> set = new CompactSet<>();
        set.add("alpha");
        set.add("beta");
        set.add("gamma");

        // Act: obtain the array representation
        Object[] array = set.toArray();

        // Assert: array length matches set size
        assertEquals("Array length should match set size", set.size(), array.length);

        // Assert: array contains exactly the elements added (order not guaranteed)
        assertThat("Array should contain all set elements", array,
                arrayContainingInAnyOrder("alpha", "beta", "gamma"));

        // Assert: each call returns a new array instance
        Object[] secondArray = set.toArray();
        assertNotSame("Subsequent calls should return distinct array instances", array, secondArray);

        // Assert: modifying the returned array does not affect the set
        array[0] = "modified";
        assertFalse("Set should not contain the modified value", set.contains("modified"));
        // original elements must still be present
        assertTrue(set.contains("alpha"));
        assertTrue(set.contains("beta"));
        assertTrue(set.contains("gamma"));
    }
}
