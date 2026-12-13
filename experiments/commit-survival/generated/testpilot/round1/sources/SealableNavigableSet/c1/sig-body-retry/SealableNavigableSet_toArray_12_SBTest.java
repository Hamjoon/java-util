package com.cedarsoftware.util;

import com.cedarsoftware.util.SealableNavigableSet;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.NavigableSet;
import java.util.TreeSet;
import java.util.Arrays;

public class SealableNavigableSet_toArray_12_SBTest {

    @Test
    public void testToArray() {
        // Prepare a NavigableSet with known ordering
        NavigableSet<Integer> base = new TreeSet<>();
        base.addAll(Arrays.asList(3, 1, 2)); // TreeSet will sort them to 1,2,3

        // Wrap it with SealableNavigableSet
        SealableNavigableSet<Integer> set = new SealableNavigableSet<Integer>(base);

        // 1) Provide an array whose length exactly matches the set size
        Integer[] exact = new Integer[3];
        Integer[] resultExact = set.toArray(exact);
        // The same array instance should be returned
        assertSame("When the supplied array fits, the same array should be returned", exact, resultExact);
        // Contents must be in the set's order
        assertArrayEquals(new Integer[]{1, 2, 3}, resultExact);

        // 2) Provide a larger array; the method should fill the first elements,
        // set the element after the last to null and return the same array.
        Integer[] larger = new Integer[5];
        larger[3] = 99; // pre‑fill a slot to verify it gets nulled
        Integer[] resultLarger = set.toArray(larger);
        assertSame("When the supplied array is larger, the same array should be returned", larger, resultLarger);
        assertArrayEquals(new Integer[]{1, 2, 3, null, 99}, resultLarger);

        // 3) Provide a zero‑length array; a new correctly‑sized array should be created.
        Integer[] zero = set.toArray(new Integer[0]);
        assertArrayEquals(new Integer[]{1, 2, 3}, zero);
        assertNotSame("A new array should be created when the supplied array is zero‑length", zero, new Integer[0]);

        // 4) Verify that an incompatible array type triggers ArrayStoreException
        try {
            set.toArray(new String[0]);
            fail("Expected ArrayStoreException when using an incompatible array type");
        } catch (ArrayStoreException expected) {
            // expected behaviour
        }
    }
}
