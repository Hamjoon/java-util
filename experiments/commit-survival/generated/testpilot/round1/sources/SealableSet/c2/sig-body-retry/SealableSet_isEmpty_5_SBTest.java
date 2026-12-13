package com.cedarsoftware.util;

import org.junit.Test;
import static org.junit.Assert.*;

public class SealableSet_isEmpty_5_SBTest {

    @Test
    public void testIsEmpty() {
        // 1. A newly created SealableSet must be empty.
        SealableSet<String> emptySet = new SealableSet<String>();
        assertTrue("A new SealableSet should be empty", emptySet.isEmpty());

        // 2. After adding an element it must report non‑empty.
        emptySet.add("first");
        assertFalse("SealableSet with an element should not be empty", emptySet.isEmpty());

        // 3. Sealing the set must not change the result of isEmpty().
        emptySet.seal();
        assertFalse("Sealed SealableSet with an element should still not be empty", emptySet.isEmpty());

        // 4. A sealed set that never received any elements must still be empty.
        SealableSet<Integer> sealedEmpty = new SealableSet<Integer>();
        sealedEmpty.seal();
        assertTrue("Sealed empty SealableSet should be empty", sealedEmpty.isEmpty());
    }
}
