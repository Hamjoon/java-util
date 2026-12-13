package com.cedarsoftware.util;

import com.cedarsoftware.util.ArrayUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

public class ArrayUtilities_createArray_4_SBTest {

    @Test
    public void testCreateArray() {
        // Test with a non‑empty array of Integers
        Integer[] intArray = ArrayUtilities.createArray(1, 2, 3);
        assertEquals("Length should be 3", 3, intArray.length);
        assertArrayEquals("Elements should match the supplied values",
                new Integer[]{1, 2, 3}, intArray);
        // Verify that the returned array is mutable
        intArray[0] = 99;
        assertEquals("First element should be updated to 99", Integer.valueOf(99), intArray[0]);
        // Verify component type
        assertEquals("Component type should be Integer", Integer.class, intArray.getClass().getComponentType());

        // Test with null elements and mixed values
        String[] strArray = ArrayUtilities.createArray("a", null, "c");
        assertEquals("Length should be 3", 3, strArray.length);
        assertThat("Array should contain the expected elements (including null)",
                strArray, Matchers.arrayContaining("a", null, "c"));
        // Verify component type
        assertEquals("Component type should be String", String.class, strArray.getClass().getComponentType());

        // Test with an empty var‑args call
        Object[] emptyArray = ArrayUtilities.createArray();
        assertEquals("Empty array should have length 0", 0, emptyArray.length);
        assertEquals("Component type of empty array should be Object", Object.class, emptyArray.getClass().getComponentType());
    }
}
