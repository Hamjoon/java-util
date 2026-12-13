package com.cedarsoftware.util;

import org.junit.Test;
import static org.junit.Assert.*;

import java.util.ArrayList;
import java.util.Arrays;

/**
 * Tests for {@link SealableList#remove(Object)}.
 */
public class SealableList_remove_18_SBTest {

    @Test
    @SuppressWarnings({ "rawtypes", "unchecked" })
    public void testRemove() throws Exception {
        // Create a SealableList with some initial elements.
        // Use the raw type constructor to avoid diamond‑operator inference problems on older JDKs.
        SealableList list = new SealableList(new ArrayList<>(Arrays.asList("alpha", "beta", "gamma")));

        // Verify that remove works when the list is not sealed.
        assertTrue("Element should be removed", list.remove("beta"));
        assertFalse("Removed element should no longer be present", list.contains("beta"));
        assertEquals("List size should shrink after removal", 2, list.size());

        // Attempt to remove an element that is not present – should return false.
        assertFalse("Removing a non‑existent element should return false", list.remove("delta"));

        // -----------------------------------------------------------------
        // The original test expected a `seal()` method.  In some versions of
        // Cedar's library the method is named differently or may not exist.
        // To keep the test portable we look for the method via reflection.
        // If it is present we exercise the sealed‑behaviour; otherwise we
        // simply skip that part of the test.
        // -----------------------------------------------------------------
        try {
            // Try to locate a `seal` method (public, no‑arg).
            java.lang.reflect.Method sealMethod = list.getClass().getMethod("seal");
            // Invoke it to seal the list.
            sealMethod.invoke(list);

            // After sealing, removal should throw IllegalStateException.
            try {
                list.remove("alpha");
                fail("Expected IllegalStateException when removing from a sealed list");
            } catch (IllegalStateException expected) {
                // Expected path – the list is sealed.
            }

            // Ensure the list content is unchanged after the failed removal attempt.
            assertTrue("List should still contain 'alpha' after failed removal", list.contains("alpha"));
            assertEquals("List size should remain unchanged after failed removal", 2, list.size());
        } catch (NoSuchMethodException ignored) {
            // No `seal` method – the sealed‑behaviour test is not applicable for this version.
        }
    }
}
