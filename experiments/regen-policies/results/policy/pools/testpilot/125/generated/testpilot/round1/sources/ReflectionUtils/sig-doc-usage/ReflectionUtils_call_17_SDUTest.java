package com.cedarsoftware.util;

import com.cedarsoftware.util.ReflectionUtils;
import org.junit.Test;
import static org.junit.Assert.*;

public class ReflectionUtils_call_17_SDUTest {

    /** Simple class used to exercise ReflectionUtils.call(...) */
    static class Sample {
        public String greet(String name) {
            return "Hello " + name;
        }

        public int add(int a, int b) {
            return a + b;
        }

        public void doSomething() {
            // intentionally empty
        }

        // Two overloads – the first declared one takes a String
        public String overloaded(String s) {
            return "String:" + s;
        }

        public String overloaded(Integer i) {
            return "Integer:" + i;
        }
    }

    @Test
    public void testCall() {
        Sample sample = new Sample();

        // 1. Simple public method returning a value
        Object greetResult = ReflectionUtils.call(sample, "greet", "World");
        assertEquals("Hello World", greetResult);

        // 2. Method with primitive arguments (auto‑boxing works)
        Object addResult = ReflectionUtils.call(sample, "add", 2, 3);
        assertEquals(5, ((Integer) addResult).intValue());

        // 3. Void method should return null
        Object voidResult = ReflectionUtils.call(sample, "doSomething");
        assertNull(voidResult);

        // 4. Overloaded method – the implementation selects the first matching method
        Object overloadResult = ReflectionUtils.call(sample, "overloaded", "test");
        assertEquals("String:test", overloadResult);

        // 5. Passing an argument type that does not match the first overload should fail
        try {
            ReflectionUtils.call(sample, "overloaded", Integer.valueOf(10));
            fail("Expected an exception due to argument type mismatch");
        } catch (IllegalArgumentException | RuntimeException e) {
            // Expected – ReflectionUtils converts reflection problems to runtime exceptions
        }

        // 6. Requesting a non‑existent method must throw IllegalArgumentException
        try {
            ReflectionUtils.call(sample, "nonExistentMethod");
            fail("Expected IllegalArgumentException for missing method");
        } catch (IllegalArgumentException e) {
            // Expected
        }
    }
}
