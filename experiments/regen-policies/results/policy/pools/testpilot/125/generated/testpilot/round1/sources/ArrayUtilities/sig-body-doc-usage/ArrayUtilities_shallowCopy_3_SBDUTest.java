package com.cedarsoftware.util;

import com.cedarsoftware.util.ArrayUtilities;
import org.junit.Test;

import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;
import static org.hamcrest.CoreMatchers.sameInstance;

public class ArrayUtilities_shallowCopy_3_SBDUTest {

    @Test
    public void testShallowCopy() {
        // 1. Null input should yield null
        assertNull("shallowCopy(null) must return null", ArrayUtilities.shallowCopy(null));

        // 2. Normal array – verify a new array instance is created
        String[] original = {"a", "b", "c"};
        String[] copy = ArrayUtilities.shallowCopy(original);

        assertNotSame("Returned array must be a different instance", original, copy);
        assertArrayEquals("Returned array must contain the same elements", original, copy);
        assertSame("Elements themselves must be the same references (shallow copy)", original[0], copy[0]);

        // 3. Changing the original array reference must not affect the copy
        original[0] = "z";
        assertEquals("Copy must retain the original element value after original array is mutated",
                     "a", copy[0]);

        // 4. Verify shallow semantics with a mutable element
        java.util.List<Integer> mutable = new java.util.ArrayList<>();
        mutable.add(1);
        Object[] arrOriginal = { mutable };
        Object[] arrCopy = ArrayUtilities.shallowCopy(arrOriginal);

        // Both arrays should reference the same mutable object
        assertThat(arrCopy[0], sameInstance(mutable));

        // Mutate the shared object and ensure the change is visible through the copy
        mutable.add(2);
        assertThat(((java.util.List<Integer>) arrCopy[0]).size(), is(2));
    }
}
