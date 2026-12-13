package com.cedarsoftware.util;

import com.cedarsoftware.util.ArrayUtilities;
import org.junit.Test;
import static org.junit.Assert.*;

public class ArrayUtilities_removeItem_6_SBDUTest {

    @Test
    public void testRemoveItem() {
        // ----- Normal removal -----
        Integer[] intArray = {1, 2, 3, 4};
        Integer[] intResult = ArrayUtilities.removeItem(intArray, 1);
        assertArrayEquals(new Integer[]{1, 3, 4}, intResult);
        // original unchanged
        assertArrayEquals(new Integer[]{1, 2, 3, 4}, intArray);

        // ----- Remove first element -----
        String[] strArray = {"a", "b", "c"};
        String[] strResult = ArrayUtilities.removeItem(strArray, 0);
        assertArrayEquals(new String[]{"b", "c"}, strResult);
        assertArrayEquals(new String[]{"a", "b", "c"}, strArray);

        // ----- Remove last element -----
        Double[] dblArray = {1.0, 2.0};
        Double[] dblResult = ArrayUtilities.removeItem(dblArray, 1);
        assertArrayEquals(new Double[]{1.0}, dblResult);
        assertArrayEquals(new Double[]{1.0, 2.0}, dblArray);

        // ----- Out‑of‑bounds (negative index) -----
        try {
            ArrayUtilities.removeItem(intArray, -1);
            fail("Expected ArrayIndexOutOfBoundsException for negative index");
        } catch (ArrayIndexOutOfBoundsException expected) {
            // expected
        }

        // ----- Out‑of‑bounds (index >= length) -----
        try {
            ArrayUtilities.removeItem(strArray, 3);
            fail("Expected ArrayIndexOutOfBoundsException for index equal to length");
        } catch (ArrayIndexOutOfBoundsException expected) {
            // expected
        }

        // ----- Null array -----
        try {
            ArrayUtilities.removeItem(null, 0);
            fail("Expected NullPointerException for null array");
        } catch (NullPointerException expected) {
            // expected
        }
    }
}
