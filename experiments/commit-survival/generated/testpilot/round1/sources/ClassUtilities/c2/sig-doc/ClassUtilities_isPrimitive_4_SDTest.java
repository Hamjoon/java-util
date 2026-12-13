package com.cedarsoftware.util;

import com.cedarsoftware.util.ClassUtilities;
import org.junit.Test;
import static org.junit.Assert.*;

public class ClassUtilities_isPrimitive_4_SDTest {

    // Simple dummy class for negative testing
    private static class Dummy {}

    @Test
    public void testIsPrimitive() {
        // --- Positive cases: Java primitives ---
        assertTrue(ClassUtilities.isPrimitive(int.class));
        assertTrue(ClassUtilities.isPrimitive(boolean.class));
        assertTrue(ClassUtilities.isPrimitive(double.class));
        assertTrue(ClassUtilities.isPrimitive(byte.class));
        assertTrue(ClassUtilities.isPrimitive(short.class));
        assertTrue(ClassUtilities.isPrimitive(long.class));
        assertTrue(ClassUtilities.isPrimitive(char.class));
        assertTrue(ClassUtilities.isPrimitive(float.class));

        // --- Positive cases: Wrapper classes (treated as primitives by the utility) ---
        assertTrue(ClassUtilities.isPrimitive(Integer.class));
        assertTrue(ClassUtilities.isPrimitive(Boolean.class));
        assertTrue(ClassUtilities.isPrimitive(Double.class));
        assertTrue(ClassUtilities.isPrimitive(Byte.class));
        assertTrue(ClassUtilities.isPrimitive(Short.class));
        assertTrue(ClassUtilities.isPrimitive(Long.class));
        assertTrue(ClassUtilities.isPrimitive(Character.class));
        assertTrue(ClassUtilities.isPrimitive(Float.class));

        // --- Negative cases: non‑primitive types ---
        assertFalse(ClassUtilities.isPrimitive(String.class));
        assertFalse(ClassUtilities.isPrimitive(Object.class));
        assertFalse(ClassUtilities.isPrimitive(int[].class));
        assertFalse(ClassUtilities.isPrimitive(Dummy.class));
        assertFalse(ClassUtilities.isPrimitive(Void.class));
    }
}
