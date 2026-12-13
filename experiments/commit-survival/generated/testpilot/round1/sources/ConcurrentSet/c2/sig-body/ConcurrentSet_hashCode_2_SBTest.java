package com.cedarsoftware.util;

import com.cedarsoftware.util.ConcurrentSet;
import org.junit.Test;
import static org.junit.Assert.*;

public class ConcurrentSet_hashCode_2_SBTest {

    @Test
    public void testHashCode() {
        // Empty set should have hash code 0
        ConcurrentSet<String> empty = new ConcurrentSet<>();
        assertEquals(0, empty.hashCode());

        // Set with several elements, including null
        ConcurrentSet<String> set = new ConcurrentSet<>();
        set.add("alpha");
        set.add("beta");
        set.add(null);          // null contributes 0 to the sum
        set.add("gamma");

        int expected = 0;
        expected += "alpha".hashCode();
        expected += "beta".hashCode();
        expected += "gamma".hashCode(); // null adds 0, already accounted for

        assertEquals(expected, set.hashCode());

        // Verify that insertion order does not affect the hash code
        ConcurrentSet<String> reordered = new ConcurrentSet<>();
        reordered.add("gamma");
        reordered.add(null);
        reordered.add("alpha");
        reordered.add("beta");

        assertEquals(set.hashCode(), reordered.hashCode());
    }
}
