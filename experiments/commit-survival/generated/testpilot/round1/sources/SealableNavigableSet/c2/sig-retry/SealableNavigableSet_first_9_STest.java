package com.cedarsoftware.util;

import com.cedarsoftware.util.SealableNavigableSet;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.NoSuchElementException;

/**
 * Tests for {@link SealableNavigableSet#first()}.
 */
public class SealableNavigableSet_first_9_STest {

    @Test
    public void testFirst() {
        // ----- Normal (non‑empty) case -------------------------------------------------
        SealableNavigableSet<String> set = new SealableNavigableSet<String>();
        // Insert elements in non‑sorted order
        set.add("beta");
        set.add("alpha");
        set.add("gamma");

        // The first (lowest) element according to natural ordering should be "alpha"
        assertEquals("alpha", set.first());

        // ----- Empty set case ---------------------------------------------------------
        SealableNavigableSet<Integer> empty = new SealableNavigableSet<Integer>();

        try {
            empty.first();
            fail("Calling first() on an empty SealableNavigableSet should throw NoSuchElementException");
        } catch (NoSuchElementException expected) {
            // Expected exception – test passes
        }
    }
}
