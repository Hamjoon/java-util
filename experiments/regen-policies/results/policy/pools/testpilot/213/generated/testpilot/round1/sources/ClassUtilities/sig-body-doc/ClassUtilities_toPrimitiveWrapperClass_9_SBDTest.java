package com.cedarsoftware.util;

import com.cedarsoftware.util.ClassUtilities;
import org.junit.Test;
import static org.junit.Assert.*;

public class ClassUtilities_toPrimitiveWrapperClass_9_SBDTest {

    @Test
    public void testToPrimitiveWrapperClass() {
        // Verify each primitive maps to its wrapper class
        Class<?>[][] primitiveWrapperPairs = {
                {boolean.class, Boolean.class},
                {byte.class, Byte.class},
                {char.class, Character.class},
                {double.class, Double.class},
                {float.class, Float.class},
                {int.class, Integer.class},
                {long.class, Long.class},
                {short.class, Short.class},
                {void.class, Void.class}
        };

        for (Class<?>[] pair : primitiveWrapperPairs) {
            Class<?> primitive = pair[0];
            Class<?> expectedWrapper = pair[1];
            assertEquals("Primitive " + primitive + " should map to wrapper " + expectedWrapper,
                    expectedWrapper,
                    ClassUtilities.toPrimitiveWrapperClass(primitive));
        }

        // Non‑primitive types should be returned unchanged
        assertSame("Non‑primitive class should be returned unchanged",
                String.class,
                ClassUtilities.toPrimitiveWrapperClass(String.class));

        // Null argument should throw NullPointerException
        try {
            ClassUtilities.toPrimitiveWrapperClass(null);
            fail("Expected NullPointerException when passing null");
        } catch (NullPointerException expected) {
            // expected exception
        }
    }
}
