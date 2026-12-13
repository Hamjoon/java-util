package com.cedarsoftware.util;

import com.cedarsoftware.util.ArrayUtilities;
import org.junit.Test;
import static org.junit.Assert.*;

public class ArrayUtilities_shallowCopy_3_STest {

    /** Simple holder class used to verify reference identity after copying. */
    private static class Dummy {
        final int id;
        Dummy(int id) { this.id = id; }
    }

    @Test
    public void testShallowCopy() {
        // ----- Test non‑null array -----
        Dummy a = new Dummy(1);
        Dummy b = new Dummy(2);
        Dummy c = new Dummy(3);
        Dummy[] original = new Dummy[] { a, b, c };

        Dummy[] copy = ArrayUtilities.shallowCopy(original);

        // The copy must be a different array instance
        assertNotSame("shallowCopy should return a new array instance", original, copy);
        // Length must be preserved
        assertEquals("shallowCopy should preserve array length", original.length, copy.length);
        // Each element must be the same reference (shallow copy)
        for (int i = 0; i < original.length; i++) {
            assertSame("Element at index " + i + " should be the same reference", original[i], copy[i]);
        }

        // ----- Test null input -----
        Dummy[] nullCopy = ArrayUtilities.shallowCopy(null);
        assertNull("shallowCopy(null) should return null", nullCopy);
    }
}
