package com.cedarsoftware.util;

import com.cedarsoftware.util.CompactSet;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.*;

public class CompactSet_equals_15_SBUTest {

    @Test
    public void testEquals() {
        // Create a CompactSet with two elements
        CompactSet<String> compactSet = new CompactSet<>();
        compactSet.add("a");
        compactSet.add("b");

        // 1. Equality with a regular Set containing the same elements (order irrelevant)
        Set<String> hashSet = new HashSet<>();
        hashSet.add("b");
        hashSet.add("a");
        assertTrue("CompactSet should be equal to a Set with the same elements", compactSet.equals(hashSet));
        assertTrue("HashSet should be equal to CompactSet with the same elements", hashSet.equals(compactSet));

        // 2. Equality with another CompactSet containing the same elements
        CompactSet<String> anotherCompactSet = new CompactSet<>();
        anotherCompactSet.addAll(hashSet);
        assertTrue("Two CompactSets with identical contents should be equal", compactSet.equals(anotherCompactSet));
        assertTrue("Symmetry: the other CompactSet should also consider them equal", anotherCompactSet.equals(compactSet));

        // 3. Inequality with a Set that has a different content
        Set<String> differentSet = new HashSet<>();
        differentSet.add("a");
        assertFalse("CompactSet should not be equal to a Set with different elements", compactSet.equals(differentSet));

        // 4. Inequality with null
        assertFalse("CompactSet should not be equal to null", compactSet.equals(null));

        // 5. Inequality with an object of a different type
        assertFalse("CompactSet should not be equal to an object of a different class", compactSet.equals("a"));

        // 6. Inequality with a List that happens to contain the same elements (order matters for List)
        List<String> list = Arrays.asList("a", "b");
        assertFalse("CompactSet should not be equal to a List even if it contains the same elements", compactSet.equals(list));

        // 7. Equality changes after mutation
        compactSet.remove("b");          // now compactSet contains only "a"
        assertFalse("After removal, CompactSet should no longer equal the original HashSet", compactSet.equals(hashSet));

        // Adjust the HashSet to match the CompactSet's new state
        hashSet.remove("b");
        assertTrue("After both collections contain only \"a\", they should be equal again", compactSet.equals(hashSet));
    }
}
