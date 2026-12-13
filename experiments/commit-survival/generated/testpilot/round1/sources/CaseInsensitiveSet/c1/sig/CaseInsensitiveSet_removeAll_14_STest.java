package com.cedarsoftware.util;

import com.cedarsoftware.util.CaseInsensitiveSet;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.*;

public class CaseInsensitiveSet_removeAll_14_STest {

    @Test
    public void testRemoveAll() {
        // Arrange: create a case‑insensitive set with mixed‑case elements
        CaseInsensitiveSet<String> set = new CaseInsensitiveSet<>();
        set.add("Apple");
        set.add("Banana");
        set.add("Cherry");
        set.add(null);               // also test null handling

        // Act 1: remove a collection that contains one matching element (different case) and one non‑matching element
        Collection<String> toRemove1 = Arrays.asList("banana", "Durian");
        boolean changed1 = set.removeAll(toRemove1);

        // Assert 1: the method should report a change
        assertTrue("removeAll should return true when at least one element is removed", changed1);
        // The set should no longer contain "Banana" (any case) but still contain the others and null
        assertFalse("Set should not contain 'Banana' after removal", set.contains("Banana"));
        assertTrue("Set should still contain 'Apple'", set.contains("Apple"));
        assertTrue("Set should still contain 'Cherry'", set.contains("Cherry"));
        assertTrue("Set should still contain null", set.contains(null));
        assertEquals("Set size should be 3 after removing one element", 3, set.size());

        // Act 2: attempt to remove a collection that matches no elements
        Collection<String> toRemove2 = Collections.singletonList("fig");
        boolean changed2 = set.removeAll(toRemove2);

        // Assert 2: the method should report no change and the set should stay the same
        assertFalse("removeAll should return false when no elements are removed", changed2);
        assertTrue("Set should still contain 'Apple'", set.contains("Apple"));
        assertTrue("Set should still contain 'Cherry'", set.contains("Cherry"));
        assertTrue("Set should still contain null", set.contains(null));
        assertEquals("Set size should remain 3", 3, set.size());

        // Act 3: remove null via a collection containing null
        Collection<String> toRemove3 = Collections.singletonList(null);
        boolean changed3 = set.removeAll(toRemove3);

        // Assert 3: null should be removed and method should report a change
        assertTrue("removeAll should return true when null is removed", changed3);
        assertFalse("Set should no longer contain null", set.contains(null));
        assertEquals("Set size should be 2 after removing null", 2, set.size());
    }
}
