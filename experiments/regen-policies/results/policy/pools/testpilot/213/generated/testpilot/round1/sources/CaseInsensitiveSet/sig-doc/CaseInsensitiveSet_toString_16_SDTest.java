package com.cedarsoftware.util;

import com.cedarsoftware.util.CaseInsensitiveSet;
import org.junit.Test;
import static org.junit.Assert.*;

public class CaseInsensitiveSet_toString_16_SDTest {

    @Test
    public void testToString() {
        // Create a case‑insensitive set and add elements with varying case.
        CaseInsensitiveSet<String> set = new CaseInsensitiveSet<>();
        set.add("Hello");
        set.add("world");
        set.add("HELLO");   // duplicate of "Hello" (different case)
        set.add("Java");
        set.add("JAVA");    // duplicate of "Java"

        // The set should keep only the first occurrence of each case‑insensitive value,
        // preserving the original case of the first insertion.
        String expected = "[Hello, world, Java]";
        String actual = set.toString();

        // Verify the string representation matches the expected format and order.
        assertEquals("toString() should return elements in insertion order with original case preserved",
                     expected, actual);

        // Additional sanity check: the string must start with '[' and end with ']'
        assertTrue("String should start with '['", actual.startsWith("["));
        assertTrue("String should end with ']'", actual.endsWith("]"));
        // And elements should be separated by ", "
        assertTrue("Elements should be separated by ', '", actual.contains(", "));
    }
}
