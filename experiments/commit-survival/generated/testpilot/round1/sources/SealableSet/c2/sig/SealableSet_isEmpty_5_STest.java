package com.cedarsoftware.util;

import com.cedarsoftware.util.SealableSet;
import org.junit.Test;
import static org.junit.Assert.*;

public class SealableSet_isEmpty_5_STest {

    @Test
    public void testIsEmpty() {
        // 1. A newly created SealableSet must be empty.
        SealableSet<String> emptySet = new SealableSet<>();
        assertTrue("A newly created set should be empty", emptySet.isEmpty());

        // 2. After adding an element it must no longer be empty.
        emptySet.add("first");
        assertFalse("Set should not be empty after adding an element", emptySet.isEmpty());

        // 3. Sealing the set must not change the result of isEmpty().
        emptySet.seal();
        assertFalse("Sealed set should still report not empty", emptySet.isEmpty());

        // 4. A sealed set that never received elements must still report empty.
        SealableSet<Integer> sealedEmpty = new SealableSet<>();
        sealedEmpty.seal();
        assertTrue("A sealed empty set should report empty", sealedEmpty.isEmpty());
    }
}
