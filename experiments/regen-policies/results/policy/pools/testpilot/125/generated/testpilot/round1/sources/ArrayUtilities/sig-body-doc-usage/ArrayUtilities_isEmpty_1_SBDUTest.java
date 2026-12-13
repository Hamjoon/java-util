package com.cedarsoftware.util;

import com.cedarsoftware.util.ArrayUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

public class ArrayUtilities_isEmpty_1_SBDUTest {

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

        // Empty multi‑dimensional array (first dimension length 0)
        int[][] empty2DArray = new int[0][5];
        assertTrue("empty 2‑D int[][] should be empty", ArrayUtilities.isEmpty(empty2DArray));

        // Verify that passing a non‑array object throws IllegalArgumentException
        try {
            ArrayUtilities.isEmpty("not an array");
            fail("Expected IllegalArgumentException when passing a non‑array object");
        } catch (IllegalArgumentException expected) {
            // expected exception
        }

        // Additional sanity check using Hamcrest matcher
        assertThat("empty byte[] should be empty",
                ArrayUtilities.isEmpty(new byte[0]), Matchers.is(true));
    }
}
