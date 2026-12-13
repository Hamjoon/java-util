package com.cedarsoftware.util;

import org.junit.jupiter.api.*;
import java.lang.reflect.Constructor;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import static org.junit.jupiter.api.Assertions.*;

class ClassUtilities_trySetAccessible_Test {

    /**
     * A class with a private constructor, method and field.
     */
    private static class Sample {

        private final String secret = "hidden";

        private Sample() {
        }

        private String reveal() {
            return secret;
        }
    }

    @Test
    @DisplayName("trySetAccessible makes a private constructor accessible")
    void testTrySetAccessibleOnPrivateConstructor() throws Exception {
        Constructor<Sample> ctor = Sample.class.getDeclaredConstructor();
        // Prior to invoking trySetAccessible the reflective flag should be false.
        // Using the deprecated isAccessible() method reflects the actual flag state,
        // independent of Java module accessibility rules.
        assertFalse(ctor.isAccessible(), "Constructor should not be accessible before call");
        ClassUtilities.trySetAccessible(ctor);
        assertTrue(ctor.isAccessible(), "Constructor should be accessible after trySetAccessible");
        // Verify that we can actually instantiate the class now.
        // (already true, but keep for clarity)
        ctor.setAccessible(true);
        Sample instance = ctor.newInstance();
        assertNotNull(instance, "Instance created via reflective constructor should not be null");
    }

    @Test
    @DisplayName("trySetAccessible makes a private method accessible")
    void testTrySetAccessibleOnPrivateMethod() throws Exception {
        Method method = Sample.class.getDeclaredMethod("reveal");
        // Prior to invoking trySetAccessible the reflective flag should be false.
        assertFalse(method.isAccessible(), "Method should not be accessible before call");
        ClassUtilities.trySetAccessible(method);
        assertTrue(method.isAccessible(), "Method should be accessible after trySetAccessible");
        // Invoke to ensure it works.
        Sample s = new Sample();
        String result = (String) method.invoke(s);
        assertEquals("hidden", result, "Method should return the expected value");
    }

    @Test
    @DisplayName("trySetAccessible makes a private field accessible")
    void testTrySetAccessibleOnPrivateField() throws Exception {
        Field field = Sample.class.getDeclaredField("secret");
        Sample s = new Sample();
        // Prior to invoking trySetAccessible the reflective flag should be false.
        assertFalse(field.isAccessible(), "Field should not be accessible before call");
        ClassUtilities.trySetAccessible(field);
        assertTrue(field.isAccessible(), "Field should be accessible after trySetAccessible");
        // Read the value to ensure accessibility works.
        String value = (String) field.get(s);
        assertEquals("hidden", value, "Field should contain the expected value");
    }

    @Test
    @DisplayName("trySetAccessible silently ignores a null argument")
    void testTrySetAccessibleWithNullDoesNotThrow() {
        // The method should simply return without throwing any exception.
        assertDoesNotThrow(() -> ClassUtilities.trySetAccessible(null), "Calling trySetAccessible with null should not throw");
    }

    @Test
    @DisplayName("trySetAccessible gracefully handles a null AccessibleObject")
    void testTrySetAccessibleNullHandledGracefully() {
        // The lambda inside safelyIgnoreException will receive a NPE,
        // which is caught and ignored, so the call must not throw.
        assertDoesNotThrow(() -> ClassUtilities.trySetAccessible(null), "Passing null should not result in an exception");
    }
}
