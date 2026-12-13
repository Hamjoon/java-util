package com.cedarsoftware.util;

import com.cedarsoftware.util.ConcurrentSet;
import org.junit.Test;
import static org.junit.Assert.*;

public class ConcurrentSet_hashCode_2_SBTest {

    @Test
    public void testHashCode() {
        // Create first set and add elements in one order, including a null
        ConcurrentSet<Object> set1 = new ConcurrentSet<>();
        set1.add("alpha");
        set1.add("beta");
        set1.add(null);

        // Expected hash code is the sum of the hash codes of the non‑null elements
        int expectedHash = "alpha".hashCode() + "beta".hashCode(); // null contributes 0
        assertEquals("Hash code should be sum of element hash codes (null = 0)", expectedHash, set1.hashCode());

        // Create second set with the same elements but added in a different order
        ConcurrentSet<Object> set2 = new ConcurrentSet<>();
        set2.add(null);
        set2.add("beta");
        set2.add("alpha");

        // The hash codes must be identical regardless of insertion order
        assertEquals("Hash codes must be equal for sets with identical contents", set1.hashCode(), set2.hashCode());

        // Adding a duplicate element must not change the hash code
        int hashBeforeDuplicate = set1.hashCode();
        set1.add("alpha"); // duplicate, should be ignored
        assertEquals("Hash code must remain unchanged when adding a duplicate element", hashBeforeDuplicate, set1.hashCode());

        // Removing an element must change the hash code accordingly
        set1.remove("beta");
        int expectedAfterRemoval = "alpha".hashCode(); // only "alpha" remains, null still contributes 0
        assertEquals("Hash code should reflect removal of an element", expectedAfterRemoval, set1.hashCode());
    }
}
