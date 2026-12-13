package com.cedarsoftware.util;

import com.cedarsoftware.util.ClassUtilities;
import org.junit.Test;
import static org.junit.Assert.*;

public class ClassUtilities_isPrimitive_4_SBTest {

    @Test
    public void testIsPrimitive() {
        // primitive types
        assertTrue(ClassUtilities.isPrimitive(boolean.class));
        assertTrue(ClassUtilities.isPrimitive(byte.class));
        assertTrue(ClassUtilities.isPrimitive(char.class));
        assertTrue(ClassUtilities.isPrimitive(short.class));
        assertTrue(ClassUtilities.isPrimitive(int.class));
        assertTrue(ClassUtilities.isPrimitive(long.class));
        assertTrue(ClassUtilities.isPrimitive(float.class));
        assertTrue(ClassUtilities.isPrimitive(double.class));
        assertTrue(ClassUtilities.isPrimitive(void.class));

        // wrapper types (the utility does NOT treat them as primitive)
        assertFalse(ClassUtilities.isPrimitive(Boolean.class));
        assertFalse(ClassUtilities.isPrimitive(Byte.class));
        assertFalse(ClassUtilities.isPrimitive(Character.class));
        assertFalse(ClassUtilities.isPrimitive(Short.class));
        assertFalse(ClassUtilities.isPrimitive(Integer.class));
        assertFalse(ClassUtilities.isPrimitive(Long.class));
        assertFalse(ClassUtilities.isPrimitive(Float.class));
        assertFalse(ClassUtilities.isPrimitive(Double.class));
        assertFalse(ClassUtilities.isPrimitive(Void.class));

        // non‑primitive types
        assertFalse(ClassUtilities.isPrimitive(String.class));
        assertFalse(ClassUtilities.isPrimitive(Object.class));
        assertFalse(ClassUtilities.isPrimitive(Object[].class));
        assertFalse(ClassUtilities.isPrimitive(java.util.List.class));

        // null argument should result in false (as per the current implementation)
        assertFalse(ClassUtilities.isPrimitive(null));
    }
}
