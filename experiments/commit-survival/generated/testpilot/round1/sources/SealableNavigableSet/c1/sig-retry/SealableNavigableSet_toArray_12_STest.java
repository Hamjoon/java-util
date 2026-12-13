package com.cedarsoftware.util;

import com.cedarsoftware.util.SealableNavigableSet;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class SealableNavigableSet_toArray_12_STest {

    @SuppressWarnings("unchecked")
    @Test
    public void testToArray() {
        // Create a SealableNavigableSet with a known ordering.
        // SealableNavigableSet is not generic, so we use a raw instance.
        SealableNavigableSet set = new SealableNavigableSet();
        set.add(3);
        set.add(1);
        set.add(2); // natural order will be 1,2,3

        // 1) Provide an array larger than the set size.
        Integer[] largeArray = new Integer[5];
        // pre‑fill with a sentinel to ensure it is not overwritten beyond the null terminator
        largeArray[3] = -99;
        largeArray[4] = -99;

        Integer[] returnedLarge = set.toArray(largeArray);

        // The same array instance must be returned
        assertSame(
                "When the supplied array is large enough, the same array should be returned",
                largeArray, returnedLarge);
        // Elements must be placed in natural order and the element after the last must be null
        assertArrayEquals(new Integer[]{1, 2, 3, null, -99}, returnedLarge);
        // The runtime type must be Integer[]
        assertThat(returnedLarge.getClass(), equalTo(Integer[].class));

        // 2) Provide an array that is too small (size 0). A new array should be allocated.
        Integer[] emptyArray = new Integer[0];
        Integer[] returnedSmall = set.toArray(emptyArray);

        // Must be a different instance
        assertNotSame(
                "When the supplied array is too small, a new array must be created",
                emptyArray, returnedSmall);
        // Length must equal the set size
        assertEquals(
                "Returned array length must match the collection size", 3, returnedSmall.length);
        // Contents must be in natural order
        assertArrayEquals(new Integer[]{1, 2, 3}, returnedSmall);
        // Runtime type must still be Integer[]
        assertThat(returnedSmall.getClass(), equalTo(Integer[].class));
    }
}
