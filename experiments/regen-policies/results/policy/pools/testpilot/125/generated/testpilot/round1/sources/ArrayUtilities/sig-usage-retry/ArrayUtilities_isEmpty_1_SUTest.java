package com.cedarsoftware.util;

import com.cedarsoftware.util.ArrayUtilities;
import org.junit.Test;
import static org.junit.Assert.*;

public class ArrayUtilities_isEmpty_1_SUTest {

    @Test
    public void testIsEmpty() {
        // null reference should be considered empty
        assertTrue("null should be empty", ArrayUtilities.isEmpty(null));

        // Empty primitive array
        int[] emptyIntArray = new int[0];
        assertTrue("empty int[] should be empty", ArrayUtilities.isEmpty(emptyIntArray));

        // Empty object array
        String[] emptyStringArray = new String[0];
        assertTrue("empty String[] should be empty", ArrayUtilities.isEmpty(emptyStringArray));

        // Non‑empty primitive array
        int[] nonEmptyIntArray = new int[]{1, 2, 3};
        assertFalse("non‑empty int[] should not be empty", ArrayUtilities.isEmpty(nonEmptyIntArray));

        // Non‑empty object array
        Object[] nonEmptyObjArray = new Object[]{"a", "b"};
        assertFalse("non‑empty Object[] should not be empty", ArrayUtilities.isEmpty(nonEmptyObjArray));
    }

    @Test(expected = IllegalArgumentException.class)
    public void testIsEmptyWithNonArrayThrowsException() {
        // Passing a non‑array object should throw IllegalArgumentException
        String notAnArray = "just a string";
        ArrayUtilities.isEmpty(notAnArray);
    }
}
