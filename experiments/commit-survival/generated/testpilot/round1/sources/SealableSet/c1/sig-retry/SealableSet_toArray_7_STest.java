package com.cedarsoftware.util;

import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

/**
 * Tests for {@link SealableSet#toArray()}.
 */
public class SealableSet_toArray_7_STest {

    @Test
    public void testToArray() {
        // Arrange: create a SealableSet and populate it
        // SealableSet in this project is a raw type (non‑generic), so we use the raw form.
        SealableSet set = new SealableSet();
        set.add("alpha");
        set.add("beta");
        set.add("gamma");

        // Act: obtain the array representation
        Object[] array = set.toArray();

        // Assert: array length matches set size
        assertEquals("Array length should match set size", set.size(), array.length);

        // Assert: array contains exactly the same elements (order is not guaranteed)
        assertThat("Array should contain all set elements",
                array, Matchers.arrayContainingInAnyOrder("alpha", "beta", "gamma"));

        // Modify the returned array and verify it does NOT affect the original set
        array[0] = "delta";
        assertTrue("Original set should still contain 'alpha' after array mutation",
                set.contains("alpha"));
        assertFalse("Original set should not contain the mutated value 'delta'",
                set.contains("delta"));

        // The current version of SealableSet does not expose a public seal() method.
        // Therefore we only verify that toArray continues to work after normal usage.
        Object[] laterArray = set.toArray();
        assertEquals("Later array length should still match set size", set.size(), laterArray.length);
        assertThat("Later array should still contain all original elements",
                laterArray, Matchers.arrayContainingInAnyOrder("alpha", "beta", "gamma"));
    }
}
