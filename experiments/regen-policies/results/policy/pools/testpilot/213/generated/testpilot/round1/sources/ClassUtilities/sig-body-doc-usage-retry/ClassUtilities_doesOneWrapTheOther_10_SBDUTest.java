package com.cedarsoftware.util;

import com.cedarsoftware.util.ClassUtilities;
import org.junit.Test;
import static org.junit.Assert.*;

public class ClassUtilities_doesOneWrapTheOther_10_SBDUTest {

    @Test
    public void testDoesOneWrapTheOther() {
        // Positive cases – primitive and its wrapper in both directions
        assertTrue(ClassUtilities.doesOneWrapTheOther(Integer.class, int.class));
        assertTrue(ClassUtilities.doesOneWrapTheOther(int.class, Integer.class));
        assertTrue(ClassUtilities.doesOneWrapTheOther(Boolean.class, boolean.class));
        assertTrue(ClassUtilities.doesOneWrapTheOther(boolean.class, Boolean.class));
        assertTrue(ClassUtilities.doesOneWrapTheOther(Character.class, char.class));
        assertTrue(ClassUtilities.doesOneWrapTheOther(char.class, Character.class));

        // Negative case – unrelated types
        assertFalse(ClassUtilities.doesOneWrapTheOther(Integer.class, long.class));
        assertFalse(ClassUtilities.doesOneWrapTheOther(String.class, int.class));

        // Null handling – the method should simply return false for null arguments
        assertFalse("Null first argument should return false",
                ClassUtilities.doesOneWrapTheOther(null, int.class));
        assertFalse("Null second argument should return false",
                ClassUtilities.doesOneWrapTheOther(Integer.class, null));
        assertFalse("Both arguments null should return false",
                ClassUtilities.doesOneWrapTheOther(null, null));
    }
}
