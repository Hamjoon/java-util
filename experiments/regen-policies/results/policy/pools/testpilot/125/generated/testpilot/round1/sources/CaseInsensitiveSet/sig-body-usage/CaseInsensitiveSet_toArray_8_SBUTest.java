package com.cedarsoftware.util;

import com.cedarsoftware.util.CaseInsensitiveSet;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

import java.util.Arrays;
import java.util.List;

public class CaseInsensitiveSet_toArray_8_SBUTest {

    @Test
    public void testToArray() {
        // Create a case‑insensitive set and add elements with varying case
        CaseInsensitiveSet<String> set = new CaseInsensitiveSet<>();
        set.add("Apple");
        set.add("banana");
        set.add("CHERRY");
        // Adding a duplicate with different case must not increase the size
        set.add("apple");
        assertEquals("Set should contain 3 unique case‑insensitive elements", 3, set.size());

        // 1) toArray(T[]) with a zero‑length array – a new array should be created
        String[] zeroLen = set.toArray(new String[0]);
        assertEquals("Array length should match set size", 3, zeroLen.length);
        List<String> zeroLenList = Arrays.asList(zeroLen);
        assertThat("Array contents must match set elements (any order)",
                zeroLenList,
                Matchers.containsInAnyOrder("Apple", "banana", "CHERRY"));

        // 2) toArray(T[]) with a larger pre‑sized array – the same array should be returned
        String[] larger = new String[5];
        larger[3] = "preserve";
        larger[4] = "keep";
        String[] result = set.toArray(larger);

        // The method must return the supplied array when it is large enough
        assertSame("Returned array should be the same instance as the supplied one", larger, result);

        // First three slots contain the set elements (order not guaranteed)
        List<String> firstThree = Arrays.asList(result[0], result[1], result[2]);
        assertThat("First three slots must contain the set elements (any order)",
                firstThree,
                Matchers.containsInAnyOrder("Apple", "banana", "CHERRY"));

        // The element immediately after the last populated slot must be null
        assertNull("Slot after the last element must be null per Collection.toArray contract", result[3]);

        // Remaining slots must retain their original values
        assertEquals("Slot beyond the null terminator must remain unchanged", "keep", result[4]);
    }
}
