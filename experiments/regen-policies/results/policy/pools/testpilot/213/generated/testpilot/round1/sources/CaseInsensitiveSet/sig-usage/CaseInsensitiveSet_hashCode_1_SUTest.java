package com.cedarsoftware.util;

import com.cedarsoftware.util.CaseInsensitiveSet;
import org.junit.Test;
import static org.junit.Assert.*;

public class CaseInsensitiveSet_hashCode_1_SUTest {

    @Test
    public void testHashCode() {
        // Two sets with the same logical elements (ignoring case) must be equal and have identical hash codes
        CaseInsensitiveSet set1 = new CaseInsensitiveSet();
        set1.add("Apple");
        set1.add("Banana");
        set1.add("Cherry");

        CaseInsensitiveSet set2 = new CaseInsensitiveSet();
        set2.add("apple");   // different case
        set2.add("BANANA");  // different case
        set2.add("cHeRrY");  // different case

        // Verify logical equality
        assertEquals("Sets with case‑insensitive equivalents should be equal", set1, set2);
        // Verify hashCode contract
        assertEquals("Equal sets must have identical hash codes", set1.hashCode(), set2.hashCode());

        // Changing the content must affect the hash code
        int originalHash = set1.hashCode();
        set1.add("Date"); // new element, should change hash
        assertNotEquals("Hash code must change when the set content changes", originalHash, set1.hashCode());

        // Removing an element must also affect the hash code
        int afterAddHash = set1.hashCode();
        set1.remove("banana"); // remove an existing element (case‑insensitive)
        assertNotEquals("Hash code must change when an element is removed", afterAddHash, set1.hashCode());
    }
}
