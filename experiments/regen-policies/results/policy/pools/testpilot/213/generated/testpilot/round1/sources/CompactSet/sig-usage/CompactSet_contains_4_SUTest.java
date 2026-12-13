package com.cedarsoftware.util;

import com.cedarsoftware.util.CompactSet;
import org.junit.Test;
import static org.junit.Assert.*;

public class CompactSet_contains_4_SUTest {

    @Test
    public void testContains() {
        // Create an empty CompactSet
        CompactSet<String> set = new CompactSet<>();

        // Empty set should not contain anything, including null
        assertFalse("Empty set should not contain \"any\"", set.contains("any"));
        assertFalse("Empty set should not contain null", set.contains(null));

        // Add elements, including a null value and a duplicate
        set.add("first");
        set.add(null);
        set.add("second");
        set.add("first"); // duplicate, should have no effect

        // Verify that present elements are reported as contained
        assertTrue("Set should contain \"first\"", set.contains("first"));
        assertTrue("Set should contain \"second\"", set.contains("second"));
        assertTrue("Set should contain null", set.contains(null));

        // Verify that absent elements are reported as not contained
        assertFalse("Set should not contain \"third\"", set.contains("third"));
        assertFalse("Set should not contain an unrelated object", set.contains(new Object()));

        // If CompactSet supports removal, ensure that removal updates containment correctly
        // (the test will still pass if remove() is not supported; the conditional guards it)
        try {
            if (set.remove("first")) {
                assertFalse("After removal, set should not contain \"first\"", set.contains("first"));
            }
        } catch (UnsupportedOperationException ignored) {
            // Removal not supported – this is acceptable for the purpose of this test
        }
    }
}
