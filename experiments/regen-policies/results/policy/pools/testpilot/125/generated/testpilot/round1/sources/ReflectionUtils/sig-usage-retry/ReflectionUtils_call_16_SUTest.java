package com.cedarsoftware.util;

import com.cedarsoftware.util.ReflectionUtils;
import org.junit.Test;

import java.lang.reflect.Method;

import static org.junit.Assert.*;

public class ReflectionUtils_call_16_SUTest {

    // Simple class used for reflection calls
    public static class Sample {
        public String concat(String s, int i) {
            return s + i;
        }

        public static int staticSum(int a, int b) {
            return a + b;
        }

        public String noArgs() {
            return "noArgs";
        }
    }

    @Test
    public void testCall() throws Exception {
        // 1. Instance method with parameters
        Method concatMethod = ReflectionUtils.getMethod(
                Sample.class,
                "concat",
                String.class,
                int.class);
        Sample sampleInstance = new Sample();
        Object concatResult = ReflectionUtils.call(sampleInstance, concatMethod, "test", 7);
        assertEquals("test7", concatResult);

        // 2. Static method (pass the class as the target)
        Method staticSumMethod = ReflectionUtils.getMethod(
                Sample.class,
                "staticSum",
                int.class,
                int.class);
        Object sumResult = ReflectionUtils.call(Sample.class, staticSumMethod, 4, 6);
        assertEquals(10, ((Number) sumResult).intValue());

        // 3. No‑argument method
        Method noArgsMethod = ReflectionUtils.getMethod(
                Sample.class,
                "noArgs");
        Object noArgsResult = ReflectionUtils.call(sampleInstance, noArgsMethod);
        assertEquals("noArgs", noArgsResult);
    }
}
