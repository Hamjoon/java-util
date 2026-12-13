package com.cedarsoftware.util;

import com.cedarsoftware.util.ConcurrentNavigableSetNullSafe;
import org.junit.Test;
import static org.junit.Assert.*;

import java.util.NavigableSet;
import java.util.TreeSet;

/**
 * Tests for {@link ConcurrentNavigableSetNullSafe#contains(Object)}.
 */
public class ConcurrentNavigableSetNullSafe_contains_21_SBTest {

    @Test
    public void testContains() {
        // Create a simple underlying NavigableSet implementation.
        NavigableSet<String> backingSet = new TreeSet<>();

        // Wrap it with the null‑safe implementation.
        ConcurrentNavigableSetNullSafe<String> set = new ConcurrentNavigableSetNullSafe<>(backingSet);

        // Populate the set with a non‑null element and a null element.
        set.add("apple");
        set.add(null);

        // 1. The set should report that it contains the non‑null element that was added.
        assertTrue("Set should contain the element \"apple\" that was added.", set.contains("apple"));

        // 2. The set should report that it does NOT contain a different non‑null element.
        assertFalse("Set should not contain the element \"banana\" which was never added.", set.contains("banana"));

        // 3. The set should correctly report that it contains null (null is masked internally).
        assertTrue("Set should contain null after it has been added.", set.contains(null));

        // 4. After removing the null element, the set should no longer contain null.
        set.remove(null);
        assertFalse("Set should not contain null after it has been removed.", set.contains(null));
    }
}
