package com.cedarsoftware.util;

import com.cedarsoftware.util.SealableSet;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.*;

public class SealableSet_retainAll_14_SBTest {

    @Test
    public void testRetainAll() {
        // ----- non‑sealed behavior -------------------------------------------------
        // create a SealableSet with three elements
        SealableSet<String> set = new SealableSet<>(new HashSet<>());
        set.add("a");
        set.add("b");
        set.add("c");

        // retain only "a" and "b"
        Collection<String> toKeep = Arrays.asList("a", "b");
        boolean changed = set.retainAll(toKeep);

        // retainAll should report that the set changed
        assertTrue("retainAll should return true when the set is modified", changed);
        // the set must now contain exactly "a" and "b"
        assertEquals("Set should contain exactly two elements after retainAll", 
                     new HashSet<>(Arrays.asList("a", "b")), new HashSet<>(set));

        // ----- sealed behavior ----------------------------------------------------
        // seal the set – further modifications must be prohibited
        set.seal();

        // attempt to retain a different collection; expect an IllegalStateException
        try {
            set.retainAll(Collections.singleton("a"));
            fail("Expected IllegalStateException when calling retainAll on a sealed set");
        } catch (IllegalStateException e) {
            // expected path – optionally verify the message
            assertTrue(e.getMessage().contains("sealed"));
        }
    }
}
