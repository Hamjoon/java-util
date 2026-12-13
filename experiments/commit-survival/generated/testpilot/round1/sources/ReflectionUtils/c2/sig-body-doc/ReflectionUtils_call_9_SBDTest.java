package com.cedarsoftware.util;

import com.cedarsoftware.util.ReflectionUtils;
import org.junit.Test;
import static org.junit.Assert.*;

public class ReflectionUtils_call_9_SBDTest {

    // Simple class with methods to be invoked via reflection
    public static class Sample {
        public String greet(String name) {
            return "Hello " + name;
        }

        public int add(int a, int b) {
            return a + b;
        }

        // Method with no arguments
        public String ping() {
            return "pong";
        }
    }

    @Test
    public void testCall() {
        Sample sample = new Sample();

        // Test invoking a method with a single argument
        Object greetResult = ReflectionUtils.call(sample, "greet", "World");
        assertEquals("Hello World", greetResult);

        // Test invoking a method with two arguments (primitive types are autoboxed)
        Object addResult = ReflectionUtils.call(sample, "add", 5, 7);
        assertEquals(12, ((Integer) addResult).intValue());

        // Test invoking a method with no arguments
        Object pingResult = ReflectionUtils.call(sample, "ping");
        assertEquals("pong", pingResult);
    }
}
