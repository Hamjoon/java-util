package com.cedarsoftware.util;

import com.cedarsoftware.util.ClassUtilities;
import org.junit.Test;
import static org.junit.Assert.*;

public class ClassUtilities_doesOneWrapTheOther_10_SBUTest {

    @Test
    public void testDoesOneWrapTheOther() {
        // Positive cases – primitive class as first argument, wrapper as second argument
        assertTrue("int should wrap to Integer", ClassUtilities.doesOneWrapTheOther(int.class, Integer.class));
        assertTrue("boolean should wrap to Boolean", ClassUtilities.doesOneWrapTheOther(boolean.class, Boolean.class));
        assertTrue("char should wrap to Character", ClassUtilities.doesOneWrapTheOther(char.class, Character.class));
        assertTrue("double should wrap to Double", ClassUtilities.doesOneWrapTheOther(double.class, Double.class));
        assertTrue("float should wrap to Float", ClassUtilities.doesOneWrapTheOther(float.class, Float.class));
        assertTrue("long should wrap to Long", ClassUtilities.doesOneWrapTheOther(long.class, Long.class));
        assertTrue("short should wrap to Short", ClassUtilities.doesOneWrapTheOther(short.class, Short.class));
        assertTrue("byte should wrap to Byte", ClassUtilities.doesOneWrapTheOther(byte.class, Byte.class));

        // Positive cases – wrapper as first argument, primitive as second argument
        // (the implementation is symmetric, so these should also be true)
        assertTrue("Integer should wrap to int", ClassUtilities.doesOneWrapTheOther(Integer.class, int.class));
        assertTrue("Boolean should wrap to boolean", ClassUtilities.doesOneWrapTheOther(Boolean.class, boolean.class));
        assertTrue("Character should wrap to char", ClassUtilities.doesOneWrapTheOther(Character.class, char.class));
        assertTrue("Double should wrap to double", ClassUtilities.doesOneWrapTheOther(Double.class, double.class));
        assertTrue("Float should wrap to float", ClassUtilities.doesOneWrapTheOther(Float.class, float.class));
        assertTrue("Long should wrap to long", ClassUtilities.doesOneWrapTheOther(Long.class, long.class));
        assertTrue("Short should wrap to short", ClassUtilities.doesOneWrapTheOther(Short.class, short.class));
        assertTrue("Byte should wrap to byte", ClassUtilities.doesOneWrapTheOther(Byte.class, byte.class));

        // Negative cases – unrelated types
        assertFalse("String does not wrap Integer", ClassUtilities.doesOneWrapTheOther(String.class, Integer.class));
        assertFalse("int does not wrap String", ClassUtilities.doesOneWrapTheOther(int.class, String.class));

        // Negative case – both arguments are the same primitive or wrapper
        assertFalse("int does not wrap int", ClassUtilities.doesOneWrapTheOther(int.class, int.class));
        assertFalse("Integer does not wrap Integer", ClassUtilities.doesOneWrapTheOther(Integer.class, Integer.class));
    }
}
