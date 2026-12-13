package com.cedarsoftware.util;

import com.cedarsoftware.util.CaseInsensitiveSet;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.HashSet;
import java.util.Set;

public class CaseInsensitiveSet_equals_2_SBTest {

    @Test
    public void testEquals() {
        // Create a CaseInsensitiveSet with mixed‑case elements
        CaseInsensitiveSet<String> set1 = new CaseInsensitiveSet<>();
        set1.add("Hello");
        set1.add("World");

        // 1. Reflexive: a set must equal itself
        assertTrue(set1.equals(set1));

        // 2. Symmetric case‑insensitive equality with another CaseInsensitiveSet
        CaseInsensitiveSet<String> set2 = new CaseInsensitiveSet<>();
        set2.add("hello");
        set2.add("WORLD");
        assertTrue(set1.equals(set2));
        assertTrue(set2.equals(set1));

        // 3. Equality with a regular Set that contains the same strings in different case
        Set<String> hashSet = new HashSet<>();
        hashSet.add("HELLO");
        hashSet.add("world");
        assertTrue(set1.equals(hashSet));

        // 4. Inequality when the other set has a different size
        Set<String> largerSet = new HashSet<>();
        largerSet.add("hello");
        largerSet.add("world");
        largerSet.add("extra");
        assertFalse(set1.equals(largerSet));

        // 5. Inequality when the other object is not a Set
        String notASet = "not a set";
        assertFalse(set1.equals(notASet));
    }
}
