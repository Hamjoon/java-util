package com.cedarsoftware.util;

import com.cedarsoftware.util.ReflectionUtils;
import org.junit.Test;
import static org.junit.Assert.*;

public class ReflectionUtils_call_18_SUTest {

    // Simple class with various methods to be invoked via ReflectionUtils.call
    static class Sample {
        public String concat(String a, int b) {
            return a + b;
        }

        public static String staticMethod(String s) {
            return s.toUpperCase();
        }

        public String foo(String s) {
            return "String:" + s;
        }

        public String foo(int i) {
            return "Int:" + i;
        }
    }

    @Test
    public void testCall() {
        Sample instance = new Sample();

        // Instance method with mixed argument types
        Object result1 = ReflectionUtils.call(instance, "concat", "hi", 5);
        assertEquals("hi5", result1);

        // Static method invoked with the class object (instead of null)
        Object result2 = ReflectionUtils.call(Sample.class, "staticMethod", "test");
        assertEquals("TEST", result2);

        // Overloaded method – String parameter
        Object result3 = ReflectionUtils.call(instance, "foo", "abc");
        assertEquals("String:abc", result3);

        // Overloaded method – int parameter
        Object result4 = ReflectionUtils.call(instance, "foo", 7);
        assertEquals("Int:7", result4);
    }
}
