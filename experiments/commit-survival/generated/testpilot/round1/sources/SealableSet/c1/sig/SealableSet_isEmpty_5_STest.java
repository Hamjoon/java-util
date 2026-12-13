package com.cedarsoftware.util;

import com.cedarsoftware.util.SealableSet;
import org.junit.Test;
import static org.junit.Assert.*;

public class SealableSet_isEmpty_5_STest {

    @Test
    public void testIsEmpty() {
        // Create a fresh SealableSet – it should be empty.
        SealableSet<String> set = new SealableSet<>();
        assertTrue("A newly created SealableSet must be empty", set.isEmpty());

        // Add an element – now it must report non‑empty.
        set.add("first");
        assertFalse("SealableSet with one element must not be empty", set.isEmpty());

        // Remove the element – it should be empty again.
        set.remove("first");
        assertTrue("SealableSet should be empty after removing its only element", set.isEmpty());
    }
}
