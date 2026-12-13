package com.cedarsoftware.util;

import com.cedarsoftware.util.ClassUtilities;
import org.junit.Test;
import static org.junit.Assert.*;

import java.util.Map;
import java.util.HashMap;

public class ClassUtilities_toPrimitiveWrapperClass_8_SBDTest {

    @Test
    public void testToPrimitiveWrapperClass() {
        // Verify each primitive maps to its correct wrapper class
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
            assertEquals("Wrapper class for " + primitive.getName(),
                    expectedWrapper,
                    ClassUtilities.toPrimitiveWrapperClass(primitive));
        }

        // Non‑primitive types should be returned unchanged
        assertSame("Non‑primitive class should be returned unchanged",
                String.class,
                ClassUtilities.toPrimitiveWrapperClass(String.class));

        // Null argument must result in NullPointerException
        try {
            ClassUtilities.toPrimitiveWrapperClass(null);
            fail("Expected NullPointerException when passing null");
        } catch (NullPointerException ignored) {
            // Expected exception
        }
    }
}
