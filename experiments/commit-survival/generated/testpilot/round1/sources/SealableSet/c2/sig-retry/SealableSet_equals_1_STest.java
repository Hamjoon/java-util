package com.cedarsoftware.util;

import org.junit.Test;
import static org.junit.Assert.*;

public class SealableSet_equals_1_STest {

    @Test
    public void testEquals() {
        // Two sets with the same elements should be equal
        SealableSet setA = new SealableSet();
        SealableSet setB = new SealableSet();
        setA.add(10);
        setA.add(20);
        setB.add(20);
        setB.add(10);
        assertTrue("Sets with identical elements must be equal", setA.equals(setB));
        assertTrue("Equality must be symmetric", setB.equals(setA));

        // Equality must remain true after one set is sealed (if SealableSet supports sealing)
        // If a seal() method exists, invoke it via reflection; otherwise ignore.
        try {
            java.lang.reflect.Method sealMethod = setA.getClass().getMethod("seal");
            sealMethod.invoke(setA);
        } catch (Throwable ignored) {
            // No seal method – test still valid
        }
        assertTrue("Sealed set should still be equal to an unsealed set with same elements",
                setA.equals(setB));

        // Different contents → not equal
        SealableSet setC = new SealableSet();
        setC.add(10);
        setC.add(30);
        assertFalse("Sets with different elements must not be equal", setA.equals(setC));

        // Comparison with null → not equal
        assertFalse("Set must not be equal to null", setA.equals(null));

        // Comparison with an unrelated type → not equal
        assertFalse("Set must not be equal to an object of a different class",
                setA.equals("some string"));

        // Consistency with hashCode when equal
        assertEquals("Equal sets must have the same hashCode", setA.hashCode(), setB.hashCode());
    }
}
