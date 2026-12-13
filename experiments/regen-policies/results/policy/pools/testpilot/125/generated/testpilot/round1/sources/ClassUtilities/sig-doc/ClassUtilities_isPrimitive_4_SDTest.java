package com.cedarsoftware.util;

import com.cedarsoftware.util.ClassUtilities;
import org.junit.Test;
import static org.junit.Assert.*;

public class ClassUtilities_isPrimitive_4_SDTest {

    @Test
    public void testIsPrimitive() {
        // Primitive types – should be true
        assertTrue("int should be primitive", ClassUtilities.isPrimitive(int.class));
        assertTrue("boolean should be primitive", ClassUtilities.isPrimitive(boolean.class));
        assertTrue("char should be primitive", ClassUtilities.isPrimitive(char.class));
        assertTrue("byte should be primitive", ClassUtilities.isPrimitive(byte.class));
        assertTrue("short should be primitive", ClassUtilities.isPrimitive(short.class));
        assertTrue("long should be primitive", ClassUtilities.isPrimitive(long.class));
        assertTrue("float should be primitive", ClassUtilities.isPrimitive(float.class));
        assertTrue("double should be primitive", ClassUtilities.isPrimitive(double.class));

        // Wrapper classes – should also be considered primitive by this utility
        assertTrue("Integer should be primitive", ClassUtilities.isPrimitive(Integer.class));
        assertTrue("Boolean should be primitive", ClassUtilities.isPrimitive(Boolean.class));
        assertTrue("Character should be primitive", ClassUtilities.isPrimitive(Character.class));
        assertTrue("Byte should be primitive", ClassUtilities.isPrimitive(Byte.class));
        assertTrue("Short should be primitive", ClassUtilities.isPrimitive(Short.class));
        assertTrue("Long should be primitive", ClassUtilities.isPrimitive(Long.class));
        assertTrue("Float should be primitive", ClassUtilities.isPrimitive(Float.class));
        assertTrue("Double should be primitive", ClassUtilities.isPrimitive(Double.class));

        // Non‑primitive types – should be false
        assertFalse("String should not be primitive", ClassUtilities.isPrimitive(String.class));
        assertFalse("Object should not be primitive", ClassUtilities.isPrimitive(Object.class));
        assertFalse("Void should not be primitive", ClassUtilities.isPrimitive(Void.class));
        assertFalse("Array type should not be primitive", ClassUtilities.isPrimitive(int[].class));
        assertFalse("Enum type should not be primitive", ClassUtilities.isPrimitive(Thread.State.class));
    }
}
