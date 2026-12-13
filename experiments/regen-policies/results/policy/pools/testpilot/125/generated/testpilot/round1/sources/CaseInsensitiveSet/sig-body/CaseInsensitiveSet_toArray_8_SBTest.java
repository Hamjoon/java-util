package com.cedarsoftware.util;

import com.cedarsoftware.util.CaseInsensitiveSet;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

public class CaseInsensitiveSet_toArray_8_SBTest {

    @Test
    public void testToArray() {
        // Create a case‑insensitive set and add elements with varying case
        CaseInsensitiveSet<String> set = new CaseInsensitiveSet<>();
        set.add("Apple");
        set.add("banana");
        set.add("Cherry");
        // Adding a duplicate with different case should not increase the size
        set.add("apple");
        assertEquals("Set should contain exactly three distinct elements", 3, set.size());

        // 1) toArray with a zero‑length array – a new array should be created
        String[] resultZero = set.toArray(new String[0]);
        assertEquals("Result array length should match set size", 3, resultZero.length);
        // Order is not guaranteed – use a matcher that ignores order
        assertThat("Array should contain all set elements (any order)",
                resultZero, Matchers.arrayContainingInAnyOrder("Apple", "banana", "Cherry"));

        // 2) toArray with a larger pre‑allocated array – the same array instance should be returned
        String[] preAllocated = new String[5];
        String[] resultLarge = set.toArray(preAllocated);
        assertSame("When the supplied array is large enough, the same array instance must be returned",
                preAllocated, resultLarge);
        // First three slots must contain the set elements (order not guaranteed)
        assertThat("First part of the returned array must contain all set elements (any order)",
                new String[]{resultLarge[0], resultLarge[1], resultLarge[2]},
                Matchers.arrayContainingInAnyOrder("Apple", "banana", "Cherry"));
        // The element immediately after the last populated slot must be null per the Collection contract
        assertNull("Element after the last populated slot must be null", resultLarge[3]);
        // The remaining slots (if any) should stay untouched (null is acceptable)
        assertNull("Trailing slots should be null", resultLarge[4]);
    }
}
