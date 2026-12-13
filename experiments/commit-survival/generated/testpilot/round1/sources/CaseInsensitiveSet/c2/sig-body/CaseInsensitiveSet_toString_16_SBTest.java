package com.cedarsoftware.util;

import com.cedarsoftware.util.CaseInsensitiveSet;
import org.junit.Test;
import static org.junit.Assert.*;

public class CaseInsensitiveSet_toString_16_SBTest {

    @Test
    public void testToString() {
        // Empty set should produce "[]"
        CaseInsensitiveSet empty = new CaseInsensitiveSet();
        assertEquals("[]", empty.toString());

        // Add elements with varying case
        CaseInsensitiveSet set = new CaseInsensitiveSet();
        set.add("Apple");
        set.add("banana");
        set.add("APPLE"); // duplicate, different case

        // The set should treat "Apple" and "APPLE" as the same element
        assertEquals(2, set.size());

        // The toString() implementation delegates to the underlying map's keySet()
        // which preserves the original case of the first inserted value.
        // Expected order is insertion order: "Apple" then "banana".
        assertEquals("[Apple, banana]", set.toString());
    }
}
