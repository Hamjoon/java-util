package com.cedarsoftware.util;

import com.cedarsoftware.util.ReflectionUtils;
import org.junit.Test;
import static org.junit.Assert.*;

public class ReflectionUtils_call_18_SBDTest {

    // Simple class used for reflection calls
    private static class Sample {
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
    }

    @Test
    public void testCall() {
        Sample sample = new Sample();

        // 1. Invoke a method that returns a value
        Object greetResult = ReflectionUtils.call(sample, "greet", "World");
        assertEquals("Hello World", greetResult);

        // 2. Invoke a void method and verify side‑effect
        ReflectionUtils.call(sample, "setValue", 42);
        assertEquals(42, sample.getValue());

        // 3. Verify that invoking a non‑existent method throws IllegalArgumentException
        try {
            ReflectionUtils.call(sample, "nonExistentMethod");
            fail("Expected IllegalArgumentException for missing method");
        } catch (IllegalArgumentException expected) {
            // expected exception
        }
    }
}
