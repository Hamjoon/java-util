package com.cedarsoftware.util;

import com.cedarsoftware.util.ConcurrentSet;
import org.junit.Test;
import static org.junit.Assert.*;

public class ConcurrentSet_clear_16_SBTest {

    @Test
    public void testClear() {
        // Arrange: create a set and populate it with several elements
        ConcurrentSet<String> set = new ConcurrentSet<>();
        assertTrue(set.isEmpty());

        set.add("alpha");
        set.add("beta");
        set.add("gamma");

        // Pre‑condition checks
        assertEquals(3, set.size());
        assertTrue(set.contains("alpha"));
        assertTrue(set.contains("beta"));
        assertTrue(set.contains("gamma"));

        // Act: clear the set
        set.clear();

        // Assert: the set should be empty and size should be zero
        assertTrue(set.isEmpty());
        assertEquals(0, set.size());

        // Verify that after clearing we can add new elements again
        set.add("delta");
        assertEquals(1, set.size());
        assertTrue(set.contains("delta"));
    }
}
