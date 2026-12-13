package com.cedarsoftware.util;

import com.cedarsoftware.util.ReflectionUtils;
import org.junit.Test;
import static org.junit.Assert.*;

public class ReflectionUtils_call_9_STest {

    // Simple bean used for reflection calls
    public static class TestBean {
        public String greet(String name) {
            return "Hello " + name;
        }

        public String combine(String a, String b) {
            return a + b;
        }

        public String hello() {
            return "hi";
        }

        public String varArgsMethod(String... parts) {
            return String.join("-", parts);
        }

        public Object returnNull() {
            return null;
        }
    }

    @Test
    public void testCall() {
        TestBean bean = new TestBean();

        // invoke a method with a single argument
        Object r1 = ReflectionUtils.call(bean, "greet", "Alice");
        assertEquals("Hello Alice", r1);

        // invoke a method with two arguments
        Object r2 = ReflectionUtils.call(bean, "combine", "foo", "bar");
        assertEquals("foobar", r2);

        // invoke a no‑argument method
        Object r3 = ReflectionUtils.call(bean, "hello");
        assertEquals("hi", r3);

        // invoke a var‑args method (pass a single array as the var‑args parameter)
        Object r4 = ReflectionUtils.call(bean, "varArgsMethod", new String[]{"a", "b", "c"});
        assertEquals("a-b-c", r4);

        // invoke a method that returns null
        Object r5 = ReflectionUtils.call(bean, "returnNull");
        assertNull(r5);
    }
}
