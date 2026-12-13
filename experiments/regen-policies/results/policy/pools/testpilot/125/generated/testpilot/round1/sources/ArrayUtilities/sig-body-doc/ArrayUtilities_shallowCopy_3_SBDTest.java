package com.cedarsoftware.util;

import com.cedarsoftware.util.ArrayUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

public class ArrayUtilities_shallowCopy_3_SBDTest {

    @Test
    public void testShallowCopy() {
        // 1. Null input should return null
        assertNull("shallowCopy(null) must return null", ArrayUtilities.shallowCopy(null));

        // 2. Normal array copy – new array instance, same contents
        String[] original = {"alpha", "beta", "gamma"};
        String[] copy = ArrayUtilities.shallowCopy(original);

        // The returned array must be a different object
        assertNotSame("Returned array must be a new instance", original, copy);
        // Length and element values must match
        assertArrayEquals("Elements must be equal after shallow copy", original, copy);

        // 3. Changing the original after copy must not affect the copy (array is cloned)
        original[0] = "delta";
        assertEquals("Copy must retain original value at index 0", "alpha", copy[0]);

        // 4. Shallow semantics – the elements themselves are not cloned
        Object shared = new Object();
        Object[] objArray = {shared, "string"};
        Object[] objCopy = ArrayUtilities.shallowCopy(objArray);
        // The element references must be identical
        assertSame("Element references must be identical (shallow copy)", shared, objCopy[0]);
        // The array container must be distinct
        assertNotSame("Array container must be a new instance", objArray, objCopy);
    }
}
