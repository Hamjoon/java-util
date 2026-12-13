package com.cedarsoftware.util;

import com.cedarsoftware.util.ClassUtilities;
import org.junit.Test;
import static org.junit.Assert.*;

public class ClassUtilities_toPrimitiveWrapperClass_9_SDUTest {

    @Test
    public void testToPrimitiveWrapperClass() {
        // Verify each primitive maps to its wrapper
        assertEquals(Integer.class, ClassUtilities.toPrimitiveWrapperClass(int.class));
        assertEquals(Boolean.class, ClassUtilities.toPrimitiveWrapperClass(boolean.class));
        assertEquals(Byte.class,    ClassUtilities.toPrimitiveWrapperClass(byte.class));
        assertEquals(Character.class, ClassUtilities.toPrimitiveWrapperClass(char.class));
        assertEquals(Double.class,  ClassUtilities.toPrimitiveWrapperClass(double.class));
        assertEquals(Float.class,   ClassUtilities.toPrimitiveWrapperClass(float.class));
        assertEquals(Long.class,    ClassUtilities.toPrimitiveWrapperClass(long.class));
        assertEquals(Short.class,   ClassUtilities.toPrimitiveWrapperClass(short.class));
        assertEquals(Void.class,    ClassUtilities.toPrimitiveWrapperClass(void.class));

        // Non‑primitive types should be returned unchanged
        assertSame(String.class, ClassUtilities.toPrimitiveWrapperClass(String.class));
        assertSame(Object.class, ClassUtilities.toPrimitiveWrapperClass(Object.class));

        // Null argument must throw NullPointerException
        try {
            ClassUtilities.toPrimitiveWrapperClass(null);
            fail("Expected NullPointerException for null argument");
        } catch (NullPointerException expected) {
            // expected
        }

        // An unrecognized primitive (should not happen, but guard against future changes)
        // Using a proxy class that is primitive-like but not in the map – we simulate by
        // passing a primitive array class which is not a primitive type itself.
        try {
            ClassUtilities.toPrimitiveWrapperClass(int[].class);
            // If no exception, the method should simply return the same class
            assertSame(int[].class, ClassUtilities.toPrimitiveWrapperClass(int[].class));
        } catch (IllegalArgumentException e) {
            // Acceptable if the implementation chooses to reject it
        }
    }
}
