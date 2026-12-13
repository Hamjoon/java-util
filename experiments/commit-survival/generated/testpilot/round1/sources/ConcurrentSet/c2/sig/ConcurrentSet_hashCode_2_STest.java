// Use this package and copy the imports your test needs.
package com.cedarsoftware.util;

import com.cedarsoftware.util.ConcurrentSet;
import org.junit.Test;
import static org.junit.Assert.*;

public class ConcurrentSet_hashCode_2_STest {

    @Test
    public void testHashCode() {
        // Create a set with two known elements
        ConcurrentSet<String> set1 = new ConcurrentSet<>();
        set1.add("alpha");
        set1.add("beta");

        // Expected hash code according to Set contract: sum of element hash codes
        int expectedHash = "alpha".hashCode() + "beta".hashCode();
        assertEquals("Hash code should be sum of element hash codes", expectedHash, set1.hashCode());

        // Create another set with the same elements in different order
        ConcurrentSet<String> set2 = new ConcurrentSet<>();
        set2.add("beta");
        set2.add("alpha");

        // Hash codes must be equal regardless of insertion order
        assertEquals("Hash codes of sets with same elements must match", set1.hashCode(), set2.hashCode());

        // Remove an element and verify hash code updates accordingly
        set1.remove("alpha");
        int expectedAfterRemoval = "beta".hashCode();
        assertEquals("Hash code should reflect removal of an element", expectedAfterRemoval, set1.hashCode());

        // An empty set should have hash code 0
        ConcurrentSet<String> emptySet = new ConcurrentSet<>();
        assertEquals("Empty set hash code should be 0", 0, emptySet.hashCode());
    }
}
