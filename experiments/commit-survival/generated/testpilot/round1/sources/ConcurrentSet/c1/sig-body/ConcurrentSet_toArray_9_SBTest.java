package com.cedarsoftware.util;

import com.cedarsoftware.util.ConcurrentSet;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.containsInAnyOrder;
import java.util.Arrays;

public class ConcurrentSet_toArray_9_SBTest {

    @Test
    public void testToArray() {
        // Prepare a set containing two non‑null elements and a null element.
        ConcurrentSet<String> set = new ConcurrentSet<>();
        set.add("alpha");
        set.add(null);
        set.add("beta");

        // 1. Exact‑size array: the same array instance should be returned.
        String[] exact = new String[3];
        String[] exactResult = set.toArray(exact);
        assertSame("Exact‑size array should be returned unchanged", exact, exactResult);
        assertThat("Exact‑size array should contain all elements (any order)",
                Arrays.asList(exactResult), containsInAnyOrder("alpha", "beta", null));

        // 2. Smaller array: a new array of the correct size must be created.
        String[] smaller = new String[0];
        String[] smallerResult = set.toArray(smaller);
        assertNotSame("Smaller array should result in a new array", smaller, smallerResult);
        assertEquals("New array must have the same size as the set", 3, smallerResult.length);
        assertThat("New array should contain all elements (any order)",
                Arrays.asList(smallerResult), containsInAnyOrder("alpha", "beta", null));

        // 3. Larger array: the original array is returned, with an extra null terminator.
        String[] larger = new String[5];
        String[] largerResult = set.toArray(larger);
        assertSame("Larger array should be returned unchanged", larger, largerResult);
        // First three slots hold the set elements (order not guaranteed)
        assertThat("First part of larger array should contain all elements (any order)",
                Arrays.asList(largerResult).subList(0, 3), containsInAnyOrder("alpha", "beta", null));
        // The element immediately after the last set element must be null (terminator)
        assertNull("Terminator slot after the last element must be null", largerResult[3]);
        // The remaining slots stay at their default null value
        assertNull("Remaining slots should also be null", largerResult[4]);
    }
}
