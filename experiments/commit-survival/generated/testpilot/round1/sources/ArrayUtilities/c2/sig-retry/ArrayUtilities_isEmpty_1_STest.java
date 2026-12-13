package com.cedarsoftware.util;

import com.cedarsoftware.util.ArrayUtilities;
import org.junit.Test;
import static org.junit.Assert.*;

/**
 * Tests for {@link ArrayUtilities#isEmpty(Object)}.
 */
public class ArrayUtilities_isEmpty_1_STest {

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
        int[] nonEmptyIntArray = new int[] {1, 2, 3};
        assertFalse("non‑empty int[] should not be empty", ArrayUtilities.isEmpty(nonEmptyIntArray));

        // non‑empty object array
        String[] nonEmptyStringArray = new String[] {"a", "b"};
        assertFalse("non‑empty String[] should not be empty", ArrayUtilities.isEmpty(nonEmptyStringArray));
    }

    @Test(expected = IllegalArgumentException.class)
    public void testIsEmptyNonArrayThrowsException() {
        // Passing a non‑array object should throw IllegalArgumentException
        Object notAnArray = new Object();
        ArrayUtilities.isEmpty(notAnArray);
    }
}
