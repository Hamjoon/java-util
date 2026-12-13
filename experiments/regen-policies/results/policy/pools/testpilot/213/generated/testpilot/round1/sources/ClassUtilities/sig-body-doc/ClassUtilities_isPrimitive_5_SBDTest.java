package com.cedarsoftware.util;

import com.cedarsoftware.util.ClassUtilities;
import org.junit.Test;
import static org.junit.Assert.*;

public class ClassUtilities_isPrimitive_5_SBDTest {

    @Test
    public void testIsPrimitive() {
        // Primitive types
        assertTrue("int should be primitive", ClassUtilities.isPrimitive(int.class));
        assertTrue("boolean should be primitive", ClassUtilities.isPrimitive(boolean.class));
        assertTrue("double should be primitive", ClassUtilities.isPrimitive(double.class));
        assertTrue("char should be primitive", ClassUtilities.isPrimitive(char.class));

        // Wrapper types (treated as primitives by the utility)
        assertTrue("Integer wrapper should be primitive", ClassUtilities.isPrimitive(Integer.class));
        assertTrue("Boolean wrapper should be primitive", ClassUtilities.isPrimitive(Boolean.class));
        assertTrue("Double wrapper should be primitive", ClassUtilities.isPrimitive(Double.class));
        assertTrue("Character wrapper should be primitive", ClassUtilities.isPrimitive(Character.class));

        // Non‑primitive types
        assertFalse("String is not primitive", ClassUtilities.isPrimitive(String.class));
        assertFalse("Object is not primitive", ClassUtilities.isPrimitive(Object.class));
        assertFalse("int[] is not primitive", ClassUtilities.isPrimitive(int[].class));

        // Null argument should throw NullPointerException
        try {
            ClassUtilities.isPrimitive(null);
            fail("Calling isPrimitive(null) should throw NullPointerException");
        } catch (NullPointerException expected) {
            // expected behavior
        }
    }
}
