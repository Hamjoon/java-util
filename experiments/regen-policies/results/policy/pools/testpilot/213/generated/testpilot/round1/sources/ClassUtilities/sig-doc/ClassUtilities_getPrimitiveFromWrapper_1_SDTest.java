package com.cedarsoftware.util;

import com.cedarsoftware.util.ClassUtilities;
import com.cedarsoftware.util.convert.Converter;
import com.cedarsoftware.util.ExceptionUtilities;
import org.junit.Test;
import static org.junit.Assert.*;

public class ClassUtilities_getPrimitiveFromWrapper_1_SDTest {

    @Test
    public void testGetPrimitiveFromWrapper() {
        // Verify each standard wrapper class maps to its primitive type
        assertEquals(int.class,    ClassUtilities.getPrimitiveFromWrapper(Integer.class));
        assertEquals(boolean.class,ClassUtilities.getPrimitiveFromWrapper(Boolean.class));
        assertEquals(byte.class,   ClassUtilities.getPrimitiveFromWrapper(Byte.class));
        assertEquals(char.class,   ClassUtilities.getPrimitiveFromWrapper(Character.class));
        assertEquals(double.class, ClassUtilities.getPrimitiveFromWrapper(Double.class));
        assertEquals(float.class,  ClassUtilities.getPrimitiveFromWrapper(Float.class));
        assertEquals(long.class,   ClassUtilities.getPrimitiveFromWrapper(Long.class));
        assertEquals(short.class,  ClassUtilities.getPrimitiveFromWrapper(Short.class));

        // Non‑wrapper types should return null
        assertNull(ClassUtilities.getPrimitiveFromWrapper(String.class));
        assertNull(ClassUtilities.getPrimitiveFromWrapper(Object.class));

        // Null argument must cause IllegalArgumentException
        try {
            ClassUtilities.getPrimitiveFromWrapper(null);
            fail("Expected IllegalArgumentException when argument is null");
        } catch (IllegalArgumentException expected) {
            // expected path – test passes
        }
    }
}
