package com.cedarsoftware.util;

import com.cedarsoftware.util.CompactCILinkedSet;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import java.util.Set;

/**
 * Tests the protected {@code getNewSet()} method of {@link CompactCILinkedSet}.
 * The test is placed in the same package so the protected method is directly accessible.
 */
public class CompactCILinkedSet_getNewSet_1_SBTest {

    @Test
    public void testGetNewSet() {
        // Create an empty CompactCILinkedSet instance.
        CompactCILinkedSet<String> cilSet = new CompactCILinkedSet<>();

        // Invoke the protected method directly (same‑package access).
        Set<String> newSet = cilSet.getNewSet();

        // Verify that a non‑null Set is returned.
        assertNotNull("getNewSet() should not return null", newSet);

        // The concrete implementation should be the internal CaseInsensitiveSet.
        // Since CaseInsensitiveSet is package‑private we check the simple class name.
        assertThat("Returned Set should be a CaseInsensitiveSet",
                newSet.getClass().getSimpleName(),
                Matchers.equalTo("CaseInsensitiveSet"));

        // The set should behave case‑insensitively.
        newSet.add("HelloWorld");
        assertTrue("Set should contain the same string regardless of case (lowercase)",
                newSet.contains("helloworld"));
        assertTrue("Set should contain the same string regardless of case (uppercase)",
                newSet.contains("HELLOWORLD"));
        assertEquals("Set should contain exactly one element", 1, newSet.size());
    }
}
