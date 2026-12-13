package com.cedarsoftware.util;

import com.cedarsoftware.util.CompactSet;
import org.junit.Test;
import static org.junit.Assert.*;

public class CompactSet_toString_17_SBUTest {

    @Test
    public void testToString() {
        // Empty set should produce "[]"
        CompactSet<String> set = new CompactSet<>();
        assertEquals("[]", set.toString());

        // Add elements and verify the exact string representation (insertion order)
        set.add("first");
        set.add("second");
        set.add("third");
        assertEquals("[first, second, third]", set.toString());

        // Removing an element must be reflected in the string
        set.remove("second");
        assertEquals("[first, third]", set.toString());

        // Adding a duplicate element must not change the representation
        set.add("first");
        assertEquals("[first, third]", set.toString());

        // Adding a null element (if supported) should appear as "null"
        set.add(null);
        assertEquals("[first, third, null]", set.toString());
    }
}
