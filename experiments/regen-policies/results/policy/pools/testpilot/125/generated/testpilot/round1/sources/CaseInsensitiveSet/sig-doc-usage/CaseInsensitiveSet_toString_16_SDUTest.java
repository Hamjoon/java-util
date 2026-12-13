package com.cedarsoftware.util;

import com.cedarsoftware.util.CaseInsensitiveSet;
import org.junit.Test;
import static org.junit.Assert.*;

public class CaseInsensitiveSet_toString_16_SDUTest {

    @Test
    public void testToString() {
        // Empty set should produce "[]"
        CaseInsensitiveSet set = new CaseInsensitiveSet();
        assertEquals("[]", set.toString());

        // Add elements with varying case
        set.add("Apple");
        set.add("banana");
        // Adding a case‑insensitive duplicate must not change the set
        set.add("APPLE");
        set.add("BANANA");

        // The original case of the first occurrence is preserved
        // and the iteration order follows insertion order of the first unique values
        assertEquals("[Apple, banana]", set.toString());
        assertEquals(2, set.size());

        // Adding a new distinct element should appear at the end
        set.add("Cherry");
        assertEquals("[Apple, banana, Cherry]", set.toString());
        assertEquals(3, set.size());
    }
}
