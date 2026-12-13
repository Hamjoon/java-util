package com.cedarsoftware.util;

import com.cedarsoftware.util.CompactSet;
import org.junit.Test;
import static org.junit.Assert.*;

public class CompactSet_contains_4_SBUTest {

    @Test
    public void testContains() {
        // Create an empty CompactSet of Strings
        CompactSet<String> set = new CompactSet<>();

        // Empty set must not contain any element
        assertFalse("Empty set should not contain \"alpha\"", set.contains("alpha"));
        assertFalse("Empty set should not contain null", set.contains(null));

        // Add a regular element and verify containment
        set.add("alpha");
        assertTrue("Set should contain \"alpha\" after addition", set.contains("alpha"));
        assertFalse("Set should not contain \"beta\" (not added yet)", set.contains("beta"));

        // Add a second element and verify both are present
        set.add("beta");
        assertTrue("Set should contain \"beta\" after addition", set.contains("beta"));
        assertTrue("Set should still contain \"alpha\"", set.contains("alpha"));

        // Add a null element and verify that null is now reported as present
        set.add(null);
        assertTrue("Set should contain null after addition", set.contains(null));

        // Verify that contains correctly returns false for an object of a different type
        assertFalse("Set should not claim to contain an Integer", set.contains(123));

        // Verify that contains works for a new String instance with the same content
        String anotherAlpha = new String("alpha");
        assertTrue("Set should contain a different String instance with same content", set.contains(anotherAlpha));
    }
}
