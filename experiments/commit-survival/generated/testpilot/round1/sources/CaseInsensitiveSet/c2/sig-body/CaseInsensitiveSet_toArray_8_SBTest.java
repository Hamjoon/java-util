package com.cedarsoftware.util;

import com.cedarsoftware.util.CaseInsensitiveSet;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import java.util.Arrays;

public class CaseInsensitiveSet_toArray_8_SBTest {

    @Test
    public void testToArray() {
        // Create a case‑insensitive set and add elements with differing case
        CaseInsensitiveSet set = new CaseInsensitiveSet();
        set.add("Apple");
        set.add("banana");
        set.add("APPLE"); // duplicate in different case – should not increase size

        // 1. Array of exact size – should be returned unchanged and contain the elements
        String[] exact = new String[2];
        String[] resultExact = set.toArray(exact);
        assertSame("Returned array should be the same instance when size matches", exact, resultExact);
        assertThat("Array should contain both elements irrespective of order",
                Arrays.asList(resultExact), Matchers.containsInAnyOrder("Apple", "banana"));

        // 2. Array larger than needed – should be returned unchanged, extra slot set to null
        String[] larger = new String[5];
        String[] resultLarger = set.toArray(larger);
        assertSame("Returned array should be the same instance when larger", larger, resultLarger);
        assertThat("First two slots must contain the set elements",
                Arrays.asList(resultLarger[0], resultLarger[1]),
                Matchers.containsInAnyOrder("Apple", "banana"));
        assertNull("Element immediately after the last populated slot must be null", resultLarger[2]);

        // 3. Array smaller than needed – a new array of the proper size should be created
        String[] smaller = new String[1];
        String[] resultSmaller = set.toArray(smaller);
        assertNotSame("A new array should be allocated when the supplied one is too small", smaller, resultSmaller);
        assertEquals("New array should have the exact size of the set", 2, resultSmaller.length);
        assertThat("New array must contain the set elements",
                Arrays.asList(resultSmaller), Matchers.containsInAnyOrder("Apple", "banana"));
    }
}
