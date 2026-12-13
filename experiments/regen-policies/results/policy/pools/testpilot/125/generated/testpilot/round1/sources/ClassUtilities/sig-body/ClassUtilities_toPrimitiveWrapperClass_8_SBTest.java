package com.cedarsoftware.util;

import com.cedarsoftware.util.ClassUtilities;
import org.junit.Test;
import static org.junit.Assert.*;

public class ClassUtilities_toPrimitiveWrapperClass_8_SBTest {

    @Test
    public void testToPrimitiveWrapperClass() {
        // Primitive types should be mapped to their wrapper classes
        assertEquals(Integer.class, ClassUtilities.toPrimitiveWrapperClass(int.class));
        assertEquals(Boolean.class, ClassUtilities.toPrimitiveWrapperClass(boolean.class));
        assertEquals(Character.class, ClassUtilities.toPrimitiveWrapperClass(char.class));
        assertEquals(Double.class, ClassUtilities.toPrimitiveWrapperClass(double.class));
        assertEquals(Long.class, ClassUtilities.toPrimitiveWrapperClass(long.class));
        assertEquals(Float.class, ClassUtilities.toPrimitiveWrapperClass(float.class));
        assertEquals(Byte.class, ClassUtilities.toPrimitiveWrapperClass(byte.class));
        assertEquals(Short.class, ClassUtilities.toPrimitiveWrapperClass(short.class));
        assertEquals(Void.class, ClassUtilities.toPrimitiveWrapperClass(void.class));

        // Non‑primitive types should be returned unchanged
        assertSame(String.class, ClassUtilities.toPrimitiveWrapperClass(String.class));
        assertSame(Object.class, ClassUtilities.toPrimitiveWrapperClass(Object.class));

        // Passing null should result in a NullPointerException
        try {
            ClassUtilities.toPrimitiveWrapperClass(null);
            fail("Expected NullPointerException when passing null");
        } catch (NullPointerException expected) {
            // expected exception
        }
    }
}
