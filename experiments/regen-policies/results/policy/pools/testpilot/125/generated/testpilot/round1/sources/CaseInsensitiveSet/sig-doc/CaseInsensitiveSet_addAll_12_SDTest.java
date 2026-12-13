package com.cedarsoftware.util;

import com.cedarsoftware.util.CaseInsensitiveSet;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;

/**
 * Tests for {@link CaseInsensitiveSet#addAll(Collection)}.
 */
public class CaseInsensitiveSet_addAll_12_SDTest {

    @Test
    public void testAddAll() {
        // Create a case‑insensitive set and pre‑populate it.
        CaseInsensitiveSet<String> set = new CaseInsensitiveSet<>();
        set.add("Alpha");
        set.add("Beta");

        // 1. Adding a collection with new elements (different case) should change the set.
        List<String> newElements = new ArrayList<>();
        newElements.add("gamma");   // new, lower‑case
        newElements.add("DELTA");   // new, upper‑case
        boolean changed = set.addAll(newElements);
        assertTrue("addAll should return true when new elements are added", changed);
        assertThat(set, Matchers.containsInAnyOrder("Alpha", "Beta", "gamma", "DELTA"));

        // 2. Adding a collection that only contains duplicates (case‑insensitive) should not change the set.
        List<String> duplicateElements = new ArrayList<>();
        duplicateElements.add("ALPHA"); // duplicate of "Alpha"
        duplicateElements.add("beta");  // duplicate of "Beta"
        duplicateElements.add("Gamma"); // duplicate of "gamma"
        changed = set.addAll(duplicateElements);
        assertFalse("addAll should return false when no new elements are added", changed);
        // Size must remain the same.
        assertEquals("Set size should remain unchanged after adding only duplicates", 4, set.size());

        // 3. Null collection should throw NullPointerException.
        try {
            set.addAll(null);
            fail("addAll(null) should throw NullPointerException");
        } catch (NullPointerException expected) {
            // expected
        }

        // 4. Collection containing a null element should also throw NullPointerException.
        List<String> containsNull = new ArrayList<>();
        containsNull.add("epsilon");
        containsNull.add(null);
        try {
            set.addAll(containsNull);
            fail("addAll(collectionWithNull) should throw NullPointerException");
        } catch (NullPointerException expected) {
            // expected
        }
    }
}
