package com.cedarsoftware.util;

import com.cedarsoftware.util.CaseInsensitiveSet;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.*;

public class CaseInsensitiveSet_addAll_12_SBDUTest {

    @Test
    public void testAddAll() {
        // Create an empty case‑insensitive set
        CaseInsensitiveSet<String> set = new CaseInsensitiveSet<>();

        // 1. Adding a collection with case‑duplicate elements
        List<String> firstBatch = Arrays.asList("Hello", "world", "HELLO");
        boolean changed = set.addAll(firstBatch);
        assertTrue("addAll should report a change when new elements are added", changed);
        assertEquals("Set should contain only two distinct case‑insensitive values", 2, set.size());
        assertTrue("Set should contain 'hello' (case‑insensitive)", set.contains("hello"));
        assertTrue("Set should contain 'WORLD' (case‑insensitive)", set.contains("WORLD"));

        // 2. Adding a collection where some elements already exist (case‑insensitively)
        List<String> secondBatch = Arrays.asList("WORLD", "new");
        boolean changedAgain = set.addAll(secondBatch);
        assertTrue("addAll should report a change when at least one new element is added", changedAgain);
        assertEquals("Set should now contain three distinct values", 3, set.size());
        assertTrue("Set should contain the newly added element 'new'", set.contains("new"));

        // 3. Adding an empty collection – should not change the set
        boolean unchanged = set.addAll(Collections.emptyList());
        assertFalse("addAll should return false when the collection is empty and no change occurs", unchanged);
        assertEquals("Set size must remain unchanged after adding an empty collection", 3, set.size());

        // 4. Null collection argument – should throw NullPointerException
        try {
            set.addAll(null);
            fail("addAll(null) must throw NullPointerException");
        } catch (NullPointerException expected) {
            // expected
        }

        // 5. Collection containing a null element – should be accepted (null is a valid element)
        List<String> containsNull = Arrays.asList("a", null);
        boolean changedWithNull = set.addAll(containsNull);
        assertTrue("addAll should report a change when new elements (including null) are added", changedWithNull);
        assertEquals("Set should now contain five distinct values (including null)", 5, set.size());
        assertTrue("Set should contain the newly added element 'a'", set.contains("a"));
        assertTrue("Set should contain the newly added null element", set.contains(null));
    }
}
