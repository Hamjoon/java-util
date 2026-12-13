package com.cedarsoftware.util;

import com.cedarsoftware.util.CaseInsensitiveSet;
import org.junit.Test;
import static org.junit.Assert.*;

public class CaseInsensitiveSet_size_3_SDTest {

    @Test
    public void testSize() {
        // Empty set should report size 0
        CaseInsensitiveSet<String> set = new CaseInsensitiveSet<>();
        assertEquals("Empty set size should be 0", 0, set.size());

        // Add a first element
        set.add("Hello");
        assertEquals("After adding 'Hello', size should be 1", 1, set.size());

        // Add a distinct element
        set.add("world");
        assertEquals("After adding 'world', size should be 2", 2, set.size());

        // Adding the same word with different case must not increase size
        set.add("HELLO");
        assertEquals("Adding 'HELLO' (case‑insensitive duplicate) must not change size", 2, set.size());

        // Another case‑insensitive duplicate
        set.add("World");
        assertEquals("Adding 'World' (case‑insensitive duplicate) must not change size", 2, set.size());

        // Add a new distinct element
        set.add("Java");
        assertEquals("After adding 'Java', size should be 3", 3, set.size());

        // Removing an element (case‑insensitively) must decrease size
        set.remove("hello");
        assertEquals("After removing 'hello', size should be 2", 2, set.size());
    }
}
