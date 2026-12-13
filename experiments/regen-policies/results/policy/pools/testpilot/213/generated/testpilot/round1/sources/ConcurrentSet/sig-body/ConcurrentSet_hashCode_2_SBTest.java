package com.cedarsoftware.util;

import com.cedarsoftware.util.ConcurrentSet;
import org.junit.Test;
import static org.junit.Assert.*;

public class ConcurrentSet_hashCode_2_SBTest {

    @Test
    public void testHashCode() {
        // Create a set with two non‑null elements and a null element
        ConcurrentSet<String> set = new ConcurrentSet<>();
        set.add("foo");
        set.add("bar");
        set.add(null);

        // Expected hash code is the sum of the hash codes of the non‑null elements
        int expected = "foo".hashCode() + "bar".hashCode(); // null contributes 0
        assertEquals("Hash code should be sum of element hash codes (null = 0)", expected, set.hashCode());

        // Verify that insertion order does not affect the hash code
        ConcurrentSet<String> set2 = new ConcurrentSet<>();
        set2.add(null);
        set2.add("bar");
        set2.add("foo");
        assertEquals("Hash code must be order‑independent", set.hashCode(), set2.hashCode());

        // Removing an element must change the hash code accordingly
        set.remove("foo");
        int expectedAfterRemoval = "bar".hashCode(); // only "bar" remains (null still 0)
        assertEquals("Hash code after removal should reflect remaining elements", expectedAfterRemoval, set.hashCode());
    }
}
