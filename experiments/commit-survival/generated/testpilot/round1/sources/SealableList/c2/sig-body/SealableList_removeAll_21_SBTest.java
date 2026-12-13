package com.cedarsoftware.util;

import com.cedarsoftware.util.SealableList;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Arrays;
import java.util.Collection;

/**
 * Tests for {@link SealableList#removeAll(Collection)}.
 */
public class SealableList_removeAll_21_SBTest {

    @Test
    public void testRemoveAll() {
        // ----- non‑sealed behavior -----
        SealableList<String> list = new SealableList<>();
        list.add("alpha");
        list.add("beta");
        list.add("gamma");
        list.add("delta");

        // collection to remove contains two existing elements and one absent element
        Collection<String> toRemove = Arrays.asList("alpha", "gamma", "omega");

        // removeAll should return true because at least one element was removed
        boolean changed = list.removeAll(toRemove);
        assertTrue("removeAll should report a change when elements are removed", changed);
        // after removal only "beta" and "delta" should remain, in original order
        assertEquals("List should contain exactly two elements after removal", 2, list.size());
        assertEquals("First remaining element should be 'beta'", "beta", list.get(0));
        assertEquals("Second remaining element should be 'delta'", "delta", list.get(1));

        // ----- sealed behavior -----
        list.seal(); // now the list is immutable
        try {
            list.removeAll(toRemove);
            fail("Expected an IllegalStateException (or subclass) when calling removeAll on a sealed list");
        } catch (IllegalStateException | UnsupportedOperationException e) {
            // Expected path – the list is sealed and modification is prohibited
        }
    }
}
