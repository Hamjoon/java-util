package com.cedarsoftware.util;

import com.cedarsoftware.util.ConcurrentSet;
import org.junit.Test;
import static org.junit.Assert.*;

public class ConcurrentSet_hashCode_2_SBUTest {

    @Test
    public void testHashCode() {
        // ---- basic hash code calculation ----
        ConcurrentSet<Object> set = new ConcurrentSet<>();
        String s1 = "alpha";
        String s2 = "beta";
        Integer i1 = 42;

        set.add(s1);
        set.add(s2);
        set.add(i1);

        int expected = (s1 == null ? 0 : s1.hashCode())
                     + (s2 == null ? 0 : s2.hashCode())
                     + (i1 == null ? 0 : i1.hashCode());

        assertEquals("Hash code should be the sum of element hash codes", expected, set.hashCode());

        // ---- order independence ----
        ConcurrentSet<Object> setReordered = new ConcurrentSet<>();
        setReordered.add(i1);
        setReordered.add(s2);
        setReordered.add(s1);

        assertEquals("Hash code must be independent of insertion order", set.hashCode(), setReordered.hashCode());

        // ---- empty set hash code ----
        ConcurrentSet<Object> empty = new ConcurrentSet<>();
        assertEquals("Empty set should have hash code 0", 0, empty.hashCode());

        // ---- hash code after removal ----
        set.remove(s1);
        int expectedAfterRemoval = (s2 == null ? 0 : s2.hashCode())
                                 + (i1 == null ? 0 : i1.hashCode());
        assertEquals("Hash code must reflect current contents after removal", expectedAfterRemoval, set.hashCode());
    }
}
