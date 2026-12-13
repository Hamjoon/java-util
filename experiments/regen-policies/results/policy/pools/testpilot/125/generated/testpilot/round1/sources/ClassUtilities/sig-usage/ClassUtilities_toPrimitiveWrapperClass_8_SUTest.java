package com.cedarsoftware.util;

import com.cedarsoftware.util.ClassUtilities;
import org.junit.Test;
import static org.junit.Assert.*;

import java.util.Map;
import java.util.HashMap;

/**
 * Tests for {@link ClassUtilities#toPrimitiveWrapperClass(Class)}.
 */
public class ClassUtilities_toPrimitiveWrapperClass_8_SUTest {

    @Test
    public void testToPrimitiveWrapperClass() {
        // Mapping of primitive types to their expected wrapper classes
        Map<Class<?>, Class<?>> primitiveToWrapper = new HashMap<>();
        primitiveToWrapper.put(boolean.class, Boolean.class);
        primitiveToWrapper.put(byte.class,    Byte.class);
        primitiveToWrapper.put(char.class,    Character.class);
        primitiveToWrapper.put(short.class,   Short.class);
        primitiveToWrapper.put(int.class,     Integer.class);
        primitiveToWrapper.put(long.class,    Long.class);
        primitiveToWrapper.put(float.class,   Float.class);
        primitiveToWrapper.put(double.class,  Double.class);
        primitiveToWrapper.put(void.class,    Void.class);

        // Verify each primitive is converted to its wrapper
        for (Map.Entry<Class<?>, Class<?>> entry : primitiveToWrapper.entrySet()) {
            Class<?> primitive = entry.getKey();
            Class<?> expectedWrapper = entry.getValue();
            Class<?> actualWrapper = ClassUtilities.toPrimitiveWrapperClass(primitive);
            assertEquals("Primitive " + primitive.getName() + " should map to " + expectedWrapper.getName(),
                         expectedWrapper, actualWrapper);
        }

        // Non‑primitive types should be returned unchanged
        Class<?>[] nonPrimitives = {
                String.class,
                Object.class,
                Integer.class,   // already a wrapper
                ClassUtilities.class
        };

        for (Class<?> nonPrimitive : nonPrimitives) {
            Class<?> result = ClassUtilities.toPrimitiveWrapperClass(nonPrimitive);
            assertSame("Non‑primitive " + nonPrimitive.getName() + " should be returned unchanged",
                       nonPrimitive, result);
        }

        // Null argument should throw NullPointerException (as per typical contract)
        try {
            ClassUtilities.toPrimitiveWrapperClass(null);
            fail("Expected NullPointerException when passing null");
        } catch (NullPointerException expected) {
            // expected path
        }
    }
}
