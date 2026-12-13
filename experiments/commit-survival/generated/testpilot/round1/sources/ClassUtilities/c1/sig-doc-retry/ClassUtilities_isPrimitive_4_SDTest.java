package com.cedarsoftware.util;

import com.cedarsoftware.util.ClassUtilities;
import org.junit.Test;
import static org.junit.Assert.*;

public class ClassUtilities_isPrimitive_4_SDTest {

    @Test
    public void testIsPrimitive() {
        // Positive cases – Java primitives and their wrapper types (excluding Void, which is not treated as primitive)
        Class<?>[] primitiveAndWrappers = {
                boolean.class, Boolean.class,
                byte.class, Byte.class,
                char.class, Character.class,
                short.class, Short.class,
                int.class, Integer.class,
                long.class, Long.class,
                float.class, Float.class,
                double.class, Double.class,
                void.class               // only the primitive void is considered primitive here
        };

        for (Class<?> c : primitiveAndWrappers) {
            assertTrue("Expected " + c.getName() + " to be reported as primitive", ClassUtilities.isPrimitive(c));
        }

        // Negative cases – non‑primitive types (including Void, which is not considered primitive by ClassUtilities)
        Class<?>[] nonPrimitives = {
                String.class,
                Object.class,
                java.util.List.class,
                int[].class,
                Integer[].class,
                ClassUtilities.class,
                Void.class               // Void should be reported as non‑primitive
        };

        for (Class<?> c : nonPrimitives) {
            assertFalse("Expected " + c.getName() + " to NOT be reported as primitive", ClassUtilities.isPrimitive(c));
        }
    }
}
