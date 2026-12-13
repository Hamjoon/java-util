package com.cedarsoftware.util;

import com.cedarsoftware.util.ConcurrentSet;
import org.junit.Test;
import static org.junit.Assert.*;

public class ConcurrentSet_clear_16_STest {

    @Test
    public void testClear() {
        // Create a new ConcurrentSet and verify it starts empty
        ConcurrentSet<String> set = new ConcurrentSet<>();
        assertTrue(set.isEmpty());
        assertEquals(0, set.size());

        // Populate the set with a few elements
        set.add("one");
        set.add("two");
        set.add("three");
        assertEquals(3, set.size());
        assertTrue(set.contains("one"));
        assertTrue(set.contains("two"));
        assertTrue(set.contains("three"));

        // Invoke clear and verify the set is empty afterwards
        set.clear();
        assertTrue(set.isEmpty());
        assertEquals(0, set.size());
        assertFalse(set.contains("one"));
        assertFalse(set.contains("two"));
        assertFalse(set.contains("three"));

        // Calling clear on an already‑empty set should be a no‑op and not throw
        set.clear();
        assertTrue(set.isEmpty());

        // After clearing, the set should still be usable
        set.add("four");
        assertEquals(1, set.size());
        assertTrue(set.contains("four"));
    }
}
