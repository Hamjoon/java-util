package com.cedarsoftware.util;

import com.cedarsoftware.util.ArrayUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class ArrayUtilities_shallowCopy_3_SUTest {

    @Test
    public void testShallowCopy() {
        // ----- Scenario 1: non‑empty array with mutable objects -----
        StringBuilder sb1 = new StringBuilder("a");
        StringBuilder sb2 = new StringBuilder("b");
        StringBuilder sb3 = new StringBuilder("c");
        StringBuilder[] original = new StringBuilder[]{ sb1, sb2, sb3 };

        // Perform shallow copy
        StringBuilder[] copy = ArrayUtilities.shallowCopy(original);

        // The returned array must be a different instance
        assertNotSame("shallowCopy should return a new array instance", original, copy);
        // Length must be preserved
        assertEquals("shallowCopy should preserve array length", original.length, copy.length);
        // Elements must be the same *references* (shallow copy)
        for (int i = 0; i < original.length; i++) {
            assertSame("Element at index " + i + " should be the same reference", original[i], copy[i]);
        }

        // Mutating an element through the original should be visible via the copy
        sb1.append("-modified");
        assertEquals("Modification through original should be reflected in copy",
                "a-modified", copy[0].toString());

        // Replacing an element in the copy must not affect the original array's slot
        StringBuilder sbNew = new StringBuilder("new");
        copy[1] = sbNew;
        assertSame("Original array's element at index 1 should remain unchanged",
                sb2, original[1]);
        assertSame("Copy's element at index 1 should now be the new instance",
                sbNew, copy[1]);

        // ----- Scenario 2: empty array -----
        Integer[] empty = new Integer[0];
        Integer[] emptyCopy = ArrayUtilities.shallowCopy(empty);
        assertNotSame("shallowCopy of empty array should return a new instance", empty, emptyCopy);
        assertEquals("shallowCopy of empty array should have length 0", 0, emptyCopy.length);
    }
}
