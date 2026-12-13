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

        // wrapper types (should be considered primitive by the utility)
        assertTrue(ClassUtilities.isPrimitive(Boolean.class));
        assertTrue(ClassUtilities.isPrimitive(Byte.class));
        assertTrue(ClassUtilities.isPrimitive(Character.class));
        assertTrue(ClassUtilities.isPrimitive(Short.class));
        assertTrue(ClassUtilities.isPrimitive(Integer.class));
        assertTrue(ClassUtilities.isPrimitive(Long.class));
        assertTrue(ClassUtilities.isPrimitive(Float.class));
        assertTrue(ClassUtilities.isPrimitive(Double.class));
        assertTrue(ClassUtilities.isPrimitive(Void.class));

        // non‑primitive types
        assertFalse(ClassUtilities.isPrimitive(String.class));
        assertFalse(ClassUtilities.isPrimitive(Object.class));
        assertFalse(ClassUtilities.isPrimitive(Object[].class));
        assertFalse(ClassUtilities.isPrimitive(java.util.List.class));

        // null argument should result in NPE (as per the implementation)
        try {
            ClassUtilities.isPrimitive(null);
            fail("Expected NullPointerException when passing null");
        } catch (NullPointerException expected) {
            // expected behavior
        }
    }
}
