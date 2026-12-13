package com.cedarsoftware.util;

import com.cedarsoftware.util.CaseInsensitiveSet;
import org.junit.Test;
import static org.junit.Assert.*;

public class CaseInsensitiveSet_hashCode_1_SUTest {

    @Test
    public void testHashCode() {
        // Two empty sets must have the same hash code
        CaseInsensitiveSet empty1 = new CaseInsensitiveSet();
        CaseInsensitiveSet empty2 = new CaseInsensitiveSet();
        assertEquals("Empty sets should have identical hash codes", empty1.hashCode(), empty2.hashCode());

        // Populate both sets with the same logical elements, differing only by case
        empty1.add("Hello");
        empty1.add("World");
        empty2.add("hello");
        empty2.add("WORLD");

        // Because the set is case‑insensitive, the hash codes must be equal
        assertEquals("Case‑insensitive sets with same logical contents should have identical hash codes",
                empty1.hashCode(), empty2.hashCode());

        // Adding a new element to one set must change its hash code
        empty2.add("extra");
        assertNotEquals("Hash code must change when the set's logical contents change",
                empty1.hashCode(), empty2.hashCode());

        // Hash code must be stable across multiple invocations for an unchanged set
        int firstHash = empty1.hashCode();
        assertEquals("Hash code should be stable across calls", firstHash, empty1.hashCode());
    }
}
