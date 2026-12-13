package com.cedarsoftware.util;

import com.cedarsoftware.util.ArrayUtilities;
import org.junit.Test;
import static org.junit.Assert.*;

public class ArrayUtilities_getArraySubset_7_STest {

    @Test
    public void testGetArraySubset() {
        // Normal subset extraction
        Integer[] source = {1, 2, 3, 4, 5};
        Integer[] subset = ArrayUtilities.getArraySubset(source, 1, 4);
        assertArrayEquals(new Integer[]{2, 3, 4}, subset);

        // Empty subset (start == end)
        Integer[] empty = ArrayUtilities.getArraySubset(source, 2, 2);
        assertNotNull(empty);
        assertEquals(0, empty.length);

        // Full array extraction
        Integer[] full = ArrayUtilities.getArraySubset(source, 0, source.length);
        assertArrayEquals(source, full);

        // Null input should throw NullPointerException (as per current implementation)
        assertThrows(NullPointerException.class,
                () -> ArrayUtilities.getArraySubset(null, 0, 0));
    }
}
