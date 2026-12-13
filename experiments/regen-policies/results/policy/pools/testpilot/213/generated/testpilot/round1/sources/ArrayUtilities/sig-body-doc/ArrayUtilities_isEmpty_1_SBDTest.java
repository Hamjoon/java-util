package com.cedarsoftware.util;

import com.cedarsoftware.util.ArrayUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

public class ArrayUtilities_isEmpty_1_SBDTest {

    @Test
    public void testIsEmpty() {
        // null should be considered empty
        assertTrue("null should be empty", ArrayUtilities.isEmpty(null));

        // empty primitive array
        int[] emptyInt = new int[0];
        assertTrue("empty int[] should be empty", ArrayUtilities.isEmpty(emptyInt));

        // non‑empty primitive array
        int[] intArr = new int[]{1, 2, 3};
        assertFalse("non‑empty int[] should not be empty", ArrayUtilities.isEmpty(intArr));

        // empty object array
        String[] emptyStr = new String[0];
        assertTrue("empty String[] should be empty", ArrayUtilities.isEmpty(emptyStr));

        // non‑empty object array
        String[] strArr = new String[]{"a"};
        assertFalse("non‑empty String[] should not be empty", ArrayUtilities.isEmpty(strArr));

        // empty multi‑dimensional array (first dimension length 0)
        int[][] empty2d = new int[0][];
        assertTrue("empty int[][] should be empty", ArrayUtilities.isEmpty(empty2d));

        // verify that a non‑array argument throws IllegalArgumentException
        try {
            ArrayUtilities.isEmpty("not an array");
            fail("Expected IllegalArgumentException when passing a non‑array object");
        } catch (IllegalArgumentException expected) {
            // expected path – nothing to do
        }

        // Demonstrate Hamcrest matcher usage (optional)
        assertThat("Hamcrest check for empty int[]", ArrayUtilities.isEmpty(emptyInt), Matchers.is(true));
    }
}
