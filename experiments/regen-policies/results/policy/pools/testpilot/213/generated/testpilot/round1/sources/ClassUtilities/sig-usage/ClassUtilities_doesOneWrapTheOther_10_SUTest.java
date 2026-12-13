package com.cedarsoftware.util;

import com.cedarsoftware.util.ClassUtilities;
import org.junit.Test;
import static org.junit.Assert.*;

public class ClassUtilities_doesOneWrapTheOther_10_SUTest {

    @Test
    public void testDoesOneWrapTheOther() {
        // Positive cases – primitive ↔ wrapper pairs
        assertTrue(ClassUtilities.doesOneWrapTheOther(int.class, Integer.class));
        assertTrue(ClassUtilities.doesOneWrapTheOther(Integer.class, int.class));

        assertTrue(ClassUtilities.doesOneWrapTheOther(boolean.class, Boolean.class));
        assertTrue(ClassUtilities.doesOneWrapTheOther(Boolean.class, boolean.class));

        assertTrue(ClassUtilities.doesOneWrapTheOther(byte.class, Byte.class));
        assertTrue(ClassUtilities.doesOneWrapTheOther(Byte.class, byte.class));

        assertTrue(ClassUtilities.doesOneWrapTheOther(char.class, Character.class));
        assertTrue(ClassUtilities.doesOneWrapTheOther(Character.class, char.class));

        assertTrue(ClassUtilities.doesOneWrapTheOther(double.class, Double.class));
        assertTrue(ClassUtilities.doesOneWrapTheOther(Double.class, double.class));

        assertTrue(ClassUtilities.doesOneWrapTheOther(float.class, Float.class));
        assertTrue(ClassUtilities.doesOneWrapTheOther(Float.class, float.class));

        assertTrue(ClassUtilities.doesOneWrapTheOther(long.class, Long.class));
        assertTrue(ClassUtilities.doesOneWrapTheOther(Long.class, long.class));

        assertTrue(ClassUtilities.doesOneWrapTheOther(short.class, Short.class));
        assertTrue(ClassUtilities.doesOneWrapTheOther(Short.class, short.class));

        assertTrue(ClassUtilities.doesOneWrapTheOther(void.class, Void.class));
        assertTrue(ClassUtilities.doesOneWrapTheOther(Void.class, void.class));

        // Negative cases – same type (both primitive or both wrapper) should be false
        assertFalse(ClassUtilities.doesOneWrapTheOther(int.class, int.class));
        assertFalse(ClassUtilities.doesOneWrapTheOther(Integer.class, Integer.class));

        // Negative cases – unrelated types
        assertFalse(ClassUtilities.doesOneWrapTheOther(String.class, Integer.class));
        assertFalse(ClassUtilities.doesOneWrapTheOther(Integer.class, String.class));
        assertFalse(ClassUtilities.doesOneWrapTheOther(int.class, Long.class));
        assertFalse(ClassUtilities.doesOneWrapTheOther(Long.class, int.class));

        // Negative case – primitive vs non‑wrapper, non‑primitive class
        assertFalse(ClassUtilities.doesOneWrapTheOther(double.class, String.class));
        assertFalse(ClassUtilities.doesOneWrapTheOther(String.class, double.class));
    }
}
