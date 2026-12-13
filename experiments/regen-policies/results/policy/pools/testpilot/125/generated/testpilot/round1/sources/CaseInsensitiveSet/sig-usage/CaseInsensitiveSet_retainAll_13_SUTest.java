package com.cedarsoftware.util;

import com.cedarsoftware.util.CaseInsensitiveSet;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.*;

public class CaseInsensitiveSet_retainAll_13_SUTest {

    @Test
    public void testRetainAll() {
        // Create a case‑insensitive set with mixed‑case elements
        CaseInsensitiveSet<String> set = new CaseInsensitiveSet<>();
        set.addAll(Arrays.asList("One", "Two", "Three"));

        // Retain only elements that appear in the supplied collection,
        // using different case to verify case‑insensitive matching.
        Collection<String> toRetain = Arrays.asList("two", "FOUR");
        boolean changed = set.retainAll(toRetain);

        // The set should have changed (removed "One" and "Three")
        assertTrue("retainAll should report a change", changed);
        // Only "Two" (original case) must remain
        assertEquals("Set should contain exactly one element", 1, set.size());
        assertTrue("Set must still contain the original 'Two'", set.contains("Two"));
        assertFalse("Set must not contain 'One'", set.contains("One"));
        assertFalse("Set must not contain 'Three'", set.contains("Three"));

        // Calling retainAll again with a collection that already matches the set
        // (different case) must not modify the set and must return false.
        Collection<String> sameElements = Collections.singletonList("tWo");
        boolean changedAgain = set.retainAll(sameElements);
        assertFalse("retainAll should report no change when set already matches", changedAgain);
        assertEquals("Set size must remain unchanged", 1, set.size());
        assertTrue("Set must still contain 'Two'", set.contains("Two"));
    }
}
