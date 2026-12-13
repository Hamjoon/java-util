package com.cedarsoftware.util;

import org.junit.Test;
import static org.junit.Assert.*;

import java.util.*;
import java.lang.reflect.Field;

/**
 * Test for {@link SealableSet#retainAll(Collection)} including the behavior when the set is sealed.
 */
public class SealableSet_retainAll_14_SBTest {

    @Test
    public void testRetainAll() throws Exception {
        // ----- non‑sealed behavior -------------------------------------------------
        // create a SealableSet with three elements
        SealableSet<String> set = new SealableSet<String>(new HashSet<String>());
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
                     new HashSet<>(Arrays.asList("a", "b")),
                     new HashSet<>(set));

        // ----- sealed behavior ----------------------------------------------------
        // Seal the set – further modifications must be prohibited.
        // The public API of SealableSet in this version does not expose a seal() method,
        // so we set the internal 'sealed' flag via reflection.
        Field sealedField = set.getClass().getDeclaredField("sealed");
        sealedField.setAccessible(true);
        sealedField.setBoolean(set, true);

        // attempt to retain a different collection; expect an IllegalStateException
        try {
            set.retainAll(Collections.singleton("a"));
            fail("Expected IllegalStateException when calling retainAll on a sealed set");
        } catch (IllegalStateException e) {
            // expected path – optionally verify the message contains the word "sealed"
            assertTrue("Exception message should mention sealed", e.getMessage().toLowerCase().contains("sealed"));
        }
    }
}
