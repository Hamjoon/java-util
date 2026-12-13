package com.cedarsoftware.util;

import com.cedarsoftware.util.ClassUtilities;
import org.junit.Test;
import static org.junit.Assert.*;

public class ClassUtilities_toPrimitiveWrapperClass_9_SBDUTest {

    @Test
    public void testToPrimitiveWrapperClass() {
        // Verify conversion of each primitive type to its wrapper
        Class<?>[] primitives = {
                boolean.class, byte.class, char.class, double.class,
                float.class, int.class, long.class, short.class, void.class
        };
        Class<?>[] wrappers = {
                Boolean.class, Byte.class, Character.class, Double.class,
                Float.class, Integer.class, Long.class, Short.class, Void.class
        };
        for (int i = 0; i < primitives.length; i++) {
            Class<?> result = ClassUtilities.toPrimitiveWrapperClass(primitives[i]);
            assertEquals("Primitive " + primitives[i] + " should map to " + wrappers[i],
                    wrappers[i], result);
        }

        // Non‑primitive types should be returned unchanged
        assertSame("String class should be returned unchanged",
                String.class, ClassUtilities.toPrimitiveWrapperClass(String.class));
        assertSame("Wrapper class Integer should be returned unchanged",
                Integer.class, ClassUtilities.toPrimitiveWrapperClass(Integer.class));

        // Null argument must throw NullPointerException
        try {
            ClassUtilities.toPrimitiveWrapperClass(null);
            fail("Expected NullPointerException when passing null");
        } catch (NullPointerException expected) {
            // expected exception
        }
    }
}
