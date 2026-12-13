package com.cedarsoftware.util;

import com.cedarsoftware.util.SealableNavigableSet;
import org.junit.Test;
import static org.junit.Assert.*;

import java.util.TreeSet;

/**
 * Tests the {@code toArray()} method of {@link SealableNavigableSet}.
 */
public class SealableNavigableSet_toArray_11_SBTest {

    @Test
    public void testToArray() {
        // Create a SealableNavigableSet backed by a TreeSet (which provides natural ordering)
        SealableNavigableSet<Integer> set = new SealableNavigableSet<Integer>(new TreeSet<Integer>());

        // Populate the set with a few values in non‑sorted order
        set.add(30);
        set.add(10);
        set.add(20);

        // Verify that toArray returns the elements in the set's natural (sorted) order
        Object[] firstArray = set.toArray();
        assertArrayEquals(new Object[]{10, 20, 30}, firstArray);

        // Ensure that each call returns a fresh array instance (no shared mutable state)
        Object[] secondArray = set.toArray();
        assertNotSame("toArray should return a new array each time", firstArray, secondArray);
        assertArrayEquals("Second call should return the same contents", new Object[]{10, 20, 30}, secondArray);

        // Modifying the returned array must not affect the underlying set
        secondArray[0] = 999;
        Object[] thirdArray = set.toArray();
        assertArrayEquals("Underlying set must remain unchanged after external array mutation",
                new Object[]{10, 20, 30}, thirdArray);
    }
}
