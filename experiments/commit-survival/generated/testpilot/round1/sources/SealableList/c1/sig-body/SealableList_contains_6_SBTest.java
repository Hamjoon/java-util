package com.cedarsoftware.util;

import com.cedarsoftware.util.SealableList;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

public class SealableList_contains_6_SBTest {

    @Test
    public void testContains() {
        // Create a SealableList and populate it with a few elements
        SealableList<String> list = new SealableList<>();
        list.add("alpha");
        list.add("beta");

        // Verify that an element that was added is reported as present
        assertTrue("List should contain 'alpha'", list.contains("alpha"));

        // Verify that an element that was not added is reported as absent
        assertFalse("List should not contain 'gamma'", list.contains("gamma"));

        // Verify that null is correctly reported as absent (unless explicitly added)
        assertFalse("List should not contain null", list.contains(null));

        // Seal the list – after sealing the list becomes immutable but read‑only operations must still work
        list.seal();

        // Ensure contains still works on a sealed list
        assertTrue("Sealed list should still contain 'beta'", list.contains("beta"));
        assertFalse("Sealed list should not contain 'delta'", list.contains("delta"));
    }
}
