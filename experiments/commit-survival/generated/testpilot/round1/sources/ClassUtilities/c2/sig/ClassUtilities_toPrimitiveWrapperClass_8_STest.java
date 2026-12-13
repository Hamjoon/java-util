package com.cedarsoftware.util;

import com.cedarsoftware.util.ClassUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Map;
import java.util.HashMap;

/**
 * Tests for {@link ClassUtilities#toPrimitiveWrapperClass(Class)}.
 */
public class ClassUtilities_toPrimitiveWrapperClass_8_STest {

    @Test
    public void testToPrimitiveWrapperClass() {
        // Mapping of primitive types to their corresponding wrapper classes
        Map<Class<?>, Class<?>> primitiveToWrapper = new HashMap<>();
        primitiveToWrapper.put(boolean.class, Boolean.class);
        primitiveToWrapper.put(byte.class, Byte.class);
        primitiveToWrapper.put(char.class, Character.class);
        primitiveToWrapper.put(short.class, Short.class);
        primitiveToWrapper.put(int.class, Integer.class);
        primitiveToWrapper.put(long.class, Long.class);
        primitiveToWrapper.put(float.class, Float.class);
        primitiveToWrapper.put(double.class, Double.class);
        primitiveToWrapper.put(void.class, Void.class);

        // Verify each primitive maps to the correct wrapper
        for (Map.Entry<Class<?>, Class<?>> entry : primitiveToWrapper.entrySet()) {
            Class<?> primitive = entry.getKey();
            Class<?> expectedWrapper = entry.getValue();
            assertEquals("Wrapper for " + primitive.getName() + " should be " + expectedWrapper.getName(),
                         expectedWrapper,
                         ClassUtilities.toPrimitiveWrapperClass(primitive));
        }

        // Non‑primitive types should return null
        assertNull("Non‑primitive class should return null",
                   ClassUtilities.toPrimitiveWrapperClass(String.class));

        // Null argument should throw NullPointerException
        try {
            ClassUtilities.toPrimitiveWrapperClass(null);
            fail("Expected NullPointerException when argument is null");
        } catch (NullPointerException expected) {
            // expected exception
        }
    }
}
