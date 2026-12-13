package com.cedarsoftware.util;

import com.cedarsoftware.util.ArrayUtilities;
import org.junit.Test;
import static org.junit.Assert.*;

public class ArrayUtilities_shallowCopy_3_SBTest {

    @Test
    public void testShallowCopy() {
        // Verify that a null input returns null
        assertNull("shallowCopy(null) should return null", ArrayUtilities.shallowCopy(null));

        // Prepare a non‑null array
        String[] original = {"alpha", "beta", "gamma"};

        // Perform the shallow copy
        String[] copy = ArrayUtilities.shallowCopy(original);

        // The returned array must be a different instance
        assertNotSame("shallowCopy should return a new array instance", original, copy);

        // The contents must be equal (same order and values)
        assertArrayEquals("shallowCopy should preserve element values", original, copy);

        // Because the copy is shallow, each element reference must be identical
        for (int i = 0; i < original.length; i++) {
            assertSame("Element at index " + i + " should be the same reference in the copy",
                       original[i], copy[i]);
        }
    }
}
