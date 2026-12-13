package com.cedarsoftware.util;

import com.cedarsoftware.util.ConcurrentSet;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;
import java.util.Arrays;

public class ConcurrentSet_toArray_9_STest {

    @Test
    public void testToArray() {
        // Prepare a ConcurrentSet with a few distinct elements
        ConcurrentSet<Integer> set = new ConcurrentSet<>();
        set.add(10);
        set.add(20);
        set.add(30);

        // 1) Call toArray with a zero‑length array – a new array of the correct runtime type must be created
        Integer[] zeroLen = new Integer[0];
        Integer[] resultFromZero = set.toArray(zeroLen);
        // The returned array should be a new instance (not the same as zeroLen)
        assertNotSame("Expected a new array when input array length is 0", zeroLen, resultFromZero);
        // It must contain exactly the set elements, order is not guaranteed
        assertThat("Array should contain all set elements", resultFromZero, arrayContainingInAnyOrder(10, 20, 30));
        // Modifying the returned array must not affect the set
        resultFromZero[0] = 999;
        assertTrue("Set should still contain original element 10", set.contains(10));

        // 2) Call toArray with an array that is larger than the set size – the same array should be returned
        Integer[] larger = new Integer[5];
        Arrays.fill(larger, -1); // pre‑fill to detect leftover slots
        Integer[] resultFromLarger = set.toArray(larger);
        // The same array instance must be returned
        assertSame("When the supplied array is large enough, the same array should be returned", larger, resultFromLarger);
        // The first three positions must contain the set elements (any order)
        assertThat("First part of the array must contain the set elements", 
                   Arrays.copyOf(resultFromLarger, 3), 
                   arrayContainingInAnyOrder(10, 20, 30));
        // The element immediately after the last populated slot must be null per the contract
        assertNull("Element after the last populated slot must be null", resultFromLarger[3]);
        // Remaining slots should stay untouched (still -1)
        assertEquals("Slots beyond the null terminator must remain unchanged", Integer.valueOf(-1), resultFromLarger[4]);
    }
}
