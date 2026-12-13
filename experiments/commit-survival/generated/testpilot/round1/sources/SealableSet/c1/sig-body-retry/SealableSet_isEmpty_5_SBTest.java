package com.cedarsoftware.util;

import com.cedarsoftware.util.SealableSet;
import org.junit.Test;
import static org.junit.Assert.*;

import java.util.HashSet;

public class SealableSet_isEmpty_5_SBTest {

    @Test
    public void testIsEmpty() {
        // Create a SealableSet backed by an empty HashSet
        SealableSet<String> sealable = new SealableSet<String>(new HashSet<String>());

        // The set should report empty initially
        assertTrue("A newly created SealableSet must be empty", sealable.isEmpty());

        // Add an element and verify the set is no longer empty
        sealable.add("testElement");
        assertFalse("SealableSet should report not empty after adding an element", sealable.isEmpty());
    }
}
