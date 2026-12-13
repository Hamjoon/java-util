package com.cedarsoftware.util;

import com.cedarsoftware.util.CaseInsensitiveSet;
import org.junit.Test;
import static org.junit.Assert.*;

public class CaseInsensitiveSet_size_3_SDTest {

    @Test
    public void testSize() {
        // Create an empty CaseInsensitiveSet
        CaseInsensitiveSet<String> set = new CaseInsensitiveSet<>();

        // Empty set should have size 0
        assertEquals("Empty set should have size 0", 0, set.size());

        // Add a first element
        set.add("Hello");
        assertEquals("After adding 'Hello', size should be 1", 1, set.size());

        // Add a second, distinct element
        set.add("world");
        assertEquals("After adding 'world', size should be 2", 2, set.size());

        // Add a case‑variant of the first element – should NOT increase size
        set.add("HELLO");
        assertEquals("Adding 'HELLO' (case‑variant) should not change size", 2, set.size());

        // Add a case‑variant of the second element – should NOT increase size
        set.add("World");
        assertEquals("Adding 'World' (case‑variant) should not change size", 2, set.size());

        // Add a completely new element
        set.add("foo");
        assertEquals("After adding 'foo', size should be 3", 3, set.size());
    }
}
