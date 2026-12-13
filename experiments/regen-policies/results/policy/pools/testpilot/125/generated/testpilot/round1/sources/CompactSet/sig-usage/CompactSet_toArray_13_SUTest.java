package com.cedarsoftware.util;

import com.cedarsoftware.util.CompactSet;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

public class CompactSet_toArray_13_SUTest {

    @Test
    public void testToArray() {
        // Arrange – create a CompactSet with a few distinct elements
        CompactSet<String> set = new CompactSet<>();
        set.add("alpha");
        set.add("beta");
        set.add("gamma");

        // Act & Assert – case 1: pass a zero‑length array, a new array should be allocated
        String[] zeroLen = new String[0];
        String[] resultZero = set.toArray(zeroLen);
        assertNotSame("A new array must be created when the supplied array is too small",
                zeroLen, resultZero);
        assertEquals("Result array must have the same size as the set", set.size(), resultZero.length);
        assertThat("Result array must contain exactly the set elements (order not guaranteed)",
                resultZero, Matchers.arrayContainingInAnyOrder("alpha", "beta", "gamma"));

        // Act & Assert – case 2: pass an array that is exactly the right size, it should be reused
        String[] exactSize = new String[3];
        String[] resultExact = set.toArray(exactSize);
        assertSame("When the supplied array is the exact size, it must be returned",
                exactSize, resultExact);
        assertThat("Returned array must contain exactly the set elements",
                resultExact, Matchers.arrayContainingInAnyOrder("alpha", "beta", "gamma"));

        // Act & Assert – case 3: pass a larger array, it should be reused and the element
        // immediately after the last populated slot must be set to null
        String[] larger = new String[5];
        // pre‑fill with a sentinel to ensure it gets cleared
        larger[3] = "shouldBeCleared";
        larger[4] = "alsoCleared";
        String[] resultLarger = set.toArray(larger);
        assertSame("When the supplied array is larger than needed, it must be returned",
                larger, resultLarger);
        assertThat("First three slots must contain the set elements",
                new String[]{resultLarger[0], resultLarger[1], resultLarger[2]},
                Matchers.arrayContainingInAnyOrder("alpha", "beta", "gamma"));
        assertNull("The element immediately after the last populated slot must be null",
                resultLarger[3]);
        // The remaining slots beyond the null are unspecified by the contract; we just verify they stay unchanged
        assertEquals("Slot beyond the null should retain its original value",
                "alsoCleared", resultLarger[4]);
    }
}
