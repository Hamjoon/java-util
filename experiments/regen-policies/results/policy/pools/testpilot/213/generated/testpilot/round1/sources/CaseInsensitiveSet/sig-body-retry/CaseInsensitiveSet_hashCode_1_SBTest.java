package com.cedarsoftware.util;

import com.cedarsoftware.util.CaseInsensitiveSet;
import org.junit.Test;
import static org.junit.Assert.*;

import java.util.HashSet;
import java.util.Set;

/**
 * Tests the {@code hashCode()} implementation of {@link CaseInsensitiveSet}.
 * The test verifies that:
 * <ul>
 *   <li>The hash code is consistent with case‑insensitive equality.</li>
 *   <li>The hash code changes when the logical contents of the set change.</li>
 * </ul>
 */
public class CaseInsensitiveSet_hashCode_1_SBTest {

    @Test
    public void testHashCode() {
        // Create a case‑insensitive set and add mixed‑case elements.
        CaseInsensitiveSet<String> ciSet = new CaseInsensitiveSet<>();
        ciSet.add("Apple");
        ciSet.add("Banana");

        // Expected hash code: a normal HashSet containing the lower‑cased forms.
        Set<String> expected = new HashSet<>();
        expected.add("apple");
        expected.add("banana");
        int expectedHash = expected.hashCode();

        // Verify that the hash code matches the expected value.
        assertEquals("Hash code should match that of a normal set with lower‑cased elements",
                     expectedHash, ciSet.hashCode());

        // A different CaseInsensitiveSet with the same logical elements (ignoring case)
        // must have the same hash code as the original (before adding "Cherry").
        CaseInsensitiveSet<String> ciSet2 = new CaseInsensitiveSet<>();
        ciSet2.add("APPLE");   // different case, same logical element
        ciSet2.add("banana");  // same case as one element

        // Verify equality and hash code consistency before any further modifications.
        assertTrue("Sets with the same logical elements should be equal", ciSet.equals(ciSet2));
        assertEquals("Hash codes must be equal for sets that are case‑insensitively equal",
                     ciSet.hashCode(), ciSet2.hashCode());

        // Adding a new distinct element must change the hash code.
        int hashBefore = ciSet.hashCode();
        ciSet.add("Cherry");
        int hashAfter = ciSet.hashCode();
        assertNotEquals("Hash code must change after adding a new element", hashBefore, hashAfter);
    }
}
