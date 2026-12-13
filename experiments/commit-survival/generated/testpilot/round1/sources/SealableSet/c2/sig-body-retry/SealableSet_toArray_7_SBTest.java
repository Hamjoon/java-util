package com.cedarsoftware.util;

import com.cedarsoftware.util.SealableSet;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class SealableSet_toArray_7_SBTest {

    @Test
    public void testToArray() {
        // Arrange: create a SealableSet and populate it
        SealableSet<String> set = new SealableSet<String>();
        set.add("alpha");
        set.add("beta");
        set.add("gamma");

        // Act: obtain the array representation
        Object[] array = set.toArray();

        // Assert: the array contains exactly the same elements (order not guaranteed)
        assertThat("Array length should match set size", array.length, is(set.size()));
        assertThat("Array should contain all set elements", array,
                arrayContainingInAnyOrder("alpha", "beta", "gamma"));

        // Additional sanity check: modifying the returned array must not affect the set
        array[0] = "modified";
        assertFalse("Set should not contain the modified value", set.contains("modified"));
        assertTrue("Set should still contain the original value", set.contains("alpha"));
    }
}
