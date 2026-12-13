package com.cedarsoftware.util;

import com.cedarsoftware.util.CaseInsensitiveSet;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class CaseInsensitiveSet_toArray_8_STest {

    @Test
    public void testToArray() {
        // Create a case‑insensitive set and add a few distinct strings
        CaseInsensitiveSet<String> set = new CaseInsensitiveSet<>();
        set.add("One");
        set.add("Two");

        // 1) Pass a zero‑length array – a new array of the correct size should be created
        String[] zeroLength = new String[0];
        String[] resultFromZero = set.toArray(zeroLength);
        // The returned array must have the same component type (String) and contain exactly the set elements
        assertThat(resultFromZero, arrayContainingInAnyOrder("One", "Two"));
        // The original zero‑length array must not be returned
        assertNotSame(zeroLength, resultFromZero);

        // 2) Pass a larger pre‑allocated array – the same array should be returned,
        //    the first 'size' slots filled with the set elements and the next slot set to null
        String[] larger = new String[5];
        String[] resultFromLarger = set.toArray(larger);
        // The method should return the supplied array because it is large enough
        assertSame(larger, resultFromLarger);
        // The first two positions must contain the set elements (order not guaranteed)
        assertTrue(set.contains(resultFromLarger[0]));
        assertTrue(set.contains(resultFromLarger[1]));
        // The element immediately after the last populated slot must be null
        assertNull(resultFromLarger[2]);
        // The remaining slots should stay untouched (they are already null)
        assertNull(resultFromLarger[3]);
        assertNull(resultFromLarger[4]);
    }
}
