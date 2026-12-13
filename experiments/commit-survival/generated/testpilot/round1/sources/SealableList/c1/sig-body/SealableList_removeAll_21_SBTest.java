package com.cedarsoftware.util;

import com.cedarsoftware.util.SealableList;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.*;

public class SealableList_removeAll_21_SBTest {

    @Test
    public void testRemoveAll() {
        // ----- Normal operation -----
        SealableList<String> list = new SealableList<>();
        list.add("a");
        list.add("b");
        list.add("c");

        Collection<String> toRemove = Arrays.asList("b", "d");
        boolean changed = list.removeAll(toRemove);
        assertTrue("removeAll should return true when elements are removed", changed);
        assertEquals("List should contain two elements after removal", 2, list.size());
        assertTrue(list.contains("a"));
        assertTrue(list.contains("c"));
        assertFalse(list.contains("b"));

        // ----- No matching elements -----
        boolean unchanged = list.removeAll(Collections.singleton("z"));
        assertFalse("removeAll should return false when nothing is removed", unchanged);
        assertEquals("List size should remain unchanged", 2, list.size());

        // ----- Sealed list should reject removal -----
        SealableList<String> sealed = new SealableList<>();
        sealed.add("x");
        sealed.seal();

        try {
            sealed.removeAll(Collections.singleton("x"));
            fail("Expected IllegalStateException when calling removeAll on a sealed list");
        } catch (IllegalStateException expected) {
            // Expected exception – test passes
        }
    }
}
