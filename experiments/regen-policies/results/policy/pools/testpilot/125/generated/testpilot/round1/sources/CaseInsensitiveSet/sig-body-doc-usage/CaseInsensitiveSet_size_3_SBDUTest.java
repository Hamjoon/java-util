package com.cedarsoftware.util;

import com.cedarsoftware.util.CaseInsensitiveSet;
import org.junit.Test;
import static org.junit.Assert.*;

public class CaseInsensitiveSet_size_3_SBDUTest {

    @Test
    public void testSize() {
        // Empty set should report size 0
        CaseInsensitiveSet<String> set = new CaseInsensitiveSet<>();
        assertEquals("Empty set should have size 0", 0, set.size());

        // Adding a first element increases size to 1
        set.add("Hello");
        assertEquals("After adding 'Hello', size should be 1", 1, set.size());

        // Adding a distinct element increases size
        set.add("world");
        assertEquals("After adding 'world', size should be 2", 2, set.size());

        // Adding a case‑variant of an existing element must NOT increase size
        set.add("HELLO");
        assertEquals("Adding 'HELLO' (case‑variant) should not change size", 2, set.size());

        // Adding another case‑variant should also leave size unchanged
        set.add("World");
        assertEquals("Adding 'World' (case‑variant) should not change size", 2, set.size());

        // Adding a completely new element increases size again
        set.add("Java");
        assertEquals("After adding 'Java', size should be 3", 3, set.size());

        // Removing an element decreases size
        set.remove("hello"); // case‑insensitive remove
        assertEquals("After removing 'hello', size should be 2", 2, set.size());

        // Clearing the set resets size to 0
        set.clear();
        assertEquals("After clear(), size should be 0", 0, set.size());
    }
}
