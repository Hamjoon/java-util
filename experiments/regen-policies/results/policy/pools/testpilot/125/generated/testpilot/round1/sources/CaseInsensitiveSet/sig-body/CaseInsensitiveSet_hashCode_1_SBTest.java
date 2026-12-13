package com.cedarsoftware.util;

import com.cedarsoftware.util.CaseInsensitiveSet;
import org.junit.Test;
import static org.junit.Assert.*;

import java.util.HashSet;
import java.util.Set;

/**
 * Tests for {@link CaseInsensitiveSet#hashCode()}.
 */
public class CaseInsensitiveSet_hashCode_1_SBTest {

    @Test
    public void testHashCode() {
        // Create a case‑insensitive set and add elements with varying case.
        CaseInsensitiveSet<String> ciSet = new CaseInsensitiveSet<>();
        ciSet.add("Apple");
        ciSet.add("banana");
        ciSet.add("APPLE");   // duplicate in different case – should be ignored

        // Expected hash code: the hash code of a normal Set containing the
        // lower‑cased representations of the stored elements.
        Set<String> expectedSet = new HashSet<>();
        expectedSet.add("apple");
        expectedSet.add("banana");
        int expectedHash = expectedSet.hashCode();

        // Verify that the hash code matches the expectation.
        assertEquals("Hash code should reflect the case‑insensitive contents",
                     expectedHash, ciSet.hashCode());

        // Mutate the set and ensure the hash code updates accordingly.
        ciSet.add("Cherry");
        expectedSet.add("cherry");
        int updatedExpectedHash = expectedSet.hashCode();
        assertEquals("Hash code should change after adding a new element",
                     updatedExpectedHash, ciSet.hashCode());

        // Removing an element should also affect the hash code.
        ciSet.remove("BANANA");
        expectedSet.remove("banana");
        int removedExpectedHash = expectedSet.hashCode();
        assertEquals("Hash code should reflect removal of an element",
                     removedExpectedHash, ciSet.hashCode());
    }
}
