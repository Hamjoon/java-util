package com.cedarsoftware.util;

import com.cedarsoftware.util.CaseInsensitiveSet;
import org.junit.Test;
import static org.junit.Assert.*;

public class CaseInsensitiveSet_hashCode_1_SBDTest {

    @Test
    public void testHashCode() {
        // Create two sets that contain the same logical strings but with different capitalisation
        CaseInsensitiveSet<String> set1 = new CaseInsensitiveSet<>();
        set1.add("One");
        set1.add("Two");
        set1.add("Three");

        CaseInsensitiveSet<String> set2 = new CaseInsensitiveSet<>();
        set2.add("one");
        set2.add("TWO");
        set2.add("tHrEe");

        // The two sets must be equal because the implementation is case‑insensitive
        assertEquals("Sets with the same logical elements should be equal", set1, set2);

        // Their hash codes must also be equal
        assertEquals("Hash codes must be equal for equal case‑insensitive sets",
                     set1.hashCode(), set2.hashCode());

        // Hash code must be stable across multiple invocations on the same instance
        int firstHash = set1.hashCode();
        int secondHash = set1.hashCode();
        assertEquals("Hash code should be stable across calls", firstHash, secondHash);
    }
}
