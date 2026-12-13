package com.cedarsoftware.util;

import com.cedarsoftware.util.ReflectionUtils;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class ReflectionUtils_call_18_STest {

    // Simple target class with various methods to be invoked via reflection
    static class Sample {
        public String concat(String a, String b) { return a + b; }
        public int add(int x, int y) { return x + y; }
        public String greet() { return "hi"; }
        public String greet(String name) { return "hi " + name; }
        private String secret() { return "secret"; }
    }

    @Test
    public void testCall() throws Exception {
        Sample s = new Sample();

        // 1. Invoke a public method with two arguments
        Object result1 = ReflectionUtils.call(s, "concat", new Object[]{"Hello ", "World"});
        assertEquals("Hello World", result1);

        // 2. Invoke a method that takes primitive parameters (auto‑boxing should work)
        Object result2 = ReflectionUtils.call(s, "add", new Object[]{3, 4});
        assertEquals(7, ((Number) result2).intValue());

        // 3. Invoke an overloaded method with no arguments
        Object result3 = ReflectionUtils.call(s, "greet", new Object[]{});
        assertEquals("hi", result3);

        // 4. Invoke the overloaded method with a single argument
        Object result4 = ReflectionUtils.call(s, "greet", new Object[]{"Alice"});
        assertEquals("hi Alice", result4);

        // 5. Invoke a private method (ReflectionUtils should make it accessible)
        Object result5 = ReflectionUtils.call(s, "secret", new Object[]{});
        assertEquals("secret", result5);
    }
}
