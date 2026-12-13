package com.cedarsoftware.util;

import com.cedarsoftware.util.ReflectionUtils;
import org.junit.Test;
import static org.junit.Assert.*;

public class ReflectionUtils_call_9_SDTest {

    // Simple class with a few methods to be invoked via ReflectionUtils.call
    public static class Sample {
        public String greet() {
            return "hi";
        }

        public int sum(int a, int b) {
            return a + b;
        }

        public String concat(String a, String b) {
            return a + b;
        }

        public String withNull(Object o) {
            return o == null ? "null" : o.toString();
        }
    }

    @Test
    public void testCall() {
        Sample sample = new Sample();

        // No‑arg method
        Object resultGreet = ReflectionUtils.call(sample, "greet");
        assertEquals("hi", resultGreet);

        // Two‑int arguments (autoboxed to Integer)
        Object resultSum = ReflectionUtils.call(sample, "sum", 2, 3);
        assertEquals(5, resultSum);

        // Two‑String arguments
        Object resultConcat = ReflectionUtils.call(sample, "concat", "foo", "bar");
        assertEquals("foobar", resultConcat);

        // Method with a null argument
        Object resultNull = ReflectionUtils.call(sample, "withNull", (Object) null);
        assertEquals("null", resultNull);

        // Call the same method again to ensure the internal cache does not break subsequent calls
        Object resultSumAgain = ReflectionUtils.call(sample, "sum", 10, 20);
        assertEquals(30, resultSumAgain);
    }
}
