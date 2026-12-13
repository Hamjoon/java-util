package com.cedarsoftware.util;

import com.cedarsoftware.util.CaseInsensitiveSet;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Arrays;

public class CaseInsensitiveSet_toArray_7_SBTest {

    @Test
    public void testToArray() {
        // Create a case‑insensitive set and add elements that differ only by case
        CaseInsensitiveSet<String> set = new CaseInsensitiveSet<>();
        assertTrue(set.add("Hello"));
        assertTrue(set.add("world"));
        // Adding a duplicate with different case must be ignored
        assertFalse(set.add("HELLO"));

        // Verify the set size reflects the case‑insensitive semantics
        assertEquals(2, set.size());

        // Call toArray and verify the returned array
        Object[] array = set.toArray();

        // The array should have the same size as the set
        assertEquals(set.size(), array.length);

        // The array should contain the original values (preserving the case of the first insertion)
        assertTrue(Arrays.asList(array).contains("Hello"));
        assertTrue(Arrays.asList(array).contains("world"));

        // Ensure the returned array is a new instance (modifying it does not affect the set)
        array[0] = "modified";
        assertFalse(set.contains("modified"));
        // The original element should still be present in the set
        assertTrue(set.contains("Hello"));
    }
}
