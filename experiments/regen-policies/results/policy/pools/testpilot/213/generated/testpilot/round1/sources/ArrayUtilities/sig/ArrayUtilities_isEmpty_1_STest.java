package com.cedarsoftware.util;

import com.cedarsoftware.util.ArrayUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

public class ArrayUtilities_isEmpty_1_STest {

    @Test
    public void testIsEmpty() {
        // null reference should be considered empty
        assertTrue("null should be empty", ArrayUtilities.isEmpty(null));

        // empty Object array
        Object[] emptyObjArray = new Object[0];
        assertTrue("empty Object[] should be empty", ArrayUtilities.isEmpty(emptyObjArray));

        // non‑empty Object array
        String[] nonEmptyObjArray = new String[] {"hello"};
        assertFalse("non‑empty Object[] should not be empty", ArrayUtilities.isEmpty(nonEmptyObjArray));

        // empty primitive int array
        int[] emptyIntArray = new int[0];
        assertTrue("empty int[] should be empty", ArrayUtilities.isEmpty(emptyIntArray));

        // non‑empty primitive int array
        int[] nonEmptyIntArray = new int[] {1, 2, 3};
        assertFalse("non‑empty int[] should not be empty", ArrayUtilities.isEmpty(nonEmptyIntArray));

        // empty multi‑dimensional array (first dimension length 0)
        int[][] empty2DArray = new int[0][];
        assertTrue("empty 2D int[][] should be empty", ArrayUtilities.isEmpty(empty2DArray));

        // non‑empty multi‑dimensional array (first dimension length > 0)
        int[][] nonEmpty2DArray = new int[][] {{1}, {2, 3}};
        assertFalse("non‑empty 2D int[][] should not be empty", ArrayUtilities.isEmpty(nonEmpty2DArray));
    }
}
