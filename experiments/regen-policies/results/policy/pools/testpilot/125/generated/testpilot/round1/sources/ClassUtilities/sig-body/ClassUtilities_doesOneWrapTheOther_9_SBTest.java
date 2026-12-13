package com.cedarsoftware.util;

import com.cedarsoftware.util.ClassUtilities;
import org.junit.Test;
import static org.junit.Assert.*;

public class ClassUtilities_doesOneWrapTheOther_9_SBTest {

    @Test
    public void testDoesOneWrapTheOther() {
        // Positive case: primitive to its wrapper
        assertTrue("int should wrap to Integer", ClassUtilities.doesOneWrapTheOther(int.class, Integer.class));
        assertTrue("boolean should wrap to Boolean", ClassUtilities.doesOneWrapTheOther(boolean.class, Boolean.class));
        assertTrue("char should wrap to Character", ClassUtilities.doesOneWrapTheOther(char.class, Character.class));

        // Negative cases: wrapper to primitive (method is not symmetric)
        assertFalse("Integer should not wrap to int", ClassUtilities.doesOneWrapTheOther(Integer.class, int.class));
        assertFalse("Boolean should not wrap to boolean", ClassUtilities.doesOneWrapTheOther(Boolean.class, boolean.class));

        // Unrelated types
        assertFalse("String does not wrap to Integer", ClassUtilities.doesOneWrapTheOther(String.class, Integer.class));
        assertFalse("int does not wrap to String", ClassUtilities.doesOneWrapTheOther(int.class, String.class));

        // Null arguments – should safely return false
        assertFalse("null as first argument should return false", ClassUtilities.doesOneWrapTheOther(null, Integer.class));
        assertFalse("null as second argument should return false", ClassUtilities.doesOneWrapTheOther(int.class, null));
        assertFalse("both null should return false", ClassUtilities.doesOneWrapTheOther(null, null));
    }
}
