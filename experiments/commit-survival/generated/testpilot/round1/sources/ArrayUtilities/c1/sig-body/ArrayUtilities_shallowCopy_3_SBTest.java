package com.cedarsoftware.util;

import com.cedarsoftware.util.ArrayUtilities;
import org.junit.Test;
import static org.junit.Assert.*;

public class ArrayUtilities_shallowCopy_3_SBTest {

    @Test
    public void testShallowCopy() {
        // 1. Null input should return null
        assertNull("shallowCopy(null) must return null", ArrayUtilities.shallowCopy(null));

        // 2. Normal array – verify a new array instance is returned
        String a = new String("a");
        String b = new String("b");
        String[] original = new String[]{a, b};

        String[] copy = ArrayUtilities.shallowCopy(original);
        assertNotSame("Returned array must be a different instance", original, copy);
        assertEquals("Returned array must have the same length", original.length, copy.length);
        // 3. Elements must be the same references (shallow copy)
        assertSame("Element 0 must be the same reference", original[0], copy[0]);
        assertSame("Element 1 must be the same reference", original[1], copy[1]);

        // 4. Changing the original array reference must not affect the copy
        String c = new String("c");
        original[0] = c;
        assertSame("Copy must retain the original element reference", a, copy[0]);

        // 5. Mutating a mutable element must be visible through the copy (shallow semantics)
        StringBuilder sb = new StringBuilder("x");
        StringBuilder[] mutableOriginal = new StringBuilder[]{sb};
        StringBuilder[] mutableCopy = ArrayUtilities.shallowCopy(mutableOriginal);
        sb.append("y");
        assertEquals("Mutable element changes must be reflected in the copy", "xy", mutableCopy[0].toString());

        // 6. Empty array handling – should return a new empty array, not the same instance
        Integer[] empty = new Integer[0];
        Integer[] emptyCopy = ArrayUtilities.shallowCopy(empty);
        assertNotSame("Empty array copy must be a different instance", empty, emptyCopy);
        assertEquals("Empty array copy must have length 0", 0, emptyCopy.length);
    }
}
