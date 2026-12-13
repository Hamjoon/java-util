package com.cedarsoftware.util;

import com.cedarsoftware.util.ConcurrentList;
import org.junit.Test;
import static org.junit.Assert.*;

public class ConcurrentList_contains_6_STest {

    @Test
    public void testContains() {
        // Create an empty ConcurrentList
        ConcurrentList<String> list = new ConcurrentList<>();

        // Empty list should not contain any element
        assertFalse("Empty list should not contain \"foo\"", list.contains("foo"));

        // Populate the list
        list.add("alpha");
        list.add("beta");
        list.add("gamma");

        // Elements that were added must be reported as present
        assertTrue("List should contain \"alpha\"", list.contains("alpha"));
        assertTrue("List should contain \"beta\"", list.contains("beta"));
        assertTrue("List should contain \"gamma\"", list.contains("gamma"));

        // An element that was never added must be reported as absent
        assertFalse("List should not contain \"delta\"", list.contains("delta"));

        // Remove an element and verify that it is no longer reported as present
        list.remove("beta");
        assertFalse("List should not contain \"beta\" after removal", list.contains("beta"));

        // Verify behaviour with null (ConcurrentList may or may not allow nulls)
        try {
            list.add(null);
            assertTrue("List should contain null after adding it", list.contains(null));
            list.remove(null);
            assertFalse("List should not contain null after removal", list.contains(null));
        } catch (NullPointerException ignored) {
            // If the implementation forbids nulls, contains(null) must be false
            assertFalse("List should not contain null when nulls are not supported", list.contains(null));
        }
    }
}
