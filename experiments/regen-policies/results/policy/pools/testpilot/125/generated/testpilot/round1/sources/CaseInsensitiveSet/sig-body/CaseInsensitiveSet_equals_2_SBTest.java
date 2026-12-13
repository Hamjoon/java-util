package com.cedarsoftware.util;

import com.cedarsoftware.util.CaseInsensitiveSet;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.HashSet;
import java.util.Set;

public class CaseInsensitiveSet_equals_2_SBTest {

    @Test
    public void testEquals() {
        // Same instance should be equal
        CaseInsensitiveSet<String> ciSet = new CaseInsensitiveSet<>();
        ciSet.add("a");
        ciSet.add("b");
        assertTrue("Same instance must be equal", ciSet.equals(ciSet));

        // Different CaseInsensitiveSet with same elements (different case) must be equal
        CaseInsensitiveSet<String> ciSetDiffCase = new CaseInsensitiveSet<>();
        ciSetDiffCase.add("A");
        ciSetDiffCase.add("B");
        assertTrue("Case‑insensitive sets with same logical elements must be equal", ciSet.equals(ciSetDiffCase));

        // Different CaseInsensitiveSet with different elements must not be equal
        CaseInsensitiveSet<String> ciSetOther = new CaseInsensitiveSet<>();
        ciSetOther.add("c");
        ciSetOther.add("d");
        assertFalse("Sets with different elements must not be equal", ciSet.equals(ciSetOther));

        // Equality with a standard Set implementation (HashSet) containing same elements (same case)
        Set<String> hashSetSameCase = new HashSet<>();
        hashSetSameCase.add("a");
        hashSetSameCase.add("b");
        assertTrue("CaseInsensitiveSet should equal a HashSet with same elements", ciSet.equals(hashSetSameCase));

        // Equality with a standard Set implementation (HashSet) containing same elements (different case)
        Set<String> hashSetDiffCase = new HashSet<>();
        hashSetDiffCase.add("A");
        hashSetDiffCase.add("B");
        assertTrue("CaseInsensitiveSet should equal a HashSet with same elements irrespective of case", ciSet.equals(hashSetDiffCase));

        // Different size should cause inequality even if one element matches
        Set<String> hashSetExtra = new HashSet<>();
        hashSetExtra.add("a");
        hashSetExtra.add("b");
        hashSetExtra.add("c");
        assertFalse("Sets of different sizes must not be equal", ciSet.equals(hashSetExtra));

        // Non‑Set object must not be equal
        String notASet = "not a set";
        assertFalse("A non‑Set object must not be equal", ciSet.equals(notASet));
    }
}
