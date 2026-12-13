package com.cedarsoftware.util;

import com.cedarsoftware.util.ReflectionUtils;
import org.junit.Test;

import java.lang.reflect.Method;

import static org.junit.Assert.*;

public class ReflectionUtils_call_8_STest {

    // Simple class used for reflection calls
    static class Sample {
        public String combine(String a, String b) {
            return a + b;
        }

        private int sum(int x, int y) {
            return x + y;
        }

        public static String staticCombine(String a, String b) {
            return a + b;
        }
    }

    @Test
    public void testCall() throws Exception {
        Sample bean = new Sample();

        // 1. Public instance method
        Method combineMethod = Sample.class.getMethod("combine", String.class, String.class);
        Object combineResult = ReflectionUtils.call(bean, combineMethod, "foo", "bar");
        assertEquals("foobar", combineResult);

        // 2. Private instance method (make it accessible)
        Method sumMethod = Sample.class.getDeclaredMethod("sum", int.class, int.class);
        sumMethod.setAccessible(true);
        Object sumResult = ReflectionUtils.call(bean, sumMethod, 3, 4);
        assertEquals(7, ((Integer) sumResult).intValue());

        // 3. Static method – pass the declaring class (or any non‑null object) as the target
        Method staticCombineMethod = Sample.class.getMethod("staticCombine", String.class, String.class);
        Object staticResult = ReflectionUtils.call(Sample.class, staticCombineMethod, "hi", "there");
        assertEquals("hithere", staticResult);
    }
}
