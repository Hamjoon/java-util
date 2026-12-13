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

        // Null handling – method should return false when any argument is null
        assertFalse("Expected false when first argument is null",
                ClassUtilities.doesOneWrapTheOther(null, int.class));
        assertFalse("Expected false when second argument is null",
                ClassUtilities.doesOneWrapTheOther(int.class, null));
        assertFalse("Expected false when both arguments are null",
                ClassUtilities.doesOneWrapTheOther(null, null));
    }
}
