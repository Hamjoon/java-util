package com.cedarsoftware.util;

import com.cedarsoftware.util.ArrayUtilities;
import org.junit.Test;
import static org.junit.Assert.*;

public class ArrayUtilities_shallowCopy_3_SBDTest {

    @Test
    public void testShallowCopy() {
        // Verify that a null input returns null
        assertNull("shallowCopy(null) should return null", ArrayUtilities.shallowCopy(null));

        // Prepare a non‑null array containing mutable objects
        StringBuilder sb1 = new StringBuilder("a");
        StringBuilder sb2 = new StringBuilder("b");
        StringBuilder[] original = new StringBuilder[]{ sb1, sb2 };

        // Perform the shallow copy
        StringBuilder[] copy = ArrayUtilities.shallowCopy(original);

        // The returned array must be a different instance
        assertNotSame("The copied array should be a new instance", original, copy);
        // Length must be preserved
        assertEquals("The copied array should have the same length", original.length, copy.length);
        // Elements must be the same (shallow copy)
        assertSame("Element 0 should be the same reference", original[0], copy[0]);
        assertSame("Element 1 should be the same reference", original[1], copy[1]);

        // Mutating an element through the copy must affect the original (shallow semantics)
        copy[0].append("X");
        assertEquals("Mutating element via copy should reflect in original", "aX", original[0].toString());

        // Reassigning an element in the copy must NOT affect the original array
        StringBuilder sb3 = new StringBuilder("c");
        copy[1] = sb3;
        assertNotSame("Reassigned element should not affect original element", original[1], copy[1]);
        assertEquals("Original element should remain unchanged", "b", original[1].toString());
        assertEquals("Copy should contain the newly assigned element", "c", copy[1].toString());
    }
}
