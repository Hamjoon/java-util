package com.cedarsoftware.util;

import com.cedarsoftware.util.ArrayUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

public class ArrayUtilities_shallowCopy_3_STest {

    @Test
    public void testShallowCopy() {
        // Prepare a non‑null array with distinct object references
        String[] original = new String[] { "alpha", new String("beta"), "gamma" };

        // Perform the shallow copy
        String[] copy = ArrayUtilities.shallowCopy(original);

        // The copy must be a different array instance
        assertNotSame("shallowCopy should return a new array instance", original, copy);
        // Length must be preserved
        assertEquals("shallowCopy should preserve array length", original.length, copy.length);
        // Each element must be the same reference (shallow copy)
        for (int i = 0; i < original.length; i++) {
            assertSame("Element at index " + i + " should be the same reference", original[i], copy[i]);
        }

        // Changing the original array's element reference must NOT affect the copy
        original[0] = "delta";
        assertEquals("Copy's element at index 0 should remain unchanged after original is modified",
                     "alpha", copy[0]);

        // Verify that a null input yields a null result
        assertNull("shallowCopy(null) should return null", ArrayUtilities.shallowCopy(null));
    }
}
