package com.cedarsoftware.util;

import com.cedarsoftware.util.CaseInsensitiveSet;
import org.junit.Test;
import static org.junit.Assert.*;

public class CaseInsensitiveSet_hashCode_1_STest {

    @Test
    public void testHashCode() {
        // Create first set with mixed‑case strings
        CaseInsensitiveSet set1 = new CaseInsensitiveSet();
        set1.add("Apple");
        set1.add("Banana");
        set1.add("Cherry");

        // Create second set with the same logical elements but different casing
        CaseInsensitiveSet set2 = new CaseInsensitiveSet();
        set2.add("apple");
        set2.add("BANANA");
        set2.add("cHeRrY");

        // Hash codes must be equal because the sets are logically equal (case‑insensitive)
        assertEquals("Hash codes should match for case‑insensitive equal sets", set1.hashCode(), set2.hashCode());

        // Verify that repeated calls return the same value (hashCode contract)
        int firstCall = set1.hashCode();
        int secondCall = set1.hashCode();
        assertEquals("hashCode should be consistent across multiple invocations", firstCall, secondCall);

        // Create a third set that differs by one element
        CaseInsensitiveSet set3 = new CaseInsensitiveSet();
        set3.add("Apple");
        set3.add("Banana");
        // Note: "Cherry" is replaced with "Date"
        set3.add("Date");

        // The hash code must differ from set1 (and set2) because the element set is different
        assertNotEquals("Hash codes should differ when the underlying elements differ", set1.hashCode(), set3.hashCode());
    }
}
