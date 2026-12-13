package com.cedarsoftware.util;

import com.cedarsoftware.util.ConcurrentSet;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.HashSet;
import java.util.Set;
import java.util.Arrays;
import java.util.List;

public class ConcurrentSet_equals_1_SBTest {

    @Test
    public void testEquals() {
        // Reflexive equality
        ConcurrentSet<String> cs = new ConcurrentSet<>();
        cs.add("alpha");
        cs.add("beta");
        assertTrue("ConcurrentSet should be equal to itself", cs.equals(cs));

        // Equality with another Set having the same elements (HashSet)
        Set<String> hashSet = new HashSet<>(Arrays.asList("alpha", "beta"));
        assertTrue("ConcurrentSet should be equal to a HashSet with same elements", cs.equals(hashSet));
        assertTrue("HashSet should be equal to ConcurrentSet with same elements", hashSet.equals(cs));

        // Equality with another ConcurrentSet having the same elements
        ConcurrentSet<String> csCopy = new ConcurrentSet<>();
        csCopy.addAll(cs);
        assertTrue("Two ConcurrentSets with same elements should be equal", cs.equals(csCopy));

        // Different size
        Set<String> largerSet = new HashSet<>(Arrays.asList("alpha", "beta", "gamma"));
        assertFalse("Sets of different size must not be equal", cs.equals(largerSet));

        // Same size but different content
        Set<String> differentContent = new HashSet<>(Arrays.asList("alpha", "delta"));
        assertFalse("Sets with same size but different elements must not be equal", cs.equals(differentContent));

        // Comparison with a non‑Set object
        List<String> list = Arrays.asList("alpha", "beta");
        assertFalse("ConcurrentSet must not be equal to a non‑Set object", cs.equals(list));

        // Comparison with null
        assertFalse("ConcurrentSet must not be equal to null", cs.equals(null));

        // Verify that a Set containing null does not cause an exception and follows contract
        ConcurrentSet<String> csWithNull = new ConcurrentSet<>();
        csWithNull.add(null);
        Set<String> setWithNull = new HashSet<>();
        setWithNull.add(null);
        assertTrue("Both sets contain only null and should be equal", csWithNull.equals(setWithNull));
        assertTrue("Equality should be symmetric", setWithNull.equals(csWithNull));
    }
}
