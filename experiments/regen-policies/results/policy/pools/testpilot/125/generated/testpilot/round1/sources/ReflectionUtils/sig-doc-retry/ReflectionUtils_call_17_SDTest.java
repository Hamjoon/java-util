package com.cedarsoftware.util;

import com.cedarsoftware.util.ReflectionUtils;
import org.junit.Test;
import static org.junit.Assert.*;

public class ReflectionUtils_call_17_SDTest {

    /** Simple target class used for reflection calls. */
    public static class Target {
        private int value = 0;

        public String greet(String name) {
            return "Hello " + name;
        }

        public void setValue(int v) {
            this.value = v;
        }

        public int getValue() {
            return this.value;
        }

        public void explode() {
            throw new IllegalStateException("boom");
        }
    }

    @Test
    public void testCall() {
        Target t = new Target();

        // 1. Normal method with return value
        Object result = ReflectionUtils.call(t, "greet", "World");
        assertEquals("Hello World", result);

        // 2. Void method should return null and actually change state
        Object voidResult = ReflectionUtils.call(t, "setValue", 42);
        assertNull(voidResult);
        assertEquals(42, t.getValue());

        // 3. Calling the same method again exercises the cache – result must be identical
        Object cachedResult = ReflectionUtils.call(t, "greet", "World");
        assertEquals("Hello World", cachedResult);

        // 4. Method that throws a runtime exception should be wrapped as RuntimeException
        try {
            ReflectionUtils.call(t, "explode");
            fail("Expected RuntimeException from explode()");
        } catch (RuntimeException e) {
            // The cause should be the original IllegalStateException
            assertTrue(e.getCause() instanceof IllegalStateException);
            assertEquals("boom", e.getCause().getMessage());
        }

        // 5. Non‑existent method name must result in IllegalArgumentException
        try {
            ReflectionUtils.call(t, "nonExistentMethod");
            fail("Expected IllegalArgumentException for missing method");
        } catch (IllegalArgumentException e) {
            // expected – message may vary, just ensure it's thrown
            assertTrue(e.getMessage().contains("nonExistentMethod"));
        }

        // 6. Null instance or method name should also throw IllegalArgumentException
        try {
            ReflectionUtils.call(null, "greet", "test");
            fail("Expected IllegalArgumentException for null instance");
        } catch (IllegalArgumentException ignored) { }

        try {
            // Cast null to String to select the correct overload
            ReflectionUtils.call(t, (String) null);
            fail("Expected IllegalArgumentException for null method name");
        } catch (IllegalArgumentException ignored) { }
    }
}
