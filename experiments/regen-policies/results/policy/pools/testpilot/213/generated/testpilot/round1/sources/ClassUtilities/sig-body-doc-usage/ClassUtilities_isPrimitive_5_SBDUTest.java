package com.cedarsoftware.util;

import com.cedarsoftware.util.ClassUtilities;
import org.junit.Test;
import static org.junit.Assert.*;

public class ClassUtilities_isPrimitive_5_SBDUTest {

    @Test
    public void testIsPrimitive() {
        // Primitive types
        assertTrue("int should be primitive", ClassUtilities.isPrimitive(int.class));
        assertTrue("boolean should be primitive", ClassUtilities.isPrimitive(boolean.class));
        assertTrue("char should be primitive", ClassUtilities.isPrimitive(char.class));
        assertTrue("double should be primitive", ClassUtilities.isPrimitive(double.class));

        // Primitive wrapper types
        assertTrue("Integer wrapper should be considered primitive", ClassUtilities.isPrimitive(Integer.class));
        assertTrue("Boolean wrapper should be considered primitive", ClassUtilities.isPrimitive(Boolean.class));
        assertTrue("Character wrapper should be considered primitive", ClassUtilities.isPrimitive(Character.class));
        assertTrue("Double wrapper should be considered primitive", ClassUtilities.isPrimitive(Double.class));

        // Non‑primitive, non‑wrapper types
        assertFalse("String is not primitive", ClassUtilities.isPrimitive(String.class));
        assertFalse("Object is not primitive", ClassUtilities.isPrimitive(Object.class));
        assertFalse("Array type is not primitive", ClassUtilities.isPrimitive(int[].class));
    }
}
