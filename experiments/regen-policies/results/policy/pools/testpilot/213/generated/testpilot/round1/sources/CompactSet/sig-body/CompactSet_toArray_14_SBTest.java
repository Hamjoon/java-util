package com.cedarsoftware.util;

import com.cedarsoftware.util.CompactSet;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import java.util.Arrays;
import java.util.List;

public class CompactSet_toArray_14_SBTest {

    @Test
    public void testToArray() {
        // Create a CompactSet and populate it
        CompactSet<String> set = new CompactSet<>();
        set.add("alpha");
        set.add("beta");
        set.add("gamma");

        // 1) toArray with a zero‑length array – a new array should be created
        String[] result = set.toArray(new String[0]);
        assertEquals("Result array should have the same size as the set", 3, result.length);
        // Order is not guaranteed, so we check for presence only
        assertThat("Result should contain all set elements (any order)",
                Arrays.asList(result),
                Matchers.containsInAnyOrder("alpha", "beta", "gamma"));

        // 2) toArray with a larger pre‑allocated array – the same array should be returned,
        //    populated with the set elements followed by nulls
        String[] larger = new String[5];
        String[] returned = set.toArray(larger);
        assertSame("When the supplied array is large enough, the same instance must be returned", larger, returned);
        // Verify the first three slots contain the set elements (order not important)
        List<String> firstThree = Arrays.asList(returned).subList(0, 3);
        assertThat("First three slots must contain the set elements (any order)",
                firstThree,
                Matchers.containsInAnyOrder("alpha", "beta", "gamma"));
        // Verify the remaining slots are null as per Collection.toArray(T[]) contract
        assertNull("Slot after the last element must be null", returned[3]);
        assertNull("Trailing slots must be null", returned[4]);
    }
}
