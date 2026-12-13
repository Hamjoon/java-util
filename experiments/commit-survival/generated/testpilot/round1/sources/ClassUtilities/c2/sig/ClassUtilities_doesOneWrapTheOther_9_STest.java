package com.cedarsoftware.util;

import com.cedarsoftware.util.ClassUtilities;
import org.junit.Test;
import static org.junit.Assert.*;

public class ClassUtilities_doesOneWrapTheOther_9_STest {

    @Test
    public void testDoesOneWrapTheOther() {
        // Primitive ↔ Wrapper pairs – should be true
        assertTrue(ClassUtilities.doesOneWrapTheOther(int.class, Integer.class));
        assertTrue(ClassUtilities.doesOneWrapTheOther(Integer.class, int.class));

        assertTrue(ClassUtilities.doesOneWrapTheOther(boolean.class, Boolean.class));
        assertTrue(ClassUtilities.doesOneWrapTheOther(Boolean.class, boolean.class));

        assertTrue(ClassUtilities.doesOneWrapTheOther(double.class, Double.class));
        assertTrue(ClassUtilities.doesOneWrapTheOther(Double.class, double.class));

        assertTrue(ClassUtilities.doesOneWrapTheOther(char.class, Character.class));
        assertTrue(ClassUtilities.doesOneWrapTheOther(Character.class, char.class));

        // Non‑matching primitive/wrapper – should be false
        assertFalse(ClassUtilities.doesOneWrapTheOther(int.class, Long.class));
        assertFalse(ClassUtilities.doesOneWrapTheOther(Long.class, int.class));

        // Both are primitives – should be false
        assertFalse(ClassUtilities.doesOneWrapTheOther(int.class, long.class));

        // Both are wrappers – should be false
        assertFalse(ClassUtilities.doesOneWrapTheOther(Integer.class, Long.class));

        // Unrelated reference types – should be false
        assertFalse(ClassUtilities.doesOneWrapTheOther(String.class, Integer.class));

        // Same class (wrapper) – should be false
        assertFalse(ClassUtilities.doesOneWrapTheOther(Integer.class, Integer.class));

        // Same class (primitive) – should be false
        assertFalse(ClassUtilities.doesOneWrapTheOther(int.class, int.class));
    }
}
