package com.cedarsoftware.util;

import com.cedarsoftware.util.ArrayUtilities;
import org.junit.Test;
import static org.junit.Assert.*;

public class ArrayUtilities_shallowCopy_3_STest {

    @Test
    public void testShallowCopy() {
        // ----- Test non‑null array -----
        StringBuilder sb1 = new StringBuilder("first");
        StringBuilder sb2 = new StringBuilder("second");
        StringBuilder[] original = new StringBuilder[]{ sb1, sb2 };

        // Perform shallow copy
        StringBuilder[] copy = ArrayUtilities.shallowCopy(original);

        // The returned array must be a new instance, not the same reference
        assertNotNull("Copy should not be null", copy);
        assertNotSame("Copy should be a different array instance", original, copy);

        // Length must be preserved
        assertEquals("Copy should have the same length as original", original.length, copy.length);

        // Elements must be the same *references* (shallow copy)
        assertSame("Element 0 should be the same reference", sb1, copy[0]);
        assertSame("Element 1 should be the same reference", sb2, copy[1]);

        // Changing the reference in the original array must NOT affect the copy
        StringBuilder sb3 = new StringBuilder("third");
        original[0] = sb3;
        assertSame("Copy's element 0 should still refer to the original sb1", sb1, copy[0]);

        // ----- Test null input -----
        String[] nullCopy = ArrayUtilities.shallowCopy((String[]) null);
        assertNull("shallowCopy(null) should return null", nullCopy);
    }
}
