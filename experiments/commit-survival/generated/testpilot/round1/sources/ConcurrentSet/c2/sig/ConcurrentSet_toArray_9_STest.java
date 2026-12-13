package com.cedarsoftware.util;

import com.cedarsoftware.util.ConcurrentSet;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import java.util.Arrays;

public class ConcurrentSet_toArray_9_STest {

    @Test
    public void testToArray() {
        // Prepare a ConcurrentSet with known elements
        ConcurrentSet<String> set = new ConcurrentSet<>();
        set.add("alpha");
        set.add("beta");
        set.add("gamma");

        // 1. Exact‑size array – should be returned unchanged and contain all elements
        String[] exact = new String[3];
        String[] exactResult = set.toArray(exact);
        assertSame("Exact‑size array should be returned unchanged", exact, exactResult);
        assertThat("Exact‑size result must contain all set elements (any order)",
                Arrays.asList(exactResult),
                Matchers.containsInAnyOrder("alpha", "beta", "gamma"));

        // 2. Larger array – should be returned unchanged, extra slots set to null
        String[] larger = new String[5];
        String[] largerResult = set.toArray(larger);
        assertSame("Larger array should be returned unchanged", larger, largerResult);
        assertThat("Larger result must contain all set elements (any order)",
                Arrays.asList(largerResult).subList(0, 3),
                Matchers.containsInAnyOrder("alpha", "beta", "gamma"));
        assertNull("Slot after last element must be null", largerResult[3]);
        assertNull("Final slot must be null", largerResult[4]);

        // 3. Smaller array – a new array of the proper runtime type must be created
        String[] smaller = new String[2];
        String[] smallerResult = set.toArray(smaller);
        assertNotSame("Smaller array should not be returned (new array created)", smaller, smallerResult);
        assertEquals("New array must have the exact size of the set", 3, smallerResult.length);
        assertThat("New array must contain all set elements (any order)",
                Arrays.asList(smallerResult),
                Matchers.containsInAnyOrder("alpha", "beta", "gamma"));

        // 4. Modifying the returned array must not affect the original set
        smallerResult[0] = "delta";
        assertTrue("Original set must still contain its original element after array mutation",
                set.contains("alpha"));
        assertFalse("Original set must not contain the mutated value", set.contains("delta"));
    }
}
