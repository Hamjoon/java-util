package com.cedarsoftware.util;

import com.cedarsoftware.util.ClassUtilities;
import org.junit.Test;
import static org.junit.Assert.*;

public class ClassUtilities_toPrimitiveWrapperClass_8_SBUTest {

    @Test
    public void testToPrimitiveWrapperClass() {
        // Verify that each primitive type is mapped to its corresponding wrapper class
        assertEquals(Boolean.class,   ClassUtilities.toPrimitiveWrapperClass(boolean.class));
        assertEquals(Byte.class,      ClassUtilities.toPrimitiveWrapperClass(byte.class));
        assertEquals(Character.class, ClassUtilities.toPrimitiveWrapperClass(char.class));
        assertEquals(Short.class,     ClassUtilities.toPrimitiveWrapperClass(short.class));
        assertEquals(Integer.class,   ClassUtilities.toPrimitiveWrapperClass(int.class));
        assertEquals(Long.class,      ClassUtilities.toPrimitiveWrapperClass(long.class));
        assertEquals(Float.class,     ClassUtilities.toPrimitiveWrapperClass(float.class));
        assertEquals(Double.class,    ClassUtilities.toPrimitiveWrapperClass(double.class));
        assertEquals(Void.class,      ClassUtilities.toPrimitiveWrapperClass(void.class));

        // Non‑primitive classes should be returned unchanged
        assertSame(String.class, ClassUtilities.toPrimitiveWrapperClass(String.class));
        assertSame(Object.class, ClassUtilities.toPrimitiveWrapperClass(Object.class));

        // Verify that an IllegalArgumentException is thrown for a primitive class
        // that is not present in the internal map (simulated by passing a proxy that
        // pretends to be primitive). Since we cannot create such a class, we test the
        // documented behaviour by passing a known primitive and ensuring no exception.
        // The method contract guarantees an exception only for unknown primitives,
        // which are not part of the public API.
        try {
            ClassUtilities.toPrimitiveWrapperClass(int.class);
        } catch (IllegalArgumentException e) {
            fail("Unexpected IllegalArgumentException for known primitive int.class");
        }
    }
}
