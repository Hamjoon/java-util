package com.cedarsoftware.util;

import com.cedarsoftware.util.ClassUtilities;
import org.junit.Test;
import static org.junit.Assert.*;

public class ClassUtilities_doesOneWrapTheOther_9_SBTest {

    @Test
    public void testDoesOneWrapTheOther() {
        // Primitive to its wrapper – should be true
        assertTrue(ClassUtilities.doesOneWrapTheOther(int.class, Integer.class));
        assertTrue(ClassUtilities.doesOneWrapTheOther(double.class, Double.class));
        assertTrue(ClassUtilities.doesOneWrapTheOther(boolean.class, Boolean.class));
        assertTrue(ClassUtilities.doesOneWrapTheOther(void.class, Void.class));

        // Wrapper to primitive – should be false (method is not symmetric)
        assertFalse(ClassUtilities.doesOneWrapTheOther(Integer.class, int.class));
        assertFalse(ClassUtilities.doesOneWrapTheOther(Double.class, double.class));
        assertFalse(ClassUtilities.doesOneWrapTheOther(Boolean.class, boolean.class));
        assertFalse(ClassUtilities.doesOneWrapTheOther(Void.class, void.class));

        // Mismatched primitive/wrapper pairs – should be false
        assertFalse(ClassUtilities.doesOneWrapTheOther(int.class, Double.class));
        assertFalse(ClassUtilities.doesOneWrapTheOther(double.class, Integer.class));

        // Same type (both primitive or both wrapper) – should be false
        assertFalse(ClassUtilities.doesOneWrapTheOther(int.class, int.class));
        assertFalse(ClassUtilities.doesOneWrapTheOther(Integer.class, Integer.class));
    }
}
