package com.cedarsoftware.util;

import com.cedarsoftware.util.CaseInsensitiveSet;
import org.junit.Test;
import static org.junit.Assert.*;

public class CaseInsensitiveSet_equals_2_SDTest {

    @Test
    public void testEquals() {
        // Two sets with the same strings but different cases should be equal
        CaseInsensitiveSet set1 = new CaseInsensitiveSet();
        set1.add("Hello");
        set1.add("World");

        CaseInsensitiveSet set2 = new CaseInsensitiveSet();
        set2.add("hello");
        set2.add("WORLD");

        assertTrue("Sets with case‑insensitive matching elements must be equal", set1.equals(set2));
        assertTrue("Equality must be symmetric", set2.equals(set1));

        // Different size – not equal
        CaseInsensitiveSet set3 = new CaseInsensitiveSet();
        set3.add("hello");
        assertFalse("Sets of different size must not be equal", set1.equals(set3));

        // Same size but different element – not equal
        CaseInsensitiveSet set4 = new CaseInsensitiveSet();
        set4.add("hello");
        set4.add("planet");
        assertFalse("Sets with different elements must not be equal", set1.equals(set4));

        // Comparison with null – must be false
        assertFalse("Set must not be equal to null", set1.equals(null));

        // Comparison with an object of another type – must be false
        assertFalse("Set must not be equal to an object of a different class", set1.equals("Hello"));
    }
}
