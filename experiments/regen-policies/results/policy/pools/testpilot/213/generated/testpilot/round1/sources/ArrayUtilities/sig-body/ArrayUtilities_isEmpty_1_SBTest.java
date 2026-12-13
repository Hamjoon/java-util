package com.cedarsoftware.util;

import com.cedarsoftware.util.ArrayUtilities;
import org.junit.Test;
import static org.junit.Assert.*;

public class ArrayUtilities_isEmpty_1_SBTest {

    @Test
    public void testIsEmpty() {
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
        String[] nonEmptyStringArray = new String[]{"a"};
        assertFalse("non‑empty String[] should not be empty", ArrayUtilities.isEmpty(nonEmptyStringArray));

        // passing a non‑array object should throw IllegalArgumentException
        try {
            ArrayUtilities.isEmpty(new Object());
            fail("Expected IllegalArgumentException when passing a non‑array object");
        } catch (IllegalArgumentException expected) {
            // expected path
        }
    }
}
