package com.cedarsoftware.util;

import com.cedarsoftware.util.ArrayUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

public class ArrayUtilities_createArray_4_STest {

    @Test
    public void testCreateArray() {
        // Test with a non‑empty var‑args list
        Integer[] numbers = ArrayUtilities.createArray(10, 20, 30);
        // Verify length
        assertEquals("Array length should match number of supplied elements", 3, numbers.length);
        // Verify contents
        assertArrayEquals("Array contents should be the supplied elements", new Integer[]{10, 20, 30}, numbers);
        // Verify component type is the expected wrapper class
        assertEquals("Component type should be Integer", Integer.class, numbers.getClass().getComponentType());

        // Test with an empty var‑args list
        String[] empty = ArrayUtilities.createArray();
        // Verify length is zero
        assertEquals("Empty array should have length 0", 0, empty.length);
        // The component type of an empty generic array is Object (due to type erasure);
        // we only assert that it is indeed an array class.
        assertTrue("Result should be an array", empty.getClass().isArray());
    }
}
