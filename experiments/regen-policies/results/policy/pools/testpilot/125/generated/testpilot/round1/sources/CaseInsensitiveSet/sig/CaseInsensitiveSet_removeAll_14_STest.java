package com.cedarsoftware.util;

import com.cedarsoftware.util.CaseInsensitiveSet;
import org.junit.Test;
import static org.junit.Assert.*;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;

/**
 * Tests for {@link CaseInsensitiveSet#removeAll(java.util.Collection)}.
 */
public class CaseInsensitiveSet_removeAll_14_STest {

    @Test
    public void testRemoveAll() {
        // Arrange – create a case‑insensitive set with three distinct values
        CaseInsensitiveSet set = new CaseInsensitiveSet();
        set.add("Apple");
        set.add("Banana");
        set.add("Cherry");

        // Act – remove two values using different capitalisation
        List<String> toRemove = Arrays.asList("apple", "CHERRY");
        boolean changed = set.removeAll(toRemove);

        // Assert – the set reports a change, contains only the untouched element,
        // and the removal was case‑insensitive
        assertTrue("removeAll should return true when the set is modified", changed);
        assertEquals("Set should contain exactly one element after removal", 1, set.size());
        assertTrue("Remaining element should be 'Banana'", set.contains("Banana"));

        // Act – attempt to remove a value that is not present
        List<String> notPresent = Collections.singletonList("Durian");
        boolean changed2 = set.removeAll(notPresent);

        // Assert – no change reported and the set remains unchanged
        assertFalse("removeAll should return false when nothing is removed", changed2);
        assertEquals("Set size should stay the same when removing non‑existent elements", 1, set.size());

        // Act – finally remove the last element using a different case
        boolean changed3 = set.removeAll(Collections.singleton("BANANA"));

        // Assert – the set is now empty and the method reports a change
        assertTrue("removeAll should return true when the last element is removed", changed3);
        assertTrue("Set should be empty after removing the final element", set.isEmpty());
    }
}
