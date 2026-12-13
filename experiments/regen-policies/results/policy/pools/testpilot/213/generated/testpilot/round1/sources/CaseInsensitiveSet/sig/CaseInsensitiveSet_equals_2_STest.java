package com.cedarsoftware.util;

import com.cedarsoftware.util.CaseInsensitiveSet;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Arrays;

public class CaseInsensitiveSet_equals_2_STest {

    @Test
    public void testEquals() {
        // Create two sets with the same logical elements but different cases
        CaseInsensitiveSet<String> set1 = new CaseInsensitiveSet<>();
        set1.add("Apple");
        set1.add("Banana");

        CaseInsensitiveSet<String> set2 = new CaseInsensitiveSet<>();
        set2.add("apple");   // lower‑case
        set2.add("BANANA");  // upper‑case

        // They should be considered equal (case‑insensitive)
        assertTrue("Sets with same elements differing only by case must be equal", set1.equals(set2));
        assertTrue("Equality must be symmetric", set2.equals(set1));

        // Adding an extra element to one set makes them unequal
        set2.add("Cherry");
        assertFalse("Sets with different elements must not be equal", set1.equals(set2));

        // Equality with null must be false
        assertFalse("Set should not be equal to null", set1.equals(null));

        // Equality with a different type (e.g., a List) must be false
        assertFalse("Set should not be equal to an object of a different type",
                set1.equals(Arrays.asList("Apple", "Banana")));
    }
}
