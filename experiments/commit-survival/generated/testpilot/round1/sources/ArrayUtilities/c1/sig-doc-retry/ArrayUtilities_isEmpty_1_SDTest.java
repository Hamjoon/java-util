package com.cedarsoftware.util;

import com.cedarsoftware.util.ArrayUtilities;
import org.junit.Test;
import static org.junit.Assert.*;

public class ArrayUtilities_isEmpty_1_SDTest {

    @Test
    public void testIsEmptyWithArrays() {
        // null should be considered empty
        assertTrue("null should be empty", ArrayUtilities.isEmpty(null));

        // empty primitive array
        int[] emptyIntArray = new int[0];
        assertTrue("empty int[] should be empty", ArrayUtilities.isEmpty(emptyIntArray));

        // empty object array
        String[] emptyStringArray = new String[0];
        assertTrue("empty String[] should be empty", ArrayUtilities.isEmpty(emptyStringArray));

        // non‑empty primitive array
        int[] nonEmptyIntArray = new int[]{1, 2, 3};
        assertFalse("non‑empty int[] should not be empty", ArrayUtilities.isEmpty(nonEmptyIntArray));

        // non‑empty object array
        Object[] nonEmptyObjectArray = new Object[]{new Object()};
        assertFalse("non‑empty Object[] should not be empty", ArrayUtilities.isEmpty(nonEmptyObjectArray));
    }

    @Test(expected = IllegalArgumentException.class)
    public void testIsEmptyWithNonArrayObjectThrowsException() {
        // a non‑array object should cause an IllegalArgumentException
        Object notAnArray = new Object();
        ArrayUtilities.isEmpty(notAnArray);
    }
}
