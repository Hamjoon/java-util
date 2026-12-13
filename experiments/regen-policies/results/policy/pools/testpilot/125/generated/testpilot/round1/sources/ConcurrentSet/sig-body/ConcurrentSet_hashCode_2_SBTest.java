package com.cedarsoftware.util;

import com.cedarsoftware.util.ConcurrentSet;
import org.junit.Test;
import static org.junit.Assert.*;

public class ConcurrentSet_hashCode_2_SBTest {

    @Test
    public void testHashCode() {
        // 1. Empty set should have hashCode 0
        ConcurrentSet<Object> empty = new ConcurrentSet<>();
        assertEquals("Empty set hashCode should be 0", 0, empty.hashCode());

        // 2. Set containing a single null should also have hashCode 0
        ConcurrentSet<Object> withNull = new ConcurrentSet<>();
        withNull.add(null);
        assertEquals("Set with only null should have hashCode 0", 0, withNull.hashCode());

        // 3. Set with two distinct non‑null elements
        ConcurrentSet<String> setA = new ConcurrentSet<>();
        setA.add("a");
        setA.add("b");
        int expectedSum = "a".hashCode() + "b".hashCode();
        assertEquals("HashCode should be sum of element hashCodes", expectedSum, setA.hashCode());

        // 4. Order independence – same elements added in different order must yield same hashCode
        ConcurrentSet<String> setB = new ConcurrentSet<>();
        setB.add("b");
        setB.add("a");
        assertEquals("HashCode must be independent of insertion order", setA.hashCode(), setB.hashCode());
    }
}
