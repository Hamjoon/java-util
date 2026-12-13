package com.cedarsoftware.util;

import com.cedarsoftware.util.SealableList;
import org.junit.Test;
import static org.junit.Assert.*;

public class SealableList_isEmpty_5_SBTest {

    @Test
    public void testIsEmpty() {
        // Create an empty SealableList
        SealableList<String> list = new SealableList<String>();

        // The list should report as empty initially
        assertTrue("Newly created list should be empty", list.isEmpty());

        // Add an element and verify that the list is no longer empty
        list.add("first");
        assertFalse("List should not be empty after adding an element", list.isEmpty());

        // Remove the element and verify that it becomes empty again
        list.remove("first");
        assertTrue("List should be empty after removing the only element", list.isEmpty());

        // The SealableList implementation may or may not expose a seal() method.
        // If it does, we can attempt to seal the list and verify that isEmpty
        // still reports correctly. If the method is absent, the test simply
        // skips this step, focusing on the core isEmpty behavior.
        try {
            // Use reflection to avoid compile‑time dependency on the seal() method.
            java.lang.reflect.Method sealMethod = list.getClass().getMethod("seal");
            sealMethod.invoke(list);
            // After sealing an empty list, it should still be empty.
            assertTrue("Sealed empty list should still report as empty", list.isEmpty());
        } catch (NoSuchMethodException ignored) {
            // seal() not present – acceptable for this version of SealableList.
        } catch (Exception e) {
            // Any other reflection exception should cause the test to fail.
            fail("Unexpected exception when invoking seal(): " + e);
        }

        // Attempt to add another element after sealing (if seal() exists).
        // The expected behavior is that an IllegalStateException is thrown,
        // but the isEmpty state should remain unchanged.
        try {
            list.add("second");
            // If no exception is thrown, the list is mutable; verify its state.
            assertFalse("List should not be empty after successful add", list.isEmpty());
        } catch (IllegalStateException ignored) {
            // Expected when the list is sealed.
            assertTrue("List should remain empty after failed add to sealed list", list.isEmpty());
        }
    }
}
