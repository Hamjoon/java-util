package com.cedarsoftware.util;

import com.cedarsoftware.util.CaseInsensitiveSet;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

public class CaseInsensitiveSet_toArray_7_SBDUTest {

    @Test
    public void testToArray() {
        // Create a case‑insensitive set and add elements with varying case
        CaseInsensitiveSet<String> set = new CaseInsensitiveSet<>();
        set.add("Apple");
        set.add("banana");
        // Adding a duplicate with different case should not increase the size
        set.add("APPLE");

        // Verify the logical size of the set
        assertEquals("Set should contain only two distinct case‑insensitive values", 2, set.size());

        // Convert to array
        Object[] array = set.toArray();

        // The returned array must be a new Object[] instance
        assertNotNull("toArray() must not return null", array);
        assertEquals("Array length must match set size", set.size(), array.length);
        assertTrue("Returned array should be an Object[]", array instanceof Object[]);

        // The array should contain the original case of the first inserted values
        assertThat("Array contents must match the set elements (case‑sensitive)",
                java.util.Arrays.asList(array),
                Matchers.containsInAnyOrder("Apple", "banana"));

        // Modifying the returned array must not affect the set
        array[0] = "changed";
        assertTrue("Set should still contain the original 'Apple' element after array mutation",
                set.contains("Apple"));
        assertFalse("Set should not contain the mutated value 'changed'",
                set.contains("changed"));

        // Ensure each call returns a fresh array (different reference)
        Object[] secondArray = set.toArray();
        assertNotSame("Each call to toArray() should return a new array instance", array, secondArray);
    }
}
