package com.cedarsoftware.util;

import com.cedarsoftware.util.ArrayUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

public class ArrayUtilities_removeItem_6_SBUTest {

    @Test
    public void testRemoveItem() {
        // Remove from middle of an Integer array
        Integer[] intArray = {1, 2, 3, 4};
        Integer[] intResult = ArrayUtilities.removeItem(intArray, 1);
        assertArrayEquals(new Integer[]{1, 3, 4}, intResult);
        // original array must stay unchanged
        assertArrayEquals(new Integer[]{1, 2, 3, 4}, intArray);

        // Remove first element of a String array
        String[] strArray = {"a", "b", "c"};
        String[] strResultFirst = ArrayUtilities.removeItem(strArray, 0);
        assertArrayEquals(new String[]{"b", "c"}, strResultFirst);

        // Remove last element of the same String array
        String[] strResultLast = ArrayUtilities.removeItem(strArray, 2);
        assertArrayEquals(new String[]{"a", "b"}, strResultLast);

        // Verify that an out‑of‑bounds index throws the expected exception
        try {
            ArrayUtilities.removeItem(strArray, 3);
            fail("Expected ArrayIndexOutOfBoundsException for index 3");
        } catch (ArrayIndexOutOfBoundsException e) {
            // expected path
        }

        // Verify that a null array propagates a NullPointerException
        try {
            ArrayUtilities.removeItem(null, 0);
            fail("Expected NullPointerException for null array");
        } catch (NullPointerException e) {
            // expected path
        }
    }
}
