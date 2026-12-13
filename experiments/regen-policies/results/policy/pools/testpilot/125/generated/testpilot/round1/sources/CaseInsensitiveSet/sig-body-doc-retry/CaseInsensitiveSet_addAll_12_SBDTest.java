package com.cedarsoftware.util;

import com.cedarsoftware.util.CaseInsensitiveSet;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Arrays;
import java.util.List;

public class CaseInsensitiveSet_addAll_12_SBDTest {

    @Test
    public void testAddAll() {
        // Create a fresh set and add an initial element
        CaseInsensitiveSet<String> set = new CaseInsensitiveSet<>();
        assertTrue(set.add("Hello"));
        assertEquals(1, set.size());

        // Add a collection containing new elements and a case‑duplicate
        List<String> firstBatch = Arrays.asList("World", "HELLO", "Test");
        boolean changedFirst = set.addAll(firstBatch);
        // "HELLO" is a case‑duplicate of "Hello", so only "World" and "Test" are new
        assertTrue(changedFirst);
        assertEquals(3, set.size());
        assertTrue(set.contains("hello")); // original element (case‑insensitive)
        assertTrue(set.contains("world"));
        assertTrue(set.contains("test"));

        // Add a collection that only contains duplicates (different cases)
        List<String> duplicateBatch = Arrays.asList("hello", "WORLD");
        boolean changedSecond = set.addAll(duplicateBatch);
        assertFalse(changedSecond);
        assertEquals(3, set.size());

        // Verify that a null collection triggers NullPointerException
        try {
            set.addAll(null);
            fail("Expected NullPointerException when passing a null collection");
        } catch (NullPointerException expected) {
            // expected exception
        }

        // Verify that a collection containing a null element does NOT throw,
        // but the null element is ignored and other non‑null elements are added.
        List<String> containsNull = Arrays.asList("new", null);
        boolean changedThird = set.addAll(containsNull);
        assertTrue(changedThird);                 // the non‑null element caused a change
        assertEquals(4, set.size());             // only "new" was added
        assertTrue(set.contains("new"));          // the new element is present
        assertFalse(set.contains(null));          // null is not stored in the set
    }
}
