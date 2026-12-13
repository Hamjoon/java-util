package com.cedarsoftware.util;

import com.cedarsoftware.util.ConcurrentSet;
import org.junit.Test;
import static org.junit.Assert.*;

public class ConcurrentSet_contains_6_SUTest {

    @Test
    public void testContains() {
        // Create a set and populate it with a mix of values, including null
        ConcurrentSet<String> set = new ConcurrentSet<>();
        assertTrue("Set should be empty initially", set.isEmpty());

        set.add("first");
        set.add(null);
        set.add("second");

        // Positive checks – the elements we added must be reported as present
        assertTrue("Set should contain the string \"first\"", set.contains("first"));
        assertTrue("Set should contain the string \"second\"", set.contains("second"));
        assertTrue("Set should contain null", set.contains(null));

        // Negative checks – values not added must be reported as absent
        assertFalse("Set should not contain a non‑added string", set.contains("third"));
        assertFalse("Set should not contain an Integer object", set.contains(42));

        // Remove an element and verify that it is no longer reported as present
        assertTrue("Removal should succeed for an existing element", set.remove("first"));
        assertFalse("Set should no longer contain \"first\" after removal", set.contains("first"));

        // Ensure other elements are still present after removal
        assertTrue("Set should still contain \"second\" after removal of another element", set.contains("second"));
        assertTrue("Set should still contain null after removal of another element", set.contains(null));

        // Verify that the set's size reflects the current contents
        assertEquals("Set size should be 2 after one removal", 2, set.size());
    }
}
