package com.cedarsoftware.util;

import com.cedarsoftware.util.SealableSet;
import org.junit.Test;
import static org.junit.Assert.*;

public class SealableSet_contains_6_SBTest {

    @Test
    public void testContains() {
        // Create a SealableSet and populate it with a few elements
        SealableSet<String> set = new SealableSet<>();
        set.add("apple");
        set.add("banana");
        set.add("cherry");

        // Positive cases – the set should contain the elements we added
        assertTrue("Set should contain 'apple'", set.contains("apple"));
        assertTrue("Set should contain 'banana'", set.contains("banana"));
        assertTrue("Set should contain 'cherry'", set.contains("cherry"));

        // Negative cases – the set should not contain elements that were never added
        assertFalse("Set should not contain 'date'", set.contains("date"));
        assertFalse("Set should not contain null", set.contains(null));
        assertFalse("Set should not contain an object of a different type", set.contains(123));

        // Seal the set and verify that contains still works correctly after sealing
        set.seal();
        assertTrue("After sealing, set should still contain 'apple'", set.contains("apple"));
        assertFalse("After sealing, set should still not contain 'fig'", set.contains("fig"));
    }
}
