package com.cedarsoftware.util;

import com.cedarsoftware.util.ClassUtilities;
import org.junit.Test;
import static org.junit.Assert.*;

public class ClassUtilities_getPrimitiveFromWrapper_1_STest {

    @Test
    public void testGetPrimitiveFromWrapper() {
        // Wrapper → primitive mappings
        assertEquals(int.class,    ClassUtilities.getPrimitiveFromWrapper(Integer.class));
        assertEquals(boolean.class,ClassUtilities.getPrimitiveFromWrapper(Boolean.class));
        assertEquals(long.class,   ClassUtilities.getPrimitiveFromWrapper(Long.class));
        assertEquals(double.class, ClassUtilities.getPrimitiveFromWrapper(Double.class));
        assertEquals(float.class,  ClassUtilities.getPrimitiveFromWrapper(Float.class));
        assertEquals(short.class,  ClassUtilities.getPrimitiveFromWrapper(Short.class));
        assertEquals(byte.class,   ClassUtilities.getPrimitiveFromWrapper(Byte.class));
        assertEquals(char.class,   ClassUtilities.getPrimitiveFromWrapper(Character.class));
        assertEquals(void.class,   ClassUtilities.getPrimitiveFromWrapper(Void.class));

        // Non‑wrapper types should yield null
        assertNull(ClassUtilities.getPrimitiveFromWrapper(String.class));
        assertNull(ClassUtilities.getPrimitiveFromWrapper(Object.class));
        assertNull(ClassUtilities.getPrimitiveFromWrapper(int.class)); // already primitive
    }

    @Test(expected = IllegalArgumentException.class)
    public void testGetPrimitiveFromWrapper_NullArgument() {
        // Null argument is expected to throw IllegalArgumentException
        ClassUtilities.getPrimitiveFromWrapper(null);
    }
}
