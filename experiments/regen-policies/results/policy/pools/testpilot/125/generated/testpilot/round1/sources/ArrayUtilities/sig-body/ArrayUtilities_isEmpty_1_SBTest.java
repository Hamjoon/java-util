package com.cedarsoftware.util;

import com.cedarsoftware.util.ArrayUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

public class ArrayUtilities_isEmpty_1_SBTest {

    @Test
    public void testIsEmpty() {
        // null should be considered empty
        assertTrue("null array should be empty", ArrayUtilities.isEmpty(null));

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
        Object[] nonEmptyObjArray = new Object[]{new Object()};
        assertFalse("non‑empty Object[] should not be empty", ArrayUtilities.isEmpty(nonEmptyObjArray));

        // passing a non‑array object should throw IllegalArgumentException
        try {
            ArrayUtilities.isEmpty("not an array");
            fail("Expected IllegalArgumentException when passing a non‑array object");
        } catch (IllegalArgumentException expected) {
            // expected path – optionally verify the message
            assertThat(expected.getMessage(), Matchers.containsString("Argument is not an array"));
        }
    }
}
