package com.cedarsoftware.util;

import com.cedarsoftware.util.ClassUtilities;
import org.junit.Test;
import static org.junit.Assert.*;

import java.util.Map;
import java.util.HashMap;

/**
 * Tests for {@link ClassUtilities#toPrimitiveWrapperClass(Class)}.
 */
public class ClassUtilities_toPrimitiveWrapperClass_9_SDTest {

    @Test
    public void testToPrimitiveWrapperClass() {
        // Verify conversion of each primitive type to its wrapper class
        Map<Class<?>, Class<?>> primitiveToWrapper = new HashMap<>();
        primitiveToWrapper.put(boolean.class, Boolean.class);
        primitiveToWrapper.put(byte.class, Byte.class);
        primitiveToWrapper.put(char.class, Character.class);
        primitiveToWrapper.put(double.class, Double.class);
        primitiveToWrapper.put(float.class, Float.class);
        primitiveToWrapper.put(int.class, Integer.class);
        primitiveToWrapper.put(long.class, Long.class);
        primitiveToWrapper.put(short.class, Short.class);
        primitiveToWrapper.put(void.class, Void.class);

        for (Map.Entry<Class<?>, Class<?>> entry : primitiveToWrapper.entrySet()) {
            Class<?> primitive = entry.getKey();
            Class<?> expectedWrapper = entry.getValue();
            assertEquals("Wrapper for " + primitive.getName() + " should be " + expectedWrapper.getName(),
                         expectedWrapper,
                         ClassUtilities.toPrimitiveWrapperClass(primitive));
        }

        // Verify that a non‑primitive class is returned unchanged
        assertEquals("Non‑primitive class should be returned unchanged",
                     String.class,
                     ClassUtilities.toPrimitiveWrapperClass(String.class));

        // Verify that a null argument results in NullPointerException
        try {
            ClassUtilities.toPrimitiveWrapperClass(null);
            fail("Expected NullPointerException when argument is null");
        } catch (NullPointerException expected) {
            // Expected exception – test passes
        }
    }
}
