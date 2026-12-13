package com.cedarsoftware.util;

import com.cedarsoftware.util.ClassUtilities;
import org.junit.Test;
import static org.junit.Assert.*;

public class ClassUtilities_toPrimitiveWrapperClass_8_SDUTest {

    @Test
    public void testToPrimitiveWrapperClass() {
        // Primitive types should be converted to their wrapper classes
        assertEquals(Boolean.class,   ClassUtilities.toPrimitiveWrapperClass(boolean.class));
        assertEquals(Byte.class,      ClassUtilities.toPrimitiveWrapperClass(byte.class));
        assertEquals(Character.class, ClassUtilities.toPrimitiveWrapperClass(char.class));
        assertEquals(Double.class,    ClassUtilities.toPrimitiveWrapperClass(double.class));
        assertEquals(Float.class,     ClassUtilities.toPrimitiveWrapperClass(float.class));
        assertEquals(Integer.class,   ClassUtilities.toPrimitiveWrapperClass(int.class));
        assertEquals(Long.class,      ClassUtilities.toPrimitiveWrapperClass(long.class));
        assertEquals(Short.class,     ClassUtilities.toPrimitiveWrapperClass(short.class));
        assertEquals(Void.class,      ClassUtilities.toPrimitiveWrapperClass(void.class));

        // Non‑primitive types should be returned unchanged
        assertEquals(String.class,   ClassUtilities.toPrimitiveWrapperClass(String.class));
        assertEquals(Object.class,    ClassUtilities.toPrimitiveWrapperClass(Object.class));
        assertEquals(Class.class,     ClassUtilities.toPrimitiveWrapperClass(Class.class));

        // Null argument must throw NullPointerException
        try {
            ClassUtilities.toPrimitiveWrapperClass(null);
            fail("Expected NullPointerException for null argument");
        } catch (NullPointerException expected) {
            // expected exception
        }
    }
}
