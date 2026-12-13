package com.cedarsoftware.util;

import com.cedarsoftware.util.ReflectionUtils;
import org.junit.Test;

import static org.junit.Assert.*;

public class ReflectionUtils_call_17_SBDUTest {

    /** Simple class used for reflection calls */
    public static class TestClass {
        public String greet(String name) {
            return "Hello " + name;
        }

        public void doNothing() {
            // intentionally empty
        }

        public void throwException() {
            throw new IllegalStateException("boom");
        }
    }

    @Test
    public void testCall() {
        TestClass instance = new TestClass();

        // 1. Successful call with return value
        Object greetResult = ReflectionUtils.call(instance, "greet", "World");
        assertEquals("Hello World", greetResult);

        // 2. Successful call to a void method should return null
        Object voidResult = ReflectionUtils.call(instance, "doNothing");
        assertNull(voidResult);

        // 3. Missing method should raise IllegalArgumentException
        try {
            ReflectionUtils.call(instance, "nonExistentMethod");
            fail("Expected IllegalArgumentException for missing method");
        } catch (IllegalArgumentException e) {
            // expected – message may vary, just ensure it's thrown
        }

        // 4. Null instance should raise IllegalArgumentException
        try {
            ReflectionUtils.call(null, "greet", "World");
            fail("Expected IllegalArgumentException for null instance");
        } catch (IllegalArgumentException e) {
            // expected
        }

        // 5. Null method name should raise IllegalArgumentException
        try {
            // Cast null to String to disambiguate the overloaded call method
            ReflectionUtils.call(instance, (String) null);
            fail("Expected IllegalArgumentException for null method name");
        } catch (IllegalArgumentException e) {
            // expected
        }

        // 6. Method that throws a checked/unchecked exception should be wrapped in RuntimeException
        try {
            ReflectionUtils.call(instance, "throwException");
            fail("Expected RuntimeException wrapping the target exception");
        } catch (RuntimeException e) {
            // The cause should be the original IllegalStateException
            assertTrue(e.getCause() instanceof IllegalStateException);
            assertEquals("boom", e.getCause().getMessage());
        }
    }
}
