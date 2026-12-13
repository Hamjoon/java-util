package com.cedarsoftware.util;

import com.cedarsoftware.util.CaseInsensitiveSet;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

public class CaseInsensitiveSet_toArray_7_SBDTest {

    @Test
    public void testToArray() {
        // Create a case‑insensitive set and add elements that differ only by case
        CaseInsensitiveSet<String> set = new CaseInsensitiveSet<>();
        set.add("Hello");
        set.add("world");
        set.add("HELLO"); // should be considered a duplicate of "Hello"

        // Verify the set size reflects the case‑insensitive semantics
        assertEquals("Set should contain only two distinct elements", 2, set.size());

        // Convert to array
        Object[] array = set.toArray();

        // The array length must match the set size
        assertEquals("Array length must match set size", set.size(), array.length);

        // The original case of the stored strings must be preserved in the array
        // Use a matcher that ignores order because the underlying set does not guarantee ordering
        assertThat("Array should contain the original strings preserving case",
                array,
                Matchers.arrayContainingInAnyOrder("Hello", "world"));
    }
}
