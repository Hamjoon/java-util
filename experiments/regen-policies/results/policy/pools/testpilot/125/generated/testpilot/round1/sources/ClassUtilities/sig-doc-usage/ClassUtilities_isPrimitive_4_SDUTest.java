package com.cedarsoftware.util;

import com.cedarsoftware.util.ClassUtilities;
import org.junit.Test;
import static org.junit.Assert.*;

public class ClassUtilities_isPrimitive_4_SDUTest {

    @Test
    public void testIsPrimitive() {
        // Primitive types – should be true
        assertTrue("int primitive should be recognized", ClassUtilities.isPrimitive(int.class));
        assertTrue("boolean primitive should be recognized", ClassUtilities.isPrimitive(boolean.class));
        assertTrue("char primitive should be recognized", ClassUtilities.isPrimitive(char.class));
        assertTrue("double primitive should be recognized", ClassUtilities.isPrimitive(double.class));

        // Wrapper classes – also considered primitives by this method
        assertTrue("Integer wrapper should be recognized", ClassUtilities.isPrimitive(Integer.class));
        assertTrue("Boolean wrapper should be recognized", ClassUtilities.isPrimitive(Boolean.class));
        assertTrue("Character wrapper should be recognized", ClassUtilities.isPrimitive(Character.class));
        assertTrue("Double wrapper should be recognized", ClassUtilities.isPrimitive(Double.class));

        // Non‑primitive classes – should be false
        assertFalse("String is not a primitive", ClassUtilities.isPrimitive(String.class));
        assertFalse("Object is not a primitive", ClassUtilities.isPrimitive(Object.class));
        assertFalse("Custom class is not a primitive", ClassUtilities.isPrimitive(ClassUtilities_isPrimitive_4_SDUTest.class));

        // Array types – should be false
        assertFalse("int[] is not a primitive", ClassUtilities.isPrimitive(int[].class));
        assertFalse("Integer[] is not a primitive", ClassUtilities.isPrimitive(Integer[].class));
    }
}
