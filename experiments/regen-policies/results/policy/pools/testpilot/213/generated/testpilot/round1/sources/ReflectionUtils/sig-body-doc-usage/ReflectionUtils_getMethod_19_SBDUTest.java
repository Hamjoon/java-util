package com.cedarsoftware.util;

import com.cedarsoftware.util.ReflectionUtils;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Method;

/**
 * Tests for {@link ReflectionUtils#getMethod(Class, String, Class[])}.
 */
public class ReflectionUtils_getMethod_19_SBDUTest {

    // -------------------------------------------------------------------------
    // Helper classes used in the test
    // -------------------------------------------------------------------------

    /** Superclass containing a private method. */
    static class SuperClass {
        private String secret(String s) {
            return "secret:" + s;
        }
    }

    /** Subclass that inherits the private method and defines its own public method. */
    static class SubClass extends SuperClass {
        public int add(int a, int b) {
            return a + b;
        }
    }

    // -------------------------------------------------------------------------
    // Test
    // -------------------------------------------------------------------------

    @Test
    public void testGetMethod() throws Exception {
        // 1. Retrieve a public method declared in the subclass.
        Method addMethod = ReflectionUtils.getMethod(SubClass.class, "add", int.class, int.class);
        assertNotNull("add method should be found", addMethod);
        assertEquals("add", addMethod.getName());
        // invoke the method to ensure it is accessible
        Object addResult = addMethod.invoke(new SubClass(), 2, 3);
        assertEquals("add method should compute sum", 5, addResult);

        // 2. Retrieve a private method declared in the superclass.
        Method secretMethod = ReflectionUtils.getMethod(SubClass.class, "secret", String.class);
        assertNotNull("secret method should be found via inheritance", secretMethod);
        assertEquals("secret", secretMethod.getName());
        // invoke the private method – ReflectionUtils should have made it accessible.
        Object secretResult = secretMethod.invoke(new SubClass(), "hello");
        assertEquals("secret method should return concatenated string", "secret:hello", secretResult);

        // 3. Verify that a null class argument throws IllegalArgumentException.
        try {
            ReflectionUtils.getMethod(null, "any", new Class<?>[0]);
            fail("Expected IllegalArgumentException for null class");
        } catch (IllegalArgumentException e) {
            // expected
        }

        // 4. Verify that a null method name argument throws IllegalArgumentException.
        try {
            ReflectionUtils.getMethod(SubClass.class, null, new Class<?>[0]);
            fail("Expected IllegalArgumentException for null method name");
        } catch (IllegalArgumentException e) {
            // expected
        }

        // 5. Verify that a non‑existent method returns null.
        Method missing = ReflectionUtils.getMethod(SubClass.class, "doesNotExist", new Class<?>[0]);
        assertNull("Non‑existent method should return null", missing);
    }
}
