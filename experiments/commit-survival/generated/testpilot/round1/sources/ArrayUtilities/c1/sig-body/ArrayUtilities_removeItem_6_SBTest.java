package com.cedarsoftware.util;

import com.cedarsoftware.util.ArrayUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

public class ArrayUtilities_removeItem_6_SBTest {

    @Test
    public void testRemoveItem() {
        // original array
        Integer[] original = {1, 2, 3, 4, 5};

        // remove a middle element (index 2, value 3)
        Integer[] removedMiddle = ArrayUtilities.removeItem(original, 2);
        // verify length and content
        assertEquals(4, removedMiddle.length);
        assertThat(removedMiddle, Matchers.arrayContaining(1, 2, 4, 5));
        // original must stay unchanged
        assertArrayEquals(new Integer[]{1, 2, 3, 4, 5}, original);
        // component type must be preserved
        assertEquals(Integer.class, removedMiddle.getClass().getComponentType());

        // remove the first element (index 0)
        Integer[] removedFirst = ArrayUtilities.removeItem(original, 0);
        assertArrayEquals(new Integer[]{2, 3, 4, 5}, removedFirst);
        assertEquals(Integer.class, removedFirst.getClass().getComponentType());

        // remove the last element (index original.length - 1)
        Integer[] removedLast = ArrayUtilities.removeItem(original, original.length - 1);
        assertArrayEquals(new Integer[]{1, 2, 3, 4}, removedLast);
        assertEquals(Integer.class, removedLast.getClass().getComponentType());
    }
}
