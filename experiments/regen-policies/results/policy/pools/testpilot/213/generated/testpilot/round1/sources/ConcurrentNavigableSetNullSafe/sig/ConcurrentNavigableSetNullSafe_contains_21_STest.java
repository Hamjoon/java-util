package com.cedarsoftware.util;

import com.cedarsoftware.util.ConcurrentNavigableSetNullSafe;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.concurrent.ConcurrentSkipListSet;

public class ConcurrentNavigableSetNullSafe_contains_21_STest {

    @Test
    public void testContains() {
        // Set up an underlying concurrent navigable set with a couple of elements.
        ConcurrentSkipListSet<String> underlying = new ConcurrentSkipListSet<>();
        underlying.add("apple");
        underlying.add("banana");

        // Wrap it with the null‑safe implementation.
        ConcurrentNavigableSetNullSafe<String> safeSet = new ConcurrentNavigableSetNullSafe<>(underlying);

        // Positive case – element that is present.
        assertTrue("safeSet should contain 'apple'", safeSet.contains("apple"));

        // Negative case – element that is not present.
        assertFalse("safeSet should not contain 'cherry'", safeSet.contains("cherry"));

        // Null case – should return false and not throw NPE.
        assertFalse("safeSet should return false for null", safeSet.contains(null));
    }
}
