package com.cedarsoftware.util;

import com.cedarsoftware.util.CaseInsensitiveSet;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.*;

public class CaseInsensitiveSet_removeAll_14_SBTest {

    @Test
    public void testRemoveAll() {
        // Arrange: create a case‑insensitive set and populate it
        CaseInsensitiveSet<String> set = new CaseInsensitiveSet<>();
        set.add("Apple");
        set.add("Banana");
        set.add("Cherry");

        // Act: attempt to remove a mixture of present and absent elements,
        // using different capitalisations to verify case‑insensitivity
        List<String> toRemove = Arrays.asList("apple", "BANANA", "Durian");
        boolean firstCallResult = set.removeAll(toRemove);

        // Assert: the method should report that a modification occurred
        assertTrue("removeAll should return true when at least one element is removed", firstCallResult);
        // The set should now contain only the element that was not removed
        assertEquals("Set should contain exactly one element after removal", 1, set.size());
        assertTrue("Remaining element should be 'Cherry'", set.contains("Cherry"));
        assertFalse("Set should no longer contain 'Apple'", set.contains("Apple"));
        assertFalse("Set should no longer contain 'Banana'", set.contains("Banana"));

        // Act: call removeAll with a collection that does not match any element
        boolean secondCallResult = set.removeAll(Collections.singleton("fig"));

        // Assert: the method should report no modification and the set should stay unchanged
        assertFalse("removeAll should return false when no elements are removed", secondCallResult);
        assertEquals("Set size should remain unchanged after a no‑op removal", 1, set.size());
        assertTrue("Set should still contain 'Cherry'", set.contains("Cherry"));
    }
}
