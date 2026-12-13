package com.cedarsoftware.util;

import com.cedarsoftware.util.CaseInsensitiveSet;
import org.junit.Test;

import java.util.Arrays;
import java.util.Collection;
import java.util.List;

import static org.junit.Assert.*;

public class CaseInsensitiveSet_containsAll_11_SBDTest {

    @Test
    public void testContainsAll() {
        // Prepare a case‑insensitive set with mixed‑case entries
        CaseInsensitiveSet<String> set = new CaseInsensitiveSet<>();
        set.add("Hello");
        set.add("World");

        // 1. Collection with same strings but different case → should be true
        List<String> sameValuesDifferentCase = Arrays.asList("hello", "WORLD");
        assertTrue("Set should contain all elements irrespective of case", set.containsAll(sameValuesDifferentCase));

        // 2. Collection that contains an element not present in the set → should be false
        List<String> containsExtra = Arrays.asList("hello", "world", "extra");
        assertFalse("Set should not contain an element that was never added", set.containsAll(containsExtra));

        // 3. Null collection should trigger NullPointerException
        try {
            set.containsAll(null);
            fail("Expected NullPointerException when passing null collection");
        } catch (NullPointerException expected) {
            // expected exception
        }

        // 4. Empty collection should always return true
        Collection<String> empty = Arrays.asList();
        assertTrue("Set should contain all elements of an empty collection", set.containsAll(empty));
    }
}
