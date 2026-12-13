package com.cedarsoftware.util;

import org.junit.Test;
import static org.junit.Assert.*;

import java.lang.reflect.Method;
import java.util.*;

public class SealableSet_removeAll_13_SBTest {

    @Test
    public void testRemoveAll() throws Exception {
        // create a SealableSet and populate it
        // SealableSet in this version is not generic, so we use the raw type
        SealableSet set = new SealableSet();
        set.add("a");
        set.add("b");
        set.add("c");

        // remove a collection that partially overlaps the set
        Collection<String> toRemove = Arrays.asList("a", "c", "x");
        boolean changed = set.removeAll(toRemove);
        assertTrue("removeAll should report a change when elements are removed", changed);
        assertEquals("Set should contain only the non‑removed element", 1, set.size());
        assertTrue("Remaining element should be 'b'", set.contains("b"));

        // remove a collection that does not intersect the set
        Collection<String> noMatch = Collections.singleton("z");
        boolean unchanged = set.removeAll(noMatch);
        assertFalse("removeAll should report no change when nothing is removed", unchanged);
        assertEquals("Set size should stay the same after a no‑op removeAll", 1, set.size());

        // seal the set and verify that further modifications are prohibited.
        // The seal() method is not public in this version, so we invoke it via reflection.
        Method sealMethod = set.getClass().getDeclaredMethod("seal");
        sealMethod.setAccessible(true);
        sealMethod.invoke(set);

        try {
            set.removeAll(Collections.singleton("b"));
            fail("Expected IllegalStateException when calling removeAll on a sealed set");
        } catch (IllegalStateException e) {
            // expected exception
        }
    }
}
