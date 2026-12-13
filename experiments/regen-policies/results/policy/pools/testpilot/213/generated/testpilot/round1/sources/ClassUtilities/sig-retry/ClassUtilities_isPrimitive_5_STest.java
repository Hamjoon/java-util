package com.cedarsoftware.util;

import com.cedarsoftware.util.ClassUtilities;
import org.junit.Test;
import static org.junit.Assert.*;

public class ClassUtilities_isPrimitive_5_STest {

    @Test
    public void testIsPrimitive() {
        // Primitive types – should be true
        assertTrue("int should be primitive", ClassUtilities.isPrimitive(int.class));
        assertTrue("boolean should be primitive", ClassUtilities.isPrimitive(boolean.class));
        assertTrue("double should be primitive", ClassUtilities.isPrimitive(double.class));
        assertTrue("char should be primitive", ClassUtilities.isPrimitive(char.class));
        assertTrue("void should be primitive (as per Class.isPrimitive)", ClassUtilities.isPrimitive(void.class));

        // Wrapper types – should be true (ClassUtilities treats wrappers as primitive equivalents)
        assertTrue("Integer should be considered primitive", ClassUtilities.isPrimitive(Integer.class));
        assertTrue("Boolean should be considered primitive", ClassUtilities.isPrimitive(Boolean.class));
        assertTrue("Double should be considered primitive", ClassUtilities.isPrimitive(Double.class));

        // Non‑primitive reference types – should be false
        assertFalse("String should NOT be primitive", ClassUtilities.isPrimitive(String.class));
        assertFalse("Object[] should NOT be primitive", ClassUtilities.isPrimitive(Object[].class));

        // Null argument – should be false (method should handle null safely)
        assertFalse("null should NOT be primitive", ClassUtilities.isPrimitive(null));
    }
}
