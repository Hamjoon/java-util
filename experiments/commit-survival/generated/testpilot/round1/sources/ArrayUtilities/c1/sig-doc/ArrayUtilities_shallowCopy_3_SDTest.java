package com.cedarsoftware.util;

import com.cedarsoftware.util.ArrayUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

public class ArrayUtilities_shallowCopy_3_SDTest {

    @Test
    public void testShallowCopy() {
        // 1. Null input should return null
        assertNull("shallowCopy(null) must return null", ArrayUtilities.shallowCopy(null));

        // 2. Normal object array – verify a new array is created with the same element references
        String[] original = new String[] {"alpha", "beta", "gamma"};
        String[] copy = ArrayUtilities.shallowCopy(original);

        assertNotNull("Resulting copy must not be null", copy);
        assertNotSame("Copy must be a different array instance", original, copy);
        assertEquals("Copy must have the same length as the original", original.length, copy.length);
        assertArrayEquals("Copy must contain equal elements", original, copy);
        for (int i = 0; i < original.length; i++) {
            assertSame("Elements must be the same reference (shallow copy)", original[i], copy[i]);
        }

        // 3. Changing the original array reference must not affect the copy
        original[0] = "delta";
        assertEquals("Copy must remain unchanged after original is mutated", "alpha", copy[0]);

        // 4. Verify that the method works with non‑String objects (using a Mockito mock)
        Object mock = Mockito.mock(Object.class);
        Object[] objArray = new Object[] { mock };
        Object[] objCopy = ArrayUtilities.shallowCopy(objArray);
        assertNotNull("Copy of object array must not be null", objCopy);
        assertNotSame("Copy must be a different array instance", objArray, objCopy);
        assertSame("Mock object reference must be preserved in the shallow copy", mock, objCopy[0]);
    }
}
