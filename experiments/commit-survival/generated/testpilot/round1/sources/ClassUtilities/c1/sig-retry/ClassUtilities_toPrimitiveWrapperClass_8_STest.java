package com.cedarsoftware.util;

import com.cedarsoftware.util.ClassUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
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
        primitiveToWrapper.put(byte.class,    Byte.class);
        primitiveToWrapper.put(char.class,    Character.class);
        primitiveToWrapper.put(short.class,   Short.class);
        primitiveToWrapper.put(int.class,     Integer.class);
        primitiveToWrapper.put(long.class,    Long.class);
        primitiveToWrapper.put(float.class,   Float.class);
        primitiveToWrapper.put(double.class,  Double.class);
        primitiveToWrapper.put(void.class,    Void.class);

        // Verify that each primitive is correctly mapped to its wrapper
        for (Map.Entry<Class<?>, Class<?>> entry : primitiveToWrapper.entrySet()) {
            Class<?> primitive = entry.getKey();
            Class<?> expectedWrapper = entry.getValue();
            Class<?> actualWrapper = ClassUtilities.toPrimitiveWrapperClass(primitive);
            assertThat("Wrapper for " + primitive.getName() + " should be " + expectedWrapper.getName(),
                       actualWrapper, Matchers.is(expectedWrapper));
        }

        // Non‑primitive types should be returned unchanged
        assertThat(ClassUtilities.toPrimitiveWrapperClass(String.class), Matchers.is(String.class));
        assertThat(ClassUtilities.toPrimitiveWrapperClass(Integer.class), Matchers.is(Integer.class));

        // Null input currently throws NullPointerException (method does not handle null)
        try {
            ClassUtilities.toPrimitiveWrapperClass(null);
            fail("Expected NullPointerException when passing null");
        } catch (NullPointerException expected) {
            // Expected behavior – test passes
        }
    }
}
