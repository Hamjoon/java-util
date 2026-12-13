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

        // 2. Normal object array – new array instance, same element references
        String[] original = new String[] { "alpha", "beta", "gamma" };
        String[] copy = ArrayUtilities.shallowCopy(original);

        assertNotNull("Resulting copy must not be null", copy);
        assertNotSame("The returned array must be a different instance", original, copy);
        assertArrayEquals("Elements must be equal (by equals())", original, copy);
        // verify that the copy holds the same object references (shallow copy)
        for (int i = 0; i < original.length; i++) {
            assertSame("Element reference must be identical", original[i], copy[i]);
        }

        // 3. Changing the original array's contents must not affect the copy
        original[0] = "delta";
        assertEquals("Copy must retain original element value", "alpha", copy[0]);

        // 4. Use Mockito mocks to prove that references are preserved, not cloned
        Object mockA = Mockito.mock(Object.class);
        Object mockB = Mockito.mock(Object.class);
        Object[] mockArray = new Object[] { mockA, mockB };
        Object[] mockCopy = ArrayUtilities.shallowCopy(mockArray);

        assertNotSame("Mock array copy must be a new array instance", mockArray, mockCopy);
        assertSame("First mock reference must be identical", mockA, mockCopy[0]);
        assertSame("Second mock reference must be identical", mockB, mockCopy[1]);

        // 5. Modifying the original array reference after copying must not affect the copy
        mockArray[0] = null;
        assertNotNull("Copy must still hold the original mock reference", mockCopy[0]);
    }
}
