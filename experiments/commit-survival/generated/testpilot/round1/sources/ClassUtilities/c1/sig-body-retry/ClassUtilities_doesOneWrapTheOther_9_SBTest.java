package com.cedarsoftware.util;

import com.cedarsoftware.util.ClassUtilities;
import org.junit.Test;
import static org.junit.Assert.*;

public class ClassUtilities_doesOneWrapTheOther_9_SBTest {

    @Test
    public void testDoesOneWrapTheOther() {
        // Positive cases – primitive type as first argument, its wrapper as second argument
        assertTrue(ClassUtilities.doesOneWrapTheOther(boolean.class, Boolean.class));
        assertTrue(ClassUtilities.doesOneWrapTheOther(byte.class, Byte.class));
        assertTrue(ClassUtilities.doesOneWrapTheOther(char.class, Character.class));
        assertTrue(ClassUtilities.doesOneWrapTheOther(short.class, Short.class));
        assertTrue(ClassUtilities.doesOneWrapTheOther(int.class, Integer.class));
        assertTrue(ClassUtilities.doesOneWrapTheOther(long.class, Long.class));
        assertTrue(ClassUtilities.doesOneWrapTheOther(float.class, Float.class));
        assertTrue(ClassUtilities.doesOneWrapTheOther(double.class, Double.class));

        // Positive cases – wrapper as first argument, primitive as second argument
        // (the utility method treats the relationship as symmetric)
        assertTrue(ClassUtilities.doesOneWrapTheOther(Boolean.class, boolean.class));
        assertTrue(ClassUtilities.doesOneWrapTheOther(Byte.class, byte.class));
        assertTrue(ClassUtilities.doesOneWrapTheOther(Character.class, char.class));
        assertTrue(ClassUtilities.doesOneWrapTheOther(Short.class, short.class));
        assertTrue(ClassUtilities.doesOneWrapTheOther(Integer.class, int.class));
        assertTrue(ClassUtilities.doesOneWrapTheOther(Long.class, long.class));
        assertTrue(ClassUtilities.doesOneWrapTheOther(Float.class, float.class));
        assertTrue(ClassUtilities.doesOneWrapTheOther(Double.class, double.class));

        // Negative cases – different wrapper/primitive pairs, same type, or unrelated types
        assertFalse(ClassUtilities.doesOneWrapTheOther(int.class, Long.class));      // different wrapper
        assertFalse(ClassUtilities.doesOneWrapTheOther(int.class, int.class));       // same type, not a wrapper
        assertFalse(ClassUtilities.doesOneWrapTheOther(String.class, String.class)); // non‑primitive, non‑wrapper
        assertFalse(ClassUtilities.doesOneWrapTheOther(void.class, Void.class));     // void is not considered a primitive wrapper pair in this utility
    }
}
