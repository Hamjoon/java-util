package com.cedarsoftware.util;

import com.cedarsoftware.util.ArrayUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

public class ArrayUtilities_shallowCopy_3_SBTest {

    @Test
    public void testShallowCopy() {
        // 1. Verify that a null input returns null.
        Integer[] nullResult = ArrayUtilities.shallowCopy(null);
        assertNull("shallowCopy(null) should return null", nullResult);

        // 2. Verify that a non‑null array is cloned (different instance) but contains equal elements.
        Integer[] original = new Integer[] {1, 2, 3};
        Integer[] copy = ArrayUtilities.shallowCopy(original);
        assertNotSame("The returned array must be a different instance", original, copy);
        assertArrayEquals("The contents of the cloned array must be equal to the original", original, copy);

        // 3. Changing the original array after copying must not affect the copy (shallow copy of the array itself).
        original[0] = 99;
        assertEquals("Original array should reflect the change", Integer.valueOf(99), original[0]);
        assertEquals("Copy must retain the original value at index 0", Integer.valueOf(1), copy[0]);

        // 4. Verify that the copy holds the same element references (shallow copy of elements).
        // Use a mutable holder object to prove that both arrays reference the same object.
        class Holder {
            int value;
            Holder(int v) { this.value = v; }
        }
        Holder h1 = new Holder(10);
        Holder h2 = new Holder(20);
        Holder[] objArray = new Holder[] { h1, h2 };
        Holder[] objCopy = ArrayUtilities.shallowCopy(objArray);
        assertSame("Elements must be the same reference after shallow copy", h1, objCopy[0]);
        assertSame("Elements must be the same reference after shallow copy", h2, objCopy[1]);

        // Mutate the holder through one array and see the effect through the other.
        objCopy[0].value = 999;
        assertEquals("Mutation via copy must be visible via original (shallow copy)", 999, objArray[0].value);
    }
}
