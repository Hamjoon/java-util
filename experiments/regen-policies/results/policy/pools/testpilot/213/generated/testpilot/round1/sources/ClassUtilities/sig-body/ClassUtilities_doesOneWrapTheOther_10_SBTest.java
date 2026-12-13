package com.cedarsoftware.util;

import com.cedarsoftware.util.ClassUtilities;
import org.junit.Test;
import static org.junit.Assert.*;

import java.util.HashMap;
import java.util.Map;

/**
 * Tests for {@link ClassUtilities#doesOneWrapTheOther(Class, Class)}.
 */
public class ClassUtilities_doesOneWrapTheOther_10_SBTest {

    @Test
    public void testDoesOneWrapTheOther() {
        // Mapping of primitive types to their wrapper classes as used by ClassUtilities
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

        // Verify that each primitive correctly wraps its wrapper
        for (Map.Entry<Class<?>, Class<?>> entry : primitiveToWrapper.entrySet()) {
            Class<?> primitive = entry.getKey();
            Class<?> wrapper = entry.getValue();

            // Positive case: primitive -> wrapper should be true
            assertTrue("Expected " + primitive.getName() + " to wrap " + wrapper.getName(),
                    ClassUtilities.doesOneWrapTheOther(primitive, wrapper));

            // Negative case: wrapper -> primitive should be false (method is not symmetric)
            assertFalse("Did not expect " + wrapper.getName() + " to wrap " + primitive.getName(),
                    ClassUtilities.doesOneWrapTheOther(wrapper, primitive));
        }

        // Unrelated classes should return false
        assertFalse(ClassUtilities.doesOneWrapTheOther(String.class, Integer.class));
        assertFalse(ClassUtilities.doesOneWrapTheOther(Integer.class, String.class));

        // Same class (neither primitive nor wrapper) should return false
        assertFalse(ClassUtilities.doesOneWrapTheOther(Object.class, Object.class));

        // Null arguments – the implementation is expected to return false rather than throw
        // (if it throws, the test will fail, which is acceptable as it reveals a contract violation)
        try {
            assertFalse(ClassUtilities.doesOneWrapTheOther(null, Integer.class));
            assertFalse(ClassUtilities.doesOneWrapTheOther(Integer.class, null));
            assertFalse(ClassUtilities.doesOneWrapTheOther(null, null));
        } catch (Exception e) {
            fail("doesOneWrapTheOther should handle null arguments without throwing, but threw: " + e);
        }
    }
}
