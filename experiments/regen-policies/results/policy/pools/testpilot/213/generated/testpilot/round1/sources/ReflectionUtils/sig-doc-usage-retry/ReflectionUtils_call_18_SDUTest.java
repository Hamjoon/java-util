package com.cedarsoftware.util;

import com.cedarsoftware.util.ReflectionUtils;
import org.junit.Test;
import static org.junit.Assert.*;

public class ReflectionUtils_call_18_SDUTest {

    // Helper class with various methods to be invoked via reflection
    public static class Sample {
        public String concat(String a, String b) {
            return a + b;
        }

        public int add(int x, int y) {
            return x + y;
        }

        public void doNothing() {
            // intentionally empty
        }

        // Overloaded methods named "over"
        public String over() {
            return "zero";
        }

        public String over(String s) {
            return "one:" + s;
        }

        public String over(String s, int i) {
            return "two:" + s + i;
        }
    }

    @Test
    public void testCall() {
        Sample sample = new Sample();

        // Simple method with two String arguments
        Object concatResult = ReflectionUtils.call(sample, "concat", "Hello", "World");
        assertEquals("HelloWorld", concatResult);

        // Method returning a primitive int (auto‑boxed)
        Object addResult = ReflectionUtils.call(sample, "add", 2, 3);
        assertEquals(5, ((Integer) addResult).intValue());

        // Void method should return null
        Object voidResult = ReflectionUtils.call(sample, "doNothing");
        assertNull(voidResult);

        // Overloaded method with one argument – should pick the correct overload
        Object overOneResult = ReflectionUtils.call(sample, "over", "test");
        assertEquals("one:test", overOneResult);

        // Overloaded method with two arguments – should pick the correct overload
        Object overTwoResult = ReflectionUtils.call(sample, "over", "test", 7);
        assertEquals("two:test7", overTwoResult);

        // Attempt to call a non‑existent method – expect IllegalArgumentException
        try {
            ReflectionUtils.call(sample, "nonExistentMethod");
            fail("Expected IllegalArgumentException for missing method");
        } catch (IllegalArgumentException ignored) {
            // expected
        }

        // Null instance – expect IllegalArgumentException
        try {
            ReflectionUtils.call(null, "concat", "a", "b");
            fail("Expected IllegalArgumentException for null instance");
        } catch (IllegalArgumentException ignored) {
            // expected
        }

        // Null method name – expect IllegalArgumentException
        try {
            // Cast null to String to disambiguate the overloaded call method
            ReflectionUtils.call(sample, (String) null, "a");
            fail("Expected IllegalArgumentException for null method name");
        } catch (IllegalArgumentException ignored) {
            // expected
        }
    }
}
