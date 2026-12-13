package com.cedarsoftware.util;

import com.cedarsoftware.util.ReflectionUtils;
import org.junit.Test;
import static org.junit.Assert.*;

public class ReflectionUtils_call_17_STest {

    // Simple target class with various method signatures
    static class Sample {
        private String greet(String a, String b) {
            return a + b;
        }

        public int add(int x, int y) {
            return x + y;
        }

        public String noArgs() {
            return "noargs";
        }
    }

    @Test
    public void testCall() {
        Sample target = new Sample();

        // Invoke a private method with two arguments
        Object greetResult = ReflectionUtils.call(target, "greet", new Object[]{"Hello", " World"});
        assertEquals("Hello World", greetResult);

        // Invoke a public method that uses primitive arguments
        Object addResult = ReflectionUtils.call(target, "add", new Object[]{5, 7});
        // ReflectionUtils returns boxed types for primitives
        assertEquals(12, ((Number) addResult).intValue());

        // Invoke a no‑argument method
        Object noArgsResult = ReflectionUtils.call(target, "noArgs", new Object[]{});
        assertEquals("noargs", noArgsResult);
    }
}
