package com.cedarsoftware.util;

import com.cedarsoftware.util.CaseInsensitiveSet;
import org.junit.Test;
import static org.junit.Assert.*;

public class CaseInsensitiveSet_hashCode_1_STest {

    @Test
    public void testHashCode() {
        // Empty sets must have identical hash codes
        CaseInsensitiveSet empty1 = new CaseInsensitiveSet();
        CaseInsensitiveSet empty2 = new CaseInsensitiveSet();
        assertEquals(empty1.hashCode(), empty2.hashCode());

        // Same elements, same case
        CaseInsensitiveSet setA = new CaseInsensitiveSet();
        CaseInsensitiveSet setB = new CaseInsensitiveSet();
        setA.add("Hello");
        setA.add("World");
        setB.add("Hello");
        setB.add("World");
        assertEquals(setA.hashCode(), setB.hashCode());

        // Same elements, different case – should still be equal hash codes
        CaseInsensitiveSet setC = new CaseInsensitiveSet();
        setC.add("hello");
        setC.add("WORLD");
        assertEquals(setA.hashCode(), setC.hashCode());

        // Changing the content must change the hash code
        int originalHash = setA.hashCode();
        setA.add("Extra");
        assertNotEquals(originalHash, setA.hashCode());

        // Hash code must be stable across multiple invocations for an unchanged set
        int stableHash = setB.hashCode();
        assertEquals(stableHash, setB.hashCode());
        assertEquals(stableHash, setB.hashCode());
    }
}
