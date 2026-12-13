package com.cedarsoftware.util;

import com.cedarsoftware.util.SealableNavigableSet;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.NavigableSet;
import java.util.TreeSet;

public class SealableNavigableSet_isEmpty_5_SBTest {

    @Test
    public void testIsEmpty() {
        // Create an empty underlying NavigableSet
        NavigableSet<Integer> underlying = new TreeSet<>();

        // Wrap it with SealableNavigableSet
        SealableNavigableSet<Integer> sealableSet = new SealableNavigableSet<Integer>(underlying);

        // The wrapped set should report empty initially
        assertTrue("SealableNavigableSet should be empty when underlying set is empty", sealableSet.isEmpty());

        // Add an element and verify that isEmpty reflects the change
        sealableSet.add(42);
        assertFalse("SealableNavigableSet should not be empty after adding an element", sealableSet.isEmpty());
    }
}
