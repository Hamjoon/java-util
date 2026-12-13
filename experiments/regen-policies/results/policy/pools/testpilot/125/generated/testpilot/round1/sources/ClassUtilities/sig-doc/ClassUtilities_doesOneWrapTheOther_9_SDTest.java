package com.cedarsoftware.util;

import com.cedarsoftware.util.ClassUtilities;
import com.cedarsoftware.util.convert.Converter;
import com.cedarsoftware.util.ExceptionUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

public class ClassUtilities_doesOneWrapTheOther_9_SDTest {

    @Test
    public void testDoesOneWrapTheOther() {
        // Positive cases – primitive and its wrapper in both orders
        assertTrue(ClassUtilities.doesOneWrapTheOther(Integer.class, int.class));
        assertTrue(ClassUtilities.doesOneWrapTheOther(int.class, Integer.class));
        assertTrue(ClassUtilities.doesOneWrapTheOther(Boolean.class, boolean.class));
        assertTrue(ClassUtilities.doesOneWrapTheOther(boolean.class, Boolean.class));
        assertTrue(ClassUtilities.doesOneWrapTheOther(Character.class, char.class));
        assertTrue(ClassUtilities.doesOneWrapTheOther(char.class, Character.class));
        assertTrue(ClassUtilities.doesOneWrapTheOther(Double.class, double.class));
        assertTrue(ClassUtilities.doesOneWrapTheOther(double.class, Double.class));
        assertTrue(ClassUtilities.doesOneWrapTheOther(Float.class, float.class));
        assertTrue(ClassUtilities.doesOneWrapTheOther(float.class, Float.class));
        assertTrue(ClassUtilities.doesOneWrapTheOther(Long.class, long.class));
        assertTrue(ClassUtilities.doesOneWrapTheOther(long.class, Long.class));
        assertTrue(ClassUtilities.doesOneWrapTheOther(Short.class, short.class));
        assertTrue(ClassUtilities.doesOneWrapTheOther(short.class, Short.class));
        assertTrue(ClassUtilities.doesOneWrapTheOther(Byte.class, byte.class));
        assertTrue(ClassUtilities.doesOneWrapTheOther(byte.class, Byte.class));

        // Negative cases – unrelated types
        assertFalse(ClassUtilities.doesOneWrapTheOther(Integer.class, long.class));
        assertFalse(ClassUtilities.doesOneWrapTheOther(String.class, int.class));
        assertFalse(ClassUtilities.doesOneWrapTheOther(Boolean.class, Integer.class));

        // Null handling – should throw NullPointerException
        try {
            ClassUtilities.doesOneWrapTheOther(null, int.class);
            fail("Expected NullPointerException when first argument is null");
        } catch (NullPointerException ignored) {
            // expected
        }

        try {
            ClassUtilities.doesOneWrapTheOther(Integer.class, null);
            fail("Expected NullPointerException when second argument is null");
        } catch (NullPointerException ignored) {
            // expected
        }

        try {
            ClassUtilities.doesOneWrapTheOther(null, null);
            fail("Expected NullPointerException when both arguments are null");
        } catch (NullPointerException ignored) {
            // expected
        }
    }
}
