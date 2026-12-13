package com.cedarsoftware.util;

import com.cedarsoftware.util.ArrayUtilities;
import org.junit.Test;
import static org.junit.Assert.*;

public class ArrayUtilities_isEmpty_1_SBUTest {

    @Test
    public void testIsEmpty() {
        // null should be considered empty
        assertTrue("null array should be empty", ArrayUtilities.isEmpty(null));

        // Empty arrays of various types should be considered empty
        Object[] emptyObj = new Object[0];
        int[] emptyInt = new int[0];
        byte[] emptyByte = new byte[0];
        double[] emptyDouble = new double[0];

        assertTrue("empty Object[] should be empty", ArrayUtilities.isEmpty(emptyObj));
        assertTrue("empty int[] should be empty", ArrayUtilities.isEmpty(emptyInt));
        assertTrue("empty byte[] should be empty", ArrayUtilities.isEmpty(emptyByte));
        assertTrue("empty double[] should be empty", ArrayUtilities.isEmpty(emptyDouble));

        // Non‑empty arrays should not be considered empty
        Object[] obj = new Object[]{"a"};
        int[] ints = new int[]{1, 2, 3};
        byte[] bytes = new byte[]{0x1};
        double[] doubles = new double[]{0.0, 1.1};

        assertFalse("non‑empty Object[] should not be empty", ArrayUtilities.isEmpty(obj));
        assertFalse("non‑empty int[] should not be empty", ArrayUtilities.isEmpty(ints));
        assertFalse("non‑empty byte[] should not be empty", ArrayUtilities.isEmpty(bytes));
        assertFalse("non‑empty double[] should not be empty", ArrayUtilities.isEmpty(doubles));

        // Passing a non‑array object should throw IllegalArgumentException
        try {
            ArrayUtilities.isEmpty(new Object());
            fail("Expected IllegalArgumentException when passing a non‑array object");
        } catch (IllegalArgumentException expected) {
            // expected path
        }
    }
}
