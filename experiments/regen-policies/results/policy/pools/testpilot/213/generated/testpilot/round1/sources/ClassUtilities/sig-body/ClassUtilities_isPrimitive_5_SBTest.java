package com.cedarsoftware.util;

import com.cedarsoftware.util.ClassUtilities;
import org.junit.Test;
import static org.junit.Assert.*;

public class ClassUtilities_isPrimitive_5_SBTest {

    @Test
    public void testIsPrimitive() {
        // Primitive types should be reported as primitive
        assertTrue(ClassUtilities.isPrimitive(boolean.class));
        assertTrue(ClassUtilities.isPrimitive(byte.class));
        assertTrue(ClassUtilities.isPrimitive(char.class));
        assertTrue(ClassUtilities.isPrimitive(short.class));
        assertTrue(ClassUtilities.isPrimitive(int.class));
        assertTrue(ClassUtilities.isPrimitive(long.class));
        assertTrue(ClassUtilities.isPrimitive(float.class));
        assertTrue(ClassUtilities.isPrimitive(double.class));
        assertTrue(ClassUtilities.isPrimitive(void.class));

        // Wrapper types should also be reported as primitive
        assertTrue(ClassUtilities.isPrimitive(Boolean.class));
        assertTrue(ClassUtilities.isPrimitive(Byte.class));
        assertTrue(ClassUtilities.isPrimitive(Character.class));
        assertTrue(ClassUtilities.isPrimitive(Short.class));
        assertTrue(ClassUtilities.isPrimitive(Integer.class));
        assertTrue(ClassUtilities.isPrimitive(Long.class));
        assertTrue(ClassUtilities.isPrimitive(Float.class));
        assertTrue(ClassUtilities.isPrimitive(Double.class));
        assertTrue(ClassUtilities.isPrimitive(Void.class));

        // Non‑primitive, non‑wrapper types should be reported as not primitive
        assertFalse(ClassUtilities.isPrimitive(String.class));
        assertFalse(ClassUtilities.isPrimitive(Object.class));
        assertFalse(ClassUtilities.isPrimitive(java.util.Date.class));

        // Null argument should throw NullPointerException
        try {
            ClassUtilities.isPrimitive(null);
            fail("Expected NullPointerException for null argument");
        } catch (NullPointerException expected) {
            // expected exception
        }
    }
}
