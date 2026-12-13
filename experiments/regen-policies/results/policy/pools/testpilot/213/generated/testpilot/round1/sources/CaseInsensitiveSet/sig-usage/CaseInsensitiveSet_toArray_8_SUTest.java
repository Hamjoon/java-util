package com.cedarsoftware.util;

import com.cedarsoftware.util.CaseInsensitiveSet;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class CaseInsensitiveSet_toArray_8_SUTest {

    @Test
    public void testToArray() {
        // Create a case‑insensitive set and add elements with differing case
        CaseInsensitiveSet<String> set = new CaseInsensitiveSet<>();
        set.add("Apple");
        set.add("banana");
        set.add("APPLE"); // duplicate, should be ignored because of case‑insensitivity

        // Verify the set contains only two distinct elements
        assertEquals(2, set.size());

        // -------------------------------------------------
        // 1) toArray(T[]) with a zero‑length array – a new array must be created
        // -------------------------------------------------
        String[] zeroLength = set.toArray(new String[0]);
        assertEquals(2, zeroLength.length);
        // The resulting array must contain both elements, order is not defined
        assertThat(java.util.Arrays.asList(zeroLength), containsInAnyOrder("Apple", "banana"));

        // -------------------------------------------------
        // 2) toArray(T[]) with a larger pre‑allocated array – the same array should be returned
        // -------------------------------------------------
        String[] larger = new String[5];
        larger[0] = "placeholder"; // ensure the array is not all nulls before the call
        String[] returned = set.toArray(larger);

        // The method should have returned the original array because it was large enough
        assertSame(larger, returned);

        // The first two slots must hold the set elements (order not guaranteed)
        assertThat(java.util.Arrays.asList(returned[0], returned[1]), containsInAnyOrder("Apple", "banana"));

        // The element immediately after the last populated slot must be null per the Collection contract
        assertNull(returned[2]);
    }
}
