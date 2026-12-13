package com.cedarsoftware.util;

import com.cedarsoftware.util.ClassUtilities;
import org.junit.Test;
import static org.junit.Assert.*;

public class ClassUtilities_doesOneWrapTheOther_10_SDTest {

    @Test
    public void testDoesOneWrapTheOther() {
        // Positive cases – each primitive with its wrapper (both directions)
        assertTrue(ClassUtilities.doesOneWrapTheOther(Boolean.class, boolean.class));
        assertTrue(ClassUtilities.doesOneWrapTheOther(boolean.class, Boolean.class));

        assertTrue(ClassUtilities.doesOneWrapTheOther(Byte.class, byte.class));
        assertTrue(ClassUtilities.doesOneWrapTheOther(byte.class, Byte.class));

        assertTrue(ClassUtilities.doesOneWrapTheOther(Character.class, char.class));
        assertTrue(ClassUtilities.doesOneWrapTheOther(char.class, Character.class));

        assertTrue(ClassUtilities.doesOneWrapTheOther(Double.class, double.class));
        assertTrue(ClassUtilities.doesOneWrapTheOther(double.class, Double.class));

        assertTrue(ClassUtilities.doesOneWrapTheOther(Float.class, float.class));
        assertTrue(ClassUtilities.doesOneWrapTheOther(float.class, Float.class));

        assertTrue(ClassUtilities.doesOneWrapTheOther(Integer.class, int.class));
        assertTrue(ClassUtilities.doesOneWrapTheOther(int.class, Integer.class));

        assertTrue(ClassUtilities.doesOneWrapTheOther(Long.class, long.class));
        assertTrue(ClassUtilities.doesOneWrapTheOther(long.class, Long.class));

        assertTrue(ClassUtilities.doesOneWrapTheOther(Short.class, short.class));
        assertTrue(ClassUtilities.doesOneWrapTheOther(short.class, Short.class));

        // Void is also considered a primitive‑wrapper pair by ClassUtilities
        assertTrue(ClassUtilities.doesOneWrapTheOther(Void.class, void.class));
        assertTrue(ClassUtilities.doesOneWrapTheOther(void.class, Void.class));

        // Negative cases – unrelated types
        assertFalse(ClassUtilities.doesOneWrapTheOther(String.class, int.class));
        assertFalse(ClassUtilities.doesOneWrapTheOther(Integer.class, long.class));

        // Null handling – should throw NullPointerException
        try {
            ClassUtilities.doesOneWrapTheOther(null, int.class);
            fail("Expected NullPointerException for null first argument");
        } catch (NullPointerException ignored) {
        }

        try {
            ClassUtilities.doesOneWrapTheOther(Integer.class, null);
            fail("Expected NullPointerException for null second argument");
        } catch (NullPointerException ignored) {
        }

        try {
            ClassUtilities.doesOneWrapTheOther(null, null);
            fail("Expected NullPointerException for both arguments null");
        } catch (NullPointerException ignored) {
        }
    }
}
