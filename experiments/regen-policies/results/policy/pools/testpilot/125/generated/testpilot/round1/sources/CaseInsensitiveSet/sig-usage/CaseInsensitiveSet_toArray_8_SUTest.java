package com.cedarsoftware.util;

import com.cedarsoftware.util.CaseInsensitiveSet;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;
import static org.hamcrest.MatcherAssert.assertThat;

public class CaseInsensitiveSet_toArray_8_SUTest {

    @Test
    public void testToArray() {
        // Create a case‑insensitive set and add elements that differ only by case.
        CaseInsensitiveSet<String> set = new CaseInsensitiveSet<>();
        set.add("Apple");
        set.add("banana");
        set.add("APPLE");   // duplicate, should be ignored

        // Verify the set size is 2 (case‑insensitive duplicate removed)
        assertEquals(2, set.size());

        // -------------------------------------------------
        // Scenario 1: supplied array is larger than the set
        // -------------------------------------------------
        String[] largeArray = new String[5];
        // pre‑fill with a sentinel value to ensure it gets overwritten / nulled
        java.util.Arrays.fill(largeArray, "sentinel");

        String[] resultArray = set.toArray(largeArray);

        // The same array instance must be returned when it is large enough
        assertSame("Returned array should be the same instance when it has sufficient capacity",
                largeArray, resultArray);

        // The first two positions must contain the set elements (order is unspecified)
        assertThat("Array should contain exactly the set elements (any order)",
                java.util.Arrays.asList(resultArray[0], resultArray[1]),
                containsInAnyOrder("Apple", "banana"));

        // The element immediately after the last populated slot must be null,
        // and all following slots must also be null per Collection.toArray contract.
        assertNull("Element after the last populated slot must be null", resultArray[2]);
        assertNull("Subsequent elements must also be null", resultArray[3]);
        assertNull("Subsequent elements must also be null", resultArray[4]);

        // -------------------------------------------------
        // Scenario 2: supplied array is too small
        // -------------------------------------------------
        String[] smallArray = new String[1]; // smaller than set size
        String[] newArray = set.toArray(smallArray);

        // A new array must be created (different instance)
        assertNotSame("A new array should be created when supplied array is too small", smallArray, newArray);

        // The new array must be of the same runtime component type (String[])
        assertEquals("New array should have the same component type as the supplied array",
                String.class, newArray.getClass().getComponentType());

        // It must contain exactly the set elements (order not important) and have length == set size
        assertEquals("New array length must equal set size", set.size(), newArray.length);
        assertThat(java.util.Arrays.asList(newArray), containsInAnyOrder("Apple", "banana"));
    }
}
