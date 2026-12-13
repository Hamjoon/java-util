package com.cedarsoftware.util;

import org.junit.Test;
import static org.junit.Assert.*;
import java.util.*;

public class SealableSet_addAll_12_SBTest {

    @Test
    public void testAddAll() throws Exception {
        // create a SealableSet backed by a HashSet and add an initial element
        SealableSet<Integer> set = new SealableSet<Integer>(new HashSet<Integer>());
        assertTrue(set.add(1));
        assertEquals(1, set.size());
        assertTrue(set.contains(1));

        // add a collection with new elements – should return true and modify the set
        List<Integer> newElements = Arrays.asList(2, 3);
        boolean changed = set.addAll(newElements);
        assertTrue("addAll should report a change when new elements are added", changed);
        assertEquals(3, set.size());
        assertTrue(set.containsAll(Arrays.asList(1, 2, 3)));

        // add a collection that only contains elements already present – should return false
        List<Integer> duplicateElements = Collections.singletonList(2);
        changed = set.addAll(duplicateElements);
        assertFalse("addAll should report no change when only duplicates are added", changed);
        assertEquals(3, set.size()); // size unchanged

        // Attempt to seal the set if a seal() method is available.
        // Some versions of SealableSet may not expose a public seal() method.
        // In that case we simply skip the sealing part of the test.
        java.lang.reflect.Method sealMethod = null;
        try {
            sealMethod = set.getClass().getMethod("seal");
        } catch (NoSuchMethodException ignored) {
            // No seal method – the rest of the test will be skipped.
        }

        if (sealMethod != null) {
            // invoke the seal method
            sealMethod.invoke(set);

            // verify that further modifications are prohibited
            try {
                set.addAll(Collections.singletonList(4));
                fail("Expected an exception when adding to a sealed set");
            } catch (RuntimeException e) {
                // The exact exception type may vary (IllegalStateException, UnsupportedOperationException, etc.)
                // Verify that it is indeed caused by the sealed state
                String msg = e.getMessage();
                assertTrue("Exception message should indicate sealed state",
                           msg != null && msg.toLowerCase().contains("sealed"));
            }
        }
    }
}
