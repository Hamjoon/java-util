package com.cedarsoftware.util;

import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

/**
 * Tests the {@link SealableSet#clear()} method.
 */
public class SealableSet_clear_15_STest {

    @Test
    public void testClear() {
        // Create a SealableSet and populate it
        @SuppressWarnings("unchecked")
        SealableSet set = new SealableSet();          // raw type – the class is not generic in this version
        set.add(1);
        set.add(2);
        set.add(3);

        // Verify the set contains the added elements
        assertEquals("Set should contain three elements before clear", 3, set.size());
        assertTrue(set.contains(1));
        assertTrue(set.contains(2));
        assertTrue(set.contains(3));

        // Clear the set and verify it is empty
        set.clear();
        assertTrue("Set should be empty after clear", set.isEmpty());
        assertEquals("Size should be zero after clear", 0, set.size());

        // Re‑populate, seal the set and verify that clear() is prohibited
        set.add(4);
        set.add(5);

        // The SealableSet implementation may expose a `seal()` method directly or via an interface.
        // Use reflection to invoke it so the test compiles even if the method is not declared in the
        // compile‑time type.
        try {
            java.lang.reflect.Method sealMethod = set.getClass().getMethod("seal");
            sealMethod.invoke(set);
        } catch (Exception e) {
            fail("Failed to seal the set via reflection: " + e);
        }

        try {
            set.clear();
            fail("Expected IllegalStateException when calling clear() on a sealed set");
        } catch (IllegalStateException e) {
            // Expected exception – verify the message contains something indicative
            String msg = e.getMessage();
            assertThat(msg, Matchers.containsString("sealed"));
        }

        // Ensure the sealed set still contains its elements
        assertEquals("Sealed set should still contain two elements", 2, set.size());
        assertTrue(set.contains(4));
        assertTrue(set.contains(5));
    }
}
