package com.cedarsoftware.util;

import com.cedarsoftware.util.CaseInsensitiveSet;
import org.junit.Test;
import static org.junit.Assert.*;

public class CaseInsensitiveSet_size_3_SBDTest {

    @Test
    public void testSize() {
        // Empty set should report size 0
        CaseInsensitiveSet<String> set = new CaseInsensitiveSet<>();
        assertEquals(0, set.size());

        // Add a first element
        set.add("Hello");
        assertEquals(1, set.size());

        // Add a different element
        set.add("world");
        assertEquals(2, set.size());

        // Adding the same word with different case must NOT increase size
        set.add("HELLO");
        assertEquals(2, set.size());

        // Same for the second word
        set.add("World");
        assertEquals(2, set.size());

        // Add a third distinct element
        set.add("test");
        assertEquals(3, set.size());

        // Removing an element (case‑insensitively) should decrement size
        set.remove("HELLO");
        assertEquals(2, set.size());

        // Clearing the set resets size to 0
        set.clear();
        assertEquals(0, set.size());
    }
}
