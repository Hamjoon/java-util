package com.cedarsoftware.util;

import com.cedarsoftware.util.SealableNavigableSet;
import com.cedarsoftware.util.Sealable;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.*;

public class SealableNavigableSet_retainAll_31_SBTest {

    @Test
    public void testRetainAll() {
        // ----- set‑up a normal (un‑sealed) SealableNavigableSet -----
        NavigableSet<Integer> backing = new TreeSet<>();
        backing.addAll(Arrays.asList(1, 2, 3));

        // the class under test – explicit generic type arguments for the constructor
        SealableNavigableSet<Integer> sealable = new SealableNavigableSet<Integer>(backing);

        // ----- retainAll when the set is NOT sealed -----
        Collection<Integer> toRetain = Arrays.asList(2, 3, 4);
        boolean changed = sealable.retainAll(toRetain);

        // retainAll should report that the set changed
        assertTrue("retainAll should return true when the set is modified", changed);
        // the resulting contents must be exactly the intersection of the original set and toRetain
        List<Integer> expected = Arrays.asList(2, 3);
        assertEquals("Set contents after retainAll are incorrect", expected, new ArrayList<>(sealable));

        // ----- seal the set and verify that retainAll now throws -----
        // SealableNavigableSet implements the Sealable interface; use it to seal the set
        ((Sealable) sealable).seal();

        try {
            sealable.retainAll(Collections.singleton(2));
            fail("Expected IllegalStateException (or subclass) when retainAll is invoked on a sealed set");
        } catch (IllegalStateException e) {
            // Expected path – the set is sealed, so retainAll must refuse the operation
        }
    }
}
