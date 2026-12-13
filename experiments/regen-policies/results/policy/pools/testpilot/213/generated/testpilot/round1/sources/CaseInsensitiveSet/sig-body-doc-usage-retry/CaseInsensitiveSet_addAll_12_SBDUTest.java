package com.cedarsoftware.util;

import com.cedarsoftware.util.CaseInsensitiveSet;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Arrays;
import java.util.List;

/**
 * Tests for {@link CaseInsensitiveSet#addAll(java.util.Collection)}.
 */
public class CaseInsensitiveSet_addAll_12_SBDUTest {

    @Test
    public void testAddAll() {
        // Create a case‑insensitive set and add an initial element.
        CaseInsensitiveSet<String> set = new CaseInsensitiveSet<>();
        set.add("Hello");

        // 1️⃣ Add a collection containing new values and a duplicate (different case).
        List<String> firstBatch = Arrays.asList("world", "HELLO", "test");
        boolean changedFirst = set.addAll(firstBatch);

        // The set should report a change and contain exactly three distinct elements.
        assertTrue("addAll should return true when the set is modified", changedFirst);
        assertEquals("Set should contain three distinct elements", 3, set.size());
        assertTrue("Set should contain 'hello' (case‑insensitive)", set.contains("hello"));
        assertTrue("Set should contain 'WORLD' (case‑insensitive)", set.contains("WORLD"));
        assertTrue("Set should contain 'Test' (case‑insensitive)", set.contains("Test"));

        // 2️⃣ Add a collection that only contains duplicates (different case).
        List<String> duplicateBatch = Arrays.asList("HELLO", "World");
        boolean changedSecond = set.addAll(duplicateBatch);

        // No new elements are added, so the method must return false and the size stay the same.
        assertFalse("addAll should return false when no new elements are added", changedSecond);
        assertEquals("Set size must remain unchanged after adding only duplicates", 3, set.size());

        // 3️⃣ Verify that a null collection causes NullPointerException.
        try {
            set.addAll(null);
            fail("addAll(null) should throw NullPointerException");
        } catch (NullPointerException expected) {
            // Expected exception.
        }

        // 4️⃣ Verify that a collection containing a null element is handled correctly.
        // The current implementation treats null as a regular element, so the set should grow
        // and the method should return true.
        List<String> containsNull = Arrays.asList("foo", null);
        boolean changedThird = set.addAll(containsNull);

        assertTrue("addAll should return true when new elements (including null) are added", changedThird);
        assertEquals("Set size must increase by two (\"foo\" and null)", 5, set.size());
        assertTrue("Set should contain 'foo' (case‑insensitive)", set.contains("foo"));
        assertTrue("Set should contain null element", set.contains(null));
    }
}
