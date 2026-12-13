package com.cedarsoftware.util;

import com.cedarsoftware.util.ClassUtilities;
import org.junit.Test;

import static org.junit.Assert.*;

public class ClassUtilities_isPrimitive_4_SBUTest {

    @Test
    public void testIsPrimitive() {
        // Primitive types – should be true
        assertTrue("int primitive", ClassUtilities.isPrimitive(int.class));
        assertTrue("boolean primitive", ClassUtilities.isPrimitive(boolean.class));
        assertTrue("double primitive", ClassUtilities.isPrimitive(double.class));
        assertTrue("char primitive", ClassUtilities.isPrimitive(char.class));
        assertTrue("long primitive", ClassUtilities.isPrimitive(long.class));
        assertTrue("float primitive", ClassUtilities.isPrimitive(float.class));
        assertTrue("byte primitive", ClassUtilities.isPrimitive(byte.class));
        assertTrue("short primitive", ClassUtilities.isPrimitive(short.class));
        assertTrue("void primitive", ClassUtilities.isPrimitive(void.class));

        // Wrapper types – should also be true according to ClassUtilities implementation
        assertTrue("Integer wrapper", ClassUtilities.isPrimitive(Integer.class));
        assertTrue("Boolean wrapper", ClassUtilities.isPrimitive(Boolean.class));
        assertTrue("Double wrapper", ClassUtilities.isPrimitive(Double.class));
        assertTrue("Character wrapper", ClassUtilities.isPrimitive(Character.class));
        assertTrue("Long wrapper", ClassUtilities.isPrimitive(Long.class));
        assertTrue("Float wrapper", ClassUtilities.isPrimitive(Float.class));
        assertTrue("Byte wrapper", ClassUtilities.isPrimitive(Byte.class));
        assertTrue("Short wrapper", ClassUtilities.isPrimitive(Short.class));
        // Void is not considered a primitive wrapper by ClassUtilities
        assertFalse("Void wrapper", ClassUtilities.isPrimitive(Void.class));

        // Non‑primitive / non‑wrapper types – should be false
        assertFalse("String is not primitive", ClassUtilities.isPrimitive(String.class));
        assertFalse("Object is not primitive", ClassUtilities.isPrimitive(Object.class));
        assertFalse("Array is not primitive", ClassUtilities.isPrimitive(int[].class));
        assertFalse("Enum is not primitive", ClassUtilities.isPrimitive(Thread.State.class));
        assertFalse("Custom class is not primitive", ClassUtilities.isPrimitive(ClassUtilities_isPrimitive_4_SBUTest.class));
    }
}
