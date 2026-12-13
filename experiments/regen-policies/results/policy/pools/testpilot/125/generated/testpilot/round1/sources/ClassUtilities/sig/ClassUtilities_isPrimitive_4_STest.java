package com.cedarsoftware.util;

import com.cedarsoftware.util.ClassUtilities;
import org.junit.Test;
import static org.junit.Assert.*;

public class ClassUtilities_isPrimitive_4_STest {

    @Test
    public void testIsPrimitive() {
        // Primitive types – should be true
        assertTrue("int should be primitive", ClassUtilities.isPrimitive(int.class));
        assertTrue("boolean should be primitive", ClassUtilities.isPrimitive(boolean.class));
        assertTrue("double should be primitive", ClassUtilities.isPrimitive(double.class));
        assertTrue("char should be primitive", ClassUtilities.isPrimitive(char.class));
        assertTrue("void should be primitive", ClassUtilities.isPrimitive(void.class));

        // Primitive wrapper types – should also be true (they are treated as primitives by the utility)
        assertTrue("Integer wrapper should be primitive", ClassUtilities.isPrimitive(Integer.class));
        assertTrue("Boolean wrapper should be primitive", ClassUtilities.isPrimitive(Boolean.class));
        assertTrue("Double wrapper should be primitive", ClassUtilities.isPrimitive(Double.class));
        assertTrue("Character wrapper should be primitive", ClassUtilities.isPrimitive(Character.class));

        // Non‑primitive type – should be false
        assertFalse("Object should not be primitive", ClassUtilities.isPrimitive(Object.class));
    }
}
