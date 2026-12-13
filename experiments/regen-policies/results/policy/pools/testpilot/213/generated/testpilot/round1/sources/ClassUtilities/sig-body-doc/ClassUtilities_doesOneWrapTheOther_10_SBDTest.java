package com.cedarsoftware.util;

import com.cedarsoftware.util.ClassUtilities;
import org.junit.Test;
import static org.junit.Assert.*;

public class ClassUtilities_doesOneWrapTheOther_10_SBDTest {

    @Test
    public void testDoesOneWrapTheOther() {
        // Positive cases – primitive and its wrapper in both orders
        assertTrue(ClassUtilities.doesOneWrapTheOther(Integer.class, int.class));
        assertTrue(ClassUtilities.doesOneWrapTheOther(int.class, Integer.class));
        assertTrue(ClassUtilities.doesOneWrapTheOther(Boolean.class, boolean.class));
        assertTrue(ClassUtilities.doesOneWrapTheOther(boolean.class, Boolean.class));

        // Negative case – unrelated primitive/wrapper pair
        assertFalse(ClassUtilities.doesOneWrapTheOther(Integer.class, long.class));
        assertFalse(ClassUtilities.doesOneWrapTheOther(long.class, Integer.class));

        // Null handling – should throw NullPointerException
        try {
            ClassUtilities.doesOneWrapTheOther(null, int.class);
            fail("Expected NullPointerException when first argument is null");
        } catch (NullPointerException ignored) {
        }

        try {
            ClassUtilities.doesOneWrapTheOther(int.class, null);
            fail("Expected NullPointerException when second argument is null");
        } catch (NullPointerException ignored) {
        }

        try {
            ClassUtilities.doesOneWrapTheOther(null, null);
            fail("Expected NullPointerException when both arguments are null");
        } catch (NullPointerException ignored) {
        }
    }
}
