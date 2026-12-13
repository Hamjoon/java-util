package com.cedarsoftware.util;

import com.cedarsoftware.util.CaseInsensitiveSet;
import org.junit.Test;
import static org.junit.Assert.*;

public class CaseInsensitiveSet_hashCode_1_STest {

    @Test
    public void testHashCode() {
        // Two sets with the same logical elements (ignoring case) must have identical hash codes
        CaseInsensitiveSet<String> set1 = new CaseInsensitiveSet<>();
        set1.add("Apple");
        set1.add("Banana");

        CaseInsensitiveSet<String> set2 = new CaseInsensitiveSet<>();
        set2.add("apple");
        set2.add("BANANA");

        assertEquals("Hash codes should match for case‑insensitive equivalent sets", set1.hashCode(), set2.hashCode());

        // A set with different logical content should (very likely) produce a different hash code
        CaseInsensitiveSet<String> set3 = new CaseInsensitiveSet<>();
        set3.add("Cherry");
        assertNotEquals("Hash codes should differ for sets with different elements", set1.hashCode(), set3.hashCode());

        // Empty sets must have a consistent hash code
        CaseInsensitiveSet<String> empty1 = new CaseInsensitiveSet<>();
        CaseInsensitiveSet<String> empty2 = new CaseInsensitiveSet<>();
        assertEquals("Empty sets must have identical hash codes", empty1.hashCode(), empty2.hashCode());
    }
}
