package com.cedarsoftware.util;

import com.cedarsoftware.util.CaseInsensitiveSet;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

public class CaseInsensitiveSet_toArray_8_SBUTest {

    @Test
    public void testToArray() {
        // Create a case‑insensitive set and add elements that differ only by case
        CaseInsensitiveSet<String> set = new CaseInsensitiveSet<>();
        set.add("Apple");
        set.add("banana");
        set.add("APPLE"); // duplicate, should be ignored

        // Verify the set size reflects case‑insensitive uniqueness
        assertEquals("Set should contain only two distinct elements", 2, set.size());

        // 1) toArray(T[]) with a zero‑length array – a new array should be created
        String[] zeroLen = set.toArray(new String[0]);
        assertNotNull("Resulting array must not be null", zeroLen);
        assertEquals("Resulting array length must match set size", 2, zeroLen.length);
        // Elements may be in any order, so use a matcher that ignores order
        assertThat("Array contents must match set elements (any order)",
                zeroLen, Matchers.arrayContainingInAnyOrder("Apple", "banana"));

        // 2) toArray(T[]) with a larger pre‑allocated array – the same array should be returned
        String[] larger = new String[5];
        // Fill with a sentinel value to ensure it gets overwritten / null‑terminated correctly
        for (int i = 0; i < larger.length; i++) larger[i] = "sentinel";

        String[] returned = set.toArray(larger);
        // The method should return the same array instance when it is large enough
        assertSame("When the supplied array is large enough, the same array instance must be returned",
                larger, returned);

        // The first 'size' positions must contain the set elements (order not guaranteed)
        // Collect the first two entries for verification
        String[] firstTwo = new String[2];
        System.arraycopy(returned, 0, firstTwo, 0, 2);
        assertThat("First part of the array must contain the set elements (any order)",
                firstTwo, Matchers.arrayContainingInAnyOrder("Apple", "banana"));

        // The element immediately after the last populated slot must be null per Collection contract
        assertNull("Element after the last populated slot must be null", returned[2]);

        // Remaining slots should retain their original values (they are not required to be cleared)
        assertEquals("Sentinel value should remain unchanged beyond the null terminator",
                "sentinel", returned[3]);
        assertEquals("Sentinel value should remain unchanged beyond the null terminator",
                "sentinel", returned[4]);
    }
}
