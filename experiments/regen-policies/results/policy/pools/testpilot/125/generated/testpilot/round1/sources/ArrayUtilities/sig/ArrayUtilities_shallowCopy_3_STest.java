package com.cedarsoftware.util;

import com.cedarsoftware.util.ArrayUtilities;
import org.junit.Test;
import static org.junit.Assert.*;

public class ArrayUtilities_shallowCopy_3_STest {

    /** Simple mutable holder used to verify that the copy is shallow (same object references). */
    private static class Dummy {
        int value;
        Dummy(int value) { this.value = value; }
    }

    @Test
    public void testShallowCopy() {
        // 1. Null input should return null.
        assertNull("shallowCopy(null) must return null", ArrayUtilities.shallowCopy(null));

        // 2. Normal array – verify a new array instance is returned with identical element references.
        Dummy[] original = new Dummy[] { new Dummy(1), new Dummy(2), null };
        Dummy[] copy = ArrayUtilities.shallowCopy(original);

        // The returned array must be a different object.
        assertNotSame("Returned array must not be the same instance as the source", original, copy);
        // Length must be preserved.
        assertEquals("Returned array must have the same length as the source", original.length, copy.length);
        // Each element must be the exact same reference (shallow copy).
        for (int i = 0; i < original.length; i++) {
            assertSame("Element at index " + i + " must be the same reference", original[i], copy[i]);
        }

        // 3. Changing a mutable field in an element of the original must be visible through the copy.
        original[0].value = 99;
        assertEquals("Shallow copy must reflect changes made to the original element", 99, copy[0].value);

        // 4. Empty array – should still produce a new (non‑null) array of length 0.
        Dummy[] empty = new Dummy[0];
        Dummy[] emptyCopy = ArrayUtilities.shallowCopy(empty);
        assertNotSame("Empty array copy must be a new instance", empty, emptyCopy);
        assertEquals("Empty array copy must have length 0", 0, emptyCopy.length);
    }
}
