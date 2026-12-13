package com.cedarsoftware.util;

import com.cedarsoftware.util.ClassUtilities;
import org.junit.Test;
import static org.junit.Assert.*;

public class ClassUtilities_isPrimitive_5_SUTest {

    @Test
    public void testIsPrimitive() {
        // Primitive types – should be true
        assertTrue("int primitive", ClassUtilities.isPrimitive(int.class));
        assertTrue("long primitive", ClassUtilities.isPrimitive(long.class));
        assertTrue("short primitive", ClassUtilities.isPrimitive(short.class));
        assertTrue("byte primitive", ClassUtilities.isPrimitive(byte.class));
        assertTrue("char primitive", ClassUtilities.isPrimitive(char.class));
        assertTrue("boolean primitive", ClassUtilities.isPrimitive(boolean.class));
        assertTrue("float primitive", ClassUtilities.isPrimitive(float.class));
        assertTrue("double primitive", ClassUtilities.isPrimitive(double.class));

        // Primitive wrapper types – should also be true
        assertTrue("Integer wrapper", ClassUtilities.isPrimitive(Integer.class));
        assertTrue("Long wrapper", ClassUtilities.isPrimitive(Long.class));
        assertTrue("Short wrapper", ClassUtilities.isPrimitive(Short.class));
        assertTrue("Byte wrapper", ClassUtilities.isPrimitive(Byte.class));
        assertTrue("Character wrapper", ClassUtilities.isPrimitive(Character.class));
        assertTrue("Boolean wrapper", ClassUtilities.isPrimitive(Boolean.class));
        assertTrue("Float wrapper", ClassUtilities.isPrimitive(Float.class));
        assertTrue("Double wrapper", ClassUtilities.isPrimitive(Double.class));

        // Non‑primitive types – should be false
        assertFalse("String is not primitive", ClassUtilities.isPrimitive(String.class));
        assertFalse("Object is not primitive", ClassUtilities.isPrimitive(Object.class));
        assertFalse("Array is not primitive", ClassUtilities.isPrimitive(int[].class));
        assertFalse("Enum is not primitive", ClassUtilities.isPrimitive(Thread.State.class));
    }
}
