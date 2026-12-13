package com.cedarsoftware.util;

import com.cedarsoftware.util.ArrayUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

public class ArrayUtilities_removeItem_6_STest {

    @Test
    public void testRemoveItem() {
        // Normal removal from the middle of the array
        String[] original = {"a", "b", "c", "d"};
        String[] removedMiddle = ArrayUtilities.removeItem(original, 2);
        assertArrayEquals(new String[]{"a", "b", "d"}, removedMiddle);
        // Verify the original array is unchanged
        assertArrayEquals(new String[]{"a", "b", "c", "d"}, original);

        // Removal from the start of the array
        String[] removedFirst = ArrayUtilities.removeItem(original, 0);
        assertArrayEquals(new String[]{"b", "c", "d"}, removedFirst);

        // Removal from the end of the array
        String[] removedLast = ArrayUtilities.removeItem(original, original.length - 1);
        assertArrayEquals(new String[]{"a", "b", "c"}, removedLast);

        // Null array should throw NullPointerException
        try {
            ArrayUtilities.removeItem(null, 0);
            fail("Expected NullPointerException");
        } catch (NullPointerException expected) {
            // expected exception
        }

        // Index out of bounds should throw ArrayIndexOutOfBoundsException
        try {
            ArrayUtilities.removeItem(original, 5);
            fail("Expected ArrayIndexOutOfBoundsException");
        } catch (ArrayIndexOutOfBoundsException expected) {
            // expected exception
        }
    }
}
