package com.cedarsoftware.util;

import com.cedarsoftware.util.ArrayUtilities;
import org.junit.Test;
import static org.junit.Assert.*;

public class ArrayUtilities_isEmpty_1_SDUTest {

    @Test
    public void testIsEmpty() {
        // null is considered empty
        assertTrue("null should be empty", ArrayUtilities.isEmpty(null));

        // Empty primitive arrays
        assertTrue("int[0] should be empty", ArrayUtilities.isEmpty(new int[0]));
        assertTrue("boolean[0] should be empty", ArrayUtilities.isEmpty(new boolean[0]));
        assertTrue("double[0] should be empty", ArrayUtilities.isEmpty(new double[0]));

        // Empty object arrays
        assertTrue("Object[0] should be empty", ArrayUtilities.isEmpty(new Object[0]));
        assertTrue("String[0] should be empty", ArrayUtilities.isEmpty(new String[0]));

        // Non‑empty primitive arrays
        assertFalse("int[1] should not be empty", ArrayUtilities.isEmpty(new int[]{1}));
        assertFalse("boolean[1] should not be empty", ArrayUtilities.isEmpty(new boolean[]{true}));
        assertFalse("double[2] should not be empty", ArrayUtilities.isEmpty(new double[]{0.0, 1.1}));

        // Non‑empty object arrays
        assertFalse("Object[1] should not be empty", ArrayUtilities.isEmpty(new Object[]{"x"}));
        assertFalse("String[2] should not be empty", ArrayUtilities.isEmpty(new String[]{"a", "b"}));
    }
}
