package com.cedarsoftware.util;

import org.junit.Test;

import java.lang.reflect.Method;

import static org.junit.Assert.*;

public class SealableSet_clear_15_SBTest {

    @Test
    public void testClear() throws Exception {
        // Create a SealableSet and populate it
        SealableSet<String> set = new SealableSet<String>();
        set.add("alpha");
        set.add("beta");
        assertEquals("Set should contain two elements before clear", 2, set.size());

        // Clear when the set is NOT sealed
        set.clear();
        assertTrue("Set should be empty after clear()", set.isEmpty());

        // Add an element again to verify the set still works after a clear
        set.add("gamma");
        assertEquals("Set should contain one element after re‑adding", 1, set.size());

        // Seal the set (using reflection so the test compiles even if the method is not public)
        Method sealMethod = set.getClass().getMethod("seal");
        sealMethod.invoke(set);

        // Verify that clear() now throws an exception
        try {
            set.clear();
            fail("Expected IllegalStateException when calling clear() on a sealed set");
        } catch (IllegalStateException expected) {
            // Expected path – the set is sealed, so clear() must fail
        }

        // Ensure the element added before sealing is still present
        assertEquals("Sealed set should still contain the element added before sealing", 1, set.size());
        assertTrue("Sealed set should still contain 'gamma'", set.contains("gamma"));
    }
}
