package com.cedarsoftware.util;

import com.cedarsoftware.util.CaseInsensitiveSet;
import org.junit.Test;
import static org.junit.Assert.*;

public class CaseInsensitiveSet_hashCode_1_SBUTest {

    @Test
    public void testHashCode() {
        // Create two sets with the same logical elements but different casing
        CaseInsensitiveSet set1 = new CaseInsensitiveSet();
        set1.add("Apple");
        set1.add("Banana");

        CaseInsensitiveSet set2 = new CaseInsensitiveSet();
        set2.add("apple");   // lower‑case
        set2.add("BANANA");  // upper‑case

        // The hashCode implementation is case‑insensitive, so both sets must produce the same hash
        assertEquals(set1.hashCode(), set2.hashCode());

        // hashCode must be stable for an unchanged set
        int firstHash = set1.hashCode();
        int secondHash = set1.hashCode();
        assertEquals(firstHash, secondHash);

        // Modifying the set must change its hashCode
        set2.add("Cherry");
        assertNotEquals(set1.hashCode(), set2.hashCode());

        // Removing the element restores the original hashCode
        set2.remove("Cherry");
        assertEquals(set1.hashCode(), set2.hashCode());
    }
}
