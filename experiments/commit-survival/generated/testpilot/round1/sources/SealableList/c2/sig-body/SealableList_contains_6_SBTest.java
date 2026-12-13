package com.cedarsoftware.util;

import com.cedarsoftware.util.SealableList;
import org.junit.Test;
import static org.junit.Assert.*;

public class SealableList_contains_6_SBTest {

    @Test
    public void testContains() {
        // Create a fresh SealableList and verify the contract of contains(Object)
        SealableList<String> list = new SealableList<>();

        // Empty list should not contain any element
        assertFalse("Empty list should not contain \"foo\"", list.contains("foo"));

        // Populate the list
        list.add("foo");
        list.add("bar");

        // Positive matches
        assertTrue("List should contain \"foo\"", list.contains("foo"));
        assertTrue("List should contain \"bar\"", list.contains("bar"));

        // Negative match
        assertFalse("List should not contain \"baz\"", list.contains("baz"));

        // Null handling – add a null element and verify contains(null) works
        list.add(null);
        assertTrue("List should contain null after it is added", list.contains(null));

        // Seal the list – sealing should not affect read‑only operations like contains()
        list.seal();

        // Verify that contains still works after sealing
        assertTrue("Sealed list should still contain \"foo\"", list.contains("foo"));
        assertTrue("Sealed list should still contain null", list.contains(null));
        assertFalse("Sealed list should not contain \"qux\"", list.contains("qux"));
    }
}
