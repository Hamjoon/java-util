package com.cedarsoftware.util;

import com.cedarsoftware.util.SealableList;
import com.cedarsoftware.util.Sealable;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

@SuppressWarnings("unchecked")
public class SealableList_remove_18_STest {

    @Test
    public void testRemove() {
        // Create a SealableList and populate it
        SealableList list = new SealableList();
        list.add("alpha");
        list.add("beta");
        list.add("gamma");
        list.add("beta"); // duplicate to test first‑occurrence removal

        // Verify initial state
        assertEquals(4, list.size());
        assertTrue(list.contains("beta"));

        // Remove an element that exists (first occurrence)
        boolean removed = list.remove("beta");
        assertTrue("remove should return true for existing element", removed);
        assertEquals(3, list.size());
        // The first "beta" should be gone, the second should remain
        assertThat(list, contains("alpha", "gamma", "beta"));

        // Attempt to remove an element that is not present
        boolean notRemoved = list.remove("delta");
        assertFalse("remove should return false when element is absent", notRemoved);
        assertEquals(3, list.size());

        // Seal the list and verify that further modifications are prohibited
        ((Sealable) list).seal();

        try {
            list.remove("alpha");
            fail("Expected IllegalStateException when removing from a sealed list");
        } catch (IllegalStateException e) {
            // Expected exception – verify message contains hint about sealing (optional)
            assertThat(e.getMessage(), anyOf(
                    containsString("sealed"),
                    containsString("immutable")
            ));
        }

        // Ensure the list remains unchanged after the failed removal attempt
        assertEquals(3, list.size());
        assertThat(list, contains("alpha", "gamma", "beta"));
    }
}
