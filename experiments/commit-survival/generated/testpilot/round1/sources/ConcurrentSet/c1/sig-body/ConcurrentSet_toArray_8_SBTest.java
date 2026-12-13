package com.cedarsoftware.util;

import com.cedarsoftware.util.ConcurrentSet;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Arrays;

public class ConcurrentSet_toArray_8_SBTest {

    @Test
    public void testToArray() {
        // Create a ConcurrentSet and add a mix of non‑null and null elements
        ConcurrentSet<String> set = new ConcurrentSet<>();
        set.add("first");
        set.add(null);
        set.add("second");

        // Convert to an array
        Object[] array = set.toArray();

        // Verify the array length matches the set size
        assertEquals("Array length should match set size", set.size(), array.length);

        // Verify that the array contains the expected elements (order is not guaranteed)
        assertTrue("Array should contain the first element", Arrays.asList(array).contains("first"));
        assertTrue("Array should contain the second element", Arrays.asList(array).contains("second"));
        assertTrue("Array should contain a null element", Arrays.asList(array).contains(null));

        // Ensure that there are no NullSentinel placeholders left in the returned array
        for (Object o : array) {
            assertFalse("Returned array must not contain NullSentinel placeholders",
                    o != null && o.getClass().getSimpleName().equals("NullSentinel"));
        }
    }
}
